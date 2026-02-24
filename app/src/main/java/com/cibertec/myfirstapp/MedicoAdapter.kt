package com.cibertec.myfirstapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cibertec.myfirstapp.entities.Medico

class MedicoAdapter(
    private var listaMedicos: List<Medico>
) : RecyclerView.Adapter<MedicoAdapter.MedicoViewHolder>() {

    // ViewHolder — contiene las vistas del item
    class MedicoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgMedico: ImageView = itemView.findViewById(R.id.img_medico)
        val tvNombre: TextView = itemView.findViewById(R.id.tv_nombre_medico)
        val tvEspecialidad: TextView = itemView.findViewById(R.id.tv_especialidad)
        val tvTelefono: TextView = itemView.findViewById(R.id.tv_telefono)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_especialistas, parent, false)
        return MedicoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedicoViewHolder, position: Int) {
        val medico = listaMedicos[position]

        // Asignar datos
        holder.tvNombre.text = medico.nombreCompleto
        holder.tvEspecialidad.text = medico.especialidad
        holder.tvTelefono.text = "Tel: ${medico.telefono}"


    }

    override fun getItemCount(): Int = listaMedicos.size

    // Para actualizar lista en tiempo real si deseas
    fun actualizarLista(nuevaLista: List<Medico>) {
        listaMedicos = nuevaLista
        notifyDataSetChanged()
    }
}