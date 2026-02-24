package com.cibertec.myfirstapp.repository

import com.cibertec.myfirstapp.FirebaseUtils
import com.cibertec.myfirstapp.entities.User

class UserRepository {

    private val db = FirebaseUtils.db.collection("usuarios")

    fun insertUser(user: User, onResult: (Boolean) -> Unit) {
        if (user.userId.isEmpty()) {
            onResult(false)
            return
        }

        db.document(user.userId) // 👉 Guarda con el UID como ID del documento
            .set(user)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }


    fun updateUserData(userId: String, nombre: String, apellido: String) {
        val userRef = db.document(userId)

        val updates = mapOf(
            "nombre" to nombre,
            "apellido" to apellido
        )

        userRef.update(updates)
            .addOnSuccessListener {
                println("Usuario actualizado correctamente")
            }
            .addOnFailureListener { e ->
                println("Error al actualizar usuario: ${e.message}")
            }
    }

    fun deleteUser(userId: String, onResult: (Boolean) -> Unit) {
        db.document(userId)
            .delete()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun getUserById(id: String, onResult: (User?) -> Unit) {
        db.document(id).get()
            .addOnSuccessListener { snapshot ->
                onResult(snapshot.toObject(User::class.java))
            }
            .addOnFailureListener {
                onResult(null)
            }
    }


}
