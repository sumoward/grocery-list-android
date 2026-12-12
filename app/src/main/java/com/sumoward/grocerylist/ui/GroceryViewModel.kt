package com.sumoward.grocerylist.ui

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sumoward.grocerylist.data.GroceryItem
import com.sumoward.grocerylist.data.GroceryRepository
import com.sumoward.grocerylist.data.Purchase
import com.sumoward.grocerylist.domain.Aisles
import com.sumoward.grocerylist.domain.ParsedItem
import com.sumoward.grocerylist.domain.Recurrence
import com.sumoward.grocerylist.domain.ShareFormatter
import com.sumoward.grocerylist.domain.Suggestion
import com.sumoward.grocerylist.domain.byAisle
import com.sumoward.grocerylist.domain.parseTypedItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Everything the screens show, worked out once per database change off the main thread. */
data class UiState(
    val loaded: Boolean = false,
    val items: List<GroceryItem> = emptyList(),
    val suggestions: List<Suggestion> = emptyList(),
    val toBuy: Aisles = emptyList(),
    val inBasket: List<GroceryItem> = emptyList(),
    val staples: Aisles = emptyList(),
    val repeating: List<GroceryItem> = emptyList(),
    val others: List<GroceryItem> = emptyList(),
) {
    val toBuyCount: Int = toBuy.sumOf { it.second.size }
    val onListCount: Int get() = toBuyCount + inBasket.size

    companion object {
        fun from(items: List<GroceryItem>, purchases: List<Purchase>, now: Long): UiState {
            val onList = items.filter { it.onList }
            val (inBasket, toBuy) = onList.partition { it.inBasket }
            val (repeating, others) = items.partition { it.repeatEveryDays > 0 }
            return UiState(
                loaded = true,
                items = items,
                suggestions = Recurrence.suggestions(items, purchases, now),
                toBuy = toBuy.byAisle(),
                inBasket = inBasket,
                staples = items.filter { it.isStaple }.byAisle(),
                repeating = repeating,
                others = others,
            )
        }
    }
}

/** A snackbar message, optionally with an action such as Undo. */
data class UiMessage(val text: String, val actionLabel: String? = null, val onAction: (() -> Unit)? = null)

private fun plural(count: Int, noun: String) = "$count $noun${if (count == 1) "" else "s"}"

class GroceryViewModel(private val repository: GroceryRepository) : ViewModel() {
    private val resumed = MutableStateFlow(0L)

    val state: StateFlow<UiState> = combine(repository.items, repository.purchases, resumed) { items, purchases, _ ->
        UiState.from(items, purchases, System.currentTimeMillis())
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
    val messages: SharedFlow<UiMessage> = _messages

    private fun message(text: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        viewModelScope.launch { _messages.emit(UiMessage(text, actionLabel, onAction)) }
    }

    init {
        viewModelScope.launch { repository.seedStaplesIfEmpty() }
    }

    fun refreshRecurring() = viewModelScope.launch {
        resumed.value = System.currentTimeMillis()
        val added = repository.applyRecurring()
        if (added > 0) message("Added ${plural(added, "repeating item")} to your list")
    }

    /** Adds typed text, which may hold several comma-separated items and quantities. */
    fun add(text: String) = viewModelScope.launch {
        val parsed = parseTypedItems(text)
        when (parsed.size) {
            0 -> return@launch
            1 -> repository.addToList(parsed[0].name, parsed[0].quantity)
            else -> {
                repository.addAll(parsed)
                message("Added ${plural(parsed.size, "item")}")
            }
        }
    }

    fun addItem(item: GroceryItem) = viewModelScope.launch { repository.putOnList(item) }

    private val _pendingImport = MutableStateFlow<List<ParsedItem>>(emptyList())

    /** Items parsed from text shared into the app, awaiting the user's confirmation. */
    val pendingImport: StateFlow<List<ParsedItem>> = _pendingImport

    fun importText(text: String) {
        _pendingImport.value = ShareFormatter.parse(text)
    }

    fun confirmImport() = viewModelScope.launch {
        val parsed = _pendingImport.value
        _pendingImport.value = emptyList()
        repository.addAll(parsed)
        message("Added ${plural(parsed.size, "item")} from shared text")
    }

    fun cancelImport() {
        _pendingImport.value = emptyList()
    }

    fun setInBasket(item: GroceryItem, inBasket: Boolean) = viewModelScope.launch { repository.setInBasket(item, inBasket) }

    fun removeFromList(item: GroceryItem) = viewModelScope.launch {
        repository.removeFromList(item)
        message("Removed ${item.name}", "Undo") { viewModelScope.launch { repository.restoreToList(item) } }
    }

    fun uncheckAll() = viewModelScope.launch {
        val count = repository.uncheckAll()
        if (count > 0) message("Took ${plural(count, "item")} back out of the basket")
    }

    fun update(item: GroceryItem) = viewModelScope.launch {
        try {
            repository.update(item)
        } catch (_: SQLiteConstraintException) {
            message("There's already an item called ${item.name}")
            return@launch
        }
        refreshRecurring()
    }

    fun delete(item: GroceryItem) = viewModelScope.launch {
        repository.delete(item)
        message("Deleted ${item.name}")
    }

    fun finishShopping() = viewModelScope.launch {
        val count = repository.finishShopping()
        if (count > 0) message("Nice one! ${plural(count, "item")} marked as bought")
    }

    fun shareText(): String = ShareFormatter.format(state.value.items)

    class Factory(private val repository: GroceryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GroceryViewModel(repository) as T
    }
}
