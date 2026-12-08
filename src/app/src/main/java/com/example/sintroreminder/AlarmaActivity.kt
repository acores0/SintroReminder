package com.example.sintroreminder

import android.annotation.SuppressLint
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.sintroreminder.databinding.ActivityAlarmaBinding
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.datos.ViewModel
import com.example.sintroreminder.dialog.SonidosSistema
import com.example.sintroreminder.views.Notificacion


/**
 * Clase AlarmaActivity
 * Clase que muestra la dosis a tomar cuando la alarma se activa
 */
class AlarmaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAlarmaBinding
    private lateinit var sonidoAlarma: Ringtone
    private val model: ViewModel by viewModels()
    private val handler = Handler(Looper.getMainLooper())
    private val notificacion = Notificacion()

    //Crear runnable que cerrará la actividad
    private val finishRunnable: Runnable = Runnable{
        finish()
    }


    @SuppressLint("SetTextI18n")
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAlarmaBinding.inflate(layoutInflater)
        val vista = binding.root

        setContentView(vista)

        //Reproducir el sonido de notificaciones configurado por el usuario en el sistema
        val alarmaUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        sonidoAlarma = RingtoneManager.getRingtone(this, alarmaUri)
        sonidoAlarma.play()

        //Cargar datos
        model.cargarArchivo(this)

        //Cargar medicacion hoy
        model.cargarMedicacionHoy()

        //Si mañana es la fecha de control -> mostrar nofitifación
        val fechaHoy = FechaHora()
        fechaHoy.establecerHora0()
        val fechaControl = FechaHora()
        fechaControl.establecerFechaString(model.fechaControl.obtenerFechaMySQL())
        fechaControl.establecerHora0()

        if (model.fechaControl.diferenciaFechas(fechaHoy) == 1){
            notificacion.crearCanalNotificaciones(this)
            notificacion.generarNotificacion(this, model.medicacionHoy.tomada, model.tipoUsuario, model.fechaControl.obtenerHoraString())

            binding.recordatorioControl.text = ContextCompat.getString(this, R.string.recordatorio_control) + " " + model.fechaControl.obtenerFechaHora()
            binding.recordatorioControl.visibility = View.VISIBLE
        }


        // Mostrar pantalla alarma

            //Mostrar icono dosis
            val arrayIconos = arrayOf(binding.imagenDosis0, binding.imagenDosis1, binding.imagenDosis2)
            val arraySeparadores = arrayOf(binding.separador1, binding.separador2)
            model.mostrarIconosDosis(this, arrayIconos, model.medicacionHoy.dosis, binding.mensaje, arraySeparadores)


            //Programar la ejecución del runnable después de 2 minutos
            handler.postDelayed(finishRunnable, 300000)

            binding.btnTomada.setOnClickListener{
                model.medicacionHoy.tomada = true

                //Guardar medicación
                model.guardarMedicacion(this)

                //Cerrar actividad
                finish()
            }
    }



    /**
     * Función que destruye la actividad
     */
    override fun onDestroy() {
        super.onDestroy()

        //Parar sonido
        sonidoAlarma.stop()

        //Eliminar el callback si la actividad se destruye antes de los 2 minutos
        handler.removeCallbacks(finishRunnable)
    }
}