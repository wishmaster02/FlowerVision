package com.example.flowervision.presentation.recognition

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import okio.IOException
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SelectionViewModel @Inject constructor (
    private val context: Application
): ViewModel() {

    suspend fun saveToFile(uri: Uri): File? {
        return viewModelScope.async {
            withContext(Dispatchers.IO){
                try {
                    val fileName = "${SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
                        .format(System.currentTimeMillis())}.jpg"

                    val file = File(context.cacheDir, fileName)
                    val inputStream = context.contentResolver.openInputStream(uri)!!

                    file.outputStream().use { out ->
                        inputStream.copyTo(out)
                    }
                    file
                } catch (ex: IOException) {
                    Log.e("TAG", "Failed to save file: ${ex.toString()}")
                    null
                }
            }
        }.await()
    }
}