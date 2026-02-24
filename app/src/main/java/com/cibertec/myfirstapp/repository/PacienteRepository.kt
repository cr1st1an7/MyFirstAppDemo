package com.cibertec.myfirstapp.repository

import com.cibertec.myfirstapp.FirebaseUtils
import com.cibertec.myfirstapp.entities.Paciente

class PacienteRepository {

    private val db = FirebaseUtils.db.collection("pacientes")

    // Insertar paciente
    fun insertPaciente(paciente: Paciente, onResult: (Boolean) -> Unit = {}) {
        val newDoc = db.document() // genera ID automático
        paciente.pacienteId = newDoc.id

        newDoc.set(paciente)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    // Actualizar paciente completo
    fun updatePaciente(pacienteId: String, paciente: Paciente, onResult: (Boolean) -> Unit = {}) {
        db.document(pacienteId)
            .set(paciente)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    // Obtener paciente por userId
    fun getPacienteByUserId(userId: String, onResult: (Paciente?) -> Unit) {
        db.whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val paciente = result.documents[0].toObject(Paciente::class.java)
                    onResult(paciente)
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    // Actualizar solo ciertos campos
    fun updatePacienteData(
        userId: String,
        dni: String,
        edad: Int,
        direccion: String,
        telefono: String
    ) {
        db.whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val pacienteId = result.documents[0].id
                    val updates = mapOf(
                        "dni" to dni,
                        "edad" to edad,
                        "direccion" to direccion,
                        "telefono" to telefono
                    )
                    db.document(pacienteId).update(updates)
                }
            }
    }
}