package com.janeullah.textextractorfrommedia.service

import com.google.mlkit.vision.text.Text
import com.janeullah.textextractorfrommedia.data.ImageInformation
import com.janeullah.textextractorfrommedia.data.TweetMediaText


fun recognizeText(response: Text, tweetMediaItem: ImageInformation): TweetMediaText {
    val resultText = response.text
    return TweetMediaText(text = resultText, imageInfo = tweetMediaItem)
}
