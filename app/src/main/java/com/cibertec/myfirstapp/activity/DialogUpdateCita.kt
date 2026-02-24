package com.cibertec.myfirstapp.activity

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.*
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.entities.Cita
import com.cibertec.myfirstapp.repository.CitaRepository
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

class DialogUpdateCita(private val context: Context) {

    private val repo = CitaRepository()

    fun mostrar(cita: Cita, onActualizado: (Boolean) -> Unit) {
        val builder = AlertDialog.Builder(context)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_updatecita, null)
        builder.setView(view)

        // EditText del layout
        val edtMedico = view.findViewById<EditText>(R.id.edt_medico_dialog)
        val edtEspecialidad = view.findViewById<EditText>(R.id.edt_especialidad_dialog)
        val edtFecha = view.findViewById<EditText>(R.id.edt_fecha_dialog)
        val edtHora = view.findViewById<EditText>(R.id.edt_hora_dialog)
        val edtMotivo = view.findViewById<EditText>(R.id.edt_motivo_dialog)
        val edtObservaciones = view.findViewById<EditText>(R.id.edt_observaciones_dialog)
        val btnGuardar = view.findViewById<Button>(R.id.btn_guardar_dialog)

        // Llenar los campos con los datos actuales
        edtMedico.setText(cita.medicoNombre ?: "")
        edtEspecialidad.setText(cita.especialidad ?: "")
        cita.fechaHora?.toDate()?.let { date ->
            val sdfFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val sdfHora = SimpleDateFormat("HH:mm", Locale.getDefault())
            edtFecha.setText(sdfFecha.format(date))
            edtHora.setText(sdfHora.format(date))
        }
        edtMotivo.setText(cita.motivo)
        edtObservaciones.setText(cita.observaciones)

        // Selector de fecha
        edtFecha.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(context, { _, y, m, d ->
                edtFecha.setText("%02d/%02d/%04d".format(d, m + 1, y))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Selector de hora
        edtHora.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(context, { _, h, min ->
                edtHora.setText("%02d:%02d".format(h, min))
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        val dialog = builder.create()
        dialog.show()

        // Botón guardar
        btnGuardar.setOnClickListener {
            val fechaStr = edtFecha.text.toString().trim()
            val horaStr = edtHora.text.toString().trim()
            val motivo = edtMotivo.text.toString().trim()
            val observaciones = edtObservaciones.text.toString().trim()

            if (fechaStr.isEmpty() || horaStr.isEmpty()) {
                Toast.makeText(context, "Selecciona fecha y hora", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Combinar fecha y hora en Timestamp
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val fechaHoraDate = sdf.parse("$fechaStr $horaStr")
            val fechaHoraTimestamp = Timestamp(fechaHoraDate!!)

            // Actualizar objeto cita
            val citaActualizada = cita.copy(
                fechaHora = fechaHoraTimestamp,
                motivo = motivo,
                observaciones = observaciones
                // Estado no se cambia, se mantiene según lógica de fechas
            )

            // Guardar en Firestore
            repo.actualizarCita(citaActualizada.citaId, citaActualizada) { ok, err ->
                if (ok) {
                    Toast.makeText(context, "Cita actualizada", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    onActualizado(true)
                } else {
                    Toast.makeText(context, err ?: "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}