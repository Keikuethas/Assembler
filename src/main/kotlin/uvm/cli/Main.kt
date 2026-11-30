package uvm.cli

import kotlin.system.exitProcess

/**
 * Единая точка входа командной строки УВМ.
 *
 * Первый аргумент выбирает приложение, остальные передаются ему без изменений.
 */
object Main {

    /** Имя приложения-ассемблера. */
    const val ASSEMBLER = "assembler"

    /** Имя приложения-интерпретатора. */
    const val INTERPRETER = "interpreter"

    private const val COMMAND_OFFSET = 1

    private const val USAGE: String = "usage: uvm <command> [options]"

    private const val COMMANDS: String = "commands: $ASSEMBLER, $INTERPRETER"

    /**
     * Запускает выбранное приложение.
     *
     * @param args аргументы командной строки, первым из которых идёт команда.
     */
    @JvmStatic
    fun main(args: Array<String>) {
        val arguments = args.drop(COMMAND_OFFSET).toTypedArray()
        when (args.firstOrNull()) {
            ASSEMBLER -> AssemblerMain.main(arguments)
            INTERPRETER -> InterpreterMain.main(arguments)
            else -> printUsage()
        }
    }

    private fun printUsage() {
        System.err.println(USAGE)
        System.err.println(COMMANDS)
        exitProcess(EXIT_FAILURE)
    }
}
