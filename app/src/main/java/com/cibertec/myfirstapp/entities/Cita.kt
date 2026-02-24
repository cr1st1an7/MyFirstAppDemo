package com.cibertec.myfirstapp.entities

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class Cita(
    @PropertyName("citaId")
    var citaId: String = "",

    @PropertyName("pacienteId")
    var pacienteId: String = "",

    @PropertyName("medicoId")
    var medicoId: String = "",

    @PropertyName("medicoNombre")
    var medicoNombre: String? = null,

    @PropertyName("especialidad")
    var especialidad: String? = null,

    @PropertyName("fechaHora")
    var fechaHora: Timestamp? = null,

    @PropertyName("motivo")
    var motivo: String = "",

    @PropertyName("estado")
    var estado: String = "pendiente",

    @PropertyName("observaciones")
    var observaciones: String = "",

    @PropertyName("creadoEn")
    var creadoEn: Timestamp? = null
)