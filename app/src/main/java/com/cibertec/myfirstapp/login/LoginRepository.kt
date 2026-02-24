package com.cibertec.myfirstapp.login

import com.cibertec.myfirstapp.entities.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun login(email: String, pass: String, callback: (User?, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                db.collection("usuarios").document(uid).get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists()) {
                            val user = doc.toObject(User::class.java)
                            callback(user, null)
                        } else callback(null, "Perfil no encontrado")
                    }
                    .addOnFailureListener { callback(null, "Error al obtener datos") }
            }
            .addOnFailureListener { callback(null, "Correo o contraseña incorrectos") }
    }
}
