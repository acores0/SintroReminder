package com.example.sintroreminder.alarmas

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences

class ReceptorReinicio: BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (Intent.ACTION_BOOT_COMPLETED == intent?.action){
            restaurarAlarmas(context)
        }
    }

    private fun restaurarAlarmas(context: Context){
        val sharedPreferences: SharedPreferences = context.getSharedPreferences("Alarma", Context.MODE_PRIVATE)
        val tiempoMiliSeg = sharedPreferences.getLong("horaAlarma", -1)

        if (tiempoMiliSeg != -1L){
            val intent = Intent(context, ReceptorAlarma::class.java)
            val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, tiempoMiliSeg, AlarmManager.INTERVAL_DAY, pendingIntent)
        }
    }
}