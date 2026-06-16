package com.shubham.signbridge.ml

import android.content.Context
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult

class EmotionDetector(context: Context) {

    private val landmarker: FaceLandmarker

    init {
        val base = BaseOptions.builder()
            .setModelAssetPath("face_landmarker.task")
            .build()
        val options = FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(base)
            .setRunningMode(RunningMode.IMAGE)
            .setOutputFaceBlendshapes(true)   // gives us smile, frown, etc.
            .setNumFaces(1)
            .build()
        landmarker = FaceLandmarker.createFromOptions(context, options)
    }

    // Returns one of: "happy", "sad", "surprised", "neutral"
    fun detect(mpImage: MPImage): String {
        val result: FaceLandmarkerResult = landmarker.detect(mpImage)
        val blendshapes = result.faceBlendshapes()
        if (!blendshapes.isPresent || blendshapes.get().isEmpty()) return "neutral"

        val shapes = blendshapes.get()[0]
        var smile = 0f
        var frown = 0f
        var jawOpen = 0f
        var browUp = 0f

        for (cat in shapes) {
            when (cat.categoryName()) {
                "mouthSmileLeft", "mouthSmileRight" -> smile += cat.score()
                "mouthFrownLeft", "mouthFrownRight" -> frown += cat.score()
                "jawOpen" -> jawOpen = cat.score()
                "browInnerUp" -> browUp = cat.score()
            }
        }

        return when {
            smile > 0.5f -> "happy"
            jawOpen > 0.5f && browUp > 0.4f -> "surprised"
            frown > 0.3f -> "sad"
            else -> "neutral"
        }
    }

    fun close() = landmarker.close()
}