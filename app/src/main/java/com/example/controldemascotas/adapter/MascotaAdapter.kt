package com.example.controldemascotas.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.controldemascotas.R
import com.example.controldemascotas.model.Mascota

class MascotaAdapter(private val lista: List<Mascota>) :
    RecyclerView.Adapter<MascotaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivMascota: ImageView = view.findViewById(R.id.ivMascota)
        val tvNombre: TextView = view.findViewById(R.id.tvNombreMascota)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mascota, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mascota = lista[position]
        holder.tvNombre.text = mascota.nombre
        Glide.with(holder.itemView.context).load(mascota.urlFoto).into(holder.ivMascota)
    }

    override fun getItemCount() = lista.size
}