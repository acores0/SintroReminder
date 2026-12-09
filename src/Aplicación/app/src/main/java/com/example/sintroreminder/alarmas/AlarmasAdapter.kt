package com.example.sintroreminder.alarmas

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.sintroreminder.R
import com.example.sintroreminder.datos.Alarma
import com.example.sintroreminder.datos.ViewModel
import com.example.sintroreminder.dialog.DateTimePicker
import com.example.sintroreminder.dialog.SoundDialog


/**
 * Clase AlarmaAdapter
 * Contiene la lógica de cada una de las alarmas
 */
class AlarmaAdapter (private val model: ViewModel, private val context: Context, private val onDeleteClick: (Int) -> Unit): RecyclerView.Adapter<AlarmaAdapter.AlarmaViewHolder>() {

    inner class AlarmaViewHolder(itemAlarmaView: View) : RecyclerView.ViewHolder(itemAlarmaView) {
        @SuppressLint("UseSwitchCompatOrMaterialCode")
        private val activar: Switch = itemAlarmaView.findViewById(R.id.switch_alarma)
        private val hora: TextView = itemAlarmaView.findViewById(R.id.hora_alarma)
        private val sonido: TextView = itemAlarmaView.findViewById(R.id.sonido_alarma)
        private val vibrar: CheckBox = itemAlarmaView.findViewById(R.id.vibrar_alarma)
        private val descripcion: EditText = itemAlarmaView.findViewById(R.id.descripcion_alarma)
        private val borrar: ImageView = itemAlarmaView.findViewById(R.id.borrar_alarma)
        private lateinit var horaAntigua: String

        @SuppressLint("ClickableViewAccessibility")
        @RequiresApi(Build.VERSION_CODES.N)
        fun bind(alarma: Alarma, posicion: Int){
            hora.text = alarma.hora.substring(0, 5)
            activar.isChecked = alarma.isActiva
            sonido.text = alarma.sonido
            vibrar.isChecked = alarma.isVibrar

            if (alarma.descripcion.isNotEmpty()){
                descripcion.setText(alarma.descripcion)
            }

            if (alarma.isActiva){
                hora.setTextColor(ContextCompat.getColor(context, R.color.primary))
            }

            if (model.tipoUsuario == "Familiar"){
                activar.visibility = View.GONE
                borrar.visibility = View.GONE
                descripcion.visibility = View.GONE
                vibrar.isEnabled = false
            }


            activar.setOnCheckedChangeListener{ _, isChecked ->
                alarma.isActiva = isChecked

                if (isChecked){
                    //Cambiar color hora
                    hora.setTextColor(ContextCompat.getColor(context, R.color.primary))
                    AlarmasManager(context).crearAlarma(alarma, model.tipoUsuario)

                } else {
                    hora.setTextColor(ContextCompat.getColor(context, R.color.gris_oscuro))
                    AlarmasManager(context).borrarAlarma(alarma)
                }

                model.gestionarAlarmas("actualizar", alarma, context, alarma.hora)
            }

            hora.setOnClickListener{
                if (model.tipoUsuario == "Paciente"){
                    DateTimePicker(context).mostrarTimePicker(hora)
                }
            }

            hora.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    horaAntigua = hora.text.toString() + ":00"
                    val alarmaAntigua = Alarma(alarma.usuario, horaAntigua, alarma.sonido, alarma.isVibrar, alarma.isActiva, alarma.id)
                    if (alarma.isActiva) AlarmasManager(context).borrarAlarma(alarmaAntigua)
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    alarma.hora = hora.text.toString() + ":00"

                    if (alarma.isActiva) AlarmasManager(context).crearAlarma(alarma, model.tipoUsuario)

                    model.gestionarAlarmas("actualizar", alarma, context, horaAntigua)
                }
            })


            sonido.setOnClickListener{
                if (model.tipoUsuario == "Paciente"){
                    SoundDialog(context).mostrarSonidoDialog(sonido)
                    alarma.sonido = sonido.text.toString()

                    model.gestionarAlarmas("actualizar", alarma, context, alarma.hora)
                    AlarmasManager(context).editarAlarma(alarma, model.tipoUsuario)
                }
            }


            vibrar.setOnCheckedChangeListener{ _, isChecked ->
                alarma.isVibrar = isChecked

                model.gestionarAlarmas("actualizar", alarma, context, alarma.hora)
                AlarmasManager(context).editarAlarma(alarma, model.tipoUsuario)
            }

            descripcion.addTextChangedListener(object: TextWatcher{
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    alarma.descripcion = s.toString()
                    model.gestionarAlarmas("actualizar", alarma, context, alarma.hora)
                }

            })

            borrar.setOnClickListener{
                onDeleteClick(posicion)
                AlarmasManager(context).borrarAlarma(alarma)

                model.gestionarAlarmas("eliminar", alarma, context)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmaViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.layout_alarma, parent, false)
        return AlarmaViewHolder(vista)
    }


    @RequiresApi(Build.VERSION_CODES.N)
    override fun onBindViewHolder(holder: AlarmaViewHolder, position: Int) {
        //holder.bind(listaAlarmas[position], position)
        if (position < (model.listaAlarmas.value?.size ?: 0)){
            holder.bind(model.listaAlarmas.value!![position], position)
        }
    }


    override fun getItemCount(): Int = model.listaAlarmas.value!!.size
}