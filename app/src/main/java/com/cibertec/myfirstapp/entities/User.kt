package com.cibertec.myfirstapp.entities

import com.google.firebase.firestore.PropertyName

data class User(
    @PropertyName("userId")
    var userId: String = "",

    @PropertyName("nombre")
    var nombre: String = "",

    @PropertyName("apellido")
    var apellido: String = "",

    @PropertyName("correo")
    var correo: String = "",

    @PropertyName("rol")
    var rol: String = ""
)