package com.example.sintroreminder.alarmas


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.sintroreminder.AlarmaActivity
import com.example.sintroreminder.NotificacionActivity


/**
 * Clase ReceptorAlarma
 * Clase que contiene la lógica que se ejecuta cuando se activa una alarma
 */
class ReceptorAlarma: BroadcastReceiver() {

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onReceive(context: Context, intent: Intent) {
        //Si el usuario es un paciente -> Mostramos la interfaz AlarmaActivity
        if (intent.getStringExtra("tipoUsuario") == "Paciente"){
            val alarmIntent = Intent(context, AlarmaActivity::class.java)
            alarmIntent.putExtra("sonido", intent.getStringExtra("sonido"))
            alarmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(alarmIntent)

            //Vibrar
            if (intent.getBooleanExtra("vibrar", false)){
                //val vibrar = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                //vibrar.defaultVibrator
            }


        //Si el usuario es un familiar -> Mostrar una notificacion
        } else {
            //Reproducir el sonido de notificaciones configurado por el usuario en el sistema
            val notificacionUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val sonidoNotificacion = RingtoneManager.getRingtone(context, notificacionUri)
            sonidoNotificacion.play()

            val alarmIntent = Intent(context, NotificacionActivity::class.java)
            alarmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(alarmIntent)
        }
    }
}