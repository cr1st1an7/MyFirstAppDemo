package com.cibertec.myfirstapp.notificacion

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import android.app.NotificationManager
import android.app.NotificationChannel
import android.os.Build
import com.cibertec.myfirstapp.R

class CitaNotification : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val fechaCita = intent.getStringExtra("fechaHora") ?: "Desconocida"
        val medicoCita = intent.getStringExtra("medico") ?: "Desconocido"

        val channelId = "citas_channel"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // En Android 8 o superior se necesita crear un canal de notificación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notificaciones de citas",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Crea la notificación que se mostrará
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.img)
            .setContentTitle("¡Tienes una cita hoy!")
            .setContentText("Cita con $medicoCita a las $fechaCita")
            .setAutoCancel(true)
            .build()

        // Muestra la notificación
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}