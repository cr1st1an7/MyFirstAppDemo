package com.cibertec.myfirstapp.entities

import com.google.firebase.firestore.PropertyName

data class DetalleCita(
    @PropertyName("detalleId")
    var detalleId: String = "",

    @PropertyName("diagnostico")
    var diagnostico: String = "",

    @PropertyName("receta")
    var receta: String = ""
)
