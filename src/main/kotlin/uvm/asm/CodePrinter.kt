package uvm.asm

import java.io.PrintStream
import uvm.model.Layout

/**
 * Печать машинного кода программы в байтовом формате.
 *
 * Формат строки совпадает с тестом из спецификации УВМ:
 * `0xF1, 0x1D, 0x00, 0x00`.
 */
object CodePrinter {

    private const val HEX_FORMAT = "0x%02X"

    /**
     * Печатает машинный код, по одной команде в строке.
     *
     * @param code машинный код программы.
     * @param out поток вывода.
     */
    fun print(code: ByteArray, out: PrintStream) {
        val words = code.size / Layout.WORD_BYTES
        for (index in 0 until words) {
            out.println("${index + 1}: ${formatWord(code, index * Layout.WORD_BYTES)}")
        }
    }

    private fun formatWord(code: ByteArray, offset: Int): String =
        (0 until Layout.WORD_BYTES).joinToString(separator = ", ") { place ->
            formatByte(code[offset + place])
        }

    private fun formatByte(value: Byte): String = String.format(HEX_FORMAT, value.toInt() and MASK)

    private const val MASK = 0xFF
}
