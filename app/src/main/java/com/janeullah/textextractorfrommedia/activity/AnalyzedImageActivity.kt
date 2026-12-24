package com.janeullah.textextractorfrommedia.activity

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.janeullah.textextractorfrommedia.R
import com.janeullah.textextractorfrommedia.constants.IntentNames
import com.janeullah.textextractorfrommedia.data.ImageInformation
import java.io.File

class AnalyzedImageActivity : AppCompatActivity() {
    private var recognizer: TextRecognizer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analyzed_image)
        setSupportActionBar(findViewById<Toolbar>(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<android.view.View>(android.R.id.content).preservePaddingAroundSystemBars()
        val result = findViewById<TextView>(R.id.analyzedMediaImage)
        val item = intent.getParcelableExtra<ImageInformation>(IntentNames.TWEET_MEDIA_ITEM)
        val file = try { item?.cachedAbsolutePath?.takeIf { it.isNotBlank() }?.let { File(it).canonicalFile } }
            catch (_: java.io.IOException) { null }
            catch (_: SecurityException) { null }
        if (file == null || !file.path.startsWith(cacheDir.canonicalPath + File.separator) || !file.isFile) {
            result.setText(R.string.image_unavailable)
            return
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0 || bounds.outWidth.toLong() * bounds.outHeight > 20_000_000) {
            result.setText(R.string.image_unavailable)
            return
        }
        val bitmap = BitmapFactory.decodeFile(file.path)
        if (bitmap == null) { result.setText(R.string.image_unavailable); return }
        result.setText(R.string.recognizing_text)
        val client = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer = client
        client.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { text -> if (!isDestroyed) result.text = text.text.ifBlank { getString(R.string.no_text_found) } }
            .addOnFailureListener { if (!isDestroyed) result.setText(R.string.recognition_failed) }
            .addOnCompleteListener { bitmap.recycle() }
    }
    override fun onSupportNavigateUp(): Boolean { finish(); return true }
    override fun onDestroy() { recognizer?.close(); super.onDestroy() }
}
