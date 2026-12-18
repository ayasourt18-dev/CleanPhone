package com.example.cleanphone

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private var workId: UUID? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)

        findViewById<Button>(R.id.btnClean)
            .setOnClickListener {
                startCleaning()
            }

        findViewById<Button>(R.id.btnCancel)
            .setOnClickListener {
                cancelCleaning()
            }

        weeklyCleaning()
    }

    private fun startCleaning() {

        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = OneTimeWorkRequestBuilder<CleanCacheWorker>()
            .setInputData(workDataOf("folder" to "images"))
            .setConstraints(constraints)
            .setInitialDelay(5, TimeUnit.SECONDS)
            .build()

        workId = request.id

        val wm = WorkManager.getInstance(this)

        wm.enqueue(request)

        wm.getWorkInfoByIdLiveData(request.id)
            .observe(this) { info ->

                if (info == null || workId != request.id)
                    return@observe

                when (info.state) {

                    WorkInfo.State.ENQUEUED ->
                        tvResult.text = "En attente..."

                    WorkInfo.State.RUNNING ->
                        tvResult.text = "Nettoyage en cours..."

                    WorkInfo.State.SUCCEEDED -> {
                        val n = info.outputData.getInt("deleted", 0)
                        tvResult.text = "$n fichiers supprimés"
                    }

                    WorkInfo.State.CANCELLED ->
                        tvResult.text = "Nettoyage annulé"

                    WorkInfo.State.FAILED ->
                        tvResult.text = "Échec du nettoyage"

                    else -> {}
                }
            }
    }

    private fun cancelCleaning() {
        workId?.let {
            WorkManager.getInstance(this).cancelWorkById(it)
        }
    }

    override fun onResume() {
        super.onResume()

        val prefs = getSharedPreferences("cleanphone", MODE_PRIVATE)

        val result = prefs.getString("last_result", "aucun")

        tvResult.text = "Dernier nettoyage : $result"
    }

    private fun weeklyCleaning() {

        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<CleanCacheWorker>(
            7, TimeUnit.DAYS
        )
            .setInitialDelay(7, TimeUnit.DAYS)
            .setInputData(workDataOf("folder" to "images"))
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "weekly_clean",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
    }
}