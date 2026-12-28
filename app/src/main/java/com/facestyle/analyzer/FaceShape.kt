package com.facestyle.analyzer

enum class FaceShape(val displayName: String, val description: String) {
    OVAL("Oval", "Balanced proportions with a gently tapered jaw."),
    ROUND("Round", "Face width and length appear relatively similar, with softer angles."),
    SQUARE("Square", "A broader jaw and relatively balanced width create a more angular outline."),
    LONG("Oblong", "The face appears noticeably longer than it is wide."),
    HEART("Heart", "A wider upper face with a narrower lower face may create a heart-like outline."),
    DIAMOND("Diamond", "The cheek area appears wider than the forehead and jaw."),
    UNDETERMINED("Not enough data", "Try a front-facing photo with even light and your hair pulled away from the face.")
}

data class ShapeEstimate(val shape: FaceShape, val confidence: Float, val note: String)

object FaceShapeClassifier {
    /** Heuristic based on detected face bounds; it is a style estimate, not biometric identity. */
    fun classify(width: Float, height: Float): ShapeEstimate {
        if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) {
            return ShapeEstimate(FaceShape.UNDETERMINED, 0f, "Face bounds were unavailable.")
        }
        val ratio = height / width
        val shape = when {
            ratio > 1.48f -> FaceShape.LONG
            ratio < 1.08f -> FaceShape.ROUND
            ratio in 1.08f..1.22f -> FaceShape.SQUARE
            ratio > 1.22f -> FaceShape.OVAL
            else -> FaceShape.UNDETERMINED
        }
        val confidence = when {
            ratio > 1.65f || ratio < 0.98f -> 0.58f
            ratio in 1.12f..1.38f -> 0.52f
            else -> 0.45f
        }
        return ShapeEstimate(shape, confidence, "Estimated from face-box proportions only; a full contour assessment may differ.")
    }
}
