package com.sumoward.grocerylist.domain

import java.net.URLEncoder

/**
 * Irish supermarkets. None of them offer a public product/price API, so we deep-link into
 * each shop's own online search instead.
 */
enum class Store(val displayName: String, private val searchUrlPrefix: String) {
    TESCO("Tesco", "https://www.tesco.ie/groceries/en-IE/search?query="),
    DUNNES("Dunnes Stores", "https://www.dunnesstoresgrocery.com/sm/delivery/rsid/258/results?q="),
    SUPERVALU("SuperValu", "https://shop.supervalu.ie/sm/delivery/rsid/5550/results?q="),
    LIDL("Lidl", "https://www.lidl.ie/q/search?q="),
    ;

    fun searchUrl(query: String): String = searchUrlPrefix + URLEncoder.encode(query.trim(), "UTF-8")
}
