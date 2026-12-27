// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.digilocker.patches

import app.reseam.patch.alwaysReturn
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.Type

private val securityGateHandler = method("securityGateHandler") {
    strings("Rooted device detected", "Frida instrumentation detected")
}

private val talsecThreatHandler = method("talsecThreatHandler") {
    params("Lin/gov/digilocker/security/TalsecSecurityManager\$SecurityThreat;")
    returns(Type.Void)
}

val bypassSecurityChecks = patch(DigiLockerPatchStrings.bypassSecurityChecks) {
    description(DigiLockerPatchStrings.bypassSecurityChecksDescription)
    compatibleWith("com.digilocker.android")

    execute {
        securityGateHandler.alwaysReturn()
        log.info("Disabled BaseActivity security gate and dialogs: ${securityGateHandler.descriptor} returns early")

        talsecThreatHandler.alwaysReturn()
        log.info("Disabled Talsec threat handler: ${talsecThreatHandler.descriptor} returns early")
    }
}
