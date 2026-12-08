package com.example.sintroreminder

import android.os.Build
import android.os.Bundle
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.datos.Medicacion
import com.example.sintroreminder.datos.ViewModel
import com.example.sintroreminder.views.Notificacion


/**
 * Clase NotificacionActivity
 * Actividad que muestra una notificación al usuario familiar indicando si el usuario tomó o no la medicación
 */
class NotificacionActivity : AppCompatActivity() {

    private val model: ViewModel by viewModels()
    private val notificacion: Notificacion = Notificacion()
    private lateinit var medicacionHoy: Medicacion

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        model.cargarArchivo(this)

        //Cargar medicacion hoy
        obtenerMedicacionHoy()

        notificacion.crearCanalNotificaciones(this)
        notificacion.generarNotificacion(this, model.medicacionHoy.tomada, model.tipoUsuario)

        //Al no tener especificada una interfaz, aparece una interfaz en blanco
        finish()
    }


    /**
     * Método que obtiene la medicación de hoy
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun obtenerMedicacionHoy(){
        val fechaMedicacion = FechaHora()
        val fechaHoy = FechaHora()
        fechaHoy.establecerHora0()

        model.listaMedicacion.value?.forEach {
            fechaMedicacion.establecerFechaString(it.fecha)
            fechaMedicacion.establecerHora0()

            if (fechaHoy.compararFechas(fechaMedicacion) == "IGUAL"){
                medicacionHoy = Medicacion(it.usuario, it.fecha, it.dosis, it.tomada)
            }
        }

        model.medicacionHoy = medicacionHoy
    }
}