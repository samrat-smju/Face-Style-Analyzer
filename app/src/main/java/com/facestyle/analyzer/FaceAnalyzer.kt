package com.facestyle.analyzer

import android.graphics.Bitmap
import android.graphics.PointF
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.tasks.await

data class FaceAnalysis(
    val shape: ShapeEstimate,
    val landmarkPoints: List<PointF>,
    val faceWidth: Float,
    val faceHeight: Float,
    val smilingProbability: Float?,
    val leftEyeOpenProbability: Float?,
    val rightEyeOpenProbability: Float?,
    val shapeConfidencePercent: Int,
    val recommendations: List<String>,
    val limitations: List<String>
)

class FaceAnalyzer {
    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .enableTracking()
            .build()
    )

    suspend fun analyze(bitmap: Bitmap): FaceAnalysis {
        val faces = detector.process(InputImage.fromBitmap(bitmap, 0)).await()
        val face = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }
            ?: throw IllegalArgumentException("No face found. Try a clear, front-facing photo.")
        return face.toAnalysis()
    }

    private fun Face.toAnalysis(): FaceAnalysis {
        val box = boundingBox
        val estimate = FaceShapeClassifier.classify(box.width().toFloat(), box.height().toFloat())
        val contourTypes = listOf(
            com.google.mlkit.vision.face.FaceContour.FACE,
            com.google.mlkit.vision.face.FaceContour.LEFT_EYEBROW_TOP,
            com.google.mlkit.vision.face.FaceContour.RIGHT_EYEBROW_TOP,
            com.google.mlkit.vision.face.FaceContour.LEFT_EYE,
            com.google.mlkit.vision.face.FaceContour.RIGHT_EYE,
            com.google.mlkit.vision.face.FaceContour.NOSE_BRIDGE,
            com.google.mlkit.vision.face.FaceContour.NOSE_BOTTOM,
            com.google.mlkit.vision.face.FaceContour.UPPER_LIP_TOP,
            com.google.mlkit.vision.face.FaceContour.LOWER_LIP_BOTTOM
        )
        val points = contourTypes.flatMap { getContour(it)?.points.orEmpty() }
        val recommendations = when (estimate.shape) {
            FaceShape.ROUND -> listOf(
                "Try textured volume on top to add visual length.",
                "Consider a tapered or softly angular cut.",
                "Avoid adding too much width at the cheeks."
            )
            FaceShape.SQUARE -> listOf(
                "Textured layers can soften strong angles if that is your preference.",
                "A side part or controlled fringe is worth previewing.",
                "Keep the neckline and side volume balanced."
            )
            FaceShape.LONG -> listOf(
                "A fringe or forward texture can visually balance face length.",
                "Avoid excessive height on top if you prefer a more balanced silhouette.",
                "Medium side volume may work well."
            )
            FaceShape.OVAL -> listOf(
                "Compare a few lengths and partings before choosing a cut.",
                "Try both textured and cleaner silhouettes to see what you prefer.",
                "Choose a style that matches your maintenance routine."
            )
            FaceShape.UNDETERMINED -> listOf(
                "Use a front-facing photo with hair away from the face for a clearer scan.",
                "Try another photo with even lighting and the full face visible.",
                "Treat any style suggestion as inspiration, not a rule."
            )
        }
        return FaceAnalysis(
            shape = estimate,
            landmarkPoints = points,
            faceWidth = box.width().toFloat(),
            faceHeight = box.height().toFloat(),
            smilingProbability = smilingProbability,
            leftEyeOpenProbability = leftEyeOpenProbability,
            rightEyeOpenProbability = rightEyeOpenProbability,
            shapeConfidencePercent = (estimate.confidence * 100).toInt().coerceIn(0, 100),
            recommendations = recommendations,
            limitations = listOf(
                "Face shape is a rough estimate from detected face bounds, not a definitive classification.",
                "This version reports oval, round, square, or oblong only; it cannot reliably distinguish heart or diamond shapes.",
                "Hairline and hair density are not measured by this version.",
                "This scan does not score attractiveness or personal worth."
            )
        )
    }

    fun close() = detector.close()
}
