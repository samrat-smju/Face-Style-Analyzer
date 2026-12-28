package com.facestyle.analyzer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceShapeClassifierTest {
    @Test fun rejectsInvalidDimensions() {
        assertEquals(FaceShape.UNDETERMINED, FaceShapeClassifier.classify(0f, 100f).shape)
        assertEquals(FaceShape.UNDETERMINED, FaceShapeClassifier.classify(Float.NaN, 100f).shape)
    }

    @Test fun classifiesVeryTallFaceBoxAsLong() {
        assertEquals(FaceShape.LONG, FaceShapeClassifier.classify(100f, 160f).shape)
    }

    @Test fun classifiesNearSquareFaceBoxAsRound() {
        assertEquals(FaceShape.ROUND, FaceShapeClassifier.classify(100f, 100f).shape)
    }

    @Test fun confidenceIsBounded() {
        val estimate = FaceShapeClassifier.classify(100f, 130f)
        assertTrue(estimate.confidence in 0f..1f)
    }
}
