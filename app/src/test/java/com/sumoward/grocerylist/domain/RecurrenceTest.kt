package com.sumoward.grocerylist.domain

import com.sumoward.grocerylist.data.GroceryItem
import com.sumoward.grocerylist.data.Purchase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurrenceTest {
    private val now = 100 * DAY_MS
    private fun item(id: Long = 1, repeat: Int = 0, last: Long? = null, onList: Boolean = false) =
        GroceryItem(id = id, name = "Milk", category = Categories.DAIRY, repeatEveryDays = repeat, lastBoughtAt = last, onList = onList)

    @Test fun nonRepeatingItemIsNeverDue() = assertFalse(Recurrence.isDue(item(), now))

    @Test fun repeatingItemNeverBoughtIsDue() = assertTrue(Recurrence.isDue(item(repeat = 7), now))

    @Test fun weeklyItemDueAfterSevenDays() {
        assertFalse(Recurrence.isDue(item(repeat = 7, last = now - 6 * DAY_MS), now))
        assertTrue(Recurrence.isDue(item(repeat = 7, last = now - 7 * DAY_MS), now))
    }

    @Test fun fortnightlyItemNotDueAfterOneWeek() =
        assertFalse(Recurrence.isDue(item(repeat = 14, last = now - 8 * DAY_MS), now))

    @Test fun itemAlreadyOnListIsNotDue() =
        assertFalse(Recurrence.isDue(item(repeat = 7, last = now - 30 * DAY_MS, onList = true), now))

    @Test fun averageIntervalNeedsTwoPurchases() {
        assertNull(Recurrence.averageIntervalDays(listOf(now)))
        assertEquals(5.0, Recurrence.averageIntervalDays(listOf(0, 5 * DAY_MS, 10 * DAY_MS))!!, 0.001)
    }

    @Test fun suggestsOverdueRegularPurchases() {
        val bread = item(id = 1).copy(name = "Bread")
        val cheese = item(id = 2).copy(name = "Cheese")
        val purchases = listOf(
            Purchase(itemId = 1, boughtAt = now - 20 * DAY_MS),
            Purchase(itemId = 1, boughtAt = now - 15 * DAY_MS),
            Purchase(itemId = 1, boughtAt = now - 10 * DAY_MS),
            Purchase(itemId = 2, boughtAt = now - 30 * DAY_MS),
            Purchase(itemId = 2, boughtAt = now - 2 * DAY_MS),
        )
        val suggestions = Recurrence.suggestions(listOf(bread, cheese), purchases, now)
        assertEquals(listOf("Bread"), suggestions.map { it.item.name })
        assertEquals("Usually every 5 days · last bought 10 days ago", suggestions.single().reason)
    }

    @Test fun repeatLabels() {
        assertEquals("Every 2 weeks", RepeatOption.labelFor(14))
        assertEquals("Every 10 days", RepeatOption.labelFor(10))
    }
}
