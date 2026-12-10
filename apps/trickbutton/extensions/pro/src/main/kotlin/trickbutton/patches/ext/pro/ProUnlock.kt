// SPDX-License-Identifier: AGPL-3.0-or-later
@file:JvmName("ProUnlock")
@file:Suppress("unused")

package trickbutton.patches.ext.pro

import android.util.Log
import app.reseam.runtime.Export

private const val TAG = "ProUnlock"

@Export
fun unlock(activity: Any?, callbackFieldName: String, callbackMethodName: String) {
    if (activity == null) return
    try {
        val field = activity.javaClass.getDeclaredField(callbackFieldName).apply { isAccessible = true }
        val callback = field.get(activity) ?: return
        val method =
            callback.javaClass.getMethod(
                callbackMethodName,
                String::class.java,
                String::class.java,
                HashMap::class.java,
            )
        method.invoke(callback, "", "", HashMap<Any?, Any?>())
    } catch (t: Throwable) {
        Log.e(TAG, "Error unlocking PRO", t)
    }
}
