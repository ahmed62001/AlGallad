package com.algallad.store.util

import androidx.exifinterface.media.ExifInterface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageUtilsTest {

    @Test
    fun planScaleDown_picksFirstFittingStep() {
        assertEquals(0, ImageUtils.planScaleDown(listOf(100, 80, 60), 100))
        assertEquals(2, ImageUtils.planScaleDown(listOf(200, 150, 90, 50), 100))
        assertNull(ImageUtils.planScaleDown(listOf(200, 150, 110), 100))
    }

    @Test
    fun nextSide_shrinksAndRespectsFloor() {
        assertEquals(85, ImageUtils.nextSide(100))
        assertEquals(ImageUtils.MIN_SIDE_FLOOR, ImageUtils.nextSide(ImageUtils.MIN_SIDE_FLOOR))
        assertEquals(ImageUtils.MIN_SIDE_FLOOR, ImageUtils.nextSide(20))
    }

    @Test
    fun sampleSizeFor_computesPowerOfTwo() {
        assertEquals(1, ImageUtils.sampleSizeFor(720, 480, 720))
        assertEquals(2, ImageUtils.sampleSizeFor(1440, 960, 720))
        assertEquals(4, ImageUtils.sampleSizeFor(2880, 2000, 720))
        assertEquals(1, ImageUtils.sampleSizeFor(0, 100, 720))
        assertEquals(1, ImageUtils.sampleSizeFor(1000, 1000, 0))
    }

    @Test
    fun exifDegrees_mapsOrientations() {
        assertEquals(90, ImageUtils.exifDegrees(ExifInterface.ORIENTATION_ROTATE_90))
        assertEquals(180, ImageUtils.exifDegrees(ExifInterface.ORIENTATION_ROTATE_180))
        assertEquals(270, ImageUtils.exifDegrees(ExifInterface.ORIENTATION_ROTATE_270))
        assertEquals(0, ImageUtils.exifDegrees(ExifInterface.ORIENTATION_NORMAL))
    }

    @Test
    fun classifyDecodeFailure_distinguishesBoundsVsDecode() {
        assertEquals(ImageUtils.ImageFailure.DECODE_ERROR, ImageUtils.classifyDecodeFailure(800, 600))
        assertEquals(ImageUtils.ImageFailure.UNREADABLE, ImageUtils.classifyDecodeFailure(0, 0))
        assertEquals(ImageUtils.ImageFailure.UNREADABLE, ImageUtils.classifyDecodeFailure(-1, 600))
    }
}
