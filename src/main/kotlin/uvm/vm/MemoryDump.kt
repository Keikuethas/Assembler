package uvm.vm

import uvm.model.Layout

/**
 * Формирование дампа памяти в формате JSON.
 *
 * Дамп содержит диапазон адресов и значения 32-битных слов, начиная
 * с адреса, выровненного вниз по границе слова.
 */
object MemoryDump {

    private const val INDENT = "  "

    /**
     * Формирует JSON с содержимым памяти.
     *
     * @param memory модель памяти.
     * @param range диапазон адресов в байтах.
     * @return текст дампа в формате JSON.
     */
    fun toJson(memory: Memory, range: AddressRange): String {
        val addresses = wordAddresses(memory, range)
        val lines = addresses.map { address -> wordLine(address, memory.readWord(address)) }
        return buildString {
            appendLine("{")
            appendLine("$INDENT\"from\": ${range.from},")
            appendLine("$INDENT\"to\": ${range.to},")
            appendLine("$INDENT\"wordSize\": ${Layout.WORD_BYTES},")
            appendLine("$INDENT\"words\": [")
            appendWords(lines)
            appendLine("$INDENT]")
            appendLine("}")
        }
    }

    private fun StringBuilder.appendWords(lines: List<String>) {
        lines.forEachIndexed { index, line ->
            val separator = if (index == lines.lastIndex) "" else ","
            appendLine("$INDENT$INDENT$line$separator")
        }
    }

    private fun wordLine(address: Int, value: Int): String =
        "{\"address\": $address, \"value\": $value}"

    private fun wordAddresses(memory: Memory, range: AddressRange): List<Int> {
        val start = range.from - range.from % Layout.WORD_BYTES
        val lastWord = minOf(range.to, memory.sizeBytes - Layout.WORD_BYTES)
        return (start..lastWord step Layout.WORD_BYTES).toList()
    }
}
