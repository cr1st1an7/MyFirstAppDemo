package com.cibertec.myfirstapp.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.cibertec.myfirstapp.R
import com.cibertec.myfirstapp.fragments.CitasFragment
import com.cibertec.myfirstapp.fragments.InicioFragment
import com.cibertec.myfirstapp.fragments.PerfilFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class PanelActivity : AppCompatActivity() {

    private lateinit var homeFragment: InicioFragment
    private lateinit var citasFragment: CitasFragment
    private lateinit var perfilFragment: PerfilFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panel)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Crear fragmentos una sola vez
        homeFragment = InicioFragment.newInstance()
        citasFragment = CitasFragment.newInstance()
        perfilFragment = PerfilFragment.newInstance()


        // Cargar todos pero mostrar solo el de inicio
        supportFragmentManager.beginTransaction()
            .add(R.id.container_fragment, homeFragment)
            .add(R.id.container_fragment, citasFragment).hide(citasFragment)
            .add(R.id.container_fragment, perfilFragment).hide(perfilFragment)
            .commit()

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.itemHome -> showFragment(homeFragment)
                R.id.itemCitas -> showFragment(citasFragment)
                R.id.itemPerfil -> showFragment(perfilFragment)
            }
            true
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .hide(homeFragment).hide(citasFragment).hide(perfilFragment)
            .show(fragment)
            .commit()
    }
}
