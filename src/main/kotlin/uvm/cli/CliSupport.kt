package uvm.cli

import uvm.model.UvmException
import kotlin.system.exitProcess

/** Код успешного завершения программы. */
internal const val EXIT_SUCCESS = 0

/** Код завершения при ошибке. */
internal const val EXIT_FAILURE = 1

/**
 * Выполняет действие командной строки.
 *
 * Ошибка разбора или исполнения превращается в сообщение в стандартном
 * потоке ошибок и код завершения [EXIT_FAILURE].
 *
 * @param action действие приложения.
 */
internal fun runCli(action: () -> Unit) {
    try {
        action()
    } catch (error: UvmException) {
        System.err.println("error: ${error.message}")
        exitProcess(EXIT_FAILURE)
    }
}
