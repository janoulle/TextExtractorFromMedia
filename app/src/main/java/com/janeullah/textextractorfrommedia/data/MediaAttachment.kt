package com.janeullah.textextractorfrommedia.data

// Provider-neutral metadata. No credential-bearing SDK is needed to map images.
data class MediaAttachment(val type: String, val mediaUrlHttps: String, val width: Int, val height: Int)
