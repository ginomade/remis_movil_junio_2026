package com.nomade.movilremiscar.remiscarmovil

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.nomade.movilremiscar.remiscarmovil.databinding.ActivityComprobanteBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ComprobanteActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_UPLOAD_URL = "EXTRA_UPLOAD_URL"
        const val EXTRA_IMEI = "EXTRA_IMEI"
        const val EXTRA_MOVIL = "EXTRA_MOVIL"
        const val EXTRA_RESERVA = "EXTRA_RESERVA"
        const val EXTRA_FECHA = "EXTRA_FECHA"
        const val EXTRA_HORA = "EXTRA_HORA"
        const val EXTRA_ORIGEN = "EXTRA_ORIGEN"
        const val EXTRA_COMPROBANTE = "EXTRA_COMPROBANTE"
    }

    private lateinit var binding: ActivityComprobanteBinding

    private var photoUri: Uri? = null

    // Permiso cámara
    private val reqCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                takePhoto()
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_LONG).show()
            }
        }

    // Tomar foto (guarda directo en photoUri)
    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
            if (ok && photoUri != null) {
                Log.d("COMPROBANTE", "Foto OK uri=$photoUri")
                binding.imgPreview.setImageURI(photoUri)
                binding.imgPreview.alpha = 1f
                Toast.makeText(this, "Foto tomada", Toast.LENGTH_SHORT).show()
            } else {
                Log.w("COMPROBANTE", "Cancelado o sin uri")
                Toast.makeText(this, "No se tomó foto", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComprobanteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // (Opcional) mostrar datos recibidos
        binding.txtReserva.text = intent.getStringExtra(EXTRA_RESERVA) ?: ""
        binding.txtFecha.text = intent.getStringExtra(EXTRA_FECHA) ?: ""
        binding.txtHora.text = intent.getStringExtra(EXTRA_HORA) ?: ""
        binding.txtOrigen.text = intent.getStringExtra(EXTRA_ORIGEN) ?: ""

        binding.btnSacarFoto.setOnClickListener {
            ensureCameraPermissionThenTakePhoto()
        }

        binding.btnVolver.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        binding.btnAceptar.setOnClickListener {
            if (photoUri == null) {
                Toast.makeText(this, "Primero sacá la foto", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            // Por ahora volvemos OK (y luego hacemos upload)
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun ensureCameraPermissionThenTakePhoto() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            takePhoto()
        } else {
            reqCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun takePhoto() {
        photoUri = createImageUri() ?: run {
            Toast.makeText(this, "Error creando archivo de foto", Toast.LENGTH_LONG).show()
            return
        }
        takePicture.launch(photoUri)
    }

    private fun createImageUri(): Uri? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "COMP_${timeStamp}.jpg"
            val photoFile = File(cacheDir, fileName)

            FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                photoFile
            )
        } catch (e: Exception) {
            Log.e("COMPROBANTE", "createImageUri error: ${e.message}", e)
            null
        }
    }
}