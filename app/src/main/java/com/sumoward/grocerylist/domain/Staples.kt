package com.sumoward.grocerylist.domain

data class Staple(val name: String, val category: String)

/** The "what am I forgetting?" checklist people commonly run out of. */
object Staples {
    val defaults: List<Staple> = listOf(
        Categories.FRUIT_VEG to listOf("Bananas", "Apples", "Potatoes", "Onions", "Carrots", "Tomatoes", "Lettuce"),
        Categories.BAKERY to listOf("Bread", "Wraps"),
        Categories.DAIRY to listOf("Milk", "Butter", "Eggs", "Cheese", "Yoghurt"),
        Categories.MEAT_FISH to listOf("Chicken", "Mince", "Rashers", "Sausages", "Ham"),
        Categories.PANTRY to listOf("Tea bags", "Coffee", "Sugar", "Pasta", "Rice", "Cereal", "Porridge oats", "Baked beans", "Olive oil", "Salt"),
        Categories.FROZEN to listOf("Frozen peas", "Ice cream"),
        Categories.DRINKS to listOf("Orange juice", "Sparkling water"),
        Categories.HOUSEHOLD to listOf(
            "Toilet roll", "Kitchen roll", "Washing-up liquid", "Dishwasher tablets", "Laundry detergent",
            "Bin bags", "Tinfoil", "Batteries", "Light bulbs",
        ),
        Categories.TOILETRIES to listOf("Toothpaste", "Shampoo", "Shower gel", "Deodorant", "Paracetamol"),
    ).flatMap { (category, names) -> names.map { Staple(it, category) } }
}
