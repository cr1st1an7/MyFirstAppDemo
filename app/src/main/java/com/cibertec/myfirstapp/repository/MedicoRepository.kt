package com.cibertec.myfirstapp.repository

import com.cibertec.myfirstapp.entities.Medico
import com.google.firebase.firestore.FirebaseFirestore

class MedicoRepository {

    private val db = FirebaseFirestore.getInstance()

    fun obtenerEspecialidades(onResult: (List<String>, String?) -> Unit) {
        db.collection("medicos").get()
            .addOnSuccessListener { result ->
                val especialidades = result.mapNotNull { it.getString("especialidad") }.distinct()
                onResult(especialidades, null)
            }
            .addOnFailureListener { e -> onResult(emptyList(), e.message) }
    }

    fun obtenerMedicosPorEspecialidad(
        especialidad: String,
        onResult: (List<Medico>, String?) -> Unit
    ) {
        val listaMedicos = mutableListOf<Medico>()

        db.collection("medicos")
            .whereEqualTo("especialidad", especialidad)
            .get()
            .addOnSuccessListener { medicosDocs ->
                if (medicosDocs.isEmpty) {
                    onResult(emptyList(), null)
                    return@addOnSuccessListener
                }

                for (medicoDoc in medicosDocs) {
                    val medico = medicoDoc.toObject(Medico::class.java)
                    medico.medicoId = medicoDoc.id

                    val userId = medico.userId
                    db.collection("usuarios").document(userId).get()
                        .addOnSuccessListener { userDoc ->
                            val nombre = userDoc.getString("nombre") ?: ""
                            val apellido = userDoc.getString("apellido") ?: ""

                            // Guardamos el nombre completo en un campo auxiliar
                            medico.nombreCompleto = "Dr. $nombre $apellido"
                            listaMedicos.add(medico)

                            if (listaMedicos.size == medicosDocs.size()) {
                                onResult(listaMedicos, null)
                            }
                        }
                        .addOnFailureListener {
                            onResult(emptyList(), "Error al obtener nombre del médico")
                        }
                }
            }
            .addOnFailureListener { e ->
                onResult(emptyList(), e.message)
            }
    }

    fun obtenerPacienteId(userId: String, onResult: (String?) -> Unit) {
        val pacientesRef = db.collection("pacientes")

        pacientesRef.whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) {
                    // Ya existe el paciente
                    val pacienteId = docs.first().id
                    onResult(pacienteId)
                } else {
                    // Si no existe, lo creamos automáticamente
                    val nuevoPaciente = mapOf(
                        "userId" to userId,
                        "nombre" to "",
                        "apellido" to "",
                        "telefono" to "",
                        "email" to "",
                        "creadoEn" to com.google.firebase.Timestamp.now()
                    )

                    pacientesRef.add(nuevoPaciente)
                        .addOnSuccessListener { docRef ->
                            onResult(docRef.id)
                        }
                        .addOnFailureListener {
                            onResult(null)
                        }
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}