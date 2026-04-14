package com.example.controldemascotas.ui.fragments

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.controldemascotas.databinding.FragmentRegistroBinding
import com.example.controldemascotas.db.AdminSQLiteOpenHelper
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class RegistroFragment : Fragment() {

    private var _binding: FragmentRegistroBinding? = null
    private val binding get() = _binding!!

    private var photoUri: Uri? = null
    private var rutaFotoActual: String? = null
    private val CODIGO_CAMARA = 1001
    private val CODIGO_PERMISO_CAMARA = 1002

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistroBinding.inflate(inflater, container, false)

        binding.btnFoto.setOnClickListener {
            verificarPermisosYCamara()
        }

        binding.btnRegistrar.setOnClickListener {
            registrarMascota()
        }

        return binding.root
    }

    private fun verificarPermisosYCamara() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), CODIGO_PERMISO_CAMARA)
        } else {
            abrirCamara()
        }
    }

    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            val directorioFotos = requireContext().getExternalFilesDir("Pictures")
            if (directorioFotos != null && !directorioFotos.exists()) {
                directorioFotos.mkdirs()
            }

            val nombreImagen = "JPEG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}_"
            val imagenFile = File.createTempFile(nombreImagen, ".jpg", directorioFotos)
                .apply { rutaFotoActual = absolutePath }

            photoUri = FileProvider.getUriForFile(
                requireContext(),
                "com.example.controldemascotas.provider",
                imagenFile
            )

            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivityForResult(intent, CODIGO_CAMARA)

        } catch (e: Exception) {
            Toast.makeText(context, "Error al preparar cámara: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CODIGO_CAMARA && resultCode == Activity.RESULT_OK) {
            binding.ivPrevia.setImageURI(photoUri)
        }
    }

    private fun registrarMascota() {
        val nombre = binding.etNombre.text.toString().trim()
        val raza = binding.etRaza.text.toString().trim()
        val edadText = binding.etEdad.text.toString().trim()

        if (nombre.isEmpty() || photoUri == null || edadText.isEmpty()) {
            Toast.makeText(context, "Completa todos los datos y toma la foto", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnRegistrar.isEnabled = false
        Toast.makeText(context, "Guardando mascota...", Toast.LENGTH_SHORT).show()

        // 1. Guardar en SQLite (Local)
        try {
            val admin = AdminSQLiteOpenHelper(context)
            val db = admin.writableDatabase
            val registro = android.content.ContentValues().apply {
                put("nombre", nombre)
                put("raza", raza)
                put("edad", edadText.toInt())
                put("foto_local", rutaFotoActual)
            }
            db.insert("mascotas", null, registro)
            db.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val storageRef = FirebaseStorage.getInstance().reference
            .child("fotos_mascotas/${UUID.randomUUID()}.jpg")

        storageRef.putFile(photoUri!!).addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { url ->
                val datosMascota = hashMapOf(
                    "nombre" to nombre,
                    "raza" to raza,
                    "edad" to edadText.toInt(),
                    "urlFoto" to url.toString()
                )

                if (isAdded) {
                    FirebaseFirestore.getInstance().collection("mascotas").add(datosMascota)
                        .addOnSuccessListener {
                            if (isAdded) {
                                Toast.makeText(context, "¡Registrado en la nube!", Toast.LENGTH_SHORT).show()
                                limpiarCampos()
                            }
                        }
                        .addOnFailureListener {
                            if (isAdded) binding.btnRegistrar.isEnabled = true
                        }
                }
            }
        }.addOnFailureListener {
            if (isAdded) {
                binding.btnRegistrar.isEnabled = true
                Toast.makeText(context, "Error en Storage: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun limpiarCampos() {
        _binding?.let {
            it.etNombre.text.clear()
            it.etRaza.text.clear()
            it.etEdad.text.clear()
            it.ivPrevia.setImageResource(android.R.drawable.ic_menu_camera)
            it.btnRegistrar.isEnabled = true
        }
        photoUri = null
        rutaFotoActual = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}