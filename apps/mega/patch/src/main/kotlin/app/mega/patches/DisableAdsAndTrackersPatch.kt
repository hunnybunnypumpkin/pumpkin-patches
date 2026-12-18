// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.mega.patches

import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.shared.platform.bindings.Platform

private val googleAdsManagerFetchAdRequest = method("googleAdsManagerFetchAdRequest") {
    strings("Fetching AdRequest")
}

private val createAdRequestMethods = methods("createAdRequestMethods") {
    strings("Checking if a new AdRequest is needed", "Creating new AdRequest")
}

private val adsViewModelScheduleRefresh = method("adsViewModelScheduleRefresh") {
    inClass(klass("Lmega/privacy/android/shared/ads/advertisements/AdsViewModel;"))
    params()
    returns(Type.Void)
    calls { owner("Landroidx/lifecycle/ViewModelKt;") }
}

private val adConsentWrapperRefresh = method("adConsentWrapperRefresh") {
    inClass(klass("Lmega/privacy/android/app/consent/AdConsentWrapper;"))
    params()
    returns(Type.Void)
}

private val megaEventSender = method("megaEventSender") {
    inClass(klass("Lmega/privacy/android/analytics/EventSenderImpl;"))
    params(Type.Int, "java.lang.String", "java.lang.String")
}

private val megaAnalyticsTracker = method("megaAnalyticsTracker") {
    inClass(klass("Lmega/privacy/mobile/analytics/event/tracking/Tracker;"))
    params("mega.privacy.mobile.analytics.core.event.identifier.EventIdentifier")
}

private val firebaseCrashReporter = method("firebaseCrashReporter") {
    inClass(klass("Lmega/privacy/android/app/monitoring/FirebaseCrashReporter;"))
    params("java.lang.Throwable")
}

private val crashlyticsSetCollectionEnabled = method("crashlyticsSetCollectionEnabled") {
    inClass(klass("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"))
    name("setCrashlyticsCollectionEnabled")
    params(Type.Boolean)
}

private val crashlyticsIsCollectionEnabled = method("crashlyticsIsCollectionEnabled") {
    inClass(klass("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"))
    name("isCrashlyticsCollectionEnabled")
}

private val crashlyticsRecordException = method("crashlyticsRecordException") {
    inClass(klass("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"))
    name("recordException")
    params("java.lang.Throwable")
}

private val crashlyticsSendUnsentReports = method("crashlyticsSendUnsentReports") {
    inClass(klass("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"))
    name("sendUnsentReports")
}

private val updateReportersMethod = method("updateReportersMethod") {
    strings("Firebase Performance is permanently disabled")
}

private val measurementSetCollectionEnabled = method("measurementSetCollectionEnabled") {
    calledBy(updateReportersMethod)
    params("java.lang.Boolean")
    returns(Type.Void)
}

private val mobileAdsInitialize = methods("mobileAdsInitialize") {
    inClass(klass("Lcom/google/android/libraries/ads/mobile/sdk/MobileAds\$Companion;"))
    name("initialize")
}

private val crashlyticsDataCollectionEnabled = method("crashlyticsDataCollectionEnabled") {
    strings("Crashlytics automatic data collection ")
    returns(Type.Boolean)
}

val disableAdsAndTrackers = patch(MegaPatchStrings.disableAdsAndTrackers) {
    description(MegaPatchStrings.disableAdsAndTrackersDescription)
    compatibleWith("mega.privacy.android.app")

    execute {
        googleAdsManagerFetchAdRequest.alwaysReturn()
        log.info("Disabled GoogleAdsManager ad fetch: ${googleAdsManagerFetchAdRequest.descriptor} returns early")

        createAdRequestMethods.forEach {
            alwaysReturn()
            log.info("Disabled AdRequest creation: ${descriptor} returns early")
        }

        adsViewModelScheduleRefresh.alwaysReturn()
        log.info("Disabled AdsViewModel refresh scheduler: ${adsViewModelScheduleRefresh.descriptor} returns early")

        adConsentWrapperRefresh.alwaysReturn()
        log.info("Disabled UMP ad consent refresh: ${adConsentWrapperRefresh.descriptor} returns early")

        megaEventSender.alwaysReturn()
        log.info("Disabled MEGA event sender: ${megaEventSender.descriptor} returns early")

        megaAnalyticsTracker.alwaysReturn()
        log.info("Disabled MEGA analytics tracker: ${megaAnalyticsTracker.descriptor} returns early")

        firebaseCrashReporter.alwaysReturn()
        log.info("Disabled FirebaseCrashReporter: ${firebaseCrashReporter.descriptor} returns early")

        crashlyticsSetCollectionEnabled.before {
            param(0).assign(bool(false))
        }
        log.info("Forced Crashlytics collection disabled in ${crashlyticsSetCollectionEnabled.descriptor}")

        crashlyticsIsCollectionEnabled.alwaysReturn(false)
        log.info("Forced Crashlytics isCrashlyticsCollectionEnabled to false: ${crashlyticsIsCollectionEnabled.descriptor}")

        crashlyticsRecordException.alwaysReturn()
        log.info("Disabled Crashlytics recordException: ${crashlyticsRecordException.descriptor} returns early")

        crashlyticsSendUnsentReports.alwaysReturn()
        log.info("Disabled Crashlytics sendUnsentReports: ${crashlyticsSendUnsentReports.descriptor} returns early")

        measurementSetCollectionEnabled.before {
            param(0).assign(Platform.boxedFalse())
        }
        log.info("Forced Firebase Analytics collection disabled in ${measurementSetCollectionEnabled.descriptor}")

        mobileAdsInitialize.forEach {
            alwaysReturn()
            log.info("Disabled MobileAds SDK initialization: ${descriptor} returns early")
        }

        crashlyticsDataCollectionEnabled.alwaysReturn(false)
        log.info("Disabled Crashlytics/Sessions automatic data collection: ${crashlyticsDataCollectionEnabled.descriptor} returns false")
    }
}
