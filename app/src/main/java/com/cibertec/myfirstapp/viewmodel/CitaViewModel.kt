package com.cibertec.myfirstapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cibertec.myfirstapp.entities.Cita
import com.cibertec.myfirstapp.repository.CitaRepository
import com.google.firebase.Timestamp

class CitaViewModel : ViewModel() {

    private val repo = CitaRepository()

    private val _success = MutableLiveData<Boolean>()
    val success: LiveData<Boolean> get() = _success

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    private val _mensajeExito = MutableLiveData<String?>()
    val mensajeExito: LiveData<String?> get() = _mensajeExito

    private val _notificarCita = MutableLiveData<Cita?>()
    val notificarCita: LiveData<Cita?> get() = _notificarCita

    private val _citas = MutableLiveData<List<Cita>>()
    val citas: LiveData<List<Cita>> get() = _citas

    fun registrarCita(cita: Cita) {
        if (cita.motivo.isEmpty() || cita.fechaHora == null) {
            _error.value = "Por favor completa todos los campos"
            return
        }

        repo.registrarCita(cita) { ok, err ->
            if (ok) {
                _success.value = true
                _notificarCita.value = cita
            } else {
                _error.value = err ?: "Error desconocido"
            }
        }
    }

    // Escucha en tiempo real las citas del paciente
    fun escucharCitasPorPaciente(pacienteId: String) {
        repo.escucharCitasPorPaciente(pacienteId) { lista ->
            _citas.value = lista
            revisarYActualizarCitas()
        }
    }

    // Verifica citas pendientes y las marca como pasadas
    fun revisarYActualizarCitas() {
        val lista = _citas.value ?: return
        val ahora = Timestamp.now()

        lista.forEach { cita ->
            if (cita.estado.equals("pendiente", ignoreCase = true) &&
                cita.fechaHora?.toDate()?.before(ahora.toDate()) == true
            ) {
                repo.actualizarEstadoCita(cita.citaId, "pasada") { ok, _ ->
                    if (ok) {
                        cita.estado = "pasada"
                        _citas.value = _citas.value // fuerza actualización visual
                    }
                }
            }
        }
    }

    fun eliminarCita(citaId: String) {
        repo.eliminarCita(citaId) { ok, err ->
            if (ok) {
                _mensajeExito.value = "Cita eliminada correctamente"
                // Vuelve a cargar las citas para reflejar el cambio
                _citas.value = _citas.value?.filterNot { it.citaId == citaId }
            } else {
                _error.value = err ?: "Error al eliminar la cita"
            }
        }
    }
}