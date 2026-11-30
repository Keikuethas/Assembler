package uvm.model

/**
 * Непрерывный диапазон бит машинного слова.
 *
 * @property name имя поля в спецификации УВМ, например `A` или `B`.
 * @property from индекс младшего бита диапазона.
 * @property to индекс старшего бита диапазона.
 */
data class BitRange(val name: String, val from: Int, val to: Int) {

    /** Количество бит в диапазоне. */
    val width: Int get() = to - from + 1

    /** Наибольшее значение, которое представимо в диапазоне. */
    val maxValue: Int get() = (ONE shl width) - ONE

    /**
     * Проверяет, что значение представимо в диапазоне.
     *
     * @param value проверяемое значение.
     * @return `true`, если значение неотрицательно и не выходит за границы.
     */
    fun contains(value: Int): Boolean = value in 0..maxValue

    /**
     * Проверяет представимость значения и возвращает его без изменений.
     *
     * @param value проверяемое значение.
     * @throws UvmException если значение не помещается в диапазон.
     */
    fun requireValue(value: Int): Int {
        if (!contains(value)) {
            throw UvmException("value $value does not fit into field $name (${describe()})")
        }
        return value
    }

    /**
     * Размещает значение в битах диапазона.
     *
     * @param value значение, представимое в диапазоне.
     * @return машинное слово с заполненным полем.
     */
    fun place(value: Int): Int = requireValue(value) shl from

    /**
     * Извлекает значение поля из машинного слова.
     *
     * @param word машинное слово.
     * @return значение поля.
     */
    fun extract(word: Int): Int = (word ushr from) and maxValue

    /** Человекочитаемое описание диапазона бит. */
    fun describe(): String = "bits $from-$to"

    private companion object {
        /** Единица, используемая для вычисления маски и маскирования. */
        const val ONE = 1
    }
}
