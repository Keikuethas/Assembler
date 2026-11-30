package uvm.asm

import uvm.model.Command
import uvm.model.LoadConstCommand
import uvm.model.LoadMemCommand
import uvm.model.NegCommand
import uvm.model.StoreMemCommand

/**
 * Разбор программы на языке ассемблера УВМ.
 *
 * Каждая значащая строка текста — запись формата CSV: мнемоника команды
 * и, при необходимости, её операнд. Пустые строки и строки, начинающиеся
 * с [AssemblyFormat.COMMENT_PREFIX], пропускаются.
 */
class SourceParser {

    /**
     * Разбирает текст программы.
     *
     * @param text исходный текст в формате CSV.
     * @param sourceName имя источника для сообщений об ошибках.
     * @return команды в порядке их объявления в исходном тексте.
     * @throws uvm.model.UvmException если строка не является корректной командой.
     */
    fun parse(text: String, sourceName: String = DEFAULT_SOURCE): List<Command> =
        text.lineSequence()
            .mapIndexedNotNull { index, line -> parseLine(line, index + 1, sourceName) }
            .toList()

    private fun parseLine(line: String, number: Int, sourceName: String): Command? {
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed.startsWith(AssemblyFormat.COMMENT_PREFIX)) {
            return null
        }
        val cells = trimmed.split(AssemblyFormat.FIELD_SEPARATOR)
        return buildCommand(cells, SourcePosition(sourceName, number))
    }

    private fun buildCommand(cells: List<String>, position: SourcePosition): Command {
        val mnemonic = cells.first().trim().lowercase()
        val operand = cells.getOrNull(AssemblyFormat.OPERAND_INDEX)?.trim().orEmpty()
        return when (mnemonic) {
            LoadConstCommand.MNEMONIC -> LoadConstCommand(parseNumber(operand, position))
            LoadMemCommand.MNEMONIC -> LoadMemCommand(parseNumber(operand, position))
            StoreMemCommand.MNEMONIC -> StoreMemCommand(parseNumber(operand, position))
            NegCommand.MNEMONIC -> buildNeg(operand, position)
            else -> throw position.fail("unknown command '$mnemonic'")
        }
    }

    private fun buildNeg(operand: String, position: SourcePosition): Command {
        if (operand.isNotEmpty()) {
            throw position.fail("command '${NegCommand.MNEMONIC}' takes no operand")
        }
        return NegCommand
    }

    private fun parseNumber(text: String, position: SourcePosition): Int {
        if (text.isEmpty()) {
            throw position.fail("operand is required")
        }
        val isHex = text.startsWith(AssemblyFormat.HEX_PREFIX)
        val digits = if (isHex) text.substring(AssemblyFormat.HEX_PREFIX.length) else text
        val radix = if (isHex) AssemblyFormat.HEX_RADIX else AssemblyFormat.DECIMAL_RADIX
        val value = digits.toLongOrNull(radix)
            ?: throw position.fail("operand is not a number: $text")
        return checkOperand(value, position)
    }

    private fun checkOperand(value: Long, position: SourcePosition): Int {
        val tooBig = value > Int.MAX_VALUE
        if (value < AssemblyFormat.MIN_OPERAND || tooBig) {
            throw position.fail("operand must be a non-negative 32-bit value: $value")
        }
        return value.toInt()
    }

    private companion object {

        /** Имя источника, если он не указан. */
        const val DEFAULT_SOURCE = "<input>"
    }
}
