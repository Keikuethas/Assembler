package uvm.asm

import uvm.model.Command
import uvm.model.Layout

/**
 * Формирование машинного кода программы.
 *
 * Команда занимает одно 32-битное слово, которое записывается в файл
 * в порядке «младший байт — первым» (little-endian).
 */
object MachineCode {

    private const val BYTE_BITS = 8
    private const val BYTE_MASK = 0xFF

    /**
     * Кодирует команды в последовательность байт.
     *
     * @param commands команды программы в порядке исполнения.
     * @return машинный код программы.
     */
    fun encode(commands: List<Command>): ByteArray {
        val code = ByteArray(commands.size * Layout.WORD_BYTES)
        commands.forEachIndexed { index, command -> writeWord(code, index, command.encode()) }
        return code
    }

    /**
     * Формирует байты одного машинного слова в порядке little-endian.
     *
     * @param word машинное слово команды.
     * @return четыре байта слова.
     */
    fun bytesOf(word: Int): ByteArray = ByteArray(Layout.WORD_BYTES) { place -> byteOf(word, place) }

    /**
     * Собирает машинное слово из байтов в порядке little-endian.
     *
     * @param bytes байты слова, начиная с младшего.
     * @return машинное слово.
     */
    fun wordOf(bytes: ByteArray): Int =
        bytes.take(Layout.WORD_BYTES)
            .foldIndexed(0) { place, word, byte -> word or ((byte.toInt() and BYTE_MASK) shl (place * BYTE_BITS)) }

    private fun writeWord(code: ByteArray, commandIndex: Int, word: Int) {
        val offset = commandIndex * Layout.WORD_BYTES
        for (place in 0 until Layout.WORD_BYTES) {
            code[offset + place] = byteOf(word, place)
        }
    }

    private fun byteOf(word: Int, place: Int): Byte = (word ushr (place * BYTE_BITS)).toByte()
}
