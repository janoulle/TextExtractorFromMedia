package com.janeullah.apps.textextractorfrommedia

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.janeullah.textextractorfrommedia.R
import com.janeullah.textextractorfrommedia.activity.MainActivity
import com.janeullah.textextractorfrommedia.activity.AnalyzedImageActivity
import com.janeullah.textextractorfrommedia.activity.DisplayTweetImages
import com.janeullah.textextractorfrommedia.constants.IntentNames
import com.janeullah.textextractorfrommedia.data.ImageInformation
import java.io.File
import java.io.FileOutputStream
import org.hamcrest.Matchers.containsString
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityInstrumentedTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun invalidIdShowsInlineErrorWithoutDisablingTheForm() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tweetIdField)).perform(replaceText("not-a-number"))
            closeSoftKeyboard()
            onView(withId(R.id.submitTweetId)).perform(click())
            onView(withId(R.id.tweetIdField)).check(matches(hasErrorText(context.getString(R.string.invalid_tweet_id))))
            onView(withId(R.id.submitTweetId)).check(matches(isEnabled()))
        }
    }

    @Test fun sharedTextOnlyPrefillsAndCannotStartANetworkRequest() {
        val intent = Intent(context, MainActivity::class.java).setAction(Intent.ACTION_SEND)
            .setType("text/plain").putExtra(Intent.EXTRA_TEXT, "https://x.com/synthetic/status/123456789")
        ActivityScenario.launch<MainActivity>(intent).use {
            onView(withId(R.id.tweetIdField)).check(matches(withText("123456789")))
            assertEquals(PackageManager.PERMISSION_DENIED, context.checkSelfPermission(Manifest.permission.INTERNET))
        }
    }

    @Test fun missingImageShowsAnHonestErrorInsteadOfCrashing() {
        ActivityScenario.launch(AnalyzedImageActivity::class.java).use {
            onView(withId(R.id.analyzedMediaImage)).check(matches(withText(R.string.image_unavailable)))
        }
    }

    @Test fun bundledRecognizerReadsOnlyTheSyntheticImage() {
        val item = syntheticImage()
        val intent = Intent(context, AnalyzedImageActivity::class.java).putExtra(IntentNames.TWEET_MEDIA_ITEM, item)
        ActivityScenario.launch<AnalyzedImageActivity>(intent).use {
            val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
            assertTrue("The bundled recognizer must return real image text without network", device.wait(Until.hasObject(By.textContains("SECURITY TEST")), 30000))
            onView(withId(R.id.analyzedMediaImage)).check(matches(withText(containsString("SECURITY TEST"))))
            screenshot("recognition-synthetic")
        }
    }

    @Test fun selectingACachedImageRunsTheActualBackgroundAndRecognitionJourney() {
        val item = syntheticImage()
        val intent = Intent(context, DisplayTweetImages::class.java)
            .putExtra(IntentNames.TWEET_ID, "synthetic")
            .putParcelableArrayListExtra(IntentNames.TWEET_MEDIA_LIST, arrayListOf(item))
        ActivityScenario.launch<DisplayTweetImages>(intent).use {
            val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
            val image = device.wait(Until.findObject(By.res(context.packageName, "imageView")), 10000)
            assertNotNull("The cached image must be visible", image)
            assertTrue("The actual image tap must open recognition", image.clickAndWait(Until.newWindow(), 30000))
            assertTrue("The selected image must produce actual text", device.wait(Until.hasObject(By.textContains("SECURITY TEST")), 30000))
            onView(withId(R.id.analyzedMediaImage)).check(matches(withText(containsString("SECURITY TEST"))))
            screenshot("selected-cache-recognition")
        }
    }

    private fun syntheticImage(): ImageInformation {
        val bitmap = Bitmap.createBitmap(1200, 350, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(Color.WHITE)
            drawText("SECURITY TEST", 60f, 190f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 110f })
        }
        val file = File.createTempFile("synthetic-", ".png", context.cacheDir)
        FileOutputStream(file).use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        bitmap.recycle()
        return ImageInformation(file.toURI().toString(), 350, 1200, "synthetic", cachedAbsolutePath = file.path)
    }

    private fun screenshot(name: String) {
        val directory = File(context.getExternalFilesDir(null), "synthetic-screenshots")
        check(directory.mkdirs() || directory.isDirectory)
        onView(isRoot()).perform(captureToBitmap { bitmap ->
            FileOutputStream(File(directory, "$name.png")).use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle()
        })
    }
}
