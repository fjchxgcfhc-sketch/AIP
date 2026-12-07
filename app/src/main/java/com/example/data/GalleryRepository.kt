package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.GalleryDao
import com.example.data.local.GalleryItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

sealed interface ExportResult {
    data class SavedToDevice(val message: String) : ExportResult
    data class ShareReady(val shareUri: Uri) : ExportResult
}

class GalleryRepository(
    private val context: Context,
    private val galleryDao: GalleryDao
) {
    private val galleryDir: File
        get() = File(context.filesDir, "studio_gallery").apply { mkdirs() }

    val galleryItems: Flow<List<GalleryItemEntity>> = galleryDao.observeAll()

    suspend fun saveBitmapToGallery(
        bitmap: Bitmap,
        prompt: String,
        styleName: String,
        sourceType: String
    ): GalleryItemEntity = withContext(Dispatchers.IO) {
        val fileName = "studio_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.png"
        val outFile = File(galleryDir, fileName)
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        val entity = GalleryItemEntity(
            filePath = outFile.absolutePath,
            prompt = prompt.ifBlank { "Studio Session" },
            styleName = styleName,
            sourceType = sourceType
        )
        val insertedId = galleryDao.insert(entity)
        entity.copy(id = insertedId)
    }

    suspend fun deleteItem(item: GalleryItemEntity) = withContext(Dispatchers.IO) {
        runCatching { File(item.filePath).delete() }
        galleryDao.deleteById(item.id)
    }

    suspend fun clearGallery() = withContext(Dispatchers.IO) {
        galleryDir.listFiles()?.forEach { file ->
            runCatching { file.delete() }
        }
        galleryDao.deleteAll()
    }

    suspend fun decodeBitmapFromUri(uri: Uri): Bitmap = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: throw IllegalStateException("Unable to read selected image.")
        }
    }

    suspend fun decodeBitmapFromFile(filePath: String): Bitmap = withContext(Dispatchers.IO) {
        BitmapFactory.decodeFile(filePath)
            ?: throw IllegalStateException("Saved image file could not be loaded.")
    }

    suspend fun exportBitmapToDevice(bitmap: Bitmap, titlePrefix: String): ExportResult =
        withContext(Dispatchers.IO) {
            val fileName = "${titlePrefix}_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/AI Adult Photo Studio"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Could not create MediaStore entry.")
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                            throw IllegalStateException("Failed to encode image.")
                        }
                    } ?: throw IllegalStateException("Failed to open output stream.")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } catch (e: Exception) {
                    resolver.delete(uri, null, null)
                    throw e
                }
                ExportResult.SavedToDevice("Saved to Pictures/AI Adult Photo Studio")
            } else {
                val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val exportFile = File(exportDir, fileName)
                FileOutputStream(exportFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                val shareUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    exportFile
                )
                ExportResult.ShareReady(shareUri)
            }
        }

    fun buildShareIntent(shareUri: Uri): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
