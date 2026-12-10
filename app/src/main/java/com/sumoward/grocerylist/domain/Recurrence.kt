package com.sumoward.grocerylist.domain

import com.sumoward.grocerylist.data.GroceryItem
import com.sumoward.grocerylist.data.Purchase
import kotlin.math.roundToInt

const val DAY_MS = 24L * 60 * 60 * 1000

enum class RepeatOption(val days: Int, val label: String) {
    NONE(0, "Doesn't repeat"),
    WEEKLY(7, "Every week"),
    FORTNIGHTLY(14, "Every 2 weeks"),
    MONTHLY(28, "Every 4 weeks"),
    ;

    companion object {
        fun labelFor(days: Int): String = entries.firstOrNull { it.days == days }?.label ?: "Every $days days"
    }
}

data class Suggestion(val item: GroceryItem, val reason: String)

object Recurrence {
    fun isDue(item: GroceryItem, now: Long): Boolean {
        if (item.repeatEveryDays <= 0 || item.onList) return false
        val last = item.lastBoughtAt ?: return true
        return now >= last + item.repeatEveryDays * DAY_MS
    }

    fun nextDueAt(item: GroceryItem): Long? {
        if (item.repeatEveryDays <= 0) return null
        return item.lastBoughtAt?.plus(item.repeatEveryDays * DAY_MS)
    }

    /** Average days between purchases, or null with fewer than two purchases. */
    fun averageIntervalDays(boughtAt: List<Long>): Double? {
        if (boughtAt.size < 2) return null
        val sorted = boughtAt.sorted()
        return (sorted.last() - sorted.first()).toDouble() / DAY_MS / (sorted.size - 1)
    }

    /**
     * Items that aren't on the list but probably should be: ones you buy regularly (but haven't
     * set to repeat) whose usual gap since the last purchase has passed.
     */
    fun suggestions(items: List<GroceryItem>, purchases: List<Purchase>, now: Long): List<Suggestion> {
        val byItem = purchases.groupBy({ it.itemId }, { it.boughtAt })
        return items.asSequence()
            .filter { !it.onList && it.repeatEveryDays <= 0 }
            .mapNotNull { item ->
                val times = byItem[item.id].orEmpty()
                val avg = averageIntervalDays(times) ?: return@mapNotNull null
                if (avg < 1) return@mapNotNull null
                val sinceDays = (now - times.max()).toDouble() / DAY_MS
                if (sinceDays < avg) return@mapNotNull null
                val reason = "Usually every ${avg.roundToInt()} days · last bought ${sinceDays.roundToInt()} days ago"
                Suggestion(item, reason) to sinceDays / avg
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .toList()
    }
}
