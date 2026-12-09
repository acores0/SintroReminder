package com.example.sintroreminder

import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import com.example.sintroreminder.databinding.FragmentAjustesBinding
import com.example.sintroreminder.views.SpinnerAdapter
import com.example.sintroreminder.datos.ViewModel


/**
 * Clase AjustesFragment
 * Contiene la lógica de la pantalla de ajustes
 */
class AjustesFragment : Fragment() {
    private var _binding: FragmentAjustesBinding? = null
    private val binding: FragmentAjustesBinding
        get() = _binding!!

    val model: ViewModel by viewModels(
        ownerProducer = { this.requireActivity() }
    )

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentAjustesBinding.inflate(inflater, container, false)
        val vista = binding.root

        binding.codigoFamiliar.text = model.codigo

        if (model.tipoUsuario == "Familiar"){
            binding.contenedorCodigo.visibility = View.GONE
        }

        val spinner = binding.spinnerIdiomas
        val items = requireContext().resources.getStringArray(R.array.lista_desplegable_idioma).toList()

        val adapter = SpinnerAdapter(requireContext(), items)
        spinner.adapter = adapter

        return vista
    }
}
