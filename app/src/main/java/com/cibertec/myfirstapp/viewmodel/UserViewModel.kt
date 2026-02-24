package com.cibertec.myfirstapp.viewmodel

import androidx.lifecycle.ViewModel
import com.cibertec.myfirstapp.entities.User
import com.cibertec.myfirstapp.repository.UserRepository

class UserViewModel : ViewModel() {

    private val repository = UserRepository()

    fun insertUser(user: User, onResult: (Boolean) -> Unit) {
        repository.insertUser(user, onResult)
    }

    fun getUserById(userId: String, onResult: (User?) -> Unit) {
        repository.getUserById(userId, onResult)
    }

    fun updateUserData(userId: String, nombre: String, apellido: String) {
        repository.updateUserData(userId, nombre, apellido)
    }

    fun deleteUser(userId: String, onResult: (Boolean) -> Unit) {
        repository.deleteUser(userId, onResult)
    }

}
