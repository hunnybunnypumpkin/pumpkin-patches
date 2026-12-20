// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.kiki.patches

import app.reseam.patch.ExternalPatch
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.shared.platform.bindings.Platform

private val appsFlyerImpl = klass("appsFlyerImpl") {
    custom { superclass == "Lcom/appsflyer/AppsFlyerLib;" }
}

private val appsFlyerBlockedNames = setOf(
    "start",
    "logEvent",
    "logSession",
    "logAdRevenue",
    "logLocation",
    "sendInAppPurchaseData",
    "sendPurchaseData",
)

private val appsFlyerTrackingMethods = methods("appsFlyerTrackingMethods") {
    inClass(appsFlyerImpl)
    custom { name in appsFlyerBlockedNames }
}

private val appsFlyerIsStopped = method("appsFlyerIsStopped") {
    inClass(appsFlyerImpl)
    name("isStopped")
}

private val measurementInit = method("measurementInit") {
    strings("FA", "google_app_id")
    params("android.content.Context", "java.lang.String", "java.lang.String", "java.lang.String", "android.os.Bundle")
}

internal val measurementEnqueue = method("measurementEnqueue") {
    inClass(klass(measurementInit.owner))
    calls { name("execute") }
    returns(Type.Void)
}

private val crashlyticsRecordException = method("crashlyticsRecordException") {
    strings("A null value was passed to recordException. Ignoring.")
}

private val crashlyticsSetCollectionEnabled = method("crashlyticsSetCollectionEnabled") {
    inClass(klass(crashlyticsRecordException.owner))
    params("java.lang.Boolean")
    returns(Type.Void)
}

private val crashlyticsCoreSetCollectionEnabled = method("crashlyticsCoreSetCollectionEnabled") {
    calledBy(crashlyticsSetCollectionEnabled)
    params("java.lang.Boolean")
    returns(Type.Void)
}

private val dataCollectionArbiterSetEnabled = method("dataCollectionArbiterSetEnabled") {
    calledBy(crashlyticsCoreSetCollectionEnabled)
    params("java.lang.Boolean")
    returns(Type.Void)
}

private val dataCollectionArbiterIsEnabled = method("dataCollectionArbiterIsEnabled") {
    inClass(klass(dataCollectionArbiterSetEnabled.owner))
    params()
    returns(Type.Boolean)
    calls { name("booleanValue") }
}

private val facebookInitProviderOnCreate = method("facebookInitProviderOnCreate") {
    inClass(klass("Lcom/facebook/internal/FacebookInitProvider;"))
    name("onCreate")
}

private val facebookSdkAutoInit = method("facebookSdkAutoInit") {
    calledBy(facebookInitProviderOnCreate)
    params("android.content.Context")
    returns(Type.Void)
}

val disableTelemetry = patch(KikiPatchStrings.disableTelemetry) {
    description(KikiPatchStrings.disableTelemetryDescription)
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.removePairip"))
    compatibleWith("im.wekiki.aikeyboard")

    execute {
        appsFlyerTrackingMethods.forEach {
            alwaysReturn()
            log.info("Disabled AppsFlyer tracking: $descriptor returns early")
        }

        appsFlyerIsStopped.alwaysReturn(true)
        log.info("Forced AppsFlyer isStopped to true: ${appsFlyerIsStopped.descriptor}")

        measurementEnqueue.alwaysReturn()
        log.info("Disabled Google App Measurement task queue: ${measurementEnqueue.descriptor} returns early")

        crashlyticsRecordException.alwaysReturn()
        log.info("Disabled Crashlytics recordException: ${crashlyticsRecordException.descriptor} returns early")

        crashlyticsSetCollectionEnabled.before {
            param(0).assign(Platform.boxedFalse())
        }
        log.info("Forced Crashlytics collection disabled in ${crashlyticsSetCollectionEnabled.descriptor}")

        dataCollectionArbiterIsEnabled.alwaysReturn(false)
        log.info("Disabled Crashlytics/Sessions automatic data collection: ${dataCollectionArbiterIsEnabled.descriptor} returns false")

        facebookSdkAutoInit.alwaysReturn()
        log.info("Disabled Facebook SDK auto-init: ${facebookSdkAutoInit.descriptor} returns early")

        facebookInitProviderOnCreate.alwaysReturn(false)
        log.info("Disabled FacebookInitProvider: ${facebookInitProviderOnCreate.descriptor} returns false")
    }
}
