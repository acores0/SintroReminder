package com.example.sintroreminder.views


import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.sintroreminder.R
import com.example.sintroreminder.datos.FechaHora
import com.example.sintroreminder.datos.Medicacion
import com.example.sintroreminder.datos.ViewModel
import com.example.sintroreminder.dialog.DateTimePicker
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup


/**
 * Clase MedicacionAdapter
 * Contiene la lógica de cada uno de los ítems de la lista de medicación
 */
class MedicacionAdapter(private val listaMedicacion: List<Medicacion>, private val context: Context, private val model: ViewModel/*, private val onDeleteClick: (Int) -> Unit*/ ) : RecyclerView.Adapter<MedicacionAdapter.MedicacionViewHolder>() {
    val nombreMeses: Array<String> = context.resources.getStringArray(R.array.nombreMeses)

    inner class MedicacionViewHolder(itemMedicacionView: View) : RecyclerView.ViewHolder(itemMedicacionView) {
        private val contenedorVista: LinearLayout = itemMedicacionView.findViewById(R.id.layout_medicacion)
        private val contenedorFecha: View = itemMedicacionView.findViewById(R.id.contenedor_fecha)
        private val contenedorDosis: View = itemMedicacionView.findViewById(R.id.contenedor_dosis)
        private val numeroDia: TextView = itemMedicacionView.findViewById(R.id.numero_dia)
        private val nombreMes: TextView = itemMedicacionView.findViewById(R.id.nombre_mes)
        private val txtMedicacion: TextView = itemMedicacionView.findViewById(R.id.texto_medicacion)
        private val arrayIconos = arrayOf<ImageView>(itemMedicacionView.findViewById(R.id.icono_dosis_1),itemMedicacionView.findViewById(R.id.icono_dosis_2), itemMedicacionView.findViewById(R.id.icono_dosis_3))



        @SuppressLint("ResourceAsColor", "MissingInflatedId")
        @RequiresApi(Build.VERSION_CODES.N)
        fun bind(medicacion: Medicacion, position: Int) {
            val fecha = medicacion.fecha
            numeroDia.text = fecha.substring(8)
            nombreMes.text = nombreMeses[fecha.substring(5, 7).toInt() - 1]

            mostrarHoy(numeroDia, nombreMes, txtMedicacion, fecha)
            model.mostrarIconosDosis(context, arrayIconos, medicacion.dosis, txtMedicacion)
            mostrarFondoItem(contenedorVista, medicacion, txtMedicacion, numeroDia, nombreMes)



            contenedorFecha.setOnClickListener{
                if (model.tipoUsuario == "Paciente"){
                    DateTimePicker(context).devolverDatePicker { fechaSeleccionada ->
                        //Recoger fecha anterior
                        val fechaAnterior = medicacion.fecha

                        //Recoger fecha nueva
                        val ano = fechaSeleccionada.substring(6)
                        val mes = fechaSeleccionada.substring(3,5)
                        val dia = fechaSeleccionada.substring(0, 2)
                        medicacion.fecha = "$ano-$mes-$dia"

                        numeroDia.text = dia
                        nombreMes.text = nombreMeses[mes.toInt() - 1]

                        //Actualizar datos
                        model.gestionarMedicacion("actualizar", medicacion, context, fechaAnterior)
                        model.guardarArchivo(context)

                    }
                }
            }


            //Mostrar alert dialog
            contenedorDosis.setOnClickListener{
                if (model.tipoUsuario == "Paciente"){
                    //Inflar el diálogo
                    val inflater = LayoutInflater.from(context)
                    val vistaDialogo = inflater.inflate(R.layout.layout_dosis_dialog, null)

                    val contenedorDialogo: View = vistaDialogo.findViewById(R.id.contenedor_dosis_dialogo)
                    val contenedorDosis = arrayOf<ImageView>(vistaDialogo.findViewById(R.id.imagen_dosis_0), vistaDialogo.findViewById(R.id.imagen_dosis_1), vistaDialogo.findViewById(R.id.imagen_dosis_2))
                    val separadores = arrayOf<View>(vistaDialogo.findViewById(R.id.separador_1), vistaDialogo.findViewById(R.id.separador_2))
                    val chipGroup: ChipGroup = vistaDialogo.findViewById(R.id.chipGroup)

                    //Almacena la dosis a mostrar
                    var mostrarDosis = 0

                    //Almacena la dosis total
                    var dosisTotal = 0

                    //Almacena el número del contenedor a mostrar
                    var imagenDosis = 0

                    //Indica si se seleccionó una dosis o no
                    var seleccionDosis = false

                    //Almacena si mostramos otra pastilla
                    var cambiarVisibilidad = false

                    contenedorDialogo.setOnClickListener{
                        seleccionDosis = true

                        if (cambiarVisibilidad && imagenDosis != 3){
                            separadores[imagenDosis - 1].visibility = View.VISIBLE
                            contenedorDosis[imagenDosis].visibility = View.VISIBLE
                            cambiarVisibilidad = false

                        } else if (imagenDosis == 3){
                            imagenDosis = 0
                            cambiarVisibilidad = false

                            for (i in 1..<contenedorDosis.size){
                                contenedorDosis[i].visibility = View.GONE
                            }

                            for (i in 1..<separadores.size){
                                separadores[i].visibility = View.GONE
                            }
                        }

                        when(mostrarDosis){
                            0 -> contenedorDosis[imagenDosis].setImageResource(R.drawable.dosis_1)
                            1 -> contenedorDosis[imagenDosis].setImageResource(R.drawable.dosis_2)
                            2 -> contenedorDosis[imagenDosis].setImageResource(R.drawable.dosis_3)
                            3 -> contenedorDosis[imagenDosis].setImageResource(R.drawable.dosis_4)
                        }

                        if (mostrarDosis < 3){
                            mostrarDosis += 1

                        } else {
                            mostrarDosis = 0
                            imagenDosis += 1
                            cambiarVisibilidad = true
                        }

                        dosisTotal = if (dosisTotal < 12) dosisTotal + 1 else 0
                    }



                    lateinit var chipSeleccionado:Chip
                    chipGroup.setOnCheckedStateChangeListener{ _, checkedIds ->

                        if (checkedIds.isNotEmpty()){
                            seleccionDosis = true
                            chipSeleccionado = chipGroup.findViewById(checkedIds[0])

                            when (chipSeleccionado.id){
                                R.id.chipNoTomar -> dosisTotal = 0
                                R.id.chipControl -> dosisTotal = 14
                                R.id.chipInjeccion -> dosisTotal = 13
                            }

                        //Desmarcar el chip
                        } else if (checkedIds.isEmpty() && chipSeleccionado != null) {
                            seleccionDosis = false
                            chipSeleccionado.isChecked = false
                            chipGroup.clearCheck()
                        }
                    }


                    val builder: AlertDialog = AlertDialog.Builder(context)
                        .setView(vistaDialogo)
                        .setPositiveButton(ContextCompat.getString(context, R.string.btnAceptar)) { _, _ ->
                            //Actualizar medicacion
                            medicacion.dosis = if (seleccionDosis) dosisTotal else 4
                            actualizarMedicacion(medicacion, txtMedicacion, arrayIconos)
                            mostrarFondoItem(contenedorVista, medicacion, txtMedicacion, numeroDia, nombreMes)
                        }
                        .setNegativeButton(ContextCompat.getString(context, R.string.btnCancelar)) { dialog, _ ->
                            dialog.cancel()
                        }
                        .create()

                    // Mostrar el diálogo
                    builder.show()
                }
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicacionViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.layout_medicacion, parent, false)
        return MedicacionViewHolder(vista)
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onBindViewHolder(holder: MedicacionViewHolder, position: Int) {
        holder.bind(listaMedicacion[position], position)

    }

    override fun getItemCount(): Int = listaMedicacion.size




    /**
     * Método que actualiza la medicación
     * @param medicacion Datos de la medicación a actualizar
     * @param txtMedicacion Contenedor del texto de la medicación
     * @param arrayIconos Array con los iconos de la medicación
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun actualizarMedicacion(medicacion: Medicacion, txtMedicacion: TextView, arrayIconos: Array<ImageView>){
        //Actualizar itemMedicacion
        model.mostrarIconosDosis(context, arrayIconos, medicacion.dosis, txtMedicacion)

        //Actualizar datos
        model.gestionarMedicacion("actualizar", medicacion, context, medicacion.fecha)
        model.guardarArchivo(context)
    }


    /**
     * Método que muestra el fondo del item
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun mostrarFondoItem(contenedor: View, medicacion: Medicacion, txtMedicacion: TextView, numeroDia: TextView, nombreMes: TextView){
        numeroDia.setTextColor(ContextCompat.getColor(context, R.color.black))
        nombreMes.setTextColor(ContextCompat.getColor(context, R.color.black))
        txtMedicacion.setTextColor(ContextCompat.getColor(context, R.color.black))
        val fechaHoy = FechaHora()

        //Si la medicación es la dosis de hoy
        if (fechaHoy.obtenerFechaMySQL() == medicacion.fecha){
            when (medicacion.dosis){
                0 -> {
                    contenedor.setBackgroundColor(ContextCompat.getColor(context, R.color.background_red))
                    txtMedicacion.setTextColor(ContextCompat.getColor(context, R.color.black))
                }
                14 -> txtMedicacion.setTextColor(ContextCompat.getColor(context, R.color.primary))
                else -> contenedor.setBackgroundColor(ContextCompat.getColor(context, R.color.background))
            }

        //Si la dosis es CONTROL
        } else if (medicacion.dosis == 14) {
            contenedor.setBackgroundColor(ContextCompat.getColor(context, R.color.primary))
            txtMedicacion.setTextColor(ContextCompat.getColor(context, R.color.white))
            numeroDia.setTextColor(ContextCompat.getColor(context, R.color.white))
            nombreMes.setTextColor(ContextCompat.getColor(context, R.color.white))

        } else {
            contenedor.setBackgroundColor(ContextCompat.getColor(context, R.color.gris))
        }
    }


    /**
     * Función que cambia el tamaño del texto para indicar que es el día
     */
    @RequiresApi(Build.VERSION_CODES.N)
    private fun mostrarHoy(numeroDia: TextView, nombreMes: TextView, txtMedicacion: TextView, fechaMedicacion: String){
        val fechaHoy = FechaHora().obtenerFechaMySQL()
        if (fechaHoy == fechaMedicacion){
            numeroDia.textSize = 70f
            nombreMes.textSize = 40f
            txtMedicacion.textSize = 50f
        }
    }


}
