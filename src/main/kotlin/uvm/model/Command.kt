package uvm.model

/**
 * Значение одного поля машинного слова.
 *
 * @property range диапазон бит поля.
 * @property value значение поля.
 */
data class FieldValue(val range: BitRange, val value: Int) {

    /** Описание поля вида `A = 1 (bits 0-3)`. */
    fun describe(): String = "${range.name} = $value (${range.describe()})"
}

/**
 * Команда учебной виртуальной машины в промежуточном представлении.
 *
 * Команда хранит значения своих полей и умеет собирать из них машинное слово.
 */
sealed interface Command {

    /** Код команды, записываемый в поле `A`. */
    val opcode: Opcode

    /** Мнемоника команды в языке ассемблера. */
    val mnemonic: String

    /** Поля машинного слова команды вместе со значениями. */
    val fields: List<FieldValue>

    /**
     * Собирает машинное слово команды из значений её полей.
     *
     * @return 32-битное машинное слово.
     */
    fun encode(): Int = fields.fold(0) { word, field -> word or field.range.place(field.value) }

    /** Описание команды вида `load_const (A = 1 (bits 0-3), B = 479 (bits 4-26))`. */
    fun describe(): String {
        val described = fields.joinToString(separator = ", ") { it.describe() }
        return "$mnemonic ($described)"
    }
}

/**
 * Загрузка константы на вершину стека (`A = 1`).
 *
 * @property value константа из поля `B` (биты 4-26).
 */
data class LoadConstCommand(val value: Int) : Command {

    init {
        Layout.CONSTANT.requireValue(value)
    }

    override val opcode: Opcode get() = Opcode.LOAD_CONST

    override val mnemonic: String get() = MNEMONIC

    override val fields: List<FieldValue>
        get() = listOf(
            FieldValue(Layout.OPCODE, opcode.code),
            FieldValue(Layout.CONSTANT, value),
        )

    companion object {

        /** Мнемоника команды в языке ассемблера. */
        const val MNEMONIC = "load_const"
    }
}

/**
 * Чтение значения из памяти (`A = 4`).
 *
 * Результат команды — новый элемент на стеке.
 *
 * @property address адрес памяти из поля `B` (биты 4-24).
 */
data class LoadMemCommand(val address: Int) : Command {

    init {
        Layout.MEMORY_ADDRESS.requireValue(address)
    }

    override val opcode: Opcode get() = Opcode.LOAD_MEM

    override val mnemonic: String get() = MNEMONIC

    override val fields: List<FieldValue>
        get() = listOf(
            FieldValue(Layout.OPCODE, opcode.code),
            FieldValue(Layout.MEMORY_ADDRESS, address),
        )

    companion object {

        /** Мнемоника команды в языке ассемблера. */
        const val MNEMONIC = "load_mem"
    }
}

/**
 * Запись значения из стека в память (`A = 14`).
 *
 * Вершина стека — записываемое значение, следующий элемент — базовый адрес.
 * Значение попадает в память по адресу «базовый адрес + смещение».
 *
 * @property offset смещение из поля `B` (биты 4-11).
 */
data class StoreMemCommand(val offset: Int) : Command {

    init {
        Layout.MEMORY_OFFSET.requireValue(offset)
    }

    override val opcode: Opcode get() = Opcode.STORE_MEM

    override val mnemonic: String get() = MNEMONIC

    override val fields: List<FieldValue>
        get() = listOf(
            FieldValue(Layout.OPCODE, opcode.code),
            FieldValue(Layout.MEMORY_OFFSET, offset),
        )

    companion object {

        /** Мнемоника команды в языке ассемблера. */
        const val MNEMONIC = "store_mem"
    }
}

/**
 * Унарный минус (`A = 11`).
 *
 * Снимает элемент с вершины стека и кладёт на стек противоположное значение.
 */
data object NegCommand : Command {

    /** Мнемоника команды в языке ассемблера. */
    const val MNEMONIC = "neg"

    override val opcode: Opcode get() = Opcode.NEG

    override val mnemonic: String get() = MNEMONIC

    override val fields: List<FieldValue>
        get() = listOf(FieldValue(Layout.OPCODE, opcode.code))
}
