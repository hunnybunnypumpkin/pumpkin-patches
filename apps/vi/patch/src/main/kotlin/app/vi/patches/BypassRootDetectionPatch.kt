// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.vi.patches

import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.className
import app.reseam.patch.descriptor
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch

private val originalApplication = klass("originalApplication") {
    extends(Type.Application)
    implements("com.facebook.react.ReactApplication")
}

private val protectionLoader = method("protectionLoader") {
    strings("cachehandler")
}

private val protectionStartup = method("protectionStartup") {
    name("attachBaseContext")
    calls(protectionLoader)
}

private val rootBeerClass = klass("com.scottyab.rootbeer.RootBeer")

private val rootBeerIsRooted = method("rootBeerIsRooted") {
    inClass(rootBeerClass)
    name("isRooted")
    returns(Type.Boolean)
}

private val jusPayClass = klass("com.mventus.selfcare.activity.juspay.JusPay")

private val jusPayIsRooted = method("jusPayIsRooted") {
    inClass(jusPayClass)
    name("isRooted")
    returns(Type.Boolean)
}

private val jusPaySessionInfoClass = klass("in.juspay.hypersdk.data.SessionInfo")

private val jusPaySessionInfoIsRooted = method("jusPaySessionInfoIsRooted") {
    inClass(jusPaySessionInfoClass)
    name("isRooted")
    returns(Type.Boolean)
}

val bypassRootDetection = patch(ViPatchStrings.bypassRootDetection) {
    description(ViPatchStrings.bypassRootDetectionDescription)
    compatibleWith("com.mventus.selfcare.activity")

    execute {
        val wrapper = manifest.applicationClass ?: error("App has no Application class")
        if (protectionStartup.owner != descriptor(wrapper))
            error("App's Application does not match the known protection wrapper")

        val application = className(originalApplication.descriptor)
        manifest.setAttributeString("application", "name", application)
        log.info("Replaced application class: ${protectionStartup.descriptor} bypassed by starting $application directly")

        rootBeerIsRooted.alwaysReturn(false)
        log.info("Bypassed RootBeer check: ${rootBeerIsRooted.descriptor} returns false")

        jusPayIsRooted.alwaysReturn(false)
        log.info("Bypassed JusPay root check: ${jusPayIsRooted.descriptor} returns false")

        jusPaySessionInfoIsRooted.alwaysReturn(false)
        log.info("Bypassed JusPay SessionInfo root check: ${jusPaySessionInfoIsRooted.descriptor} returns false")
    }
}
