// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.fileorganizer.patches

import app.reseam.patch.ExternalPatch
import app.reseam.patch.patch
import app.reseam.patches.shared.native.bytePatch
import app.reseam.patches.shared.native.patchLibApp

val unlockPremium = patch(FileorganizerPatchStrings.unlockPremium) {
    description(FileorganizerPatchStrings.unlockPremiumDescription)
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.removePairip"))
    compatibleWith("com.bytedz.fileorganizer")

    execute {
        files.patchLibApp(
            bytePatch(0x00300A54, "FD 79 BF A9 FD", "C0 82 00 91 C0"),
            bytePatch(0x00300A5A, "0F AA", "5F D6"),
        )
    }
}
