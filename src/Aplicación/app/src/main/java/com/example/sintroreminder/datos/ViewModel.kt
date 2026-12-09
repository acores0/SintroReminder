package com.example.sintroreminder.datos

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.sintroreminder.R
import com.example.sintroreminder.alarmas.AlarmasManager
import com.example.sintroreminder.baseDatos.Retrofit
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response
import java.io.File

class ViewModel: ViewModel() {
    @RequiresApi(Build.VERSION_CODES.N)
    var fechaInicio: FechaHora = FechaHora()

    @RequiresApi(Build.VERSION_CODES.N)
    var fechaControl: FechaHora = FechaHora()

    var inr: Float = 0.0f
    val listaMedicacion = MutableLiveData(mutableListOf<Medicacion>())
    val listaAlarmas = MutableLiveData(mutableListOf<Alarma>())
    val listaHistorico = mutableListOf<Historico>()

    lateinit var tipoUsuario: String
    lateinit var telefono: String
    lateinit var codigo: String
    lateinit var medicacionHoy: Medicacion




//------------------------------ MOSTRAR DATOS ------------------------------
    /**
     * Método que muestra el icono de la dosis en una interfaz
     * @param context Contexto
     * @param arrayIconos Array con la lista de iconos
     * @param dosis Dosis a mostrar
     * @param txtDosis Vista que almacena el texto de la dosis
     * @param arraySeparadores Array con los separadores de las dosis (si los tiene)
     */
    fun mostrarIconosDosis(context: Context, arrayIconos: Array<ImageView>, dosis: Int, txtDosis: TextView, arraySeparadores: Array<View> = arrayOf()){
        var iconoDosis = 0

        //Ocultar todos los elementos
        arrayIconos.forEach {
            it.visibility = View.GONE
        }

        txtDosis.visibility = View.GONE

        arraySeparadores.forEach {
            it.visibility = View.GONE
        }


        //Mostrar elementos correspondientes a la dosis
        when(dosis){
            in 1..12 -> {
                if (dosis in 5..8){
                    iconoDosis += 1

                } else if (dosis in 9..12){
                    iconoDosis += 2
                }

                for (i in 0..iconoDosis){
                    arrayIconos[i].visibility = View.VISIBLE

                    if (i < iconoDosis){
                        arrayIconos[i].setImageResource(R.drawable.dosis_4)
                        if (arraySeparadores.isNotEmpty()){
                            arraySeparadores[i].visibility = View.VISIBLE
                        }

                    } else {
                        when ((dosis - 1) % 4 + 1){
                            1 -> arrayIconos[iconoDosis].setImageResource(R.drawable.dosis_1)
                            2 -> arrayIconos[iconoDosis].setImageResource(R.drawable.dosis_2)
                            3 -> arrayIconos[iconoDosis].setImageResource(R.drawable.dosis_3)
                            4 -> arrayIconos[iconoDosis].setImageResource(R.drawable.dosis_4)
                        }
                    }
                }
            }

            0 -> {
                txtDosis.text = ContextCompat.getString(context, R.string.noTomar)
                txtDosis.visibility = View.VISIBLE
            }

            13 -> {
                arrayIconos[0].setImageResource(R.drawable.ic_injection)
                arrayIconos[0].visibility = View.VISIBLE
            }

            14-> {
                txtDosis.text = ContextCompat.getString(context, R.string.control)
                txtDosis.visibility = View.VISIBLE
            }
        }
    }




//------------------------------ CARGAR DATOS ------------------------------
    /**
     * Método que obtiene los datos de la aplicación
     * @param context
     * @param usuario Usuario del que se obtienen los datos
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun cargarDatos(context: Context, usuario: String){
        if (File("${context.filesDir}/datosSintroReminder.json").exists()){
            //Cargamos los datos del archivo JSON
            cargarArchivo(context)

            //Cargar alarmas en el sistema
            listaAlarmas.value?.forEach {
                if (it.isActiva) {
                    AlarmasManager(context).crearAlarma(it, tipoUsuario)
                }
            }

        } else {
            //Cargamos los datos de la BD
            obtenerMedicacion(context, usuario)
            obtenerTratamiento(context, usuario)
            obtenerAlarmas(context, usuario)
        }

        //Cargar histórico
        cargarHistorico(context)

        //Obtener la medicacion de hoy
        cargarMedicacionHoy()
    }



    /**
     * Método que recupera la medicación del archivo datosMedicacion.json
     * @param context
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun cargarArchivo(context: Context){
        val archivoJSON = File(context.filesDir, "datosSintroReminder.json")
        if (archivoJSON.exists()){
            val contenido = JSONObject(archivoJSON.readText())

            // Recuperar datos usuario
            telefono = contenido.getString("usuario")
            codigo = contenido.getString("codigo")
            fechaInicio.establecerFechaString(contenido.getString("fechaInicio"))
            fechaControl.establecerFechaHoraString(contenido.getString("fechaControl"))
            tipoUsuario = contenido.getString("tipoUsuario")
            inr = contenido.getString("inr").toFloat()


            // Recuperar medicacion
            val arrayMedicacion = contenido.getJSONArray("medicacion")
            val medicacion = mutableListOf<Medicacion>()
            for ( i in 0 until arrayMedicacion.length()){
                val objetoJson = arrayMedicacion.getJSONObject(i)
                val fecha = objetoJson.getString("fecha")
                val dosis = objetoJson.getInt("dosis")
                val tomada = objetoJson.getBoolean("tomada")

                val itemMedicacion = Medicacion(telefono, fecha, dosis, tomada)
                medicacion.add(itemMedicacion)
            }

            // Actualizar lista y notificar a los observadores de que la propiedad cambió
            listaMedicacion.value = medicacion

            // Recuperar alarmas
            val arrayAlarmas =  contenido.getJSONArray("alarmas")
            val alarmas = mutableListOf<Alarma>()
            for (i in 0 until arrayAlarmas.length()){
                val objetoJson = arrayAlarmas.getJSONObject(i)
                val hora = objetoJson.getString("hora")
                val sonido = objetoJson.getString("sonido")
                val vibrar = objetoJson.getBoolean("isVibrar")
                val activa = objetoJson.getBoolean("isActiva")

                val itemAlarma = Alarma(telefono, hora, sonido, vibrar, activa, alarmas.size)
                alarmas.add(itemAlarma)
            }

            // Actualizar lista y notificar a los observadores de que la propiedad cambió
            listaAlarmas.value = alarmas
        }
    }



    @RequiresApi(Build.VERSION_CODES.N)
    fun cargarMedicacionHoy() {
        val fechaHoy = FechaHora().obtenerFechaMySQL()

        if (listaMedicacion.value?.isNotEmpty() == true){
            listaMedicacion.value?.forEach {
                if (it.fecha == fechaHoy){
                    medicacionHoy = it
                }
            }
        }
    }



    /**
     * Método que carga los datos del histórico
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun cargarHistorico(context: Context){
        val archivoJSON = File(context.filesDir, "historicoSintroReminder.json")

        //Cargar datos desde archivo JSON
        if (archivoJSON.exists()){
            val contenido = JSONObject(archivoJSON.readText())

            // Recuperar historico
            val arrayHistorico = contenido.getJSONArray("historico")
            for ( i in 0 until arrayHistorico.length()){
                val objetoJson = arrayHistorico.getJSONObject(i)
                val diasTomados = objetoJson.getInt("numeroDiasTomados")
                val diasOlvido = objetoJson.getInt("numeroDiasOlvido")
                val fechaInicio = objetoJson.getString("fechaInicio")
                val fechaControl = objetoJson.getString("fechaControl")
                val inr = objetoJson.getString("inr")

                val itemHistorico = Historico(diasTomados, diasOlvido, fechaInicio, fechaControl, inr.toFloat())
                listaHistorico.add(itemHistorico)
            }

            // Cargar datos desde BD
        } else {
            Retrofit.build().obtenerHistorico("obtenerHistorico", telefono).enqueue(object: retrofit2.Callback<List<InsertarHistoricoBD>>{
                override fun onResponse(call: Call<List<InsertarHistoricoBD>>, response: Response<List<InsertarHistoricoBD>> ) {
                    println("Cargar histórico: ${response.body()}")
                    response.body()?.forEach {
                        //Añadir el nuevo elemento
                        val itemHistorico = Historico(it.diasTomados, it.diasOlvido, it.fechaInicio, it.fechaControl, it.inr)
                        listaHistorico.add(itemHistorico)
                    }

                    // Guardar datos en el archivo JSON
                    guardarArchivo(context)
                }

                override fun onFailure(call: Call<List<InsertarHistoricoBD>>, t: Throwable) {
                    println("Error al obtener los datos del histórico: ${t.message}")
                }
            })
        }
    }




//------------------------------ GUARDAR DATOS ------------------------------
    /**
     * Método que almacena la medicación en el archivo datosMedicacion.json
     * @param context
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun guardarArchivo(context: Context){
        val datos = JSONObject()

        // Añadir datos del usuario
        datos.put("usuario", telefono)
        datos.put("codigo", codigo)
        datos.put("fechaInicio", fechaInicio.obtenerFechaMySQL())
        datos.put("fechaControl", fechaControl.obtenerFechaHoraMySQL())
        datos.put("tipoUsuario", tipoUsuario)
        datos.put("inr", inr)


        // Añadir medicacion
        val arrayMedicacion = JSONArray()
        listaMedicacion.value?.forEach{
            val medicacion = JSONObject()
            medicacion.put("fecha", it.fecha)
            medicacion.put("dosis", it.dosis)
            medicacion.put("tomada", it.tomada)
            arrayMedicacion.put(medicacion)
        }
        datos.put("medicacion", arrayMedicacion)

        // Añadir alarmas
        val arrayAlarmas =  JSONArray()
        listaAlarmas.value?.forEach {
            val alarma = JSONObject()
            alarma.put("hora", it.hora)
            alarma.put("sonido", it.sonido)
            alarma.put("isVibrar", it.isVibrar)
            alarma.put("isActiva", it.isActiva)
            alarma.put("id", it.id)
            arrayAlarmas.put(alarma)
        }
        datos.put("alarmas", arrayAlarmas)


        // Guardar archivo
        val archivoJSON = File(context.filesDir, "datosSintroReminder.json")
        archivoJSON.writeText(datos.toString())
    }



    /**
     * Método que guarda en un archivo JSON y en la base de datos el histórico de los datos
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun guardarHistorico(context: Context) {
        var numeroDiasTomados = 0
        var numeroDiasOlvidos = 0

        listaMedicacion.value?.forEach {
            if (it.tomada) numeroDiasTomados++ else numeroDiasOlvidos++
        }

        val datosHistoricoBD = InsertarHistoricoBD(telefono, numeroDiasTomados, numeroDiasOlvidos, fechaInicio.obtenerFechaMySQL(), fechaControl.obtenerFechaMySQL(), inr)
        val datosHistorico = Historico(numeroDiasTomados, numeroDiasOlvidos, fechaInicio.obtenerFechaMySQL(), fechaControl.obtenerFechaMySQL(), inr)

        //Guardar datos en la lista
        listaHistorico.add(datosHistorico)

        //Guardar datos en la base de datos
        guardarHistoricoBD(datosHistoricoBD)

        //Guardar datos en el archivo JSON
        guardarHistoricoArchivo(context)

    }



    /**
     * Método que almacena los datos de un histórico en la BD
     * @param datosHistorico Datos a guardar
     */
    private fun guardarHistoricoBD(datosHistorico: InsertarHistoricoBD){
        Retrofit.build().insertarHistorico("insertarHistorico", datosHistorico).enqueue(object: retrofit2.Callback<MensajeServidor>{
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                println(response.body())
            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
               println("Error al insertar el histórico: ${t.message}")
            }
        })
    }



    /**
     * Método que guarda el histórico en un archivo JSON
     * @param context
     */
    private fun guardarHistoricoArchivo (context: Context){
        val datos = JSONObject()

        // Añadir históricos existentes
        val arrayHistorico = JSONArray()

        listaHistorico.forEach{
            val historico = JSONObject()
            historico.put("numeroDiasTomados", it.diasTomados)
            historico.put("numeroDiasOlvido", it.diasOlvido)
            historico.put("fechaInicio", it.fechaInicio)
            historico.put("fechaControl", it.fechaControl)
            historico.put("inr", it.inr)
            arrayHistorico.put(historico)
        }

        datos.put("historico", arrayHistorico)

        // Guardar archivo
        val archivoJSON = File(context.filesDir, "historicoSintroReminder.json")
        archivoJSON.writeText(datos.toString())
    }


    /**
     * Función que guarda la medicación en la base de datos y en el archivo JSON
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun guardarMedicacion(context: Context){
        //Guardar datos
        val actualizarMedicacion = ActualizarMedicacion(medicacionHoy.usuario, medicacionHoy.fecha, medicacionHoy.fecha, medicacionHoy.dosis, medicacionHoy.tomada)

        //Guardar en la base de datos
        actualizarMedicacion("actualizarMedicacion", actualizarMedicacion)

        //Guardar archivo JSON
        guardarArchivo(context)
    }



    /**
     * Método que guarda los valores del usuario en sharedPreferences
     */
    fun guardarSharedPreferences(context: Context){
        val editarPreferencias = context.getSharedPreferences("SintroReminder", Context.MODE_PRIVATE).edit()
        editarPreferencias.putString("telefono", telefono)
        editarPreferencias.putString("codigo", codigo)
        editarPreferencias.putString("tipoUsuario", tipoUsuario)
        editarPreferencias.apply()
    }


//------------------------------ GESTIONAR DATOS DE LA BASE DE DATOS ------------------------------
    /**
     * Método que actualiza la lista de la medicación
     * @param peticion Tipo de gestión a realizar: insertar | actualizar | eliminar
     * @param medicacion medicacion a engadir o borrar
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun gestionarMedicacion(peticion: String, medicacion: Medicacion, context: Context, fechaAntigua: String = ""){   //Crear nueva lista
        when(peticion){
            "insertar" -> {
                listaMedicacion.value?.add(medicacion)
                peticionMedicacionBD("insertar", medicacion)
            }
            "actualizar" -> {
                val actualizarMedicacion = ActualizarMedicacion(medicacion.usuario, medicacion.fecha, fechaAntigua, medicacion.dosis, medicacion.tomada)
                actualizarMedicacion("actualizarMedicacion", actualizarMedicacion)
            }
            "eliminar" -> {
                listaMedicacion.value = listaMedicacion.value?.filter { it.fecha != medicacion.fecha }!!.toMutableList()
                peticionMedicacionBD("eliminarMedicacion", medicacion)
            }
        }

        //Guardar datos en el archivo JSON
        guardarArchivo(context)

    }



    /**
     * Método que actualiza la lista de alarmas
     * @param cambio Tipo de gestión a realizar: insertar | actualizar | eliminar
     * @param alarma alarma a engadir o borrar
     */
    @RequiresApi(Build.VERSION_CODES.N)
    fun gestionarAlarmas(cambio: String, alarma: Alarma, context: Context, horaAntigua : String = ""){
        when(cambio){
            "insertar" -> {
                listaAlarmas.value?.add(alarma)
                peticionAlarmaBD("insertarAlarma", alarma)
            }

            "actualizar" -> {
                val actualizarAlarmaBD = ActualizarAlarmaBD(alarma.usuario, alarma.hora, alarma.sonido, alarma.isVibrar, alarma.isActiva, horaAntigua, alarma.descripcion)
                actualizarAlarmaBD("actualizarAlarma", actualizarAlarmaBD)
            }

            "eliminar" -> {
                listaAlarmas.value = listaAlarmas.value?.filter { it != alarma }?.toMutableList()
                peticionAlarmaBD("eliminarAlarma", alarma)
            }
        }

        //Guardar datos en el archivo JSON
        guardarArchivo(context)
    }



    /**
     * Método que gestiona los datos de una alarma en concreto en la base de datos
     * @param peticion petición a enviar al servidor: insertarAlarma | actualizarAlarma | eliminarAlarma
     * @param alarma Datos de la alarma
     */
    private fun peticionAlarmaBD(peticion: String, alarma: Alarma){
        Retrofit.build().gestionarAlarma(peticion, alarma).enqueue(object : retrofit2.Callback<MensajeServidor> {
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                println(response.body())
            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                println("Error al $peticion: ${t.message}")
            }
        })
    }



    /**
     * Método que gestiona los datos de una alarma en concreto en la base de datos
     * @param peticion petición a enviar al servidor: insertarAlarma | actualizarAlarma | eliminarAlarma
     * @param medicacion Datos de la medicacion
     */
    private fun peticionMedicacionBD(peticion: String, medicacion: Medicacion){
        Retrofit.build().gestionarMedicacion(peticion, medicacion).enqueue(object: retrofit2.Callback<MensajeServidor>{
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                println(response.body())
            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                println("Error al $peticion: ${t.message}")
            }

        })
    }




//------------------------------ OBTENER DATOS DE LA BASE DE DATOS ------------------------------
    /**
     * Método que obtiene la medicación de un usuario
     * @param context
     * @param usuario
     */
    private fun obtenerMedicacion(context: Context, usuario: String){
        Retrofit.build().obtenerMedicacion("obtenerMedicacion", usuario).enqueue(object: retrofit2.Callback<List<Medicacion>> {
            @RequiresApi(Build.VERSION_CODES.N)
            override fun onResponse(call: Call<List<Medicacion>>, response: Response<List<Medicacion>>) {

                println("Cargar medicación: " + response.body())

                val lista = mutableListOf<Medicacion>()
                response.body()?.forEach {
                    lista.add(it)
                }

                //Actualizar lista y enviar notificación a los observadores de que la propiedad cambió
                listaMedicacion.value = lista

                //Guardar datos en el archivo JSON
                guardarArchivo(context)
            }

            override fun onFailure(call: Call<List<Medicacion>>, t: Throwable) {
                println("Error obtener medicación: ${t.message}")
            }
        })
    }



    /**
     * Método que obtiene la fecha de inicio del tratamiento y del control de un usuario
     * @param usuario
     */
    private fun obtenerTratamiento(context: Context, usuario: String){
        Retrofit.build().obtenerTratamiento("obtenerTratamiento", usuario).enqueue(object: retrofit2.Callback<DevolverTratamiento>{
            @SuppressLint("SimpleDateFormat")
            @RequiresApi(Build.VERSION_CODES.N)
            override fun onResponse(call: Call<DevolverTratamiento>, response: Response<DevolverTratamiento>) {
                println(response.body())
                if (response.body()!!.fechaInicio != null && response.body()!!.fechaControl != null){ //Error: al hacer lengh de un null en el parse
                    fechaInicio.establecerFechaString(response.body()!!.fechaInicio)
                    fechaControl.establecerFechaHoraString(response.body()!!.fechaControl)
                    inr = response.body()!!.inr.toFloat()

                    //Guardar datos en el archivo JSON
                    guardarArchivo(context)
                }
            }

            override fun onFailure(call: Call<DevolverTratamiento>, t: Throwable) {
                println("Error al obtener las fechas del usuario: ${t.message}")
            }
        })
    }



    /**
     * Método que obtiene las alarmas de un usuario
     * @param context
     * @param usuario Usuario a obtener las alarmas
     */
    private fun obtenerAlarmas(context: Context, usuario: String){
        Retrofit.build().obtenerAlarmas("obtenerAlarmas", usuario).enqueue(object: retrofit2.Callback<List<DevolverAlarmasUsuario>> {
            @RequiresApi(Build.VERSION_CODES.N)
            override fun onResponse(call: Call<List<DevolverAlarmasUsuario>>, response: Response<List<DevolverAlarmasUsuario>>) {

                println("Cargar alarmas: " + response.body())
                val lista = mutableListOf<Alarma>()
                response.body()?.forEach {
                    //Añadir el nuevo elemento
                    val itemAlarma = Alarma(it.usuario, it.hora, it.sonido, it.isVibrar, it.isActiva, listaAlarmas.value!!.size)
                    lista.add(itemAlarma)

                    //Cargar alarma en el sistema
                    if (itemAlarma.isActiva) {
                        AlarmasManager(context).crearAlarma(itemAlarma, tipoUsuario)
                    }
                }

                listaAlarmas.value = lista

                // Guardar datos en el archivo JSON
                guardarArchivo(context)
            }

            override fun onFailure(call: Call<List<DevolverAlarmasUsuario>>, t: Throwable) {
                println("Error al cargar alarmas: ${t.message}")
            }
        })
    }




//------------------------------ INSERTAR DATOS EN LA BASE DE DATOS ------------------------------
    /**
     * Función que almacena los datos de la fecha de inicio de tratamiento o control en la base de datos
     * @param peticion Tipo de petición: insertarFechaInicio | insertarFechaControl
     * @param datos Datos de la fecha a insertar y usuario al que pertenece
     */
    fun insertarTratamiento(peticion: String, datos: InsertarTratamientoBD){
        Retrofit.build().insertarTratamiento(peticion, datos).enqueue(object: retrofit2.Callback<MensajeServidor> {
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                //val respuesta = response.body()
                println("Mostrando respuesta ${response.body()}")
                //val jsonResponse = response.body()?.let { Gson().toJson(it) }
                //Log.d("JSON Response", jsonResponse ?: "Respuesta vacía")

            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                println("Error al insertar la fecha: ${t.message}")
            }
        })
    }



    /**
     * Función que almacena los datos de un día de medicación en la base de datos
     * @param medicacion Datos de la medicación
     */
    fun insertarMedicacion(medicacion: Medicacion){
        Retrofit.build().gestionarMedicacion("insertarMedicacion", medicacion).enqueue(object: retrofit2.Callback<MensajeServidor> {
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                //val respuesta = response.body()
                println("Mostrando respuesta ${response.body()}")
                //val jsonResponse = response.body()?.let { Gson().toJson(it) }
                //Log.d("JSON Response", jsonResponse ?: "Respuesta vacía")

            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                println("Error al insertar la medicación: ${t.message}")
            }
        })
    }




//------------------------------ INSERTAR DATOS EN LA BASE DE DATOS ------------------------------
    /**
     * Método que actualiza los datos de una alarma en la base de datos
     * @param peticion petición a enviar al servidor
     * @param alarma Datos de la alarma a actualizar
     */
    private fun actualizarAlarmaBD(peticion: String, alarma: ActualizarAlarmaBD){
        Retrofit.build().actualizarAlarma(peticion, alarma).enqueue(object : retrofit2.Callback<MensajeServidor> {
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                println(response.body())
            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                println("Error al $peticion: ${t.message}")
            }
        })
    }



    /**
     * Método que actualiza los datos de una medicación en la base de datos
     * @param peticion Petición a la base de datos
     * @param medicacion Datos de la medicación a actualizar
     */
    private fun actualizarMedicacion(peticion: String, medicacion: ActualizarMedicacion){
        Retrofit.build().actualizarMedicacion(peticion, medicacion).enqueue(object : retrofit2.Callback<MensajeServidor>{
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                println(response.body())
            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                println("Error al $peticion: ${t.message}")
            }

        })
    }




//------------------------------ ELIMINAR DATOS EN LA BASE DE DATOS ------------------------------
    fun eliminarDatos(peticion: String, usuario: String){
        Retrofit.build().eliminarDatos(peticion, usuario).enqueue(object: retrofit2.Callback<MensajeServidor>{
            override fun onResponse(call: Call<MensajeServidor>, response: Response<MensajeServidor>) {
                println(response.body())
            }

            override fun onFailure(call: Call<MensajeServidor>, t: Throwable) {
                println("Error al eliminar la medicación: ${t.message}")
            }

        })
    }

}