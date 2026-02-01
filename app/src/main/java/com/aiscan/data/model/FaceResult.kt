package com.aiscan.data.model

import android.graphics.Bitmap
import android.graphics.Rect

data class FaceResult(
    val id: Int,
    val boundingBox: Rect,
    val croppedBitmap: Bitmap
)
