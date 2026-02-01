package com.aiscan.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.net.Uri
import com.aiscan.data.model.FaceResult
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min

class DetectFacesUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .build()
    )

    suspend fun invoke(imageUri: Uri): List<FaceResult> {
        val inputImage = InputImage.fromFilePath(context, imageUri)
        val bitmap = loadBitmap(imageUri) ?: return emptyList()

        val faces = detector.process(inputImage).await()

        return faces.mapIndexed { index, face ->
            val box = face.boundingBox
            val safeRect = Rect(
                max(0, box.left),
                max(0, box.top),
                min(bitmap.width, box.right),
                min(bitmap.height, box.bottom)
            )

            val cropped = Bitmap.createBitmap(
                bitmap,
                safeRect.left,
                safeRect.top,
                safeRect.width(),
                safeRect.height()
            )

            FaceResult(
                id = index,
                boundingBox = safeRect,
                croppedBitmap = cropped
            )
        }
    }

    private fun loadBitmap(uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            }
        } catch (e: Exception) {
            null
        }
    }
}
