package com.sumoward.grocerylist.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryDao {
    @Query("SELECT * FROM items ORDER BY name COLLATE NOCASE")
    fun observeItems(): Flow<List<GroceryItem>>

    @Query("SELECT * FROM purchases ORDER BY boughtAt")
    fun observePurchases(): Flow<List<Purchase>>

    @Query("SELECT * FROM items")
    suspend fun getItems(): List<GroceryItem>

    @Query("SELECT * FROM items WHERE onList = 1 AND inBasket = 1")
    suspend fun getInBasket(): List<GroceryItem>

    @Query("SELECT * FROM items WHERE repeatEveryDays > 0 AND onList = 0")
    suspend fun getRepeatingOffList(): List<GroceryItem>

    @Query("SELECT * FROM items WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findByName(name: String): GroceryItem?

    @Query("SELECT COUNT(*) FROM items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: GroceryItem): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<GroceryItem>)

    @Update
    suspend fun update(item: GroceryItem)

    @Update
    suspend fun updateAll(items: List<GroceryItem>)

    @Delete
    suspend fun delete(item: GroceryItem)

    @Query("UPDATE items SET inBasket = 0 WHERE onList = 1 AND inBasket = 1")
    suspend fun uncheckAll(): Int

    @Query("UPDATE items SET onList = 1, inBasket = 0, addedToListAt = CASE WHEN onList = 1 THEN addedToListAt ELSE :now END WHERE id = :id")
    suspend fun putOnList(id: Long, now: Long)

    @Query("UPDATE items SET onList = 1, inBasket = :inBasket WHERE id = :id")
    suspend fun restoreToList(id: Long, inBasket: Boolean)

    @Insert
    suspend fun insertPurchases(purchases: List<Purchase>)

    @Transaction
    suspend fun recordPurchases(bought: List<GroceryItem>, purchases: List<Purchase>) {
        updateAll(bought)
        insertPurchases(purchases)
    }
}
