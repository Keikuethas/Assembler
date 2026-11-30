package uvm.vm

import uvm.model.UvmException

/**
 * Арифметико-логическое устройство УВМ.
 *
 * Содержит вычислительные операции, которые интерпретатор применяет
 * к элементам стека.
 */
object Alu {

    /**
     * Вычисляет унарный минус.
     *
     * @param value исходное значение.
     * @return значение с противоположным знаком.
     * @throws UvmException если результат не представим 32-битным числом.
     */
    fun negate(value: Int): Int {
        if (value == Int.MIN_VALUE) {
            throw UvmException("unary minus overflow for value $value")
        }
        return -value
    }
}
