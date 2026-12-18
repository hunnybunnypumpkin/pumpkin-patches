// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.mega.patches

import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import mega.patches.ext.linkexit.bindings.MegaLinkExit

private val megaActivity = klass("Lmega/privacy/android/app/appstate/MegaActivity;")

private val megaActivityOnCreate = method("megaActivityOnCreate") {
    inClass(megaActivity)
    name("onCreate")
}

private val megaActivityOnNewIntent = method("megaActivityOnNewIntent") {
    inClass(megaActivity)
    name("onNewIntent")
}

private val openLinkForward = method("openLinkForward") {
    inClass(klass("Lmega/privacy/android/app/presentation/openlink/OpenLinkActivity;"))
    strings("deepLinks")
}

private val pendingBackStackLog = method("pendingBackStackLog") {
    strings("Pending backstack :: ")
}

private const val PENDING_BACK_STACK_TYPE =
    "Lmega/privacy/android/app/appstate/content/navigation/PendingBackStack;"

val exitOnLinkBack = patch(MegaPatchStrings.exitOnLinkBack) {
    description(MegaPatchStrings.exitOnLinkBackDescription)
    compatibleWith("mega.privacy.android.app")

    execute {
        openLinkForward.before {
            MegaLinkExit.onOpenLink()
        }
        log.info("Hooked OpenLinkActivity link forward in ${openLinkForward.descriptor}")

        megaActivityOnCreate.before {
            MegaLinkExit.onMegaActivityIntent(thisObject)
        }
        log.info("Hooked link intent tracking in ${megaActivityOnCreate.descriptor}")

        megaActivityOnNewIntent.after {
            MegaLinkExit.onMegaActivityIntent(thisObject)
        }
        log.info("Hooked link intent tracking in ${megaActivityOnNewIntent.descriptor}")

        pendingBackStackLog.after {
            MegaLinkExit.onBackStackChanged(thisObject.fieldOfType(PENDING_BACK_STACK_TYPE))
        }
        log.info("Hooked backstack exit check in ${pendingBackStackLog.descriptor}")
    }
}
