package com.example.module5_pr2

import android.app.Application
import android.content.ContentValues
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application
    private val picturesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)

    private val _photos = MutableStateFlow<List<File>>(emptyList())
    val photos: StateFlow<List<File>> = _photos.asStateFlow()

    private var pendingPhotoFile: File? = null

    init {
        loadPhotos()
    }

    private fun loadPhotos() {
        val files = picturesDir?.listFiles { f -> f.extension == "jpg" } ?: emptyArray()
        _photos.value = files.sortedByDescending { it.lastModified() }
    }

    fun createPhotoFile(): File {
        val name = "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.jpg"
        return File(picturesDir, name).also { pendingPhotoFile = it }
    }

    fun onPhotoCaptured() {
        val file = pendingPhotoFile ?: return
        if (file.exists() && file.length() > 0) {
            _photos.value = listOf(file) + _photos.value
        }
        pendingPhotoFile = null
    }

    fun exportToGallery(file: File): Boolean {
        return exportToGalleryDir(file)

    }

    private fun exportToGalleryDir(file: File): Boolean {
        val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val targetDir = File(picturesDir, "Module5PR2")
        if (!targetDir.exists() && !targetDir.mkdirs()) return false

        val destFile = File(targetDir, file.name)
        return try {
            file.inputStream().use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            MediaScannerConnection.scanFile(context, arrayOf(destFile.absolutePath), null, null)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}