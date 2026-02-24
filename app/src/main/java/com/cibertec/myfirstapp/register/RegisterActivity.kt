package com.cibertec.myfirstapp.register

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.login.LoginActivity

class RegisterActivity : AppCompatActivity() {

    private val vm: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        val etNombre = findViewById<EditText>(R.id.et_nombre)
        val etApellido = findViewById<EditText>(R.id.et_apellidos)
        val etCorreo = findViewById<EditText>(R.id.et_correo)
        val etContrasena = findViewById<EditText>(R.id.et_contrasena)
        val btnRegistrar = findViewById<Button>(R.id.btn_registrar)
        val regresarLogin = findViewById<TextView>(R.id.text_regresar_login)

        // Observamos el usuario creado
        vm.user.observe(this) { usuario ->
            usuario?.let {
                Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }

        // Observamos errores
        vm.error.observe(this) { err ->
            err?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }

        btnRegistrar.setOnClickListener {
            vm.register(
                etNombre.text.toString().trim(),
                etApellido.text.toString().trim(),
                etCorreo.text.toString().trim(),
                etContrasena.text.toString().trim()
            )
        }

        regresarLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}