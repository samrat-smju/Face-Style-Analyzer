package com.facestyle.analyzer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoBitmapDecoderTest {
    @Test
    fun keepsImagesThatAlreadyFitTheAnalysisLimitAtFullResolution() {
        assertEquals(1, PhotoBitmapDecoder.calculateSampleSize(1920, 1080))
    }

    @Test
    fun downsamplesLargeLandscapeImagesToTheConfiguredLimit() {
        val sampleSize = PhotoBitmapDecoder.calculateSampleSize(5000, 4000)

        assertEquals(4, sampleSize)
        assertTrue(maxOf(5000, 4000) / sampleSize <= PhotoBitmapDecoder.MAX_IMAGE_DIMENSION)
    }

    @Test
    fun downsamplesLargePortraitImages() {
        assertEquals(4, PhotoBitmapDecoder.calculateSampleSize(3000, 8192))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidImageDimensions() {
        PhotoBitmapDecoder.calculateSampleSize(0, 1000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsAnInvalidMaximumDimension() {
        PhotoBitmapDecoder.calculateSampleSize(1000, 1000, 0)
    }
}
