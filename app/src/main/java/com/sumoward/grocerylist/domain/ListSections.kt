package com.sumoward.grocerylist.domain

import com.sumoward.grocerylist.data.GroceryItem

/** Items grouped by aisle, in the order you'd walk the shop. */
typealias Aisles = List<Pair<String, List<GroceryItem>>>

fun List<GroceryItem>.byAisle(): Aisles =
    groupBy { it.category }.toList().sortedWith(compareBy({ Categories.sortKey(it.first) }, { it.first }))

/**
 * Typed text to add to the list. Accepts several items at once ("milk, bread, 6 eggs") and
 * quantities ("2 milk", "milk (2L)"), using the same rules as lists shared from WhatsApp.
 */
fun parseTypedItems(text: String): List<ParsedItem> = ShareFormatter.parse(text)

/**
 * Known items not already on the list whose name matches what's being typed, best matches first
 * (name starts with the query, then a word starts with it, then it appears anywhere).
 */
fun autocomplete(items: List<GroceryItem>, query: String, limit: Int = 6): List<GroceryItem> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return items.asSequence()
        .filter { !it.onList }
        .mapNotNull { item ->
            val name = item.name.lowercase()
            val rank = when {
                name.startsWith(q) -> 0
                name.split(' ', '-').any { it.startsWith(q) } -> 1
                name.contains(q) -> 2
                else -> return@mapNotNull null
            }
            item to rank
        }
        .sortedWith(compareBy({ it.second }, { it.first.name.lowercase() }))
        .take(limit)
        .map { it.first }
        .toList()
}
