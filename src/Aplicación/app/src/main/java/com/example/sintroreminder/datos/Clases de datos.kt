package com.example.sintroreminder.datos
import java.util.Calendar



//------------------------------ Clases de datos para la medicación ------------------------------
data class Medicacion (
    var usuario: String,
    var fecha: String,
    var dosis: Int,
    var tomada: Boolean
)

data class ActualizarMedicacion (
    var usuario: String,
    var fechaNueva: String,
    var fechaAntigua: String,
    var dosis: Int,
    var tomada: Boolean
)



//------------------------------ Clases de datos para los datos del usuario ------------------------------
data class Usuario(
    var telefono: String,
    var codigo: String,
    var fechaInicio: Calendar,
    var fechaControl: Calendar,
    var inr: Float
)



//------------------------------ Clases de datos para las alarmas ------------------------------
data class Alarma (
    var usuario: String,
    var hora: String,
    var sonido : String,
    var isVibrar: Boolean,
    var isActiva : Boolean,
    var id: Int,
    var descripcion: String = ""
)

data class ActualizarAlarmaBD(
    var usuario: String,
    var hora: String,
    var sonido : String,
    var isVibrar: Boolean,
    var isActiva : Boolean,
    var horaAntigua: String,
    var descripcion: String
)


//------------------------------ Clases de datos para el histórico ------------------------------
data class Historico (
    val diasTomados: Int,
    val diasOlvido: Int,
    val fechaInicio: String,
    val fechaControl: String,
    val inr: Float
)



//------------------------------ Clases de datos para la base de datos ------------------------------

    //------------ Insertar datos ------------
    data class InsertarUsuairoBD(
        var telefono: String,
        var codigo: String
    )

    data class InsertarTratamientoBD(
        val usuario: String,
        val fechaInicio: String,
        val fechaControl: String,
        val inr: Float
    )


    data class InsertarHistoricoBD(
        val usuario: String,
        val diasTomados: Int,
        val diasOlvido: Int,
        val fechaInicio: String,
        val fechaControl: String,
        val inr: Float
    )


    //------------ Devolver datos ------------
    data class DevolverDatosUsuario(
        val mensaje: String,
        val datos: Usuario
    )

    data class DevolverTratamiento(
        val fechaInicio: String,
        val fechaControl: String,
        val inr: String
    )

    data class DevolverAlarmasUsuario(
        var usuario: String,
        var hora: String,
        var sonido : String,
        var isVibrar: Boolean,
        var isActiva : Boolean,
    )

    data class MensajeServidor(val mensaje : String)

