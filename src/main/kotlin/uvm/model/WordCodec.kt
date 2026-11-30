package uvm.model

/**
 * Преобразование машинного слова в байты и обратно.
 *
 * Слово размером [Layout.WORD_BYTES] байт записывается в порядке
 * «младший байт — первым» (little-endian).
 */
object WordCodec {

    /** Число бит в одном байте. */
    const val BYTE_BITS = 8

    /** Маска младшего байта. */
    const val BYTE_MASK = 0xFF

    /**
     * Раскладывает машинное слово на байты.
     *
     * @param word машинное слово.
     * @return байты слова, начиная с младшего.
     */
    fun toBytes(word: Int): ByteArray =
        ByteArray(Layout.WORD_BYTES) { place -> byteOf(word, place) }

    /**
     * Собирает машинное слово из байтов.
     *
     * @param bytes байты слова, начиная с младшего.
     * @return машинное слово.
     */
    fun fromBytes(bytes: ByteArray): Int =
        bytes.take(Layout.WORD_BYTES).foldIndexed(0) { place, word, byte ->
            word or ((byte.toInt() and BYTE_MASK) shl (place * BYTE_BITS))
        }

    private fun byteOf(word: Int, place: Int): Byte = (word ushr (place * BYTE_BITS)).toByte()
}
