package com.example.sintroreminder

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import com.example.sintroreminder.databinding.FragmentInicioBinding
import com.example.sintroreminder.datos.ViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView


/**
 * Clase InicioFragment
 * Contiene la lógica de la pantalla donde se selecciona el tipo de usuario
 */
class InicioFragment : Fragment() {
    private var _binding: FragmentInicioBinding? = null
    private val binding: FragmentInicioBinding
        get() = _binding!!

    private val model: ViewModel by viewModels(
        ownerProducer = { this.requireActivity() }
    )


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


     override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

         _binding = FragmentInicioBinding.inflate(inflater, container, false)
         val vista = binding.root

         //Ocultar toolbar
         (activity as AppCompatActivity).supportActionBar?.hide()

         //ocultar bottom bar
         activity?.findViewById<BottomNavigationView>(R.id.bottom_nav)?.visibility = View.GONE

         //Funcionamiento botones
         val btnPaciente = binding.btnPaciente
         btnPaciente.setOnClickListener{
             almacenarTipoUsuario("Paciente")
             vista.findNavController().navigate(R.id.action_inicioFragment_to_telefonoFragment)
         }

         binding.btnFamiliar.setOnClickListener{
             almacenarTipoUsuario("Familiar")
             vista.findNavController().navigate(R.id.action_inicioFragment_to_telefonoFragment)
         }

         return vista
    }


    /**
     * Método que almacena el tipo de usuario en sharedPreferences y en el ViewModel
     * @param tipoUsuario Tipo de usuario
     */
    private fun almacenarTipoUsuario(tipoUsuario: String){
        //Guargar valores en sharedPreferences
        val sharedPreferences = requireActivity().getSharedPreferences("SintroReminder", Context.MODE_PRIVATE)
        val editarPreferencias = sharedPreferences.edit()
        editarPreferencias.putString("tipoUsuario", tipoUsuario)
        editarPreferencias.apply()

        model.tipoUsuario = tipoUsuario
    }
}