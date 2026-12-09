package com.example.sintroreminder

import com.example.sintroreminder.alarmas.AlarmaAdapter
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sintroreminder.datos.Alarma
import com.example.sintroreminder.databinding.FragmentAlarmasBinding
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.dialog.SonidosSistema
import com.example.sintroreminder.datos.ViewModel


/**
 * Clase AlarmasFragment
 * Contiene la lógica de la pantalla de alarmas
 */
class AlarmasFragment : Fragment() {
    private var _binding: FragmentAlarmasBinding? = null
    private val binding: FragmentAlarmasBinding
        get() = _binding!!

    private val model: ViewModel by viewModels(
        ownerProducer = { this.requireActivity() }
    )

    private lateinit var adapter : AlarmaAdapter


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentAlarmasBinding.inflate(inflater, container, false)
        val vista = binding.root

        if (model.tipoUsuario == "Familiar"){
            binding.fabAlarmas.visibility = View.GONE
        }

        model.listaMedicacion.observe(viewLifecycleOwner) { _ ->
            iniciarRecyclerView()
        }

        binding.fabAlarmas.setOnClickListener{
            engadirAlarma()
        }

        return vista
    }


    @RequiresApi(Build.VERSION_CODES.N)
    private fun engadirAlarma(){
        //Comprobar si existe una alarma con esa hora
        val hora = calcularHoraAlarma()

        val listaSonidos = SonidosSistema().obtenerSonidosSistema()
        val sonido = RingtoneManager.getRingtone(context, listaSonidos[1]).getTitle(context)

        val id = model.listaAlarmas.value!!.size
        val alarma = Alarma(model.telefono, hora, sonido, false, false, id)

        //Actualizar UsuarioViewModel
        model.gestionarAlarmas("insertar", alarma, requireContext())

        adapter.notifyItemInserted(model.listaAlarmas.value!!.size - 1)
        binding.contenedorAlarmas.scrollToPosition(model.listaAlarmas.value!!.size - 1)

    }


    private fun borrarAlarma(posicion: Int){
        if (posicion >= 0 && posicion < model.listaAlarmas.value!!.size) {
            model.listaAlarmas.value!!.removeAt(posicion)
            adapter.notifyItemRemoved(posicion)
            adapter.notifyItemRangeChanged(posicion, model.listaAlarmas.value!!.size)
        }
    }

    private fun iniciarRecyclerView(){
        //Iniciar y configurar el recyclerView
        binding.contenedorAlarmas.layoutManager = LinearLayoutManager(requireContext())

        adapter = AlarmaAdapter(model, requireContext()){
            posicion ->
                borrarAlarma(posicion)
        }

        binding.contenedorAlarmas.adapter = adapter
    }


    /**
     * Método que comprueba si existe una alarma con una determinada hora
     * y devuelve una nueva hora
     * @param hora Hora a comprobar
     * @return String
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun calcularHoraAlarma(hora: String = "00:00:00"): String {
        var existeAlarma = true
        val fechaHora = FechaHora()
        fechaHora.establecerHoraString(hora)

        while(existeAlarma){
            if (model.listaAlarmas.value!!.size > 0){
                model.listaAlarmas.value?.forEach {
                    if (it.hora == fechaHora.obtenerHoraMySQL()){
                        existeAlarma = false
                    }
                }

                if (!existeAlarma){
                    fechaHora.sumarMinutos(1)
                }

            } else {
                existeAlarma = false
            }
        }

        return fechaHora.obtenerHoraMySQL()
    }
}