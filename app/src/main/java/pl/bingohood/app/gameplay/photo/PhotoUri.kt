package pl.bingohood.app.gameplay.photo

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun createPhotoUri(context: Context): Uri {
    val file = File.createTempFile("photo_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}