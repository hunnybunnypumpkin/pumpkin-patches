// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.mega.patches

import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.Type
import app.reseam.patch.method
import app.reseam.patch.point

private val videoPlayerOnScroll =
    method("videoPlayerOnScroll") {
        name("onScroll")
        params("android.view.MotionEvent", "android.view.MotionEvent", Type.Float, Type.Float)
        returns(Type.Boolean)
        calls { name("getStreamVolume") }
    }

/** Entry into the vertical-swipe brightness/volume branch of VideoPlayerController.onScroll. */
internal val scrollGesturePointerCheck =
    videoPlayerOnScroll.point("scrollGesturePointerCheck") {
        invokeVirtual { name("getPointerCount") }
    }

val disableVideoVolumeBrightnessGestures =
    patch(MegaPatchStrings.disableVideoVolumeBrightnessGestures) {
        description(MegaPatchStrings.disableVideoVolumeBrightnessGesturesDescription)
        compatibleWith("mega.privacy.android.app")

        execute {
            scrollGesturePointerCheck.before {
                returnValue(bool(false))
            }
            log.info(
                "Disabled video volume/brightness gestures at ${scrollGesturePointerCheck.method.descriptor}[${scrollGesturePointerCheck.index}]"
            )
        }
    }
