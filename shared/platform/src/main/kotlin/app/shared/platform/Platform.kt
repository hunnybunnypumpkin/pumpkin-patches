// SPDX-License-Identifier: AGPL-3.0-or-later
@file:JvmName("Platform")
@file:Suppress("unused")

package app.shared.platform

import app.reseam.runtime.Export

/** A new empty `java.util.HashMap` for app callbacks that expect one. */
@Export
fun newHashMap(): HashMap<Any?, Any?> = HashMap()

/** Boxed `java.lang.Boolean.FALSE` for app hooks expecting a `Boolean` object. */
@Export
fun boxedFalse(): Boolean? = false
