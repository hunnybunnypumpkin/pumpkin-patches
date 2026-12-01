// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.cricbuzz.patches

import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.method
import app.reseam.patch.patch

private val userState = method ("userState"){
    strings("key.user.state", "NA", "userState: ")
    returns(Type.Boolean)
    first()
}

val activeSubscription = patch(CricbuzzPatchStrings.unlockPremium) {
    description(CricbuzzPatchStrings.unlockPremiumDescription)
    compatibleWith("com.cricbuzz.android")

    execute {
        userState.alwaysReturn(true)
        log.info("Enabled premium check: ${userState.descriptor}")
    }
}