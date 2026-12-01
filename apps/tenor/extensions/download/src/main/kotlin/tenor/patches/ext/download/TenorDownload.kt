@file:JvmName("TenorDownload")

package tenor.patches.ext.download

import android.util.Log
import android.view.View
import android.widget.Toast
import app.reseam.runtime.Export
import com.riffsy.model.SendButtonsInfoItem
import com.riffsy.model.rvitem.SendButtonRVItem
import com.tenor.android.ots.model.SendButton

private const val TAG = "TenorDownload"
private const val BUTTON_LABEL = "Download GIF"
private const val BUTTON_BG_RES_ID = 0x7f0700ad

private var downloadIconResId: Int = 0x7f070130

@Export
fun setDownloadIconId(resId: Int) {
    downloadIconResId = resId
    Log.d(TAG, "Download icon set to: 0x" + Integer.toHexString(resId))
}

@Export
fun injectDownloadButton(fragment: Any?) {
    if (fragment == null) return
    try {
        val sendButtons = readSendButtons(fragment) ?: return
        if (hasDownloadButton(sendButtons)) {
            Log.d(TAG, "Download button already at index 0")
            return
        }

        val infoItem = readField<SendButtonsInfoItem>(fragment, "mSendButtonsInfoItem") ?: run {
            Log.w(TAG, "mSendButtonsInfoItem field is null")
            return
        }
        val gifUrl = resolveMediaUrl(infoItem) ?: run {
            Log.w(TAG, "No valid media URL found in SendButtonsInfoItem")
            return
        }

        val fileName = resolveFileName(infoItem)
        val clickListener = createDownloadClickListener(fragment, gifUrl, fileName)
        val sendButton = SendButton(BUTTON_BG_RES_ID, downloadIconResId, BUTTON_LABEL, clickListener)
        sendButtons.add(0, SendButtonRVItem(0, sendButton))
        Log.i(TAG, "Successfully injected Download button at index 0 of mSendButtons")
    } catch (t: Throwable) {
        Log.e(TAG, "Error injecting download button", t)
    }
}

@Suppress("UNCHECKED_CAST")
private fun readSendButtons(fragment: Any): java.util.ArrayList<Any?>? {
    val list = readField<java.util.ArrayList<Any?>>(fragment, "mSendButtons")
    if (list == null) {
        Log.w(TAG, "mSendButtons field is null or not ArrayList")
    }
    return list
}

private inline fun <reified T> readField(target: Any, fieldName: String): T? {
    val field = target.javaClass.getDeclaredField(fieldName).apply { isAccessible = true }
    return field.get(target) as? T
}

private fun hasDownloadButton(sendButtons: List<Any?>): Boolean {
    val first = sendButtons.firstOrNull() as? SendButtonRVItem ?: return false
    return first.sendButtonModel?.contentDescription() == BUTTON_LABEL
}

private fun resolveMediaUrl(infoItem: SendButtonsInfoItem): String? {
    return infoItem.gifUrl?.takeIf { it.isNotBlank() }
        ?: infoItem.loopedMp4Url?.takeIf { it.isNotBlank() }
        ?: infoItem.mp4Url?.takeIf { it.isNotBlank() }
}

private fun resolveFileName(infoItem: SendButtonsInfoItem): String {
    val gifId = infoItem.id?.takeIf { it.isNotBlank() } ?: System.currentTimeMillis().toString()
    return "tenor_$gifId.gif"
}

private fun createDownloadClickListener(
    fragment: Any,
    gifUrl: String,
    fileName: String,
): View.OnClickListener {
    return View.OnClickListener { view ->
        val ctx = view?.context ?: return@OnClickListener
        Log.d(TAG, "Download button clicked! URL: $gifUrl, file: $fileName")
        Toast.makeText(ctx, "Downloading GIF...", Toast.LENGTH_SHORT).show()
        dismissFragmentSafely(fragment)
        downloadGifAsync(ctx.applicationContext, gifUrl, fileName)
    }
}

private fun dismissFragmentSafely(fragment: Any) {
    try {
        fragment.javaClass.getMethod("dismiss").invoke(fragment)
    } catch (e: Throwable) {
        Log.w(TAG, "Could not dismiss bottom sheet", e)
    }
}
