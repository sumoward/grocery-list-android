package com.sumoward.grocerylist

import android.app.Application
import com.sumoward.grocerylist.data.GroceryDatabase
import com.sumoward.grocerylist.data.GroceryRepository
import com.sumoward.grocerylist.work.RecurrenceWorker

class GroceryApplication : Application() {
    val repository: GroceryRepository by lazy {
        GroceryRepository(GroceryDatabase.create(this).groceryDao())
    }

    override fun onCreate() {
        super.onCreate()
        RecurrenceWorker.schedule(this)
    }
}
