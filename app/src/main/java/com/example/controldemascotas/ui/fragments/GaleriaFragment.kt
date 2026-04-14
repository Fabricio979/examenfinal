package com.example.controldemascotas.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.controldemascotas.adapter.MascotaAdapter
import com.example.controldemascotas.databinding.FragmentGaleriaBinding
import com.example.controldemascotas.model.Mascota
import com.google.firebase.firestore.FirebaseFirestore

class GaleriaFragment : Fragment() {

    private var _binding: FragmentGaleriaBinding? = null
    private val binding get() = _binding!!
    private val listaMascotas = mutableListOf<Mascota>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGaleriaBinding.inflate(inflater, container, false)

        binding.rvGaleria.layoutManager = LinearLayoutManager(context)

        FirebaseFirestore.getInstance().collection("mascotas").get()
            .addOnSuccessListener { result ->
                listaMascotas.clear()
                for (document in result) {
                    val mascota = document.toObject(Mascota::class.java)
                    listaMascotas.add(mascota)
                }
                binding.rvGaleria.adapter = MascotaAdapter(listaMascotas)
            }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}