package com.cibertec.myfirstapp.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.notificacion.NotificacionHelper
import com.cibertec.myfirstapp.entities.Cita
import com.cibertec.myfirstapp.entities.Medico
import com.cibertec.myfirstapp.viewmodel.CitaViewModel
import com.cibertec.myfirstapp.viewmodel.MedicoViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class RegistrarCitaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val citaViewModel: CitaViewModel by viewModels()
    private val medicoViewModel: MedicoViewModel by viewModels()

    private lateinit var spinnerEspecialidad: Spinner
    private lateinit var spinnerMedico: Spinner
    private lateinit var edtFecha: EditText
    private lateinit var edtHora: EditText
    private lateinit var edtObservaciones: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnBack: ImageView

    private var listaEspecialidades = mutableListOf<String>()
    private var listaMedicos = mutableListOf<Medico>()
    private var pacienteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crearcita)

        auth = FirebaseAuth.getInstance()

        spinnerEspecialidad = findViewById(R.id.spinner_especialidad)
        spinnerMedico = findViewById(R.id.spinner_medico)
        edtFecha = findViewById(R.id.edt_fecha)
        edtHora = findViewById(R.id.edt_hora)
        edtObservaciones = findViewById(R.id.edt_observaciones)
        btnGuardar = findViewById(R.id.btn_guardar_cita)
        btnBack = findViewById(R.id.btn_Back)

        // Permisos de notificación para Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }

        btnBack.setOnClickListener { finish() }

        // Cargar paciente actual
        medicoViewModel.obtenerPacienteId(auth.currentUser?.uid)

        // Cargar especialidades desde los médicos
        medicoViewModel.cargarEspecialidades()

        // Observadores LiveData
        observarViewModel()

        // Cambia médicos según especialidad
        spinnerEspecialidad.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (position > 0) { // Evitar cargar si está en "Seleccione una especialidad"
                    val especialidadSeleccionada = listaEspecialidades[position]
                    medicoViewModel.cargarMedicos(especialidadSeleccionada)
                } else {
                    // Limpiar médicos si no se ha seleccionado especialidad
                    spinnerMedico.adapter = ArrayAdapter(
                        this@RegistrarCitaActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        listOf("Seleccione un médico")
                    )
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Selector de fecha
        edtFecha.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                edtFecha.setText("%02d/%02d/%04d".format(d, m + 1, y))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Selector de hora
        edtHora.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, h, min ->
                edtHora.setText("%02d:%02d".format(h, min))
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        // Guardar cita
        btnGuardar.setOnClickListener {
            val medicoSeleccionado = if (spinnerMedico.selectedItemPosition > 0)
                listaMedicos[spinnerMedico.selectedItemPosition - 1]
            else null

            val fecha = edtFecha.text.toString().trim()
            val hora = edtHora.text.toString().trim()
            val observaciones = edtObservaciones.text.toString().trim()

            if (pacienteId == null) {
                Toast.makeText(this, "Error: no se encontró el paciente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (medicoSeleccionado == null) {
                Toast.makeText(this, "Selecciona un médico", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (fecha.isEmpty() || hora.isEmpty()) {
                Toast.makeText(this, "Selecciona fecha y hora", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Combina fecha y hora en un Timestamp
            val fechaHora = combinarFechaHora(fecha, hora)

            val cita = Cita(
                citaId = "",
                pacienteId = pacienteId!!,
                medicoId = medicoSeleccionado.medicoId,
                medicoNombre = medicoSeleccionado.nombreCompleto,
                especialidad = medicoSeleccionado.especialidad,
                fechaHora = fechaHora,
                motivo = "Consulta médica",
                observaciones = observaciones,
                creadoEn = Timestamp.now()
            )

            citaViewModel.registrarCita(cita)
        }
    }

    private fun observarViewModel() {
        // Cargar especialidades en el spinner
        medicoViewModel.especialidades.observe(this) { especialidades ->
            // Añadimos una opción inicial vacía
            listaEspecialidades = mutableListOf("Seleccione una especialidad")
            listaEspecialidades.addAll(especialidades)

            spinnerEspecialidad.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                listaEspecialidades
            )
        }

        // Cargar médicos según especialidad
        medicoViewModel.medicos.observe(this) { medicos ->
            listaMedicos = medicos.toMutableList()

            val nombres = mutableListOf("Seleccione un médico")
            nombres.addAll(listaMedicos.map { it.nombreCompleto })

            spinnerMedico.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                nombres
            )
        }

        // Obtener pacienteId
        medicoViewModel.pacienteId.observe(this) {
            pacienteId = it
        }

        // Observador de éxito al registrar cita
        citaViewModel.success.observe(this) {
            if (it) {
                Toast.makeText(this, "Cita registrada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        // Observador de notificación de cita
        citaViewModel.notificarCita.observe(this) { cita ->
            cita?.let {
                it.fechaHora?.let { ts ->
                    NotificacionHelper.programarNotificacion(
                        this,
                        it.citaId,
                        ts,
                        it.medicoNombre ?: "Desconocido"
                    )
                }
            }
        }

        // Observador de errores
        citaViewModel.error.observe(this) {
            it?.let { msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() }
        }
    }

    // Función para combinar fecha y hora en Timestamp
    private fun combinarFechaHora(fecha: String, hora: String): Timestamp {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val date: Date = formato.parse("$fecha $hora")!!
        return Timestamp(date)
    }
}