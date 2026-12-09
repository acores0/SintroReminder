package com.example.sintroreminder

import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import com.example.sintroreminder.baseDatos.Retrofit
import com.example.sintroreminder.datos.InsertarUsuairoBD
import com.example.sintroreminder.datos.MensajeServidor
import com.example.sintroreminder.databinding.FragmentCodigoBinding
import com.example.sintroreminder.datos.ViewModel
import retrofit2.Call
import retrofit2.Response


/**
 * Clase CodigoFragment
 * Contiene la lógica del la pantalla donde se introduce el código del usuario
 */
class CodigoFragment : Fragment() {
    private var _binding: FragmentCodigoBinding? = null
    private val binding: FragmentCodigoBinding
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
        _binding = FragmentCodigoBinding.inflate(inflater, container, false)
        val vista = binding.root

        //Funcionamiento botones
        binding.btnAceptar.setOnClickListener{

            //Comprobar que los datos introducidos son correctos
            if (binding.inputCodigo.text.isNotEmpty() && binding.inputCodigo.text.matches(Regex("^[a-zA-Z0-9Ññ]{9}\$"))){
                val datosUsuario = InsertarUsuairoBD(model.telefono, binding.inputCodigo.text.toString())

                //Comprobar datos usuario en la base de datos
                Retrofit.build().comprobarUsuario("comprobarUsuario", datosUsuario).enqueue(object: retrofit2.Callback<MensajeServidor> {
                    @RequiresApi(Build.VERSION_CODES.N)
                    override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                        println(response.body())
                        if (response.body()!!.mensaje == "OK"){
                            model.cargarDatos(requireContext(), model.telefono)
                            model.codigo = binding.inputCodigo.text.toString()
                            model.guardarSharedPreferences(requireContext())
                            vista.findNavController().navigate(R.id.action_codigoFragment_to_medicacionFragment)
                        } else {
                            Toast.makeText(requireContext(), "Los datos introducidos son erróneos", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                        println("Error al comprobar usuario: ${t.message}")
                    }
                })

            } else {
                Toast.makeText(requireContext(), "El código introducido es incorrecto", Toast.LENGTH_LONG).show()
            }
        }

        return vista
    }

}