package com.sumoward.grocerylist.ui

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sumoward.grocerylist.data.GroceryItem
import com.sumoward.grocerylist.data.GroceryRepository
import com.sumoward.grocerylist.domain.ParsedItem
import com.sumoward.grocerylist.domain.Recurrence
import com.sumoward.grocerylist.domain.ShareFormatter
import com.sumoward.grocerylist.domain.Suggestion
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiState(
    val items: List<GroceryItem> = emptyList(),
    val suggestions: List<Suggestion> = emptyList(),
) {
    val onList: List<GroceryItem> get() = items.filter { it.onList }
    val staples: List<GroceryItem> get() = items.filter { it.isStaple }
}

class GroceryViewModel(private val repository: GroceryRepository) : ViewModel() {
    private val resumed = MutableStateFlow(0L)

    val state: StateFlow<UiState> = combine(repository.items, repository.purchases, resumed) { items, purchases, _ ->
        UiState(items, Recurrence.suggestions(items, purchases, System.currentTimeMillis()))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages

    init {
        viewModelScope.launch {
            repository.seedStaplesIfEmpty()
            refreshRecurring()
        }
    }

    fun refreshRecurring() = viewModelScope.launch {
        resumed.value = System.currentTimeMillis()
        val added = repository.applyRecurring()
        if (added > 0) _messages.emit("Added $added repeating item${if (added == 1) "" else "s"} to your list")
    }

    fun add(name: String, quantity: String = "") = viewModelScope.launch { repository.addToList(name, quantity) }

    fun addItem(item: GroceryItem) = viewModelScope.launch { repository.addToList(item.name) }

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
        _messages.emit("Added ${parsed.size} item${if (parsed.size == 1) "" else "s"} from shared text")
    }

    fun cancelImport() {
        _pendingImport.value = emptyList()
    }

    fun setInBasket(item: GroceryItem, inBasket: Boolean) = viewModelScope.launch { repository.setInBasket(item, inBasket) }

    fun removeFromList(item: GroceryItem) = viewModelScope.launch { repository.removeFromList(item) }

    fun update(item: GroceryItem) = viewModelScope.launch {
        try {
            repository.update(item)
        } catch (_: SQLiteConstraintException) {
            _messages.emit("There's already an item called ${item.name}")
            return@launch
        }
        refreshRecurring()
    }

    fun delete(item: GroceryItem) = viewModelScope.launch { repository.delete(item) }

    fun finishShopping() = viewModelScope.launch {
        val count = repository.finishShopping()
        if (count > 0) _messages.emit("Nice one! $count item${if (count == 1) "" else "s"} marked as bought")
    }

    fun shareText(): String = ShareFormatter.format(state.value.items)

    class Factory(private val repository: GroceryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GroceryViewModel(repository) as T
    }
}
