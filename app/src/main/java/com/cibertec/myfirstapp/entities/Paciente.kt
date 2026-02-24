package com.cibertec.myfirstapp.entities

import com.google.firebase.firestore.PropertyName

data class Paciente(
    @PropertyName("pacienteId")
    var pacienteId: String = "",

    @PropertyName("userId")
    var userId: String = "",

    @PropertyName("dni")
    var dni: String = "",

    @PropertyName("edad")
    var edad: Int = 0,

    @PropertyName("direccion")
    var direccion: String = "",

    @PropertyName("telefono")
    var telefono: String = ""
)