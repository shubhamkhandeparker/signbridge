package com.shubham.signbridge.ml

import android.content.Context
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class TFLiteSignClassifier(context: Context) {

    private val interpreter: Interpreter
    private val labels: List<String>

    init {
        // Load model from assets
        val modelBuffer = context.assets.open("sign_model.tflite").use { it.readBytes() }
        val buffer = ByteBuffer.allocateDirect(modelBuffer.size).apply {
            order(ByteOrder.nativeOrder())
            put(modelBuffer)
            rewind()
        }
        interpreter = Interpreter(buffer)

        // Load labels
        labels = context.assets.open("labels.txt").bufferedReader().readLines()
            .filter { it.isNotBlank() }
    }

    fun classify(landmarks: List<NormalizedLandmark>): String {
        if (landmarks.size < 21) return "..."

        // Same normalization as training: relative to wrist + scale
        val pts = Array(21) { i ->
            floatArrayOf(landmarks[i].x(), landmarks[i].y(), landmarks[i].z())
        }
        val wrist = pts[0].copyOf()
        var maxAbs = 1e-6f
        for (p in pts) {
            for (j in 0..2) {
                p[j] -= wrist[j]
                if (abs(p[j]) > maxAbs) maxAbs = abs(p[j])
            }
        }
        val input = FloatArray(63)
        var idx = 0
        for (p in pts) {
            input[idx++] = p[0] / maxAbs
            input[idx++] = p[1] / maxAbs
            input[idx++] = p[2] / maxAbs
        }

        val inputBuffer = ByteBuffer.allocateDirect(63 * 4).apply {
            order(ByteOrder.nativeOrder())
            for (v in input) putFloat(v)
            rewind()
        }

        val output = Array(1) { FloatArray(labels.size) }
        interpreter.run(inputBuffer, output)

        val probs = output[0]
        val best = probs.indices.maxByOrNull { probs[it] } ?: return "?"
        val confidence = probs[best]
        return if (confidence > 0.6f) labels[best] else "..."
    }
}