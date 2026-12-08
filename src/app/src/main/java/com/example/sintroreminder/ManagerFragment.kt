package com.example.sintroreminder

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sintroreminder.datos.ViewModel

/**
 * Clase ManagerFragment
 * Contiene la navegación dependiendo del tipo de usuario.
 * Si es el usuario Paciente redirecciona a la pantalla de medicación
 * Si es el usuario Familiar redirecciona a la pantalla del código del usuario.
 */
class ManagerFragment : Fragment() {

    private val model: ViewModel by viewModels(
        ownerProducer = { this.requireActivity() }
    )

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Comprobar si tenemos el permiso explícito del usuario para enviar notificaciones
        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){

            //Si no lo tenemos, lo pedimos
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }


        val sharedPreferences = requireActivity().getSharedPreferences("SintroReminder", Context.MODE_PRIVATE)
        if (sharedPreferences.contains("telefono")){
            //Obtenemos valores
            model.telefono = sharedPreferences.getString("telefono", "").toString()
            model.codigo = sharedPreferences.getString("codigo", "").toString()
            model.tipoUsuario = sharedPreferences.getString("tipoUsuario", "").toString()

            //Cargar datos
            model.cargarDatos(requireContext(), model.telefono)

            //Mostrar medicacionFragment
            findNavController().navigate(R.id.action_managerFragment_to_medicacionFragment)

        } else {
            //Mostrar inicioFragment
            findNavController().navigate(R.id.action_managerFragment_to_inicioFragment)
        }
    }
}