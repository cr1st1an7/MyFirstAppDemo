package com.cibertec.myfirstapp.register

import com.cibertec.myfirstapp.entities.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun registerUser(nombre: String, apellido: String, correo: String, contrasena: String,
                     callback: (User?, String?) -> Unit) {

        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnSuccessListener { result ->
                val userId = result.user?.uid ?: return@addOnSuccessListener
                val newUser = User(userId, nombre, apellido, correo, rol = "paciente")

                db.collection("usuarios").document(userId).set(newUser)
                    .addOnSuccessListener { callback(newUser, null) }
                    .addOnFailureListener { callback(null, "Error al guardar usuario en Firestore") }
            }
            .addOnFailureListener { callback(null, "Error al crear usuario: ${it.message}") }
    }
}
