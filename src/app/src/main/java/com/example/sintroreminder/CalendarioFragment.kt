package com.example.sintroreminder

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.viewModels
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.databinding.FragmentCalendarioBinding
import com.example.sintroreminder.datos.ViewModel
import java.text.SimpleDateFormat


/**
 * Clase CalendarioFragment
 * Contiene la lógica de la pantalla del calendario
 */
class CalendarioFragment : Fragment() {
    private var _binding: FragmentCalendarioBinding? = null
    private val binding: FragmentCalendarioBinding
        get() = _binding!!

    private val model: ViewModel by viewModels(
        ownerProducer = { this.requireActivity() }
    )


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


    @SuppressLint("SetTextI18n")
    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View {

        _binding = FragmentCalendarioBinding.inflate(inflater, container, false)
        val vista = binding.root

        model.cargarDatos(requireContext(), model.telefono)

        if (model.listaMedicacion.value?.size != 0){
            binding.tratamiento.text = ContextCompat.getString(requireContext(), R.string.tratamiento) + " " + model.fechaInicio.obtenerFecha() + " - " + model.fechaControl.obtenerFecha()
            binding.control.text = ContextCompat.getString(requireContext(), R.string.proximo_control) + " " + model.fechaControl.obtenerFechaHora()

            mostrarCalendario()
        }

        return vista
    }


    @SuppressLint("SetTextI18n", "SimpleDateFormat")
    @RequiresApi(Build.VERSION_CODES.N)
    private fun mostrarCalendario() {

        //Mostrar nombre días
        val arrayNombreDias = resources.getStringArray(R.array.dias_semana)
        arrayNombreDias.forEach {
            val textView = TextView(requireContext()).apply {
                text = it
                textSize = 21f
                typeface = ResourcesCompat.getFont(requireContext(), R.font.rokkitt_medium)

                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    gravity = Gravity.CENTER
                    setMargins(0,0, 0, 40)
                    setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                }
            }

            binding.calendario.addView(textView)
        }

        //Calcular días anteriores a la fecha de inicio
        val numeroDiasAnteriores = if (model.fechaInicio.obtenerNumeroDiaSemana() == 1) 6 else model.fechaInicio.obtenerNumeroDiaSemana() - 2
        for (i in 0 until numeroDiasAnteriores){
            val textView = crearTextView(requireContext(), "")
            val bordes = GradientDrawable().apply {
                setStroke(5, ContextCompat.getColor(requireContext(), R.color.secondary))
            }

            val layerDrawable = LayerDrawable(arrayOf(bordes, bordes, bordes))
            textView.background = layerDrawable
            binding.calendario.addView(textView)
        }

        //Mostrar fechas de la duración del tratamiento
        model.listaMedicacion.value!!.forEach {
            val fechaMedicacion = FechaHora()
            fechaMedicacion.establecerTime(SimpleDateFormat("yyyy-MM-dd").parse(it.fecha)!!)

            val textView = crearTextView(requireContext(), fechaMedicacion.obtenerDia().toString())
            binding.calendario.addView(aplicarBordes(requireContext(), textView, fechaMedicacion, it.tomada))
        }
    }



    /**
     * Función que crea el textView de la medicación
     * @param context
     * @param texto
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun crearTextView(context: Context, texto: String): TextView{
        val dia = TextView(context).apply {
            text = texto
            textSize = 21f
            typeface = ResourcesCompat.getFont(context, R.font.rokkitt_medium)

            layoutParams = GridLayout.LayoutParams().apply {
                width = GridLayout.LayoutParams.WRAP_CONTENT
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                gravity = Gravity.CENTER
                setMargins(0,0, 0, 0)
                setTextColor(ContextCompat.getColor(context, R.color.black))
            }
        }

        return dia
    }


    /**
     * Función que aplica bordes a un textView y lo colorea en función de si la dosis fue tomada o no
     * @param context
     * @param dia Dia a mostrar en el textView
     * @param fechaMedicacion Fecha de la medicación
     * @param tomada Indica si la dosis fue tomada o no
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun aplicarBordes(context: Context, dia: TextView, fechaMedicacion: FechaHora, tomada: Boolean): TextView{
        //Establecemos las fechas con las horas, minutos y segundos a 0
        val fechaHoy = FechaHora()
        fechaHoy.establecerHora0()
        fechaMedicacion.establecerHora0()

        val bordes = GradientDrawable().apply {
            //Bordes
            setStroke(5, ContextCompat.getColor(context, R.color.secondary))

            when(fechaMedicacion.compararFechas(fechaHoy)){
                "MENOR" -> {
                    //Color de fondo
                    if (tomada) setColor(ContextCompat.getColor(context, R.color.tomado)) else setColor(ContextCompat.getColor(context, R.color.no_tomado))
                }
                "IGUAL" -> setStroke(10, ContextCompat.getColor(context, R.color.primary))
            }
        }

        val layerDrawable = LayerDrawable(arrayOf(bordes, bordes, bordes))
        dia.background = layerDrawable

        return dia
    }

}


