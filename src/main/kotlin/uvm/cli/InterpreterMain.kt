package uvm.cli

import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import uvm.vm.AddressRange
import uvm.vm.CommandListener
import uvm.vm.Machine
import uvm.vm.MemoryDump

/**
 * Точка входа интерпретатора УВМ.
 *
 * Интерпретатор исполняет двоичный файл с машинным кодом и сохраняет
 * содержимое памяти в JSON-файл.
 */
object InterpreterMain {

    /** Имя параметра с путём к двоичному файлу программы. */
    const val INPUT = "input"

    /** Имя параметра с путём к файлу дампа памяти. */
    const val OUTPUT = "output"

    /** Имя параметра с диапазоном адресов дампа. */
    const val RANGE = "range"

    /** Имя флага трассировки исполнения. */
    const val TRACE = "trace"

    /** Имя флага вывода справки. */
    const val HELP = "help"

    /** Диапазон адресов дампа по умолчанию. */
    const val DEFAULT_RANGE = "0:1024"

    /** Строка справки по аргументам интерпретатора. */
    const val USAGE: String =
        "usage: interpreter --input <file.bin> --output <dump.json> " +
            "[--range <from:to>] [--trace] [--help]"

    private val VALUED_OPTIONS = setOf(INPUT, OUTPUT, RANGE)
    private val FLAG_OPTIONS = setOf(TRACE, HELP)

    /**
     * Запускает интерпретатор.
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
        val program = Files.readAllBytes(Path.of(options.requireValue(INPUT)))
        val range = AddressRange.parse(options.value(RANGE) ?: DEFAULT_RANGE)
        val machine = Machine()
        val executed = machine.run(program, listener(options.has(TRACE), out))
        val dump = MemoryDump.toJson(machine.memory, range)
        Files.writeString(Path.of(options.requireValue(OUTPUT)), dump)
        out.println("executed commands: $executed")
    }

    private fun listener(trace: Boolean, out: PrintStream): CommandListener =
        if (trace) {
            CommandListener { address, command -> out.println("$address: ${command.describe()}") }
        } else {
            CommandListener.NONE
        }
}
