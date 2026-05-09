package com.example.flowervision.domain.util

import android.graphics.Bitmap
import com.example.flowervision.data.source.network.model.trefle.Synonym
import com.example.flowervision.domain.Flower
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object Converter {

    fun Boolean.toInt(): Int = if(this) 1 else 0

    fun Bitmap.toByteArray(): ByteArray {
        val stream = ByteArrayOutputStream()
        this.compress(Bitmap.CompressFormat.JPEG, 70, stream)

        return stream.toByteArray()
    }

    // Inspired by a StackOverflow comment
    // https://stackoverflow.com/a/62372458
    fun Bitmap.toByteBuffer() : ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * 224 * 224 * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(224 * 224)
        getPixels(pixels, 0, width, 0, 0, width, height)

        for (pixelValue in pixels) {
            byteBuffer.putFloat(((pixelValue shr 16 and 0xFF) / 127.5f) - 1f)
            byteBuffer.putFloat(((pixelValue shr 8 and 0xFF) / 127.5f) - 1f)
            byteBuffer.putFloat(((pixelValue and 0xFF) / 127.5f) - 1f)
        }

        return byteBuffer
    }

    fun Flower.scientificNameToSlug(): String {
        val slugArray = this.scientificName
            ?.replace("'", "")
            ?.replace("(", "")
            ?.replace(")", "")
            ?.split(" ")?.toTypedArray()

        return "${slugArray?.get(0)}-${slugArray?.get(1)}".lowercase()
    }

    fun List<Synonym>?.toSimpleString(): String? {
        val synonymsList = this?.map { "- ${it.name!!}\n" }
        if (synonymsList != null && synonymsList.isNotEmpty()) {
            return synonymsList.joinToString(separator = "")
        }
        return null
    }
}