package com.cibertec.myfirstapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cibertec.myfirstapp.entities.Cita
import java.text.SimpleDateFormat
import java.util.Locale

class CitaAdapter(
    private var lista: List<Cita> = emptyList(),
    private val onItemClick: ((Cita) -> Unit)? = null,
    private val onEliminarCitaClick: ((Cita) -> Unit)? = null
) : RecyclerView.Adapter<CitaAdapter.CitaViewHolder>() {

    inner class CitaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMedico: TextView = itemView.findViewById(R.id.tvNombreMedico)
        val tvEspecialidad: TextView = itemView.findViewById(R.id.tvEspecialidad)
        val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
        val tvObservaciones: TextView = itemView.findViewById(R.id.tvObservaciones)
        val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
        val btnEliminar: ImageView? = itemView.findViewById(R.id.btnEliminarCita)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_citas, parent, false)
        return CitaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        val cita = lista[position]
        holder.tvMedico.text = cita.medicoNombre
        holder.tvEspecialidad.text = cita.especialidad
        cita.fechaHora?.let {
            val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            holder.tvFechaHora.text = formato.format(it.toDate())
        } ?: run { holder.tvFechaHora.text = "Fecha desconocida" }

        holder.tvObservaciones.text = "Obs: ${cita.observaciones}"
        holder.tvEstado.text = "Estado: ${cita.estado}"

        // Clic en el item → editar
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(cita)
        }

        // Clic en el ícono eliminar
        holder.btnEliminar?.setOnClickListener {
            onEliminarCitaClick?.invoke(cita)
        }
    }

    override fun getItemCount(): Int = lista.size

    fun setData(newList: List<Cita>) {
        lista = newList
        notifyDataSetChanged()
    }
}