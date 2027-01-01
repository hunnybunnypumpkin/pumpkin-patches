// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.shared.native

import app.reseam.patch.FileScope

const val ARM64_LIBAPP_PATH = "lib/arm64-v8a/libapp.so"

/** A verified byte-level replacement at a fixed file offset. */
class BytePatch(val offset: Int, val expected: ByteArray, val replacement: ByteArray) {
    init {
        require(offset >= 0) { "Negative offset: $offset" }
        require(expected.size == replacement.size) {
            "Size mismatch at 0x${offset.toString(16)}: expected ${expected.size} bytes, replacement ${replacement.size} bytes"
        }
    }
}

/** Bytes written at [at] bytes from the start of a [PatternPatch] anchor. */
class ByteChange(val at: Int, val replacement: ByteArray) {
    init {
        require(at >= 0) { "Negative change offset: $at" }
    }
}

/**
 * A unique byte-pattern window to locate in a native library, paired with relative [changes].
 * Patching fails if [anchor] does not occur exactly once.
 */
class PatternPatch(val description: String, val anchor: ByteArray, val changes: List<ByteChange>) {
    init {
        require(anchor.isNotEmpty()) { "Empty anchor for '$description'" }
        require(changes.isNotEmpty()) { "No changes for '$description'" }
    }
}

/** Builds a [BytePatch] from space-separated hex strings (e.g. `"FD 79 BF A9"`). */
fun bytePatch(offset: Int, expectedHex: String, replacementHex: String): BytePatch =
    BytePatch(offset, parseHex(expectedHex), parseHex(replacementHex))

/** Builds a [ByteChange] from a space-separated hex string. */
fun byteChange(at: Int, replacementHex: String): ByteChange =
    ByteChange(at, parseHex(replacementHex))

/** Builds a [PatternPatch] from a space-separated hex anchor and relative [changes]. */
fun patternPatch(description: String, anchorHex: String, vararg changes: ByteChange): PatternPatch =
    PatternPatch(description, parseHex(anchorHex), changes.toList())

/** Finds the [FileScope] (base or split) containing [path], or returns null. */
fun FileScope.findComponentWithFile(path: String): FileScope? {
    if (read(path) != null) return this
    return components().asSequence().map(::component).firstOrNull { it.read(path) != null }
}

/** Verifies and applies [patches] to [path] in base or split APKs, writing it back uncompressed. */
fun FileScope.patchNativeLib(path: String, patches: List<BytePatch>) {
    val scope = findComponentWithFile(path) ?: error("$path not found in APK or splits")
    val bytes = scope.read(path) ?: error("Failed to read $path")

    for (patch in patches) {
        val end = patch.offset + patch.expected.size
        if (end > bytes.size) {
            error("$path offset 0x${patch.offset.toString(16)} out of bounds (size ${bytes.size})")
        }
        val actual = bytes.copyOfRange(patch.offset, end)
        if (!actual.contentEquals(patch.expected)) {
            error(
                "$path mismatch at 0x${patch.offset.toString(16)}: " +
                    "expected ${formatHex(patch.expected)}, got ${formatHex(actual)}"
            )
        }
        patch.replacement.copyInto(bytes, patch.offset)
    }

    scope.writeStored(path, bytes)
}

/** Vararg overload of [patchNativeLib]. */
fun FileScope.patchNativeLib(path: String, vararg patches: BytePatch) =
    patchNativeLib(path, patches.toList())

/** Verifies and applies [patches] to `lib/arm64-v8a/libapp.so`. */
fun FileScope.patchLibApp(vararg patches: BytePatch) =
    patchNativeLib(ARM64_LIBAPP_PATH, patches.toList())

/**
 * Locates each unique [PatternPatch.anchor] in [path], applies its relative changes, and writes
 * the modified library back uncompressed. Works on both single and split APKs.
 */
fun FileScope.patchNativeLibPatterns(path: String, patches: List<PatternPatch>) {
    val scope = findComponentWithFile(path) ?: error("$path not found in APK or splits")
    val bytes = scope.read(path) ?: error("Failed to read $path")

    for (patch in patches) {
        val start = bytes.uniqueOffset(patch.anchor, patch.description, path)
        for (change in patch.changes) {
            val writeAt = start + change.at
            if (writeAt + change.replacement.size > bytes.size) {
                error("$path change for '${patch.description}' at 0x${writeAt.toString(16)} out of bounds")
            }
            change.replacement.copyInto(bytes, writeAt)
        }
    }

    scope.writeStored(path, bytes)
}

/** Vararg overload of [patchNativeLibPatterns]. */
fun FileScope.patchNativeLibPatterns(path: String, vararg patches: PatternPatch) =
    patchNativeLibPatterns(path, patches.toList())

/** Locates and applies [patches] to `lib/arm64-v8a/libapp.so`. */
fun FileScope.patchLibAppPatterns(vararg patches: PatternPatch) =
    patchNativeLibPatterns(ARM64_LIBAPP_PATH, patches.toList())

private fun ByteArray.uniqueOffset(pattern: ByteArray, description: String, path: String): Int {
    val last = size - pattern.size
    var match = -1
    var start = 0
    while (start <= last) {
        var matched = true
        for (i in pattern.indices) {
            if (this[start + i] != pattern[i]) {
                matched = false
                break
            }
        }
        if (matched) {
            if (match != -1) {
                error("$path pattern for '$description' (${formatHex(pattern)}) matched more than once")
            }
            match = start
        }
        start++
    }
    if (match == -1) {
        error("$path pattern for '$description' (${formatHex(pattern)}) not found")
    }
    return match
}

private fun parseHex(hex: String): ByteArray {
    val clean = hex.filterNot(Char::isWhitespace)
    require(clean.length % 2 == 0) { "Odd hex length: '$hex'" }
    return ByteArray(clean.length / 2) { i ->
        clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
    }
}

private fun formatHex(bytes: ByteArray): String =
    bytes.joinToString(" ") { "%02X".format(it) }
