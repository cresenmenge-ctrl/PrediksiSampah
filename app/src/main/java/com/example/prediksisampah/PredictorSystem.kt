package com.example.prediksisampah

// code Ketiga

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class PredictorSystem (context: Context) {
    private var interpreter: Interpreter? = null

    init {
        try {
            // Inisialisasi model saat class dipanggil
            val model = loadModelFile(context, "model_Prediksi_Sampah_.tflite")
            val options = Interpreter.Options()
            interpreter = Interpreter(model, options)
        } catch (e: Exception) {
            Log.e("PredictorSystem", "Error initializing TFLite interpreter", e)
        }
    }

    // Fungsi untuk memuat file dari folder assets
    private fun loadModelFile(context: Context, modelName: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    // Fungsi untuk mendapatkan prediksi
    fun getPrediction(userFeatures: Array<Any>): FloatArray {
        val currentInterpreter = interpreter ?: run {
            Log.w("PredictorSystem", "Interpreter is not initialized")
            return FloatArray(0)
        }

        return try {
            val outputTensor = currentInterpreter.getOutputTensor(0)
            val outputShape = outputTensor.shape()
            val outputSize = if (outputShape.isNotEmpty()) outputShape.last() else 5
            val output = arrayOf(FloatArray(outputSize))

            val inputTensor = currentInterpreter.getInputTensor(0)
            val inputShape = inputTensor.shape()
            val expectedFeatureCount =
                if (inputShape.size > 1) inputShape[1] else if (inputShape.size == 1) inputShape[0] else userFeatures.size

            val adjustedFeatures = FloatArray(expectedFeatureCount) { i ->
                if (i < userFeatures.size) {
                    when (val v = userFeatures[i]) {
                        is Number -> v.toFloat()
                        is String -> v.toFloatOrNull() ?: 0.0f
                        else -> 0.0f
                    }
                } else {
                    0.0f
                }
            }

            val input = arrayOf(adjustedFeatures)
            currentInterpreter.run(input, output)
            output[0]
        } catch (e: Exception) {
            Log.e("PredictorSystem", "Error running recommendation inference", e)
            FloatArray(0)
        }
    }

    // Selalu tutup interpreter untuk menghindari kebocoran memori (memory leak)
    fun close() {
        try {
            interpreter?.close()
        } catch (e: Exception) {
            Log.e("PredictorSystem", "Error closing interpreter", e)
        }
        interpreter = null
    }
}

// code ketiga