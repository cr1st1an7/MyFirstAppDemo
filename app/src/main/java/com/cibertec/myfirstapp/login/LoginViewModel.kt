package com.cibertec.myfirstapp.login

import android.util.Patterns
import androidx.lifecycle.*
import com.cibertec.myfirstapp.entities.User

class LoginViewModel : ViewModel() {

    private val repo = LoginRepository()

    private val _client = MutableLiveData<User?>()
    val client: LiveData<User?> get() = _client

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun login(email: String, pass: String) {
        when {
            email.isEmpty() || pass.isEmpty() -> _error.value = "Complete todos los campos"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> _error.value = "Correo inválido"
            else -> repo.login(email, pass) { usuario, err ->
                if (usuario != null) _client.value = usuario
                else _error.value = err
            }
        }
    }
}