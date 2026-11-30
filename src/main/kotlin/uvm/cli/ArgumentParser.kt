package uvm.cli

import uvm.model.UvmException

/**
 * Разобранные аргументы командной строки.
 *
 * @property values значения параметров, указанных вместе с операндом.
 * @property flags установленные флаги.
 */
class ParsedArguments(private val values: Map<String, String>, private val flags: Set<String>) {

    /**
     * Возвращает значение необязательного параметра.
     *
     * @param name имя параметра без префикса.
     * @return значение или `null`, если параметр не указан.
     */
    fun value(name: String): String? = values[name]

    /**
     * Возвращает значение обязательного параметра.
     *
     * @param name имя параметра без префикса.
     * @throws UvmException если параметр не указан.
     */
    fun requireValue(name: String): String =
        value(name) ?: throw UvmException("option ${ArgumentParser.PREFIX}$name is required")

    /**
     * Проверяет, установлен ли флаг.
     *
     * @param name имя флага без префикса.
     */
    fun has(name: String): Boolean = name in flags
}

/**
 * Разбор аргументов командной строки вида `--name value` и `--flag`.
 */
object ArgumentParser {

    /** Префикс именованного аргумента. */
    const val PREFIX = "--"

    private const val FIRST_ARGUMENT = 0
    private const val VALUE_WIDTH = 2
    private const val FLAG_WIDTH = 1

    /**
     * Разбирает аргументы командной строки.
     *
     * @param args аргументы, полученные точкой входа.
     * @param valued имена параметров, требующих значения.
     * @param flags имена параметров-флагов.
     * @return разобранные аргументы.
     * @throws UvmException если аргумент неизвестен или не имеет значения.
     */
    fun parse(args: Array<String>, valued: Set<String>, flags: Set<String>): ParsedArguments {
        val values = LinkedHashMap<String, String>()
        val enabled = LinkedHashSet<String>()
        var index = FIRST_ARGUMENT
        while (index < args.size) {
            val name = optionName(args[index])
            index += if (name in valued) {
                values[name] = args.getOrNull(index + 1) ?: throw missingValue(name)
                VALUE_WIDTH
            } else {
                enabled += requireFlag(name, flags)
                FLAG_WIDTH
            }
        }
        return ParsedArguments(values, enabled)
    }

    private fun optionName(token: String): String {
        if (!token.startsWith(PREFIX)) {
            throw UvmException("unexpected argument: $token")
        }
        return token.substring(PREFIX.length)
    }

    private fun requireFlag(name: String, flags: Set<String>): String =
        if (name in flags) name else throw UvmException("unknown option: $PREFIX$name")

    private fun missingValue(name: String): UvmException =
        UvmException("option $PREFIX$name requires a value")
}
