package com.sumoward.grocerylist.domain

import com.sumoward.grocerylist.data.GroceryItem

data class ParsedItem(val name: String, val quantity: String = "")

object ShareFormatter {
    /** WhatsApp-friendly text: categories in *bold*, one bullet per item. */
    fun format(items: List<GroceryItem>): String {
        val toBuy = items.filter { it.onList && !it.inBasket }
        if (toBuy.isEmpty()) return "Grocery list: nothing needed right now."
        val body = toBuy.groupBy { it.category }
            .toSortedMap(compareBy({ Categories.sortKey(it) }, { it }))
            .map { (category, group) ->
                "*$category*\n" + group.sortedBy { it.name.lowercase() }.joinToString("\n") { item ->
                    "• " + item.name + if (item.quantity.isNotBlank()) " (${item.quantity})" else ""
                }
            }
            .joinToString("\n\n")
        return "Grocery list (${toBuy.size})\n\n$body"
    }

    private val bullet = Regex("""^\s*(?:[-*•·+]\s*|\d+[.)](?!\d)\s*|\[ ?[xX ]?\]\s*)""")
    private val trailingQuantity = Regex("""^(.*\S)\s*\(([^()]+)\)\s*$""")
    private val leadingQuantity = Regex("""^(\d+(?:\.\d+)?\s*(?:x|kg|g|l|ml|pack|packs|dozen)?)\s+(.+)$""", RegexOption.IGNORE_CASE)

    /** Splits on commas that aren't inside "(…)", so "Milk (1,5L), bread" stays two items. */
    private fun splitOutsideBrackets(line: String): List<String> {
        val parts = mutableListOf<String>()
        var depth = 0
        var start = 0
        line.forEachIndexed { i, c ->
            when (c) {
                '(' -> depth++
                ')' -> if (depth > 0) depth--
                ',' -> if (depth == 0) { parts += line.substring(start, i); start = i + 1 }
            }
        }
        if (depth > 0) return line.split(',')
        parts += line.substring(start)
        return parts
    }

    /** Parses a pasted/shared list (e.g. forwarded from WhatsApp) into items. */
    fun parse(text: String): List<ParsedItem> =
        text.lines()
            .flatMap { line -> if (bullet.containsMatchIn(line) || !line.contains(',')) listOf(line) else splitOutsideBrackets(line) }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .filterNot { it.startsWith("*") && it.endsWith("*") && it.length > 1 }
            .filterNot { it.startsWith("Grocery list", ignoreCase = true) }
            .map { it.replace(bullet, "").trim().trim('*', '_').trim() }
            .filter { it.isNotEmpty() }
            .map { line ->
                trailingQuantity.matchEntire(line)?.let { ParsedItem(it.groupValues[1].trim(), it.groupValues[2].trim()) }
                    ?: leadingQuantity.matchEntire(line)?.let { ParsedItem(it.groupValues[2].trim(), it.groupValues[1].trim()) }
                    ?: ParsedItem(line)
            }
            .distinctBy { it.name.lowercase() }
}
