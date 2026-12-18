// SPDX-License-Identifier: AGPL-3.0-or-later
@file:JvmName("MegaLinkExit")
@file:Suppress("unused")

package mega.patches.ext.linkexit

import android.app.Activity
import android.content.Intent
import app.reseam.runtime.Export
import java.lang.ref.WeakReference

private var activityRef: WeakReference<Activity>? = null
private var openedFromLink = false
private var hasEnteredLinkScreen = false

@Export
fun onOpenLink() {
    openedFromLink = true
    hasEnteredLinkScreen = false
}

@Export
fun onMegaActivityIntent(activity: Activity) {
    activityRef = WeakReference(activity)
    val action = activity.intent?.action
    if (action == "deepLinks" || action == "PENDING_DEEP_LINK") {
        openedFromLink = true
        hasEnteredLinkScreen = false
        return
    }
    if (action == Intent.ACTION_MAIN) {
        openedFromLink = false
        hasEnteredLinkScreen = false
    }
}

@Export
fun onBackStackChanged(backStack: List<*>?) {
    if (!openedFromLink || backStack.isNullOrEmpty()) return
    val top = backStack.lastOrNull() ?: return
    val topName = top.javaClass.name
    if (topName.endsWith(".TourNavKey") || topName.endsWith(".LoginNavKey")) {
        if (!hasEnteredLinkScreen) return
        openedFromLink = false
        hasEnteredLinkScreen = false
        activityRef?.get()?.finish()
        return
    }
    if (topName.endsWith(".HomeScreensNavKey") || topName.endsWith(".DeepLinksDialogNavKey")) return
    hasEnteredLinkScreen = true
}
