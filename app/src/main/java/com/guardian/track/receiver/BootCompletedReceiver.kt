package com.guardian.track.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import com.guardian.track.worker.ServiceStartWorker

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED && context != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val workRequest = OneTimeWorkRequestBuilder<ServiceStartWorker>()
                    .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                    .build()
                WorkManager.getInstance(context).enqueue(workRequest)
            } else {
                val serviceIntent = Intent(context, com.guardian.track.service.SurveillanceService::class.java)
                context.startForegroundService(serviceIntent)
            }
        }
    }
}
