package eu.demo.abrastore.core.picture.domain

/** Decoded image of a store card (JPEG/PNG/GIF bytes). */
class StoreImage(
    val id: String,
    val bytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean =
        other is StoreImage && other.id == id && other.bytes.contentEquals(bytes)

    override fun hashCode(): Int = 31 * id.hashCode() + bytes.contentHashCode()

    override fun toString(): String = "StoreImage(id=$id, size=${bytes.size})"
}
