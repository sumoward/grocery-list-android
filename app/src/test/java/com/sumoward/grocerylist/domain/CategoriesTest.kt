package com.sumoward.grocerylist.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoriesTest {
    @Test fun guessesCommonItems() {
        assertEquals(Categories.DAIRY, Categories.guess("Avonmore milk"))
        assertEquals(Categories.FROZEN, Categories.guess("Ice cream"))
        assertEquals(Categories.MEAT_FISH, Categories.guess("Rashers"))
        assertEquals(Categories.HOUSEHOLD, Categories.guess("Toilet roll"))
        assertEquals(Categories.OTHER, Categories.guess("Birthday card"))
    }

    @Test fun storeSearchUrlsAreEncoded() {
        assertEquals("https://www.tesco.ie/groceries/en-IE/search?query=tea+bags", Store.TESCO.searchUrl(" tea bags "))
    }
}
