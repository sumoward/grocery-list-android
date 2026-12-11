package com.sumoward.grocerylist.domain

object Categories {
    const val FRUIT_VEG = "Fruit & Veg"
    const val BAKERY = "Bakery"
    const val DAIRY = "Dairy & Eggs"
    const val MEAT_FISH = "Meat & Fish"
    const val PANTRY = "Pantry"
    const val FROZEN = "Frozen"
    const val DRINKS = "Drinks"
    const val HOUSEHOLD = "Household"
    const val TOILETRIES = "Toiletries"
    const val BABY_PET = "Baby & Pet"
    const val OTHER = "Other"

    /** Rough order you'd walk an Irish supermarket in. */
    val all = listOf(FRUIT_VEG, BAKERY, DAIRY, MEAT_FISH, PANTRY, FROZEN, DRINKS, HOUSEHOLD, TOILETRIES, BABY_PET, OTHER)

    private val keywords: Map<String, List<String>> = mapOf(
        FRUIT_VEG to listOf(
            "apple", "banana", "orange", "lemon", "lime", "grape", "berr", "pear", "melon", "potato", "spud",
            "onion", "garlic", "carrot", "tomato", "lettuce", "salad", "spinach", "broccoli", "pepper", "cucumber",
            "mushroom", "avocado", "celery", "leek", "parsnip", "turnip", "courgette", "cabbage", "herb", "fruit", "veg",
        ),
        BAKERY to listOf("bread", "loaf", "roll", "bagel", "wrap", "scone", "croissant", "brack", "cake", "pitta"),
        DAIRY to listOf("milk", "butter", "cheese", "yog", "cream", "egg", "kerrygold", "dairygold", "creme"),
        MEAT_FISH to listOf(
            "chicken", "beef", "mince", "pork", "ham", "bacon", "rasher", "sausage", "lamb", "steak", "turkey",
            "fish", "salmon", "cod", "tuna", "prawn", "pudding",
        ),
        FROZEN to listOf("frozen", "ice cream", "chips", "peas", "pizza", "fish fingers"),
        DRINKS to listOf("water", "juice", "coke", "cola", "beer", "wine", "cider", "squash", "mineral", "lucozade", "7up"),
        HOUSEHOLD to listOf(
            "toilet roll", "kitchen roll", "bin bag", "washing", "detergent", "fabric", "dishwasher", "bleach",
            "cleaner", "sponge", "foil", "cling", "battery", "batteries", "bulb", "tissue", "firelighter", "briquette",
        ),
        TOILETRIES to listOf(
            "toothpaste", "toothbrush", "shampoo", "conditioner", "soap", "shower", "deodorant", "razor",
            "floss", "mouthwash", "sun cream", "plaster", "paracetamol", "nurofen", "lotion",
        ),
        BABY_PET to listOf("nappies", "nappy", "wipes", "formula", "dog", "cat", "pet", "litter"),
        PANTRY to listOf(
            "tea", "coffee", "sugar", "flour", "pasta", "rice", "cereal", "porridge", "oats", "bean", "soup", "sauce",
            "oil", "vinegar", "salt", "spice", "stock", "jam", "honey", "peanut", "biscuit", "crisp", "chocolate",
            "ketchup", "mayo", "mustard", "tin", "noodle", "lentil", "nut",
        ),
    )

    // Longer keywords first so "ice cream" beats "cream", "fish fingers" beats "fish", etc.
    private val keywordsByLength: List<Pair<String, String>> =
        keywords.flatMap { (category, words) -> words.map { it to category } }.sortedByDescending { it.first.length }

    private val order: Map<String, Int> = all.withIndex().associate { (index, category) -> category to index }

    fun guess(name: String): String {
        val lower = name.lowercase()
        return keywordsByLength.firstOrNull { lower.contains(it.first) }?.second ?: OTHER
    }

    fun sortKey(category: String): Int = order[category] ?: all.size
}
