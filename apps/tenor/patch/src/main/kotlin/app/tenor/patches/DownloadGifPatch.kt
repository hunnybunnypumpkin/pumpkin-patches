package app.tenor.patches

import app.reseam.patch.klass
import app.reseam.patch.point
import app.reseam.patch.method
import app.reseam.patch.before
import app.reseam.patch.patch

import tenor.patches.ext.download.bindings.TenorDownload

private const val ICON = "ic_download"
private const val ICON_PATH = "res/drawable/$ICON.xml"
private object Resources

// Target onViewCreated in SendButtonsFragment
private val onViewCreated = klass("com.riffsy.ui.activity.sendbuttons.SendButtonsFragment")
    .method("onViewCreated")

// Point right at the call: sendButtonsRecyclerView.render(mSendButtons)
private val beforeRender = onViewCreated.point {
    invokeVirtual { name("render") }
}

val downloadGif = patch(TenorPatchStrings.downloadGif) {
    description(TenorPatchStrings.downloadGifDescription)
    compatibleWith("com.riffsy.FBMGIFApp")

    execute {
        val icon = bundledResource("/drawable/$ICON.xml")
        val iconId = resources.addFile("drawable", ICON, ICON_PATH, icon).toInt()

        log.info("Registered $ICON with resource ID: 0x${Integer.toHexString(iconId)}")

        // Hook before sendButtonsRecyclerView.render(mSendButtons)
        beforeRender.before {
            TenorDownload.setDownloadIconId(int(iconId))
            TenorDownload.injectDownloadButton(thisObject)
        }

        log.info("Download GIF patch applied to SendButtonsFragment")
    }
}

internal fun bundledResource(path: String): ByteArray =
    Resources::class.java.getResourceAsStream(path)?.use { it.readBytes() }
        ?: error("Resource missing from patch JAR: $path")
