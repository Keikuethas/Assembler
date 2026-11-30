package uvm.asm

import uvm.model.Command
import uvm.model.Layout
import uvm.model.WordCodec

/**
 * Формирование машинного кода программы.
 *
 * Команда занимает одно 32-битное слово, которое записывается в файл
 * в порядке «младший байт — первым» (little-endian).
 */
object MachineCode {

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
    fun bytesOf(word: Int): ByteArray = WordCodec.toBytes(word)

    /**
     * Собирает машинное слово из байтов в порядке little-endian.
     *
     * @param bytes байты слова, начиная с младшего.
     * @return машинное слово.
     */
    fun wordOf(bytes: ByteArray): Int = WordCodec.fromBytes(bytes)

    private fun writeWord(code: ByteArray, commandIndex: Int, word: Int) {
        WordCodec.toBytes(word).copyInto(code, commandIndex * Layout.WORD_BYTES)
    }
}
