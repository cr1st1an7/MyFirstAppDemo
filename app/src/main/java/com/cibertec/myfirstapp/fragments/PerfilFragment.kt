package com.cibertec.myfirstapp.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.cibertec.myfirstapp.login.LoginActivity
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.activity.*
import com.cibertec.myfirstapp.viewmodel.PacienteViewModel
import com.cibertec.myfirstapp.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

class PerfilFragment : Fragment() {

    private lateinit var auth: FirebaseAuth
    private lateinit var userVM: UserViewModel
    private lateinit var pacienteVM: PacienteViewModel
    private lateinit var containerPerfil: FrameLayout

    private val launcher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadPerfil()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_perfil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()
        userVM = UserViewModel()
        pacienteVM = PacienteViewModel()
        containerPerfil = view.findViewById(R.id.perfilContainer)

        loadPerfil()
    }

    private fun loadPerfil() {
        val userId = auth.currentUser?.uid ?: return
        containerPerfil.removeAllViews()

        userVM.getUserById(userId) { user ->
            if (view == null || activity == null)
                return@getUserById

            pacienteVM.getPacienteByUserId(userId) { paciente ->
                if (view == null || activity == null)
                    return@getPacienteByUserId

                val layout = if (paciente == null)
                    R.layout.fragment_perfil_incompleto
                else
                    R.layout.fragment_perfil_completo

                val perfilView = layoutInflater.inflate(layout, containerPerfil, false)

                if (paciente == null) {
                    val txtNombre = perfilView.findViewById<TextView>(R.id.txtNombre)
                    val btnCompletar = perfilView.findViewById<Button>(R.id.btnCompletarPerfil)
                    txtNombre.text = "${user?.nombre ?: ""} ${user?.apellido ?: ""}"
                    btnCompletar.setOnClickListener {
                        launcher.launch(Intent(requireContext(), CompletarPerfilActivity::class.java))
                    }
                } else {
                    perfilView.findViewById<TextView>(R.id.txtNombreCompleto).text =
                        "${user?.nombre ?: ""} ${user?.apellido ?: ""}"
                    perfilView.findViewById<TextView>(R.id.txtDatosPersonales).text = """
                        DNI: ${paciente.dni}
                        Edad: ${paciente.edad}
                        Dirección: ${paciente.direccion}
                        Teléfono: ${paciente.telefono}
                    """.trimIndent()

                    perfilView.findViewById<View>(R.id.layoutDatosPersonales).setOnClickListener {
                        launcher.launch(Intent(requireContext(), EditarPerfilActivity::class.java))
                    }

                    perfilView.findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
                        auth.signOut()
                        val intent = Intent(requireContext(), LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                }

                if (isAdded && view != null) {
                    containerPerfil.addView(perfilView)
                }
            }
        }
    }

    companion object {
        fun newInstance() : PerfilFragment = PerfilFragment()
    }
}