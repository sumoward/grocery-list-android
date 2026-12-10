package com.sumoward.grocerylist.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "items", indices = [Index(value = ["name"], unique = true)])
data class GroceryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: String = "",
    val onList: Boolean = false,
    val inBasket: Boolean = false,
    val repeatEveryDays: Int = 0,
    val isStaple: Boolean = false,
    val lastBoughtAt: Long? = null,
    val addedToListAt: Long? = null,
)

@Entity(
    tableName = "purchases",
    foreignKeys = [
        ForeignKey(
            entity = GroceryItem::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("itemId")],
)
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val boughtAt: Long,
)
