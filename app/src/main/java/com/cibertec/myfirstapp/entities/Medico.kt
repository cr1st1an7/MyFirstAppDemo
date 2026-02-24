package com.cibertec.myfirstapp.entities

import com.google.firebase.firestore.PropertyName

data class Medico(
    @PropertyName("medicoId")
    var medicoId: String = "",

    @PropertyName("userId")
    var userId: String = "",

    @PropertyName("especialidad")
    var especialidad: String = "",

    @PropertyName("direccion")
    var direccion: String = "",

    @PropertyName("telefono")
    var telefono: String = "",

    var nombreCompleto: String = ""
)