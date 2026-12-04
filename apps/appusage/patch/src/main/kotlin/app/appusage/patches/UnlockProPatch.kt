// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.appusage.patches

import app.reseam.patch.ExternalPatch
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.dex.Opcode
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point

private val updateLicenseState = method("updateLicenseState") {
    strings("RequestToUpdatePurchasedProLicenseFlag")
    params(Type.Context, Type.List)
    returns(Type.Void)
}

// 1. Force entitlement on the no-purchase branch: if-eqz -> move -> goto -> move p1, v3
private val noPurchaseMove = updateLicenseState.point("noPurchaseMove") {
    opcode(Opcode.IF_EQZ)
    then { opcode(Opcode.MOVE) }
    then { opcode(Opcode.GOTO) }
    then { opcode(Opcode.MOVE) }
}

// 2. Bypass skip gate: move-result after virtual (Context) -> Boolean call
private val skipGateResult = updateLicenseState.point("skipGateResult") {
    invokeVirtual {
        params(Type.Context)
        returns(Type.Boolean)
    }
    then { resultOf(Type.Boolean) }
}

val forceProLicense = patch(AppUsagePatchStrings.forceProLicense) {
    description(AppUsagePatchStrings.forceProLicenseDescription)
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.removePairip"))
    dependsOn(ExternalPatch("reseam-patches", "app.reseam.patches.universal.spoofSignature"))
    compatibleWith("com.a0soft.gphone.uninstaller")

    execute {
        noPurchaseMove
            .captureAs("entitled", Type.Boolean)
            .after { capture("entitled").assign(bool(true)) }

        skipGateResult
            .captureAs("skipGate")
            .after { capture("skipGate").assign(bool(false)) }

        log.info("Forced PRO license entitlement in ${updateLicenseState.descriptor}")
    }
}