package com.guardian.track.service

import android.app.NotificationManager
import android.content.Context
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.guardian.track.GuardianTrackApplication.Companion.NOTIFICATION_CHANNEL_ID
import com.guardian.track.R
import com.guardian.track.data.remote.NetworkResult

class EmergencySmsServiceImpl(
    private val context: Context,
    private val notificationManager: NotificationManager
) : EmergencySmsService {

    override suspend fun sendSms(
        phoneNumber: String,
        message: String,
        simulationMode: Boolean
    ): NetworkResult<Unit> {
        return try {
            if (simulationMode) {
                // Simulation mode: notification + log
                showSimulationNotification(phoneNumber, message)
                Log.d("sms","SMS Simulation: To=$phoneNumber Message=$message")
                NetworkResult.Success(Unit)
            } else {
                // Real mode: send actual SMS
                sendRealSms(phoneNumber, message)
                NetworkResult.Success(Unit)
            }
        } catch (e: Exception) {
            Log.e("sms",e.message + " SMS send failed")
            NetworkResult.Error("SMS failed: ${e.message}")
        }
    }

    private fun sendRealSms(phoneNumber: String, message: String) {
        try {
            val smsManager = context.getSystemService(SmsManager::class.java)
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            Log.d("sms","Real SMS sent to $phoneNumber")
        } catch (e: Exception) {
            Log.e("sms",e.message + "Failed to send real SMS")
            throw e
        }
    }

    private fun showSimulationNotification(phoneNumber: String, message: String) {
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("SMS Simulation")
            .setContentText("To: $phoneNumber")
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(
            SMS_NOTIFICATION_ID,
            notification
        )
    }

    companion object {
        private const val SMS_NOTIFICATION_ID = 2001
    }
}
