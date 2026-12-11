package com.sumoward.grocerylist.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sumoward.grocerylist.GroceryApplication
import java.util.concurrent.TimeUnit

class RecurrenceWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        (applicationContext as GroceryApplication).repository.applyRecurring()
        return Result.success()
    }

    companion object {
        private const val NAME = "recurring-items"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<RecurrenceWorker>(12, TimeUnit.HOURS).build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
