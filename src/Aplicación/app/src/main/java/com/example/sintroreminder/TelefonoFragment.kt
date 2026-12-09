package com.example.sintroreminder

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import com.example.sintroreminder.baseDatos.Retrofit
import com.example.sintroreminder.databinding.FragmentTelefonoBinding
import com.example.sintroreminder.datos.DevolverDatosUsuario
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.datos.InsertarUsuairoBD
import com.example.sintroreminder.datos.ViewModel
import retrofit2.Call
import retrofit2.Response
import kotlin.random.Random

/**
 * Clase TelefonoFragment
 * Contiene la lógica para añadir el número de télefono del usuario
 * Si el usuario es un paciente y existe en la base de datos cargamos sus datos
 * Si el usuario es un paciente redirigimos a medicacionFragment
 * Si el usuairo es un familiar redirigimos a CodigoFragment
 */
class TelefonoFragment : Fragment() {
    private var _binding: FragmentTelefonoBinding? = null
    private val binding: FragmentTelefonoBinding
        get() = _binding!!

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
    private val model: ViewModel by viewModels(
        ownerProducer = { this.requireActivity() }
    )


    @SuppressLint("CommitPrefEdits")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentTelefonoBinding.inflate(inflater, container, false)
        val vista = binding.root


        //Generar código del usuario
        val codigo = generarCodigo()


        if (model.tipoUsuario == "Paciente"){
            binding.textoTelefono.text = ContextCompat.getString(requireContext(), R.string.telefono_usuario)
        } else {
            binding.textoTelefono.text = ContextCompat.getString(requireContext(), R.string.telefono_familiar)
        }

        binding.btnAceptar.setOnClickListener{

            if (binding.inputTelefono.text.isNotEmpty() && binding.inputTelefono.text.matches(Regex("^[0-9]{9}$"))){
                if (model.tipoUsuario == "Paciente"){
                    //Recogemos los valores del usuario
                    val datosUsuario = InsertarUsuairoBD(binding.inputTelefono.text.toString(), codigo)

                    //Guardar datos usuario en la base de datos
                    Retrofit.build().insertarUsuario("insertarUsuario", datosUsuario).enqueue(object: retrofit2.Callback<DevolverDatosUsuario> {
                        @RequiresApi(Build.VERSION_CODES.N)
                        override fun onResponse(call: Call<DevolverDatosUsuario>, response: Response<DevolverDatosUsuario>) {

                            println(response.body())

                            //Si el usuario se guardó
                            if (response.body()?.mensaje == "GUARDADO"){
                                //Guardamos valores en UsuarioViewModel
                                model.telefono = datosUsuario.telefono
                                model.codigo = datosUsuario.codigo

                            //Si el usuario existe en la base de datos cargamos sus datos
                            } else if (response.body()?.mensaje == "EXISTE"){
                                model.telefono = response.body()!!.datos.telefono
                                model.codigo = response.body()!!.datos.codigo

                                model.cargarDatos(requireContext(), datosUsuario.telefono)
                            }

                            //Guardar sharedPreferences
                            model.guardarSharedPreferences(requireContext())

                            //Redirigir a la pantalla de medicación
                            vista.findNavController().navigate(R.id.action_telefonoFragment_to_medicacionFragment)
                        }

                        override fun onFailure(call: Call<DevolverDatosUsuario>, t: Throwable) {
                            println("Error al conectar con la base de datos: ${t.message}")

                            //Redirigir a la pantalla de medicación
                            vista.findNavController().navigate(R.id.action_telefonoFragment_to_medicacionFragment)
                        }
                    })


                } else if (model.tipoUsuario == "Familiar") {
                    //Almacenamos el valor del teléfono introducido
                    model.telefono = binding.inputTelefono.text.toString()

                    //Redirigir a la pantalla del código
                    vista.findNavController().navigate(R.id.action_telefonoFragment_to_codigoFragment)

                }

            } else {
                Toast.makeText(requireContext(), "Introduce tu número de teléfono", Toast.LENGTH_SHORT).show()
            }

        }

        return vista
    }


    /**
     * Método que genera un código aleatorio de 9 caracteres compuestos por letras mayúsculas, minúsuclas y números
     * @return String
     */
    private fun generarCodigo(): String{
        val letras = "ABCDEFGHIJKLMNÑOPQRSTUVWXYZabcdefghijklmnñopqrstuvwxyz0123456789"
        var codigo = ""

        for (i in 0..8){
            val numeroAleatorio = Random.nextInt(letras.length)
            codigo += letras[numeroAleatorio]
        }

        return codigo
    }
}