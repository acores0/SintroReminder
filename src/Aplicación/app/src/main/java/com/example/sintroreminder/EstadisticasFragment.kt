package com.example.sintroreminder

import android.annotation.SuppressLint
import android.icu.text.DecimalFormat
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.example.sintroreminder.databinding.FragmentEstadisticasBinding
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.datos.ViewModel


/**
 * Clase EstadisticasFragment
 * Contiene la lógica de la pantalla de estadísticas
 */
class EstadisticasFragment : Fragment() {

    @RequiresApi(Build.VERSION_CODES.N)
    private val fechaInicio = FechaHora()

    @RequiresApi(Build.VERSION_CODES.N)
    private val fechaFin = FechaHora()

    @RequiresApi(Build.VERSION_CODES.N)


    private var diasTratamiento = 0
    private var mediaINR = 0.0
    private var diasTomados = 0
    private var diasOlvido = 0
    private var numeroTratamientos = 0


    private var _binding: FragmentEstadisticasBinding? = null
    private val binding: FragmentEstadisticasBinding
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

        _binding = FragmentEstadisticasBinding.inflate(inflater, container, false)
        val vista = binding.root


        if (model.listaMedicacion.value?.isNotEmpty() == true){
            val fechaHoy = FechaHora()
            fechaHoy.establecerHora0()

            val fechaMedicacion = FechaHora()

            //Calcular días del tratamiento actual
            model.listaMedicacion.value?.forEach {
                fechaMedicacion.establecerFechaString(it.fecha)
                fechaMedicacion.establecerHora0()

                if (fechaMedicacion.compararFechas(fechaHoy) == "MENOR"){
                    diasTratamiento++

                    if (it.tomada){
                        diasTomados++
                    } else {
                        diasOlvido++
                    }

                }
            }

            mediaINR += model.inr
            numeroTratamientos++


            //Calcular días de los tratamientos anteriores
            if (model.listaHistorico.size > 0) {

                //Calcular los días del tratamiento
                fechaInicio.establecerFechaString(model.listaHistorico.first().fechaInicio)
                fechaFin.establecerFechaString(model.listaHistorico.last().fechaControl)
                fechaFin.sumarDia(1)

                val diferenciaMiliSeg = fechaFin.obtenerMiliSegundos() - fechaInicio.obtenerMiliSegundos()
                diasTratamiento += (diferenciaMiliSeg / (1000 * 60 * 60 * 24)).toInt()

                model.listaHistorico.forEach {
                    // Calcular número de días tomados
                    diasTomados += it.diasTomados

                    //Calcular número de días olvidados
                    diasOlvido += it.diasOlvido

                    //Obtener media INR
                    mediaINR += it.inr

                    //Obtener número tratamientos
                    numeroTratamientos++
                }
            }


            //Mostrar dias tratamiento
            binding.diasTratamiento.text = ContextCompat.getString(requireContext(), R.string.totalDiasTratamiento) + " " + diasTratamiento

            //Mostrar dias tomados
            binding.diasTomados.text = ContextCompat.getString(requireContext(), R.string.totalDiasTomados) + " " + diasTomados.toString()

            //Mostrar dias olvidados
            binding.diasOlvidos.text = ContextCompat.getString(requireContext(), R.string.totalDiasOlvidos) + " " + diasOlvido.toString()

            //Mostrar media INR
            val media = mediaINR / numeroTratamientos
            binding.mediaInr.text = ContextCompat.getString(requireContext(), R.string.mediaINR) + " " + DecimalFormat("#.##").format(media).toString()

            // Mostrar porcentaje
            binding.porcentaje.text = if (diasTratamiento == 0) "0%" else ((diasTomados * 100) / diasTratamiento).toString() + "%"


            // Mostramos los elementos
            for (i in 0 until vista.childCount){
                val child = vista.getChildAt(i)
                child.visibility = if (child.id != R.id.no_hay_datos) View.VISIBLE else View.GONE
            }
        }

        return vista
    }

}