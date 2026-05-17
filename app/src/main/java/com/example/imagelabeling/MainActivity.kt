package com.example.imagelabeling

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.google.mlkit.vision.common.InputImage
import java.io.IOException
import android.widget.Button
import com.google.mlkit.vision.label.ImageLabel
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions

class MainActivity : AppCompatActivity() {
    var Gate = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val text1: TextView = findViewById(R.id.text1)
        val image: ImageView = findViewById(R.id.imageView2)
        val button: Button = findViewById(R.id.imagelabeling)

        val image_name = "sample.jpg"
        val bitmap: Bitmap? = assetsToBitmap(image_name)
        bitmap?.apply { image.setImageBitmap(this) }

        button.setOnClickListener {
            val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
            val input_image = InputImage.fromBitmap(bitmap!!, 0)
            labeler.process(input_image)
                .addOnSuccessListener { labels ->
                    FindImageContents(labels, text1)
                    button.alpha = 0.6F  // ✅ dim button after click
                }
                .addOnFailureListener { e -> }
            Gate = 1
        }
    }

    private fun FindImageContents(labels: List<ImageLabel>, text1: TextView) {
        var outputText = ""
        for (label in labels) {
            outputText += "class=${label.text} : conf=${"%.2f".format(label.confidence)}\n"
        }
        text1.text = outputText
        Gate = 0
    }

    fun assetsToBitmap(imagename: String): Bitmap? {
        return try {
            with(assets.open(imagename)) { BitmapFactory.decodeStream(this) }
        } catch (e: IOException) {
            null
        }
    }
}