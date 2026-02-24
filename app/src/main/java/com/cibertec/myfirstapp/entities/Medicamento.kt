package com.cibertec.myfirstapp.entities

import com.google.firebase.firestore.PropertyName

data class Medicamento(

    @PropertyName("medicamentoId")
    var medicamentoId: String = "",

    @PropertyName("pacienteId")
    var pacienteId: String = "",

    @PropertyName("nombre")
    var nombre: String = "",

    @PropertyName("dosis")
    var dosis: String = "",

    @PropertyName("frecuenciaHoras")
    var frecuenciaHoras: Int = 0,

    @PropertyName("fechaInicio")
    var fechaInicio: String = "",

    @PropertyName("fechaFin")
    var fechaFin: String = "",

    @PropertyName("horaPrimeraDosis")
    var horaPrimeraDosis: String = "",

    @PropertyName("activo")
    var activo: Boolean = true,

    @PropertyName("observaciones")
    var observaciones: String = ""
)