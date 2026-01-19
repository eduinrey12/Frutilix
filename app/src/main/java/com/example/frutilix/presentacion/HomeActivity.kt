package com.example.frutilix.presentacion

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.frutilix.R
import com.example.frutilix.databinding.ActividadHomeBinding
import com.example.frutilix.presentacion.inicio.InicioFragment
import com.example.frutilix.presentacion.balanza.BalanzaFragment

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActividadHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacion()
        if (savedInstanceState == null) cambiarFragmento(InicioFragment())
    }

    private fun configurarNavegacion() {
        binding.navegacionInferior.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> cambiarFragmento(InicioFragment())
                R.id.nav_balanza -> cambiarFragmento(BalanzaFragment())
            }
            true
        }
    }

    private fun cambiarFragmento(fragmento: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedorFragmentos, fragmento)
            .commit()
    }
}