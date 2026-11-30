package uvm.asm

import java.io.PrintStream
import uvm.model.Command

/**
 * Печать промежуточного представления программы.
 *
 * Формат строки повторяет тест из спецификации УВМ: для каждой команды
 * выводятся имена полей машинного слова и их значения.
 */
object IrPrinter {

    /**
     * Формирует строки промежуточного представления.
     *
     * @param commands команды программы.
     * @return текстовые описания команд в порядке следования.
     */
    fun format(commands: List<Command>): List<String> =
        commands.mapIndexed { index, command -> formatCommand(index + FIRST_INDEX, command) }

    /**
     * Печатает промежуточное представление программы.
     *
     * @param commands команды программы.
     * @param out поток вывода.
     */
    fun print(commands: List<Command>, out: PrintStream) {
        format(commands).forEach(out::println)
    }

    private fun formatCommand(number: Int, command: Command): String =
        "$number: ${command.mnemonic} (${command.fields.joinToString { it.describe() }})"

    private const val FIRST_INDEX = 1
}
