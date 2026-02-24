package com.cibertec.myfirstapp.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.ViewModelProvider
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.CitaAdapter
import com.cibertec.myfirstapp.activity.DialogUpdateCita
import com.cibertec.myfirstapp.activity.RegistrarCitaActivity
import com.cibertec.myfirstapp.viewmodel.CitaViewModel
import com.cibertec.myfirstapp.viewmodel.MedicoViewModel
import com.google.firebase.auth.FirebaseAuth

class CitasFragment : Fragment() {

    private lateinit var citaViewModel: CitaViewModel
    private lateinit var medicoViewModel: MedicoViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CitaAdapter
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_citas, container, false)

        recyclerView = view.findViewById(R.id.rvCitas)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        citaViewModel = ViewModelProvider(this)[CitaViewModel::class.java]
        medicoViewModel = ViewModelProvider(this)[MedicoViewModel::class.java]

        adapter = CitaAdapter(
            onItemClick = { cita ->
                DialogUpdateCita(requireContext()).mostrar(cita) { actualizado ->
                    if (actualizado) {
                        medicoViewModel.pacienteId.value?.let { pacienteId ->
                            citaViewModel.escucharCitasPorPaciente(pacienteId)
                        }
                    }
                }
            },
            onEliminarCitaClick = { cita ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar cita")
                    .setMessage("¿Deseas eliminar esta cita?")
                    .setPositiveButton("Sí") { _, _ ->
                        cita.citaId?.let { citaId ->
                            citaViewModel.eliminarCita(citaId)
                        }
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )

        recyclerView.adapter = adapter

        auth.currentUser?.uid?.let { userId ->
            medicoViewModel.obtenerPacienteId(userId)
        } ?: Toast.makeText(requireContext(), "Usuario no autenticado", Toast.LENGTH_SHORT).show()

        observarViewModels()

        val fabRegister: View = view.findViewById(R.id.floatingRegister)
        fabRegister.setOnClickListener {
            val intent = Intent(requireContext(), RegistrarCitaActivity::class.java)
            startActivity(intent)
        }

        return view
    }

    private fun observarViewModels() {
        medicoViewModel.pacienteId.observe(viewLifecycleOwner) { pacienteId ->
            pacienteId?.let {
                citaViewModel.escucharCitasPorPaciente(it)
                citaViewModel.revisarYActualizarCitas()
            }
        }

        citaViewModel.citas.observe(viewLifecycleOwner) { lista ->
            adapter.setData(lista)
        }

        citaViewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }

        citaViewModel.mensajeExito.observe(viewLifecycleOwner) { msg ->
            msg?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }
    }

    // Recarga automática al volver del registro
    override fun onResume() {
        super.onResume()
        medicoViewModel.pacienteId.value?.let { pacienteId ->
            citaViewModel.escucharCitasPorPaciente(pacienteId)
        }
    }

    companion object {
        fun newInstance(): CitasFragment = CitasFragment()
    }
}