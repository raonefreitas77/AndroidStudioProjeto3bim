package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import java.util.*
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var textoReconhecido: TextView
    private lateinit var imagem: ImageView
    private lateinit var sintetizadorVoz: TextToSpeech
    private val REQUISICAO_ESCOLHER_IMAGEM = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textoReconhecido = findViewById(R.id.textView)
        imagem = findViewById(R.id.imageView)
        val botaoEscolher: Button = findViewById(R.id.btnEscolherImagem)

        sintetizadorVoz = TextToSpeech(this, this)

        botaoEscolher.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, REQUISICAO_ESCOLHER_IMAGEM)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUISICAO_ESCOLHER_IMAGEM && resultCode == Activity.RESULT_OK) {
            val uriImagem: Uri? = data?.data
            if (uriImagem != null) {
                val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uriImagem)
                imagem.setImageBitmap(bitmap)
                processarImagem(bitmap)
            }
        }
    }

    private fun processarImagem(bitmap: Bitmap) {
        val imagemML = InputImage.fromBitmap(bitmap, 0)
        val reconhecedor = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        reconhecedor.process(imagemML)
            .addOnSuccessListener { resultado ->
                val texto = resultado.text
                textoReconhecido.text = texto

                sintetizadorVoz.speak(
                    texto,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "tts1"
                )
            }
            .addOnFailureListener { e ->
                textoReconhecido.text = "Erro: ${e.message}"
            }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            sintetizadorVoz.language = Locale("pt", "BR") // português Brasil
        }
    }

    override fun onDestroy() {
        if (::sintetizadorVoz.isInitialized) {
            sintetizadorVoz.stop()
            sintetizadorVoz.shutdown()
        }
        super.onDestroy()
    }
}
