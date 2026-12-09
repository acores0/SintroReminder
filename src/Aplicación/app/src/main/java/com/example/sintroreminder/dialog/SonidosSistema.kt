package com.example.sintroreminder.dialog

import android.media.RingtoneManager
import android.net.Uri

class SonidosSistema {
    fun obtenerSonidosSistema(): List<Uri> {
        val soundUris = mutableListOf<Uri>()

        // Obtener tonos de notificación
        val notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        soundUris.add(notificationUri)

        // Obtener tonos de alarma
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        soundUris.add(alarmUri)

        // Obtener tonos de llamada
        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        soundUris.add(ringtoneUri)

        return soundUris
    }

    fun obtenerSonidosAlarma(): Uri? {
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    }

    fun obtenerSonidosNotificaciones(): Uri? {
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    }

    fun obtenerSonidosLlamada(): Uri? {
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
    }
}