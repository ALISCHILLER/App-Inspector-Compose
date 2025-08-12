package com.msa.appinspector.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.msa.appinspector.data.repository.LogRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

@HiltWorker
class LogRotationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val logRepository: LogRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        logRepository.rotateLogs()
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            val workRequest = OneTimeWorkRequestBuilder<LogRotationWorker>()
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(context).enqueue(workRequest)
        }
    }
}