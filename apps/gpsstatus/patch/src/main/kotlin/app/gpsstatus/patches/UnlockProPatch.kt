// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.gpsstatus.patches

import app.reseam.patch.ExternalPatch
import app.reseam.patch.patch
import app.reseam.patches.shared.native.bytePatch
import app.reseam.patches.shared.native.patchLibApp

val unlockPro = patch(GpsStatusPatchStrings.unlockPro) {
    description(GpsStatusPatchStrings.unlockProDescription)
    compatibleWith("com.eclipsim.gpsstatus2")
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.removePairip"))
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.pairipVmIntegrity"))

    execute {
        // The app has no Application subclass of its own, so restore the PairIP wrapper after
        // removePairip strips its attachBaseContext; IdentityCrisis.afterDependents needs an app
        // class to hook (it fails resolving framework android.app.Application).
        manifest.edit {
            val application =
                findByTag("application").firstOrNull()
                    ?: error("GPS Status manifest has no application element")
            application["android:name"] = "com.pairip.application.Application"
        }

        files.patchLibApp(
            bytePatch(0x005B6844, "FD 79 BF A9 FD", "C0 82 00 91 C0"),
            bytePatch(0x005B684A, "0F AA", "5F D6"),
        )
    }
}
