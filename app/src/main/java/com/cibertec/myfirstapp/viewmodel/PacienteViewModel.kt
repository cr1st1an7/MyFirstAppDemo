package com.cibertec.myfirstapp.viewmodel

import androidx.lifecycle.ViewModel
import com.cibertec.myfirstapp.entities.Paciente
import com.cibertec.myfirstapp.repository.PacienteRepository

class PacienteViewModel : ViewModel() {

    private val repository = PacienteRepository()

    fun insertPaciente(paciente: Paciente, onResult: (Boolean) -> Unit = {}) {
        repository.insertPaciente(paciente, onResult)
    }

    fun updatePaciente(pacienteId: String, paciente: Paciente, onResult: (Boolean) -> Unit = {}) {
        repository.updatePaciente(pacienteId, paciente, onResult)
    }

    fun getPacienteByUserId(userId: String, onResult: (Paciente?) -> Unit) {
        repository.getPacienteByUserId(userId, onResult)
    }

    fun updatePacienteData(
        userId: String,
        dni: String,
        edad: Int,
        direccion: String,
        telefono: String
    ) {
        repository.updatePacienteData(userId, dni, edad, direccion, telefono)
    }
}