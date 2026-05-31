package com.aquasmart.iot.utils

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.data.models.TemperatureStatus
import com.aquasmart.iot.data.models.toTemperatureStatus
import com.aquasmart.iot.data.repository.TemperatureRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class TemperatureMonitorWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val temperatureRepository: TemperatureRepository,
    private val sessionManager: SessionManager
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val deviceId = sessionManager.activeDeviceId.first() ?: return Result.success()

        return when (val result = temperatureRepository.getCurrentTemperature(deviceId)) {
            is NetworkResult.Success -> {
                result.data.data?.let { temp ->
                    val status = temp.temperature.toTemperatureStatus()
                    when (status) {
                        TemperatureStatus.TOO_COLD -> {
                            NotificationHelper.showTemperatureAlert(
                                applicationContext,
                                "⚠️ Water Too Cold!",
                                "Temperature: ${temp.temperature}°C - Below safe range (24°C)"
                            )
                        }
                        TemperatureStatus.TOO_HOT -> {
                            NotificationHelper.showTemperatureAlert(
                                applicationContext,
                                "⚠️ Water Too Hot!",
                                "Temperature: ${temp.temperature}°C - Above safe range (32°C)"
                            )
                        }
                        else -> {}
                    }
                }
                Result.success()
            }
            is NetworkResult.Error -> Result.retry()
            else -> Result.success()
        }
    }

    companion object {
        const val WORK_NAME = "temperature_monitor"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<TemperatureMonitorWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 5, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
