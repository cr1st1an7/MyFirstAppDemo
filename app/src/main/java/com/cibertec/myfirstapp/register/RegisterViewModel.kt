package com.cibertec.myfirstapp.register

import androidx.lifecycle.*
import com.cibertec.myfirstapp.entities.User

class RegisterViewModel : ViewModel() {

    private val repo = RegisterRepository()

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> get() = _user

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun register(nombre: String, apellido: String, correo: String, contrasena: String) {
        if (nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
            _error.value = "Complete todos los campos"
            return
        }

        repo.registerUser(nombre, apellido, correo, contrasena) { usuario, err ->
            if (usuario != null) _user.value = usuario
            else _error.value = err
        }
    }
}
