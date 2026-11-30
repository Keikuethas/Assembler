package uvm.cli

import java.io.PrintStream
import java.nio.file.Path
import uvm.asm.Assembler
import uvm.asm.IrPrinter

/**
 * Точка входа ассемблера УВМ.
 *
 * Ассемблер читает программу на языке ассемблера и в тестовом режиме
 * печатает её промежуточное представление.
 */
object AssemblerMain {

    /** Имя параметра с путём к исходному файлу. */
    const val INPUT = "input"

    /** Имя параметра с путём к двоичному файлу результата. */
    const val OUTPUT = "output"

    /** Имя флага тестового режима. */
    const val TEST = "test"

    /** Имя флага вывода справки. */
    const val HELP = "help"

    /** Строка справки по аргументам ассемблера. */
    const val USAGE: String =
        "usage: assembler --input <file.csv> [--output <file.bin>] [--test] [--help]"

    private val VALUED_OPTIONS = setOf(INPUT, OUTPUT)
    private val FLAG_OPTIONS = setOf(TEST, HELP)

    /**
     * Запускает ассемблер.
     *
     * @param args аргументы командной строки.
     */
    @JvmStatic
    fun main(args: Array<String>) = runCli { execute(args, System.out) }

    private fun execute(args: Array<String>, out: PrintStream) {
        val options = ArgumentParser.parse(args, VALUED_OPTIONS, FLAG_OPTIONS)
        if (options.has(HELP)) {
            out.println(USAGE)
            return
        }
        val commands = Assembler().assembleFile(Path.of(options.requireValue(INPUT)))
        if (options.has(TEST)) {
            IrPrinter.print(commands, out)
        }
    }
}
