package app.aaps.implementation.remotekeys

import org.tukaani.xz.XZInputStream
import java.io.ByteArrayInputStream
import java.io.IOException

internal actual fun xzDecompress(input: ByteArray, maxBytes: Int): ByteArray {
    val unpacked = try {
        XZInputStream(ByteArrayInputStream(input)).use { it.readBytes() }
    } catch (e: IOException) {
        // XZ for Java reports a bad header, a broken check and a cut off file all as an IOException.
        throw XzDecodeException(e.message ?: "not a valid xz file")
    }
    return unpacked.checkUnpackedSize(maxBytes)
}
