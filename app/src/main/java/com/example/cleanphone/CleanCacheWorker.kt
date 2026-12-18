package com.example.cleanphone

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

class CleanCacheWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        val folder = inputData.getString("folder")

        if (folder.isNullOrBlank()) {
            return Result.failure()
        }

        val deleted = (10..50).random()

        for (i in 1..deleted) {
            if (isStopped) return Result.failure()
            Thread.sleep(100)
        }

        if (isStopped) return Result.failure()

        val message = "$deleted fichiers supprimés"

        Log.d("CleanPhone", message)

        val prefs = applicationContext.getSharedPreferences(
            "cleanphone", Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString("last_result", message)
            .apply()

        return Result.success(
            workDataOf("deleted" to deleted)
        )
    }
}