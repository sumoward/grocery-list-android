package com.sumoward.grocerylist.domain

import com.sumoward.grocerylist.data.GroceryItem
import com.sumoward.grocerylist.ui.UiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListSectionsTest {
    private fun item(id: Long, name: String, category: String = Categories.guess(name), onList: Boolean = false, inBasket: Boolean = false, repeat: Int = 0) =
        GroceryItem(id = id, name = name, category = category, onList = onList, inBasket = inBasket, repeatEveryDays = repeat)

    @Test fun aislesFollowShopOrder() {
        val aisles = listOf(item(1, "Bin bags"), item(2, "Milk"), item(3, "Bananas")).byAisle()
        assertEquals(listOf(Categories.FRUIT_VEG, Categories.DAIRY, Categories.HOUSEHOLD), aisles.map { it.first })
    }

    @Test fun typedTextAddsSeveralItemsWithQuantities() {
        assertEquals(
            listOf(ParsedItem("milk"), ParsedItem("bread", "2"), ParsedItem("Eggs", "12")),
            parseTypedItems("milk, 2 bread, Eggs (12)"),
        )
    }

    @Test fun commasInsideQuantitiesDoNotSplitItems() {
        assertEquals(listOf(ParsedItem("Milk", "1,5L"), ParsedItem("bread")), parseTypedItems("Milk (1,5L), bread"))
        assertEquals(listOf(ParsedItem("milk"), ParsedItem("bread")), parseTypedItems("milk, 2) bread"))
        assertEquals(
            listOf(ParsedItem("milk (2"), ParsedItem("bread"), ParsedItem("eggs")),
            parseTypedItems("milk (2, bread, eggs"),
        )
        assertEquals(
            listOf(ParsedItem("Milk", "1,5L"), ParsedItem("eggs (2"), ParsedItem("bread")),
            parseTypedItems("Milk (1,5L), eggs (2, bread"),
        )
    }

    @Test fun autocompleteRanksPrefixMatchesFirstAndSkipsItemsOnList() {
        val items = listOf(
            item(1, "Brown bread"),
            item(2, "Bread"),
            item(3, "Breadsticks", onList = true),
            item(4, "Shortbread"),
            item(5, "Milk"),
        )
        assertEquals(listOf("Bread", "Brown bread", "Shortbread"), autocomplete(items, "bread").map { it.name })
        assertTrue(autocomplete(items, " ").isEmpty())
    }

    @Test fun uiStateSplitsListBasketAndRepeating() {
        val state = UiState.from(
            listOf(
                item(1, "Milk", onList = true),
                item(2, "Bread", onList = true, inBasket = true),
                item(3, "Bin bags", repeat = 14),
            ),
            emptyList(),
            now = 0,
        )
        assertEquals(1, state.toBuyCount)
        assertEquals(2, state.onListCount)
        assertEquals(listOf("Bread"), state.inBasket.map { it.name })
        assertEquals(listOf("Bin bags"), state.repeating.map { it.name })
        assertEquals(listOf("Milk", "Bread"), state.others.map { it.name })
    }
}
