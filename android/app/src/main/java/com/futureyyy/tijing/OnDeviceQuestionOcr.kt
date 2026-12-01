package com.futureyyy.tijing

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * Extracts visible text from a captured screen locally. The screenshot is never uploaded
 * by this class; callers may decide whether a bank miss should use a configured remote model.
 */
object OnDeviceQuestionOcr {
    fun recognize(
        context: Context,
        dataUrl: String,
        callback: (Result<String>) -> Unit,
    ) {
        val encoded = dataUrl.substringAfter(',', missingDelimiterValue = "")
        if (encoded.isBlank()) {
            callback(Result.failure(IllegalArgumentException("Ảnh chụp màn hình không hợp lệ")))
            return
        }

        val bitmap = try {
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: throw IllegalArgumentException("Không giải mã được ảnh chụp màn hình")
        } catch (error: Exception) {
            callback(Result.failure(error))
            return
        }

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            recognizer.process(InputImage.fromBitmap(bitmap, 0))
                .addOnSuccessListener { visionText ->
                    callback(Result.success(visionText.text.trim()))
                }
                .addOnFailureListener { error ->
                    callback(Result.failure(error))
                }
                .addOnCompleteListener {
                    bitmap.recycle()
                    recognizer.close()
                }
        } catch (error: Exception) {
            bitmap.recycle()
            recognizer.close()
            callback(Result.failure(error))
        }
    }
}
