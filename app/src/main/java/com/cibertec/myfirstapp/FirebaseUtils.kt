package com.cibertec.myfirstapp

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseUtils {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
}
