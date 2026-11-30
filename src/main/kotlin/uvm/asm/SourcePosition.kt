package uvm.asm

import uvm.model.UvmException

/**
 * Позиция разбираемой строки исходного файла.
 *
 * @property source имя исходного файла.
 * @property line номер строки, начиная с единицы.
 */
internal data class SourcePosition(val source: String, val line: Int) {

    /**
     * Формирует ошибку разбора с указанием позиции.
     *
     * @param reason описание причины ошибки.
     * @return исключение с префиксом `файл:строка`.
     */
    fun fail(reason: String): UvmException = UvmException("$source:$line: $reason")
}
