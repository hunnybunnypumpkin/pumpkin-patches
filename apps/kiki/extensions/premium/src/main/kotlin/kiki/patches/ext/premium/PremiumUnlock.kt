// SPDX-License-Identifier: AGPL-3.0-or-later
@file:JvmName("PremiumUnlock")
@file:Suppress("unused")

package kiki.patches.ext.premium

import android.util.Log
import app.reseam.runtime.Export
import org.json.JSONObject

private const val TAG = "KikiPremium"
private const val ENTITLEMENT_ID = "Kiki Keyboard Premium"
private const val PRODUCT_ID = "kiki_premium_yearly_4999"
private const val PRODUCT_PLAN_ID = "yearly-premium-4999"
private const val EXPIRES_AT = "2099-12-31T00:00:00Z"
private const val EXPIRES_MILLIS = 4070908800000L
private const val PURCHASE_DATE = "2026-01-01T00:00:00Z"
private const val PURCHASE_MILLIS = 1767225600000L

/**
 * Adds the active premium subscription to RevenueCat's raw customer JSON before it is turned into
 * `EntitlementInfos`, so the Dart `ProStatusController` sees the entitlement as purchased.
 */
@Export
fun activate(entitlements: JSONObject?, subscriptions: JSONObject?) {
    if (entitlements == null || subscriptions == null) return
    try {
        subscriptions.put(
            PRODUCT_ID,
            JSONObject()
                .put("expires_date", EXPIRES_AT)
                .put("original_purchase_date", PURCHASE_DATE)
                .put("purchase_date", PURCHASE_DATE)
                .put("store", "play_store")
                .put("is_sandbox", false)
                .put("period_type", "normal")
                .put("ownership_type", "PURCHASED"),
        )
        entitlements.put(
            ENTITLEMENT_ID,
            JSONObject()
                .put("expires_date", EXPIRES_AT)
                .put("purchase_date", PURCHASE_DATE)
                .put("product_identifier", PRODUCT_ID)
                .put("product_plan_identifier", PRODUCT_PLAN_ID),
        )
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to inject the premium entitlement", t)
    }
}

/**
 * Adds the active premium entitlement to both `active` and `all` maps returned by RevenueCat's
 * hybrid SDK mapper so cached/offline `getCustomerInfo()` calls unlock premium without Restore.
 */
@Export
fun withEntitlement(entitlements: Map<String, Any?>?): Map<String, Any?> {
    val result = HashMap(entitlements.orEmpty())
    val entitlement =
        hashMapOf<String, Any?>(
            "identifier" to ENTITLEMENT_ID,
            "isActive" to true,
            "willRenew" to true,
            "periodType" to "NORMAL",
            "latestPurchaseDateMillis" to PURCHASE_MILLIS,
            "latestPurchaseDate" to PURCHASE_DATE,
            "originalPurchaseDateMillis" to PURCHASE_MILLIS,
            "originalPurchaseDate" to PURCHASE_DATE,
            "expirationDateMillis" to EXPIRES_MILLIS,
            "expirationDate" to EXPIRES_AT,
            "store" to "PLAY_STORE",
            "productIdentifier" to PRODUCT_ID,
            "productPlanIdentifier" to PRODUCT_PLAN_ID,
            "isSandbox" to false,
            "unsubscribeDetectedAt" to null,
            "unsubscribeDetectedAtMillis" to null,
            "billingIssueDetectedAt" to null,
            "billingIssueDetectedAtMillis" to null,
            "ownershipType" to "PURCHASED",
            "verification" to "VERIFIED",
        )
    for (key in listOf("active", "all")) {
        @Suppress("UNCHECKED_CAST")
        val existing = result[key] as? Map<String, Any?>
        result[key] = HashMap(existing.orEmpty()).apply { put(ENTITLEMENT_ID, entitlement) }
    }
    result["verification"] = "VERIFIED"
    return result
}
