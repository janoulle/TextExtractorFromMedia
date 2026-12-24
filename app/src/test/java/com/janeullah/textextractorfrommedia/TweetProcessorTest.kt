package com.janeullah.textextractorfrommedia

import com.janeullah.textextractorfrommedia.data.MediaAttachment
import com.janeullah.textextractorfrommedia.service.TweetProcessor
import org.junit.Assert.*
import org.junit.Test

class TweetProcessorTest {
    @Test fun preservesPhotoDimensionsAndExcludesOtherMedia() {
        val result = TweetProcessor("20").getMediaList(listOf(
            MediaAttachment("photo", "https://example.invalid/synthetic.png", 120, 80),
            MediaAttachment("video", "https://example.invalid/synthetic.mp4", 320, 240)))
        assertEquals(1, result.size)
        assertEquals(120, result[0].maxWidth)
        assertEquals(80, result[0].maxHeight)
        assertEquals("https://example.invalid/synthetic.png", result[0].imageUrl)
    }
}
