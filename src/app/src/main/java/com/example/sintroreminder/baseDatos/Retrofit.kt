package com.example.sintroreminder.baseDatos

import com.example.sintroreminder.datos.ActualizarAlarmaBD
import com.example.sintroreminder.datos.ActualizarMedicacion
import com.example.sintroreminder.datos.Alarma
import com.example.sintroreminder.datos.DevolverAlarmasUsuario
import com.example.sintroreminder.datos.DevolverDatosUsuario
import com.example.sintroreminder.datos.DevolverTratamiento
import com.example.sintroreminder.datos.InsertarHistoricoBD
import com.example.sintroreminder.datos.InsertarTratamientoBD
import com.example.sintroreminder.datos.InsertarUsuairoBD
import com.example.sintroreminder.datos.Medicacion
import com.example.sintroreminder.datos.MensajeServidor
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

object Retrofit {
    //private const val BASE_URL = "http://arancha.rial.com.es/"
    private const val BASE_URL = "http://10.0.2.2/sintroreminder/"

    private val builder: Retrofit.Builder = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())

    interface RetrofitService {

        @POST("index.php")
        fun insertarUsuario(@Query("peticion") peticion: String, @Body usuario: InsertarUsuairoBD) : Call<DevolverDatosUsuario>

        @POST("index.php")
        fun insertarTratamiento(@Query("peticion") peticion: String, @Body fecha: InsertarTratamientoBD): Call<MensajeServidor>

        @POST("index.php")
        fun gestionarMedicacion(@Query("peticion") peticion: String, @Body medicacion: Medicacion) : Call<MensajeServidor>

        @POST("index.php")
        fun gestionarAlarma(@Query("peticion") peticion: String, @Body alarma: Alarma): Call<MensajeServidor>

        @POST("index.php")
        fun insertarHistorico(@Query("peticion") peticion: String, @Body historico: InsertarHistoricoBD): Call<MensajeServidor>

        @POST("index.php")
        fun comprobarUsuario(@Query("peticion") peticion: String, @Body usuario: InsertarUsuairoBD) : Call<MensajeServidor>

        @POST("index.php")
        fun actualizarAlarma(@Query("peticion") peticion: String, @Body alarma: ActualizarAlarmaBD) : Call<MensajeServidor>

        @POST("index.php")
        fun actualizarMedicacion(@Query("peticion") peticion: String, @Body medicacion: ActualizarMedicacion): Call<MensajeServidor>

        @GET("index.php")
        fun obtenerMedicacion(@Query("peticion") peticion: String, @Query("usuario") usuario: String): Call<List<Medicacion>>
        //suspend fun obtenerMedicacion(@Query("peticion") peticion: String, @Query("usuario") usuario: String): List<Medicacion>

        @GET("index.php")
        fun obtenerTratamiento(@Query("peticion") peticion: String, @Query("usuario") usuario: String): Call<DevolverTratamiento>

        @GET("index.php")
        fun obtenerAlarmas(@Query("peticion") peticion: String, @Query("usuario") usuario: String): Call<List<DevolverAlarmasUsuario>>

        @GET("index.php")
        fun obtenerHistorico(@Query("peticion") peticion: String, @Query("usuario") usuario: String): Call<List<InsertarHistoricoBD>>

        @GET("index.php")
        fun eliminarDatos(@Query("peticion") peticion: String, @Query("usuario") usuario: String): Call<MensajeServidor>

    }

    fun build(): RetrofitService {
        return builder.build().create(RetrofitService::class.java)
    }

}