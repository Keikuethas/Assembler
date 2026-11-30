package uvm.model

/**
 * Ошибка разбора, кодирования или исполнения программы УВМ.
 *
 * @property message описание ошибки на русском языке.
 */
class UvmException(message: String) : Exception(message)
