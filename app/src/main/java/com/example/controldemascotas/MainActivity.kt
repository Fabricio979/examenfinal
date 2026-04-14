package com.example.controldemascotas

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.example.controldemascotas.databinding.ActivityMainBinding
import com.example.controldemascotas.ui.fragments.GaleriaFragment
import com.example.controldemascotas.ui.fragments.RegistroFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicialización correcta de ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Cargar el fragmento inicial (Registro)
        if (savedInstanceState == null) {
            remplazarFragment(RegistroFragment())
        }

        binding.btnIrRegistro.setOnClickListener {
            remplazarFragment(RegistroFragment())
        }

        binding.btnIrGaleria.setOnClickListener {
            remplazarFragment(GaleriaFragment())
        }
    }

    private fun remplazarFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedorFragment, fragment)
            .commit()
    }
}