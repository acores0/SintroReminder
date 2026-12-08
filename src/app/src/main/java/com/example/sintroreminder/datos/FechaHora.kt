package com.example.sintroreminder.datos

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

@RequiresApi(Build.VERSION_CODES.N)
class FechaHora{

    private var fechaHora = Calendar.getInstance()

    /**
     * Constructor que establece la fecha y hora de hoy
     */
    @RequiresApi(Build.VERSION_CODES.N)
    constructor(){}



    /**
     * Constructor que establece una fecha y hora
     * @param dia Día a establecer
     * @param mes Mes a establecer
     * @param ano Ano a establecer
     * @param hora Hora a establecer
     * @param minutos Minutos a establecer
     */
    constructor(dia: Int, mes: Int, ano: Int, hora: Int, minutos: Int) {
        fechaHora.set(Calendar.DAY_OF_MONTH, dia)
        fechaHora.set(Calendar.MONTH, mes)
        fechaHora.set(Calendar.YEAR, ano)
        fechaHora.set(Calendar.HOUR_OF_DAY, hora)
        fechaHora.set(Calendar.MINUTE, minutos)
    }



    /**
     * Constructor que establecer una fecha
     * @param dia Día a establecer
     * @param mes Mes a establecer
     * @param ano Ano a establecer
     */
    @RequiresApi(Build.VERSION_CODES.N)
    constructor(dia: Int, mes: Int, ano: Int) {
        fechaHora.set(Calendar.DAY_OF_MONTH, dia)
        fechaHora.set(Calendar.MONTH, mes)
        fechaHora.set(Calendar.YEAR, ano)
    }



    /**
     * Constructor que establece una hora y minutos
     * @param hora Hora a establecer
     * @param minutos Minutos a establecer
     */
    @RequiresApi(Build.VERSION_CODES.N)
    constructor(hora:Int, minutos: Int){
        fechaHora.set(Calendar.HOUR_OF_DAY, hora)
        fechaHora.set(Calendar.MINUTE, minutos)
    }



    /**
     * Constructor que establece una fecha y hora a partir de un objeto Calendar
     * @param fecha Fecha a establecer
     */
    constructor(fecha: Calendar){
        fechaHora.set(Calendar.DAY_OF_MONTH, fecha.get(Calendar.DAY_OF_MONTH))
        fechaHora.set(Calendar.MONTH, fecha.get(Calendar.MONTH))
        fechaHora.set(Calendar.YEAR, fecha.get(Calendar.YEAR))
        fechaHora.set(Calendar.HOUR_OF_DAY, fecha.get(Calendar.HOUR_OF_DAY))
        fechaHora.set(Calendar.MINUTE, fecha.get(Calendar.MINUTE))
    }



    /**
     * Método que compara si una fecha es mayor, menor o igual que otra
     * @param fecha Fecha a comparar
     * @return String Resultado de la comparación: MAYOR | MENOR | IGUAL
     */
    fun compararFechas(fecha: FechaHora): String{
        return when{
            fechaHora.after(fecha.obtenerFechaCalendar()) -> "MAYOR"
            fechaHora.before(fecha.obtenerFechaCalendar()) -> "MENOR"
            else -> {
                "IGUAL"
            }
        }
    }



    /**
     * Método que suma un número de días a la fecha actual
     * @param numeroDias Número de días a sumar
     */
    fun sumarDia(numeroDias: Int){
        fechaHora.add(Calendar.DAY_OF_MONTH, numeroDias)
    }


    /**
     * Método que resta un número de días a la fecha actual
     * @param numeroDias Número de días a restar
     */
    fun restarDia(numeroDias: Int){
        fechaHora.add(Calendar.DAY_OF_MONTH, -numeroDias)
    }

    /**
     * Método que suma un número de minutos a la fecha actual
     * @param numeroMinutos Número de minutos a sumar
     */
    fun sumarMinutos(numeroMinutos: Int){
        fechaHora.add(Calendar.MINUTE, numeroMinutos)
    }

    /**
     * Método que calcula la diferencia en días entre dos fechas
     * @param fecha Fecha
     * @return INT Número de días entre las dos fechas
     */
    fun diferenciaFechas(fecha: FechaHora): Int{
        //Obtener diferencia en milisegundos
        val diferenciaMiliSeg = fechaHora.timeInMillis - fecha.obtenerMiliSegundos()

        //Calcular días
        return (diferenciaMiliSeg / (1000 * 60 * 60 * 24)).toInt()
    }


    /**
     * Método que establece las horas, minutos y segundos a 0
     */
    fun establecerHora0(){
        fechaHora.set(Calendar.HOUR_OF_DAY, 0)
        fechaHora.set(Calendar.MINUTE, 0)
        fechaHora.set(Calendar.SECOND, 0)
        fechaHora.set(Calendar.MILLISECOND, 0)
    }


    /**
     * Método que establece las horas
     */
    fun establecerHoras(horas: Int){
        fechaHora.set(Calendar.HOUR_OF_DAY, horas)
    }


    /**
     * Método que establece los minutos
     */
    fun establecerMinutos(minutos: Int){
        fechaHora.set(Calendar.MINUTE, minutos)
    }

    /**
     * Método que establece los segundos y milisegundos a 0
     */
    fun establecerSegundos0(){
        fechaHora.set(Calendar.SECOND, 0)
        fechaHora.set(Calendar.MILLISECOND, 0)
    }



    /**
     * Método que establece la fecha y hora según un objeto Date
     * @param tiempo Objeto Date
     */
    fun establecerTime(tiempo: Date){
        fechaHora.time = tiempo
    }



    /**
     * Método que establece una fecha a partir de un String
     * @param fecha fecha a establecer
     */
    @SuppressLint("SimpleDateFormat")
    fun establecerFechaString(fecha: String){
        fechaHora.time = SimpleDateFormat("yyyy-MM-dd").parse(fecha)!!
    }



    /**
     * Método que establece una hora a partir de un string
     * @param hora hora a establecer
     */
    @SuppressLint("SimpleDateFormat")
    fun establecerHoraString(hora: String){
        fechaHora.time = SimpleDateFormat("hh:mm").parse(hora)!!
    }



    /**
     * Método que establece una fecha y hora a partir de un string
     * @param fechaHora
     */
    @SuppressLint("SimpleDateFormat")
    fun establecerFechaHoraString(fechaHora: String){
        this.fechaHora.time = SimpleDateFormat("yyyy-MM-dd hh:mm:ss").parse(fechaHora)!!
    }



    /**
     * Método que devuelve la fecha
     * @return DATE
     */
    @RequiresApi(Build.VERSION_CODES.N)
    @SuppressLint("SimpleDateFormat")
    fun obtenerFechaDate():Date?{
        return SimpleDateFormat("dd/MM/yyyy").parse(fechaHora.time.toString())
    }



    /**
     * Método que devuelve la hora
     * @return DATE
     */
    @RequiresApi(Build.VERSION_CODES.N)
    @SuppressLint("SimpleDateFormat")
    fun obtenerHoraDate():Date?{
        return SimpleDateFormat("HH:MM").parse(fechaHora.time.toString())
    }



    /**
     * Método que devuelve la fecha
     * @return Calendar
     */
    fun obtenerFechaCalendar():Calendar{
        return fechaHora
    }



    /**
     * Método que devuelve el día
     * @return INT
     */
    @SuppressLint("SimpleDateFormat")
    fun obtenerDia(): Int {
        return fechaHora.get(Calendar.DAY_OF_MONTH)
    }



    /**
     * Método que devuelve el número del mes
     * @return INT
     */
    @SuppressLint("SimpleDateFormat")
    fun obtenerMes(): Int{
        return fechaHora.get(Calendar.MONTH) + 1
    }



    /**
     * Método que devuelve el año
     * @return INT
     */
    fun obtenerAno(): Int{
        return fechaHora.get(Calendar.YEAR)
    }



    /**
     * Método que devuelve la hora
     * @return INT
     */
    fun obtenerHora(): Int{
        return fechaHora.get(Calendar.HOUR_OF_DAY)
    }



    /**
     * Método que devuelve los minutos
     * @return INT
     */
    fun obtenerMinutos(): Int{
        return fechaHora.get(Calendar.MINUTE)
    }



    /**
     * Método que devuelve el número de la semana: 0 - domingo
     * @return String
     */
    fun obtenerNumeroDiaSemana(): Int {
        return fechaHora.get(Calendar.DAY_OF_WEEK)
    }



    /**
     * Método que obtiene el número de milisegundos de la fecha actual
     * @return Long
     */
    fun obtenerMiliSegundos(): Long {
        return fechaHora.timeInMillis
    }



    /**
     * Método que devuelve la fecha en el formato inglés: yyyy-mm-dd
     * @return String
     */
    @SuppressLint("SimpleDateFormat")
    fun obtenerFechaMySQL(): String {
        return SimpleDateFormat("yyyy-MM-dd").format(fechaHora.time)
    }



    /**
     * Método que devuelve la fecha y hora en el formato inglés: yyyy-mm-dd hh:mm:ss
     * @return String
     */
    @SuppressLint("SimpleDateFormat")
    fun obtenerFechaHoraMySQL(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(fechaHora.time)
    }


    /**
     * Método que devuelve la hora en el formato: hh:mm:ss
     * @return String
     */
    @SuppressLint("SimpleDateFormat")
    fun obtenerHoraMySQL(): String {
        return SimpleDateFormat("HH:mm:ss").format(fechaHora.time)
    }


    /**
     * Método que devuelve la hora en el formato: hh:mm
     * @return String
     */
    fun obtenerHoraString(): String{
        return "${fechaHora.get(Calendar.HOUR_OF_DAY)}:${fechaHora.get(Calendar.MINUTE)}"
    }



    /**
     * Método que devuelve la fecha y hora en formato español: dd/mm/aaaa hh:mm
     * @return String
     */
    fun obtenerFechaHora(): String {
        return if (fechaHora.get(Calendar.MONTH) < 10 && fechaHora.get(Calendar.DAY_OF_MONTH) < 10 && fechaHora.get(Calendar.MINUTE) < 10){
            "0" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/0" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR) + " " + fechaHora.get(Calendar.HOUR_OF_DAY) + ":0" + fechaHora.get(Calendar.MINUTE)

        } else if (fechaHora.get(Calendar.DAY_OF_MONTH) < 10){
            "0" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR) + " " + fechaHora.get(Calendar.HOUR_OF_DAY) + ":" + fechaHora.get(Calendar.MINUTE)

        } else if (fechaHora.get(Calendar.MONTH) < 10){
            "" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/0" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR) + " " + fechaHora.get(Calendar.HOUR_OF_DAY) + ":" + fechaHora.get(Calendar.MINUTE)

        } else if (fechaHora.get(Calendar.MINUTE) < 10){
            "" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR) + " " + fechaHora.get(Calendar.HOUR_OF_DAY) + ":0" + fechaHora.get(Calendar.MINUTE)

        } else {
            "" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR) + " " + fechaHora.get(Calendar.HOUR_OF_DAY) + ":" + fechaHora.get(Calendar.MINUTE)
        }
    }



    /**
     * Método que devuelve la fecha y hora en formato español: dd/mm/aaaa
     * @return String
     */
    fun obtenerFecha(): String{
        return if (fechaHora.get(Calendar.MONTH) < 10 && fechaHora.get(Calendar.DAY_OF_MONTH) < 10){
            "0" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/0" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR)

        } else if (fechaHora.get(Calendar.DAY_OF_MONTH) < 10){
            "0" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR)

        } else if (fechaHora.get(Calendar.MONTH) < 10){
            "" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/0" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR)

        } else {
            "" + fechaHora.get(Calendar.DAY_OF_MONTH) + "/" + (fechaHora.get(Calendar.MONTH) + 1) + "/" + fechaHora.get(Calendar.YEAR)
        }
    }

}
