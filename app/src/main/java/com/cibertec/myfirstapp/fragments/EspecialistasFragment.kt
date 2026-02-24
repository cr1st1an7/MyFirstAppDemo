package com.cibertec.myfirstapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.MedicoAdapter
import com.cibertec.myfirstapp.entities.Medico
import com.google.firebase.firestore.FirebaseFirestore

class EspecialistasFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var medicoAdapter: MedicoAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_especialistas, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.rv_especialistas)
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)

        medicoAdapter = MedicoAdapter(emptyList())
        recyclerView.adapter = medicoAdapter

        view.findViewById<View>(R.id.btn_volver).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        cargarMedicosConUsuarios()
    }

    private fun cargarMedicosConUsuarios() {
        db.collection("medicos").get()
            .addOnSuccessListener { snapshot ->
                val listaMedicos = mutableListOf<Medico>()

                if (snapshot != null && !snapshot.isEmpty) {
                    val medicos = snapshot.toObjects(Medico::class.java)

                    for (medico in medicos) {
                        // Buscar los datos del usuario por su userId
                        db.collection("usuarios")
                            .whereEqualTo("userId", medico.userId)
                            .get()
                            .addOnSuccessListener { userSnapshot ->
                                val userDoc = userSnapshot.documents.firstOrNull()
                                if (userDoc != null) {
                                    val nombre = userDoc.getString("nombre") ?: ""
                                    val apellido = userDoc.getString("apellido") ?: ""
                                    medico.nombreCompleto = "Dr. $nombre $apellido"
                                }

                                listaMedicos.add(medico)
                                medicoAdapter.actualizarLista(listaMedicos)
                            }
                    }
                }
            }
            .addOnFailureListener {
                it.printStackTrace()
            }
    }

    companion object {
        fun newInstance(): EspecialistasFragment = EspecialistasFragment()
    }
}