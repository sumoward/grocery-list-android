package com.sumoward.grocerylist

import android.app.Application
import androidx.room.withTransaction
import com.sumoward.grocerylist.data.GroceryDatabase
import com.sumoward.grocerylist.data.GroceryRepository
import com.sumoward.grocerylist.work.RecurrenceWorker

class GroceryApplication : Application() {
    val repository: GroceryRepository by lazy {
        val db = GroceryDatabase.create(this)
        GroceryRepository(db.groceryDao(), inTransaction = { block -> db.withTransaction { block() } })
    }

    override fun onCreate() {
        super.onCreate()
        RecurrenceWorker.schedule(this)
    }
}
