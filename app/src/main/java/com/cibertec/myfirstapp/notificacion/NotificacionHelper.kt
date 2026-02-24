package com.cibertec.myfirstapp.notificacion

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

class NotificacionHelper {

    companion object {

        // Programa una notificación para 1 hora antes de la cita
        fun programarNotificacion(
            context: Context,
            citaId: String,
            fechaHora: Timestamp,
            medicoNombre: String
        ) {
            try {
                // Intent que lanza el BroadcastReceiver (CitaNotification)
                val intent = Intent(context, CitaNotification::class.java).apply {
                    putExtra("fechaHora", formatearFechaCompleta(fechaHora))
                    putExtra("medico", medicoNombre)
                }

                // PendingIntent único por cita
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    citaId.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                // Obtenemos el servicio del sistema
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

                // Hora exacta de notificación (1 hora antes de la cita)
                val triggerTime = obtenerHoraDeNotificacion(fechaHora)

                // Si la hora ya pasó, no programamos
                if (triggerTime <= System.currentTimeMillis()) return

                // Android 12 o superior → verificar permiso
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                    } else {
                        // Abrir ajustes para permitir alarmas exactas
                        val intentPermiso = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intentPermiso)
                    }
                } else {
                    // Android 11 o inferior
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }

            } catch (_: Exception) {
                // Silenciar errores para evitar cierres inesperados
            }
        }

        // Calcula la hora exacta para notificar (1 hora antes de la cita)
        private fun obtenerHoraDeNotificacion(fechaHora: Timestamp): Long {
            val cal = Calendar.getInstance().apply {
                time = fechaHora.toDate()
                add(Calendar.HOUR_OF_DAY, -1) // Notificar 1 hora antes
            }

            // Si ya pasó la hora, notificar pronto (en 30 segundos)
            return if (cal.timeInMillis > System.currentTimeMillis()) {
                cal.timeInMillis
            } else {
                System.currentTimeMillis() + 30_000
            }
        }

        // Convierte la fecha en texto legible (ejemplo: 26/10/2025 09:30)
        private fun formatearFechaCompleta(timestamp: Timestamp): String {
            val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            return formato.format(timestamp.toDate())
        }
    }
}