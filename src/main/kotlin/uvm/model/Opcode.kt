package uvm.model

/**
 * Набор команд учебной виртуальной машины.
 *
 * Код команды занимает биты 0-3 машинного слова, поэтому
 * допустимыми являются коды от [MIN_CODE] до [MAX_CODE].
 *
 * @property code значение поля `A` машинного слова.
 */
enum class Opcode(val code: Int) {

    /** Загрузка константы на вершину стека. */
    LOAD_CONST(1),

    /** Чтение значения из памяти по адресу из поля `B`. */
    LOAD_MEM(4),

    /** Запись значения из стека в память по адресу и смещению. */
    STORE_MEM(14),

    /** Унарный минус: смена знака элемента на вершине стека. */
    NEG(11);

    companion object {

        /** Наименьший код команды, представимый в поле `A`. */
        const val MIN_CODE = 0

        /** Наибольший код команды, представимый в поле `A`. */
        const val MAX_CODE = 15

        /**
         * Находит команду по коду поля `A`.
         *
         * @param code код команды из машинного слова.
         * @throws UvmException если команда с таким кодом не поддерживается.
         */
        fun fromCode(code: Int): Opcode = entries.firstOrNull { it.code == code }
            ?: throw UvmException("unknown opcode $code")
    }
}
