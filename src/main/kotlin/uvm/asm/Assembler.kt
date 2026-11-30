package uvm.asm

import java.nio.file.Files
import java.nio.file.Path
import uvm.model.Command

/**
 * Ассемблер УВМ: перевод исходного текста в промежуточное представление.
 *
 * @param parser разборщик исходного текста.
 */
class Assembler(private val parser: SourceParser = SourceParser()) {

    /**
     * Разбирает текст программы.
     *
     * @param text исходный текст в формате CSV.
     * @param sourceName имя источника для сообщений об ошибках.
     * @return команды программы в промежуточном представлении.
     */
    fun assemble(text: String, sourceName: String): List<Command> = parser.parse(text, sourceName)

    /**
     * Разбирает файл с текстом программы.
     *
     * @param path путь к файлу в формате CSV.
     * @return команды программы в промежуточном представлении.
     * @throws java.io.IOException если файл не удаётся прочитать.
     */
    fun assembleFile(path: Path): List<Command> = assemble(Files.readString(path), path.toString())
}
