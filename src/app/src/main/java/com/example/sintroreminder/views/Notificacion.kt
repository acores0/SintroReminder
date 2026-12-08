package com.example.sintroreminder.views

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity.NOTIFICATION_SERVICE
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.sintroreminder.R


/**
 * Clase Notificación
 * Contiene la lógica para mostrar las notificaciones
 */
class Notificacion {
    private val idCanal = "0"

    /**
     * Método que crea un canal para las notificaciones
     * @param context
     */
    fun crearCanalNotificaciones(context: Context){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nombre = "Canal de notificaciones de SintroReminder"
            val idCanal = idCanal
            val descripcion = "Canal de notificaciones de SintroReminder que muestra las notificaciones de la medicación"
            val importancia = NotificationManager.IMPORTANCE_DEFAULT

            val canal = NotificationChannel(idCanal, nombre, importancia).apply {
                description = descripcion
            }

            val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(canal)
        }
    }


    /**
     * Método que genera el contenido de la notificacion
     * @param context
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun generarNotificacion(context: Context, tomada: Boolean, tipoUsuario: String, hora: String = "") {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(context as Activity, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
        } else {

            val mensaje = when (tipoUsuario){
                "Paciente" -> "${ContextCompat.getString(context, R.string.notificaionPaciente)} $hora"

                "Familiar" -> {
                    if (tomada){
                        ContextCompat.getString(context, R.string.notificacionTomado)
                    } else {
                        ContextCompat.getString(context, R.string.notificacionNoTomado)
                    }
                }

                else -> ""
            }

            val notificacion = NotificationCompat.Builder(context, idCanal)
                .setSmallIcon(R.drawable.ic_blood)
                .setContentTitle("SintroReminder")
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()

            with(NotificationManagerCompat.from(context)) {
                notify(0, notificacion)
            }
        }
    }
}