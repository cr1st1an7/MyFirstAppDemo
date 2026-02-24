package com.cibertec.myfirstapp.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.viewmodel.PacienteViewModel
import com.cibertec.myfirstapp.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

class EditarPerfilActivity : AppCompatActivity() {

    private lateinit var edtDni: EditText
    private lateinit var edtCorreo: EditText
    private lateinit var edtNombre: EditText
    private lateinit var edtApellido: EditText
    private lateinit var edtEdad: EditText
    private lateinit var edtDireccion: EditText
    private lateinit var edtTelefono: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnBack: ImageView

    private val userViewModel: UserViewModel by viewModels()
    private val pacienteViewModel: PacienteViewModel by viewModels()
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_perfil)

        auth = FirebaseAuth.getInstance()
        val userId = auth.currentUser?.uid ?: return

        edtDni = findViewById(R.id.edtDni)
        edtCorreo = findViewById(R.id.edtCorreo)
        edtNombre = findViewById(R.id.edtNombre)
        edtApellido = findViewById(R.id.edtApellido)
        edtEdad = findViewById(R.id.edtEdad)
        edtDireccion = findViewById(R.id.edtDireccion)
        edtTelefono = findViewById(R.id.edtTelefono)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnBack = findViewById(R.id.btnBack)

        // --- Cargar datos actuales ---
        userViewModel.getUserById(userId) { user ->
            user?.let {
                edtCorreo.setText(it.correo)
                edtNombre.setText(it.nombre)
                edtApellido.setText(it.apellido)
            }
        }

        pacienteViewModel.getPacienteByUserId(userId) { paciente ->
            paciente?.let {
                edtDni.setText(it.dni)
                edtEdad.setText(it.edad.toString())
                edtDireccion.setText(it.direccion)
                edtTelefono.setText(it.telefono)
            }
        }

        // --- Botón guardar ---
        btnGuardar.setOnClickListener {
            val nombre = edtNombre.text.toString().trim()
            val apellido = edtApellido.text.toString().trim()
            val edadStr = edtEdad.text.toString().trim()
            val direccion = edtDireccion.text.toString().trim()
            val telefono = edtTelefono.text.toString().trim()
            val dni = edtDni.text.toString().trim()

            // === VALIDACIONES ===

            if (nombre.isEmpty()) {
                edtNombre.error = "El nombre es obligatorio"
                edtNombre.requestFocus()
                return@setOnClickListener
            }

            if (apellido.isEmpty()) {
                edtApellido.error = "El apellido es obligatorio"
                edtApellido.requestFocus()
                return@setOnClickListener
            }

            if (edadStr.isEmpty()) {
                edtEdad.error = "La edad es obligatoria"
                edtEdad.requestFocus()
                return@setOnClickListener
            }

            val edad = edadStr.toIntOrNull()
            if (edad == null || edad <= 0) {
                edtEdad.error = "Ingrese una edad válida"
                edtEdad.requestFocus()
                return@setOnClickListener
            }

            if (direccion.isEmpty()) {
                edtDireccion.error = "La dirección es obligatoria"
                edtDireccion.requestFocus()
                return@setOnClickListener
            }

            if (telefono.isEmpty()) {
                edtTelefono.error = "El teléfono es obligatorio"
                edtTelefono.requestFocus()
                return@setOnClickListener
            }

            if (telefono.length < 6) {
                edtTelefono.error = "Ingrese un número válido"
                edtTelefono.requestFocus()
                return@setOnClickListener
            }

            // === Si pasa todas las validaciones, actualizamos ===
            userViewModel.updateUserData(userId, nombre, apellido)
            pacienteViewModel.updatePacienteData(userId, dni, edad, direccion, telefono)

            Toast.makeText(this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        }

        // --- Botón volver ---
        btnBack.setOnClickListener {
            finish()
        }
    }
}