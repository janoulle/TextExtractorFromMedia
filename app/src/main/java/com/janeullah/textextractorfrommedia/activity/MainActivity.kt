package com.janeullah.textextractorfrommedia.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.janeullah.textextractorfrommedia.R
import com.janeullah.textextractorfrommedia.constants.IntentNames

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById<Toolbar>(R.id.toolbar))
        findViewById<android.view.View>(android.R.id.content).preservePaddingAroundSystemBars()
        val field = findViewById<EditText>(R.id.tweetIdField)
        val submit = findViewById<Button>(R.id.submitTweetId)
        submit.setOnClickListener {
            field.error = if (!isValidTweetId(field.text.toString())) getString(R.string.invalid_tweet_id) else null
            if (field.error == null) {
                Toast.makeText(this, R.string.lookup_unavailable, Toast.LENGTH_LONG).show()
            }
        }
        // Shared text may prefill the field. It must never trigger a provider call.
        if (savedInstanceState == null) {
            field.setText(if (intent.action == Intent.ACTION_SEND) {
                extractTweetId(intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty())
            } else intent.getStringExtra(IntentNames.TWEET_ID).orEmpty())
        }
    }

    fun isValidTweetId(value: String): Boolean = value.isNotEmpty() &&
        value.length <= 19 && value.all { it in '0'..'9' } && (value.toLongOrNull() ?: 0L) > 0

    private fun extractTweetId(value: String): String {
        if (value.length > 2048) return ""
        return try {
            val uri = java.net.URI(value.trim())
            val hosts = setOf("twitter.com", "www.twitter.com", "mobile.twitter.com", "x.com", "www.x.com")
            val segments = uri.path.orEmpty().split('/').filter { it.isNotEmpty() }
            if (uri.scheme == "https" && uri.host in hosts && uri.rawUserInfo == null &&
                segments.size == 3 && segments[1] == "status" && isValidTweetId(segments[2])) segments[2] else ""
        } catch (_: java.net.URISyntaxException) { "" }
    }
}
