// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.muvizedge.patches

import app.reseam.patch.ExternalPatch
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.method
import app.reseam.patch.patch

val allAccessPass = method("allAccessPass") {
    strings("all_access_pass")
    returns(Type.Boolean)
}

val unlockAllAccess = patch(MuvizedgePatchStrings.unlockPremium) {
    description(MuvizedgePatchStrings.unlockPremiumDescription)
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.removePairip"))
    compatibleWith("com.sparkine.muvizedge")

    execute {
        allAccessPass.alwaysReturn(true)
        log.info("Enabled premium check: ${allAccessPass.descriptor}")
    }
}