package com.cibertec.myfirstapp.login

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.register.RegisterActivity
import com.cibertec.myfirstapp.activity.PanelActivity

class LoginActivity : AppCompatActivity() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val correo = findViewById<EditText>(R.id.et_correo)
        val pass = findViewById<EditText>(R.id.et_contrasena)
        val btn = findViewById<Button>(R.id.btn_ingresar)
        val crear = findViewById<TextView>(R.id.text_crear_cuenta)

        // Observamos el usuario
        loginViewModel.client.observe(this) { usuario ->
            usuario?.let {
                startActivity(Intent(this, PanelActivity::class.java))
                finish()
            }
        }

        // Observamos errores
        loginViewModel.error.observe(this) { err ->
            err?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }

        btn.setOnClickListener {
            loginViewModel.login(correo.text.toString().trim(), pass.text.toString().trim())
        }

        crear.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}