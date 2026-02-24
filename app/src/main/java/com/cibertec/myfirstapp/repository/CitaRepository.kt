package com.cibertec.myfirstapp.repository

import com.cibertec.myfirstapp.entities.Cita
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class CitaRepository {

    private val db = FirebaseFirestore.getInstance().collection("citas")

    fun registrarCita(cita: Cita, onResult: (Boolean, String?) -> Unit) {
        val citaId = db.document().id
        cita.citaId = citaId
        cita.creadoEn = Timestamp.now()

        db.document(citaId).set(cita)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

    // Escucha en tiempo real las citas de un paciente
    fun escucharCitasPorPaciente(pacienteId: String, onResult: (List<Cita>) -> Unit) {
        db.whereEqualTo("pacienteId", pacienteId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val lista = snapshot?.toObjects(Cita::class.java) ?: emptyList()
                onResult(lista)
            }
    }

    fun actualizarEstadoCita(citaId: String, nuevoEstado: String, onResult: (Boolean, String?) -> Unit) {
        db.document(citaId).update("estado", nuevoEstado)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

    fun actualizarCita(citaId: String, cita: Cita, onResult: (Boolean, String?) -> Unit) {
        val ahora = com.google.firebase.Timestamp.now()

        // Si la fechaHora es futura → pendiente, si ya pasó → pasada
        val nuevoEstado = if (cita.fechaHora?.toDate()?.after(ahora.toDate()) == true)
            "pendiente"
        else
            "pasada"

        val datos = mapOf(
            "fechaHora" to cita.fechaHora,
            "motivo" to cita.motivo,
            "observaciones" to cita.observaciones,
            "estado" to nuevoEstado
        )

        db.document(citaId).update(datos)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

    fun eliminarCita(citaId: String, onResult: (Boolean, String?) -> Unit) {
        db.document(citaId).delete()
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }
}
