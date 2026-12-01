package tenor.patches.ext.download

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

private const val TAG = "TenorDownload"
private val executor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())

/** Downloads a GIF in the background and saves it under Pictures/Tenor. */
internal fun downloadGifAsync(context: Context, urlString: String, fileName: String) {
    executor.execute {
        try {
            val savedUri = fetchGifAndSave(context, urlString, fileName)
            Log.i(TAG, "GIF saved successfully: $savedUri")
            showToast(context, "GIF saved to Pictures/Tenor", Toast.LENGTH_LONG)
        } catch (t: Throwable) {
            Log.e(TAG, "Download failed", t)
            showToast(context, "Download failed: ${t.message}", Toast.LENGTH_SHORT)
        }
    }
}

private fun fetchGifAndSave(context: Context, urlString: String, fileName: String): Uri {
    val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15000
        readTimeout = 30000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "TenorApp/2.1.78")
    }
    connection.connect()

    val responseCode = connection.responseCode
    if (responseCode !in 200..299) {
        throw RuntimeException("HTTP error code: $responseCode")
    }

    return connection.inputStream.use { stream ->
        saveToStorage(context, stream, fileName)
            ?: throw RuntimeException("Failed to save to storage")
    }
}

private fun saveToStorage(context: Context, input: InputStream, fileName: String): Uri? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        saveViaMediaStore(context, input, fileName)
    } else {
        saveToLegacyPicturesDir(context, input, fileName)
    }
}

private fun saveViaMediaStore(context: Context, input: InputStream, fileName: String): Uri? {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/gif")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Tenor")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
    return try {
        resolver.openOutputStream(uri)?.use { out -> input.copyTo(out) }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        uri
    } catch (e: Throwable) {
        resolver.delete(uri, null, null)
        throw e
    }
}

@Suppress("DEPRECATION")
private fun saveToLegacyPicturesDir(context: Context, input: InputStream, fileName: String): Uri {
    val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
    val tenorDir = File(picturesDir, "Tenor").apply { mkdirs() }
    val targetFile = File(tenorDir, fileName)
    FileOutputStream(targetFile).use { out -> input.copyTo(out) }

    val uri = Uri.fromFile(targetFile)
    context.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri))
    return uri
}

private fun showToast(context: Context, message: String, duration: Int) {
    mainHandler.post { Toast.makeText(context, message, duration).show() }
}
