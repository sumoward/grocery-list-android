package com.sumoward.grocerylist.domain

import com.sumoward.grocerylist.data.GroceryItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareFormatterTest {
    @Test fun formatsGroupedByCategoryInStoreOrder() {
        val items = listOf(
            GroceryItem(name = "Toilet roll", category = Categories.HOUSEHOLD, onList = true),
            GroceryItem(name = "Milk", category = Categories.DAIRY, quantity = "2L", onList = true),
            GroceryItem(name = "Bananas", category = Categories.FRUIT_VEG, onList = true),
            GroceryItem(name = "Eggs", category = Categories.DAIRY, onList = true, inBasket = true),
            GroceryItem(name = "Rice", category = Categories.PANTRY, onList = false),
        )
        val expected = """
            Grocery list (3)

            *Fruit & Veg*
            • Bananas

            *Dairy & Eggs*
            • Milk (2L)

            *Household*
            • Toilet roll
        """.trimIndent()
        assertEquals(expected, ShareFormatter.format(items))
    }

    @Test fun roundTripsItsOwnFormat() {
        val items = listOf(
            GroceryItem(name = "Milk", category = Categories.DAIRY, quantity = "2L", onList = true),
            GroceryItem(name = "Bread", category = Categories.BAKERY, onList = true),
        )
        assertEquals(
            listOf(ParsedItem("Bread"), ParsedItem("Milk", "2L")),
            ShareFormatter.parse(ShareFormatter.format(items)),
        )
    }

    @Test fun parsesTypicalWhatsAppMessages() {
        val text = """
            - milk
            * 2 bread
            1. Eggs (dozen)
            [x] Cheese
            nappies, wipes, Milk
        """.trimIndent()
        assertEquals(
            listOf(
                ParsedItem("milk"),
                ParsedItem("bread", "2"),
                ParsedItem("Eggs", "dozen"),
                ParsedItem("Cheese"),
                ParsedItem("nappies"),
                ParsedItem("wipes"),
            ),
            ShareFormatter.parse(text),
        )
    }

    @Test fun keepsDecimalQuantities() =
        assertEquals(listOf(ParsedItem("mince", "0.5 kg")), ShareFormatter.parse("0.5 kg mince"))

    @Test fun keepsVariantInNameWhenQuantityFollows() =
        assertEquals(listOf(ParsedItem("Milk (lactose free)", "2L")), ShareFormatter.parse("• Milk (lactose free) (2L)"))

    @Test fun stripsNumberingWithoutSpace() =
        assertEquals(listOf(ParsedItem("Milk"), ParsedItem("Eggs")), ShareFormatter.parse("1)Milk\n2.Eggs"))
}
