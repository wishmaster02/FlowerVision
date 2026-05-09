package com.example.flowervision.domain.util

import android.content.res.Resources.getSystem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object Util {

    fun getScreenWidth(): Int {
        return getSystem().displayMetrics.widthPixels
    }

    fun getScreenHeight(): Int {
        return getSystem().displayMetrics.heightPixels
    }

    fun Int.dpToPx(): Int{
        return this * (getSystem().displayMetrics.densityDpi / 160)
    }

    fun getLocalDateTime(): String {
        val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm")
        return LocalDateTime.now().format(dateTimeFormatter).toString()
    }

    fun getLocalDate(): String {
        val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd")
        return LocalDateTime.now().format(dateTimeFormatter).toString()
    }

    fun getLocalTime(): String {
        val dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        return LocalDateTime.now().format(dateTimeFormatter).toString()
    }
}