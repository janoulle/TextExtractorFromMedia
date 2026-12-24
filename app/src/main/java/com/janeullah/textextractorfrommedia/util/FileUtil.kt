package com.janeullah.textextractorfrommedia.util

import android.content.Context
import java.io.File

// Private cache names must not retain source URLs or provider identifiers.
fun getTempFile(context: Context, @Suppress("UNUSED_PARAMETER") url: String): File =
    File.createTempFile("media-", ".jpg", context.cacheDir)
