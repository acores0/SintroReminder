package com.example.sintroreminder

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.datos.Medicacion
import com.example.sintroreminder.databinding.FragmentMedicacionBinding
import com.example.sintroreminder.datos.InsertarTratamientoBD
import com.example.sintroreminder.views.MedicacionAdapter
import com.example.sintroreminder.datos.ViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.DecimalFormat
import kotlin.random.Random


/**
 * Clase MedicacionFragment
 * Fragmento que contiene la lógica para mostrar la medicación del usuario
 */
class MedicacionFragment : Fragment() {
    private var _binding: FragmentMedicacionBinding? = null
    private val binding: FragmentMedicacionBinding
        get() = _binding!!


    private lateinit var adapter : MedicacionAdapter

    @RequiresApi(Build.VERSION_CODES.N)
    private val fechaHoy = FechaHora()

    private val model: ViewModel by viewModels(
        ownerProducer = { this.requireActivity() }
    )

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


   @SuppressLint("SimpleDateFormat")
   @RequiresApi(Build.VERSION_CODES.N)
   override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
       _binding = FragmentMedicacionBinding.inflate(inflater, container, false)
       val vista = binding.root

       //Mostrar toolbar
       (activity as AppCompatActivity).supportActionBar?.show()

       //Mostrar bottom bar
       activity?.findViewById<BottomNavigationView>(R.id.bottom_nav)?.visibility = View.VISIBLE

       println("Teléfono: ${model.telefono} codigo: ${model.codigo}")

       if (model.tipoUsuario == "Familiar"){
           binding.fabCapturarDatos.visibility = View.GONE
       }

       //Esperar a cargar los datos
       model.listaMedicacion.observe(viewLifecycleOwner) { _ ->
            iniciarRecyclerView()
       }

       binding.fabCapturarDatos.setOnClickListener{
           //Si hoy es el día de control o mayor que ese día

           if (model.listaMedicacion.value?.isEmpty() == true){
               generarMedicacion()

           } else if (fechaHoy.compararFechas(model.fechaControl) == "IGUAL" || fechaHoy.compararFechas(model.fechaControl) == "MAYOR") {
               //Guardar histórico
               model.guardarHistorico(requireContext())
               generarMedicacion()

           }

       }

      return vista
    }


    /**
     * Método que genera la medicación de un tratamiento.
     * Guarda la fecha de inicio y control.
     * Guarda los datos de la medicación en la base de datos, en el archivo JSON y en el ViewModel
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun generarMedicacion(){
        //Borrar datos de la medicación y tratamiento en la base de datos
        model.eliminarDatos("eliminarMedicacion", model.telefono)
        model.eliminarDatos("eliminarTratamiento", model.telefono)

        //Generar datos
        val fecha = FechaHora()
        val lista: MutableList<Medicacion> = mutableListOf()
        val rango = 0 until 10

        for (i in rango){

            //Crear medicacion: usuario, fecha, dosis, tomada
            val medicacion = Medicacion(model.telefono, fecha.obtenerFechaMySQL(), Random.nextInt(0, 13), false)

            //Indicar la dosis como fecha de control: 14
            if (i == rango.last){
                medicacion.dosis = 14
            }

            //Añadir medicación a la lista
            lista.add(medicacion)

            //Guardar medicacion en la base de datos
            model.insertarMedicacion(medicacion)

            //Sumar 1 día
            fecha.sumarDia(1)
        }

        //Obtener fecha de inicio y control
            //Fecha de inicio
            fecha.establecerFechaString(lista.first().fecha)
            model.fechaInicio = FechaHora(fecha.obtenerFechaCalendar())

            //Fecha de control
            fecha.establecerFechaString(lista.last().fecha)
            fecha.establecerHoras(Random.nextInt(9, 20))
            fecha.establecerMinutos(Random.nextInt(0, 59))

            model.fechaControl = FechaHora(fecha.obtenerFechaCalendar())

        //Obtener INR con dos decimales
        model.inr = DecimalFormat("#.##").format(Random.nextFloat() * 6).replace(',', '.').toFloat()


        //Almacenar fecha de inicio y fecha de control en la BD
        val datosTratamiento = InsertarTratamientoBD(model.telefono, model.fechaInicio.obtenerFechaMySQL(), model.fechaControl.obtenerFechaHoraMySQL(), model.inr)
        model.insertarTratamiento("insertarTratamiento", datosTratamiento)

        //Almacenar lista con la medicación en el ViewModel
        model.listaMedicacion.value = lista

        //Guardar medicación en el archivo JSON
        model.guardarArchivo(requireContext())
    }


    /**
     * Método que cambia la localización del botón para generar datos
     */
    private fun moverBoton(){
        val params = binding.fabCapturarDatos.layoutParams as CoordinatorLayout.LayoutParams
        params.apply {
            gravity = Gravity.BOTTOM  or Gravity.END
        }
        binding.fabCapturarDatos.layoutParams = params
    }



    /**
     * Método que añade y muestra los datos en la lista de medicación
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun iniciarRecyclerView(){
        //Iniciar y configurar el recyclerView
        binding.contendorDosis.layoutManager = LinearLayoutManager(requireContext())

        val fechaHora = FechaHora()
        val fechaHoy = FechaHora()
        fechaHoy.establecerHora0()

        val lista = model.listaMedicacion.value?.filter {
            fechaHora.establecerFechaString(it.fecha)
            fechaHora.establecerHora0()
            fechaHora.compararFechas(fechaHoy) == "MAYOR" || fechaHora.compararFechas(fechaHoy) == "IGUAL"

        } ?: emptyList()

        adapter = MedicacionAdapter(lista, requireContext(), model)
        binding.contendorDosis.adapter = adapter

        if (model.listaMedicacion.value!!.size > 0){
            moverBoton()
        }
    }

}