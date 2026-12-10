package com.sumoward.grocerylist.data

import com.sumoward.grocerylist.domain.Categories
import com.sumoward.grocerylist.domain.ParsedItem
import com.sumoward.grocerylist.domain.Recurrence
import com.sumoward.grocerylist.domain.Staples
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for the grocery list. Currently backed by a local Room database;
 * a shared (e.g. Firebase) implementation can sit behind the same API to sync between phones.
 */
class GroceryRepository(
    private val dao: GroceryDao,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    val items: Flow<List<GroceryItem>> = dao.observeItems()
    val purchases: Flow<List<Purchase>> = dao.observePurchases()

    suspend fun seedStaplesIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(Staples.defaults.map { GroceryItem(name = it.name, category = it.category, isStaple = true) })
        }
    }

    suspend fun addToList(name: String, quantity: String = "", category: String? = null) {
        val trimmed = name.trim().replaceFirstChar { it.uppercase() }
        if (trimmed.isEmpty()) return
        val now = clock()
        val existing = dao.findByName(trimmed)
        if (existing != null) {
            dao.update(
                existing.copy(
                    onList = true,
                    inBasket = false,
                    quantity = quantity.ifBlank { existing.quantity },
                    addedToListAt = if (existing.onList) existing.addedToListAt else now,
                ),
            )
        } else {
            dao.insert(
                GroceryItem(
                    name = trimmed,
                    category = category ?: Categories.guess(trimmed),
                    quantity = quantity.trim(),
                    onList = true,
                    addedToListAt = now,
                ),
            )
        }
    }

    suspend fun addAll(parsed: List<ParsedItem>) {
        parsed.forEach { addToList(it.name, it.quantity) }
    }

    suspend fun setInBasket(item: GroceryItem, inBasket: Boolean) = dao.update(item.copy(inBasket = inBasket))

    suspend fun removeFromList(item: GroceryItem) = dao.update(item.copy(onList = false, inBasket = false))

    suspend fun update(item: GroceryItem) = dao.update(item)

    suspend fun delete(item: GroceryItem) = dao.delete(item)

    /** Marks everything in the basket as bought and clears it off the list. */
    suspend fun finishShopping(): Int {
        val now = clock()
        val bought = dao.getItems().filter { it.onList && it.inBasket }
        if (bought.isEmpty()) return 0
        dao.recordPurchases(
            bought.map { it.copy(onList = false, inBasket = false, lastBoughtAt = now) },
            bought.map { Purchase(itemId = it.id, boughtAt = now) },
        )
        return bought.size
    }

    /** Puts repeating items whose interval has elapsed back on the list. Returns how many were added. */
    suspend fun applyRecurring(): Int {
        val now = clock()
        val due = dao.getItems().filter { Recurrence.isDue(it, now) }
        if (due.isNotEmpty()) dao.updateAll(due.map { it.copy(onList = true, inBasket = false, addedToListAt = now) })
        return due.size
    }
}
