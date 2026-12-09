package com.example.sintroreminder.dialog

import android.content.Context
import android.media.RingtoneManager
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.example.sintroreminder.R

class SoundDialog (private val context: Context) {

    fun mostrarSonidoDialog(input: TextView){
        val soundUris = SonidosSistema().obtenerSonidosAlarma()
        val soundList = RingtoneManager.getRingtone(context, soundUris).getTitle(context)

        val soundNames = arrayOf(soundList)
        var selectedIndex = - 1

        val builder: AlertDialog = AlertDialog.Builder(context)
            .setTitle(ContextCompat.getString(context, R.string.sonidoAlarma))
            .setSingleChoiceItems(soundNames, selectedIndex){ _, index ->
                selectedIndex = index
            }
            .setPositiveButton("Aceptar"){ dialog, _ ->
                if (selectedIndex != -1){
                    val selectedSound = soundNames[selectedIndex]
                    input.text = selectedSound
                }

                dialog.dismiss()
            }
            .setNegativeButton("Cancelar"){ dialog, _ ->
                dialog.dismiss()
            }
            .create()

        //Mostrar dialogo
        builder.show()
    }
}