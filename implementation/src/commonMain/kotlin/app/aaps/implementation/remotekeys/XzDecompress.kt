package app.aaps.implementation.remotekeys

/**
 * Unpacks an `.xz` file.
 *
 * Android and the desktop use the XZ for Java library, iOS uses Foundation's LZMA, the same call
 * LibreLoop uses for the same files.
 *
 * **Known limitation:** the whole file is unpacked before [maxBytes] is checked. A file that unpacks
 * to a very large size (an "xz bomb") would use that much memory first, and could crash the app. The
 * hash of the source cannot help here, because it can only be checked after unpacking. We accept this
 * on purpose: the real key files are a few hundred bytes, they come from Arweave, where a transaction
 * id always names the same content, and LibreLoop does not guard against it either. If a source ever
 * comes from a less trusted place, this is the spot to add a guard, for example by reading the size
 * the file declares in its index before unpacking.
 *
 * @throws XzDecodeException when the input is not a valid `.xz` file, or when it unpacks to more
 *   than [maxBytes] bytes.
 */
internal expect fun xzDecompress(input: ByteArray, maxBytes: Int): ByteArray

/**
 * [xzDecompress] could not give a result.
 *
 * @property tooLarge true when the file could be read but unpacks to more than the limit.
 */
internal class XzDecodeException(message: String, val tooLarge: Boolean = false) : Exception(message)

/** The check both platforms do after unpacking. */
internal fun ByteArray.checkUnpackedSize(maxBytes: Int): ByteArray {
    if (size > maxBytes) throw XzDecodeException("the file unpacks to $size bytes, more than $maxBytes", tooLarge = true)
    return this
}
