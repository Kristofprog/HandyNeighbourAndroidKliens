package hu.bme.aut.android.handyneighbour.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

object UriToFileHelper {
    fun getFile(context: Context, uri: Uri): File {
        val destinationFile = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri).use { input ->
            val bitmap = BitmapFactory.decodeStream(input)
            destinationFile.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, output)
            }
        }
        return destinationFile
    }
}