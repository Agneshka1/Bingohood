package pl.bingohood.app.gameplay.photo

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun savePhotoToGallery(context: Context, photoUri: Uri) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        return
    }

    withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/Bingohood")
        }
        val galleryUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext

        resolver.openInputStream(photoUri)?.use { input ->
            resolver.openOutputStream(galleryUri)?.use { output ->
                input.copyTo(output)
            }
        }
    }
}