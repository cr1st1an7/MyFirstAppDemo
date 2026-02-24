package com.cibertec.myfirstapp.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cibertec.myfirstapp.CitaAdapter
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.activity.RegistrarCitaActivity
import com.cibertec.myfirstapp.activity.DialogUpdateCita
import com.cibertec.myfirstapp.viewmodel.CitaViewModel
import com.cibertec.myfirstapp.viewmodel.MedicoViewModel
import com.google.firebase.auth.FirebaseAuth

class InicioFragment : Fragment() {

    private lateinit var citaViewModel: CitaViewModel
    private lateinit var medicoViewModel: MedicoViewModel

    private lateinit var tvSinCitas: TextView
    private lateinit var recyclerCitas: RecyclerView
    private lateinit var citaAdapter: CitaAdapter

    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_inicio, container, false)

        // Inicializamos ViewModels
        citaViewModel = ViewModelProvider(this)[CitaViewModel::class.java]
        medicoViewModel = ViewModelProvider(this)[MedicoViewModel::class.java]

        tvSinCitas = view.findViewById(R.id.tv_sin_citas)
        recyclerCitas = view.findViewById(R.id.rv_citas_pendientes)

        // RecyclerView con onItemClick
        recyclerCitas.layoutManager = LinearLayoutManager(requireContext())
        citaAdapter = CitaAdapter(
            onItemClick = { cita ->
                DialogUpdateCita(requireContext()).mostrar(cita) { actualizado ->
                    if (actualizado) {
                        medicoViewModel.pacienteId.value?.let { pacienteId ->
                            citaViewModel.escucharCitasPorPaciente(pacienteId)
                        }
                    }
                }
            }
        )
        recyclerCitas.adapter = citaAdapter

        // Botón nueva cita
        view.findViewById<View>(R.id.btn_nuevaCita).setOnClickListener {
            startActivity(Intent(requireContext(), RegistrarCitaActivity::class.java))
        }

        // Botón para abrir EspecialistasFragment
        view.findViewById<View>(R.id.btn_especialistas).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.container_fragment, EspecialistasFragment())
                .addToBackStack(null) // Permite volver atrás
                .commit()
        }

        // Obtener pacienteId a partir del usuario logueado
        val userId = auth.currentUser?.uid
        if (userId != null) {
            medicoViewModel.obtenerPacienteId(userId)
        }

        // Escuchar pacienteId y cargar citas
        medicoViewModel.pacienteId.observe(viewLifecycleOwner) { pacienteId ->
            pacienteId?.let {
                citaViewModel.escucharCitasPorPaciente(it)
            }
        }

        // Observar citas pendientes
        citaViewModel.citas.observe(viewLifecycleOwner) { lista ->
            citaViewModel.revisarYActualizarCitas()

            // Filtramos solo las pendientes
            val pendientes = lista.filter { it.estado.equals("pendiente", ignoreCase = true) }

            // Actualizamos la interfaz
            citaAdapter.setData(pendientes)
            tvSinCitas.visibility = if (pendientes.isEmpty()) View.VISIBLE else View.GONE
            recyclerCitas.visibility = if (pendientes.isEmpty()) View.GONE else View.VISIBLE
        }

        return view
    }

    companion object {
        fun newInstance(): InicioFragment = InicioFragment()
    }
}