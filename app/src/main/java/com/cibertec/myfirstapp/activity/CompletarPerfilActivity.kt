package com.cibertec.myfirstapp.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.entities.Paciente
import com.cibertec.myfirstapp.viewmodel.PacienteViewModel
import com.google.firebase.auth.FirebaseAuth

class CompletarPerfilActivity : AppCompatActivity() {

    private lateinit var edtDni: EditText
    private lateinit var edtEdad: EditText
    private lateinit var edtDireccion: EditText
    private lateinit var edtTelefono: EditText
    private lateinit var btnGuardar: Button

    private val pacienteViewModel: PacienteViewModel by viewModels()
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_completar_perfil)

        auth = FirebaseAuth.getInstance()

        edtDni = findViewById(R.id.edtDni)
        edtEdad = findViewById(R.id.edtEdad)
        edtDireccion = findViewById(R.id.edtDireccion)
        edtTelefono = findViewById(R.id.edtTelefono)
        btnGuardar = findViewById(R.id.btnGuardar)

        val userId = auth.currentUser?.uid ?: return

        btnGuardar.setOnClickListener {
            val dni = edtDni.text.toString().trim()
            val edadStr = edtEdad.text.toString().trim()
            val direccion = edtDireccion.text.toString().trim()
            val telefono = edtTelefono.text.toString().trim()

            // === Validaciones ===
            if (dni.isEmpty()) {
                edtDni.error = "El DNI es obligatorio"
                edtDni.requestFocus()
                return@setOnClickListener
            }

            if (dni.length != 8) {
                edtDni.error = "El DNI debe tener 8 dígitos"
                edtDni.requestFocus()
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

            // === Si pasa todas las validaciones, guardamos ===
            val nuevoPaciente = Paciente(
                userId = userId,
                dni = dni,
                edad = edad,
                direccion = direccion,
                telefono = telefono
            )

            pacienteViewModel.insertPaciente(nuevoPaciente)

            Toast.makeText(this, "Perfil guardado correctamente", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        }
    }
}