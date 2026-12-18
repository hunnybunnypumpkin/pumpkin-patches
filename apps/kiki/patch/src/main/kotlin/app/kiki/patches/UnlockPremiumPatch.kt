// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.kiki.patches

import app.reseam.patch.ExternalPatch
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import kiki.patches.ext.premium.bindings.PremiumUnlock

private val entitlementInfoFactories =
    klass("com.revenuecat.purchases.common.EntitlementInfoFactoriesKt")

/** Builds CustomerInfo's entitlement maps from RevenueCat's raw subscriber JSON. */
private val buildEntitlementInfos =
    method("buildEntitlementInfos") {
        inClass(entitlementInfoFactories)
        name("buildEntitlementInfos")
    }

private val entitlementInfosMapper =
    klass("com.revenuecat.purchases.hybridcommon.mappers.EntitlementInfosMapperKt")

/** Maps RevenueCat EntitlementInfos into the hybrid SDK map handed to purchases_flutter. */
private val mapEntitlementInfos =
    method("mapEntitlementInfos") {
        inClass(entitlementInfosMapper)
        name("map")
    }

private val skinActiveVipCheck =
    method("skinActiveVipCheck") {
        strings("pref_keyboard_skin_lock_state", "pref_keyboard_skin_id", "inner-system")
    }

/** Native IME VIP status check used by theme, sticker, voice, and phrase overlays. */
private val nativeVipStatus =
    method("nativeVipStatus") {
        calledBy(skinActiveVipCheck)
        params()
        returns(Type.Boolean)
        calls { name("currentTimeMillis") }
    }


val unlockPremium = patch(KikiPatchStrings.unlockPremium) {
    description(KikiPatchStrings.unlockPremiumDescription)
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.removePairip"))
    compatibleWith("im.wekiki.aikeyboard")

    execute {
        buildEntitlementInfos.before {
            PremiumUnlock.activate(param(0), param(1))
        }
        log.info("Premium: ${buildEntitlementInfos.descriptor} reports the Kiki Keyboard Premium entitlement as active.")

        mapEntitlementInfos.after {
            returnValue(PremiumUnlock.withEntitlement(result))
        }
        log.info("Premium: ${mapEntitlementInfos.descriptor} injects Kiki Keyboard Premium into mapped Flutter entitlements.")

        nativeVipStatus.alwaysReturn(true)
        log.info("Premium: ${nativeVipStatus.descriptor} reports native IME VIP status as active.")
    }
}
