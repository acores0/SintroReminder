package com.example.sintroreminder.dialog

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.icu.util.Calendar
import android.os.Build
import android.widget.TextView
import androidx.annotation.RequiresApi
import com.example.sintroreminder.R
import java.util.Date

class DateTimePicker (private val context: Context) {
    @RequiresApi(Build.VERSION_CODES.N)
    private val calendario = Calendar.getInstance()

    @RequiresApi(Build.VERSION_CODES.N)
    private val ano = calendario.get(Calendar.YEAR)

    @RequiresApi(Build.VERSION_CODES.N)
    private val mes = calendario.get(Calendar.MONTH)

    @RequiresApi(Build.VERSION_CODES.N)
    private val dia = calendario.get(Calendar.DAY_OF_MONTH)

    @RequiresApi(Build.VERSION_CODES.N)
    private val hora = calendario.get(Calendar.HOUR_OF_DAY)

    @RequiresApi(Build.VERSION_CODES.N)
    private val minutos = calendario.get(Calendar.MINUTE)

    /**
     * Método que muestra un diálogo para seleccionar una fecha a partir del día de hoy
     * @param input donde se va a mostrar la fecha seleccionada
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun mostrarDatePicker(input: TextView){
        val datePickerDialog = DatePickerDialog(context, R.style.CustomDatePickerDialog, { _, anoSeleccionado, mesSeleccionado, diaSeleccionado ->
            val fechaSeleccionada = if (dia < 10 || mes < 10){
                modificarNumero(diaSeleccionado).toString() + "/" + modificarNumero(mesSeleccionado + 1) + "/" + anoSeleccionado
            } else {
                dia.toString() + " / " + (mes + 1) + " / " + ano
            }

            input.text = fechaSeleccionada
        }, ano, mes, dia)

        //Limitar la selección de fecha del calendario a fechas a partir de hoy
        datePickerDialog.datePicker.minDate = calendario.timeInMillis
        datePickerDialog.show()
    }



    @RequiresApi(Build.VERSION_CODES.N)
    fun devolverDatePicker(onDateSelected: (String) -> Unit){
        val datePickerDialog = DatePickerDialog(context, R.style.CustomDatePickerDialog, { _, anoSeleccionado, mesSeleccionado, diaSeleccionado ->
            val fechaSeleccionada = if (dia < 10 || mes < 10){
                modificarNumero(diaSeleccionado).toString() + "/" + modificarNumero(mesSeleccionado + 1) + "/" + anoSeleccionado
            } else {
                dia.toString() + " / " + (mes + 1) + " / " + ano
            }

            //Llamar al callback con la fecha seleccionada
            onDateSelected(fechaSeleccionada)
        }, ano, mes, dia)

        //Limitar la selección de fecha del calendario a fechas a partir de hoy
        datePickerDialog.datePicker.minDate = calendario.timeInMillis
        datePickerDialog.show()
    }







    /**
     * Método que muestra un diálogo para seleccionar una hora y minutos
     * @param input donde se va a mostrar la hora y minutos seleccionados
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun mostrarTimePicker(input: TextView){
       TimePickerDialog(context, { _, horaSeleccionada, minutosSeleccionados ->
           val hora = if (horaSeleccionada < 10 || minutosSeleccionados < 10){
               "" + modificarNumero(horaSeleccionada) + ":" + modificarNumero(minutosSeleccionados)
           } else {
                "$horaSeleccionada:$minutosSeleccionados"
           }

           input.text = hora

       }, hora, minutos, true).show()
    }


    /**
     * Método que muestra un diálogo para seleccionar una fecha a partir de de hoy y,
     * a continuación muestra un diálogo para seleccionar una fecha y hora
     * @param input donde se va a mostrar la fecha y hora seleccionada
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun mostrarDateTimePicker(input: TextView, fechaMin : Date?){
        val dateTimePicker = DatePickerDialog(context, { _, anoSeleccionado, mesSeleccionado, diaSeleccionado ->
            TimePickerDialog(context, { _, horaSeleccionada, minutosSeleccionados ->
                val fechaHora = modificarNumero(diaSeleccionado).toString() + "/" + modificarNumero(mesSeleccionado + 1) + "/" + anoSeleccionado + " " + modificarNumero(horaSeleccionada) + ":" + modificarNumero(minutosSeleccionados)
                input.text = fechaHora

            }, hora, minutos, true).show()

        }, ano, mes, dia)

        //Limitar la selección de fecha del calendario
        dateTimePicker.datePicker.minDate = fechaMin?.time ?: calendario.timeInMillis

        dateTimePicker.show()
    }


    /**
     * Función que añade un 0 a un número si es menor que 10. Ejemplo: 5 -> 05
     * @param numero a convertir
     */
    private fun modificarNumero(numero : Int): Comparable<*> {
        return if (numero < 10){
            "0$numero"
        } else {
            numero
        }
    }
}