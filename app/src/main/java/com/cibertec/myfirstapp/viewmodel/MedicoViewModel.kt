package com.cibertec.myfirstapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cibertec.myfirstapp.entities.Medico
import com.cibertec.myfirstapp.repository.MedicoRepository

class MedicoViewModel : ViewModel() {

    private val repo = MedicoRepository()

    private val _especialidades = MutableLiveData<List<String>>()
    val especialidades: LiveData<List<String>> get() = _especialidades

    private val _medicos = MutableLiveData<List<Medico>>()
    val medicos: LiveData<List<Medico>> get() = _medicos

    private val _pacienteId = MutableLiveData<String?>()
    val pacienteId: LiveData<String?> get() = _pacienteId

    fun cargarEspecialidades() {
        repo.obtenerEspecialidades { list, _ -> _especialidades.value = list }
    }

    fun cargarMedicos(especialidad: String) {
        repo.obtenerMedicosPorEspecialidad(especialidad) { list, _ -> _medicos.value = list }
    }

    fun obtenerPacienteId(userId: String?) {
        if (userId == null) return
        repo.obtenerPacienteId(userId) { id -> _pacienteId.value = id }
    }
}