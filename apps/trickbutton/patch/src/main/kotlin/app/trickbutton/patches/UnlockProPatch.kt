// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.trickbutton.patches

import app.reseam.patch.CodeScope
import app.reseam.patch.Type
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.replace
import trickbutton.patches.ext.pro.bindings.ProUnlock

private const val BILLING_URL = "https://www.google.com/"
private const val HEADER_MAP = "java.util.HashMap"

/** The activity the manifest names; obfuscation keeps it. */
private const val ACTIVITY = "com.botaotrick.nickshock.MainActivity"

private val mainActivity = klass(ACTIVITY)

// The activity's PurchasesUpdatedListener: the only method in it that loads the purchase-check URL.
private val purchaseConfirmation =
    method("purchaseConfirmation") {
        inClass(mainActivity)
        strings(BILLING_URL)
    }

// The trial callback: the only class that reads the trial clock.
private val trialCallback =
    klass("trialCallback") {
        strings("time_pref")
    }

// The activity's purchased callback: the callback-interface field that the confirmation path hands
// to the HTTP helper when a purchase exists.
private val purchasedCallback =
    purchaseConfirmation.field("purchasedCallback") {
        type(trialCallback.classDef.interfaces.single())
    }

// Both overloads of the trial callback, delivered through the app's runOnUiThread.
private val trialWithoutHeaders =
    method("trialWithoutHeaders") {
        inClass(trialCallback)
        params(Type.String, Type.String)
    }

private val trialWithHeaders =
    method("trialWithHeaders") {
        inClass(trialCallback)
        params(Type.String, Type.String, HEADER_MAP)
    }

val unlockPro =
    patch(TrickButtonPatchStrings.unlockPro) {
        description(TrickButtonPatchStrings.unlockProDescription)
        compatibleWith("com.botaotrick.nickshock")

        execute {
            // The app calls both trial overloads on the UI thread, so running the purchased
            // callback there applies the PRO state directly and skips the trial and its ad.
            val runUnlock: CodeScope.() -> Unit = {
                ProUnlock.unlock(
                    thisObject.fieldOfType(ACTIVITY),
                    string(purchasedCallback.name),
                    string(trialWithHeaders.name),
                )
                returnVoid()
            }
            trialWithoutHeaders.replace(runUnlock)
            trialWithHeaders.replace(runUnlock)
            log.info(
                "PRO: ${trialWithoutHeaders.descriptor} and ${trialWithHeaders.descriptor} " +
                    "invoke ${purchasedCallback.name} (${trialWithHeaders.name}) via ProUnlock.",
            )
        }
    }
