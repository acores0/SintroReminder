package com.example.sintroreminder.alarmas

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.sintroreminder.datos.Alarma
import com.example.sintroreminder.datos.FechaHora


/**
 * Clase AlarmasManager
 * Clase que gestiona las operaciones con las alarmas
 */
class AlarmasManager (private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private lateinit var pendingIntent: PendingIntent
    private var intent = Intent(context, ReceptorAlarma::class.java)


    /**
     * Método que edita los datos de una alarma
     * @param alarma alarma a editar
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun editarAlarma(alarma: Alarma, tipoUsuario: String){
        borrarAlarma(alarma)
        crearAlarma(alarma, tipoUsuario)
    }


    /**
     * Método que crea una alarma en el sistema
     * @param alarma Datos de la alarma a crear
     */
    @RequiresApi(Build.VERSION_CODES.N)
    @SuppressLint("ScheduleExactAlarm")
    fun crearAlarma(alarma: Alarma, tipoUsuario: String){
        //Comprobar si existe una alarma con la misma hora
        if (!comprobarAlarma(alarma)){
            val tiempoMiliSeg: Long

            val fechaHora = FechaHora()
            val fechaAlarma = FechaHora(alarma.hora.substring(0, 2).toInt(), alarma.hora.substring(3, 5).toInt())
            fechaAlarma.establecerSegundos0()

            //Si la hora seleccionada es menor que la actual programamos la hora para el día siguiente
            if (fechaAlarma.compararFechas(fechaHora) == "MENOR"){
                fechaAlarma.sumarDia(1)
            }

            //Si el usuario es familiar, programamos la alarma para media hora después de la toma
            if (tipoUsuario == "Familiar"){
                fechaAlarma.sumarMinutos(30)
            }

            tiempoMiliSeg = fechaAlarma.obtenerMiliSegundos()

            intent = Intent(context, ReceptorAlarma::class.java).apply {
                putExtra("sonido", alarma.sonido)
                putExtra("vibrar", alarma.isVibrar)
                putExtra("hora", tiempoMiliSeg)
                putExtra("tipoUsuario", tipoUsuario)
            }

            pendingIntent = PendingIntent.getBroadcast(context, alarma.id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            //Establecer la alarma
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, tiempoMiliSeg, AlarmManager.INTERVAL_DAY, pendingIntent)
        }
    }


    /**
     * Método que borra una alarma
     * @param alarma alarma a borrar
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun borrarAlarma(alarma: Alarma){
        pendingIntent = PendingIntent.getBroadcast(context, alarma.id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()

    }


    /**
     * Método que comprueba si existe una alarma a una determinada hora
     * @param alarma Datos de la alarma a comprobar
     */
    private fun comprobarAlarma(alarma: Alarma): Boolean{
        val intent = Intent(context, ReceptorAlarma::class.java) // Cambia esto por tu clase de receptor de alarmas
        val pendingIntent = PendingIntent.getBroadcast(context, alarma.id, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)

        // Si el PendingIntent es nulo, significa que no hay alarma programada
        return pendingIntent != null
    }
}