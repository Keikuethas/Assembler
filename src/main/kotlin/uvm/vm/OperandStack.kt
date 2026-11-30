package uvm.vm

import uvm.model.UvmException

/**
 * Стек операндов УВМ.
 *
 * @param capacity максимальное число одновременно хранимых элементов.
 */
class OperandStack(private val capacity: Int = DEFAULT_CAPACITY) {

    private val values = IntArray(capacity)

    private var top = 0

    /** Текущее число элементов на стеке. */
    val size: Int get() = top

    /** Проверяет, что стек пуст. */
    fun isEmpty(): Boolean = top == 0

    /**
     * Кладёт значение на вершину стека.
     *
     * @param value значение.
     * @throws UvmException если стек переполнен.
     */
    fun push(value: Int) {
        if (top == capacity) {
            throw UvmException("stack overflow, capacity $capacity")
        }
        values[top] = value
        top++
    }

    /**
     * Снимает значение с вершины стека.
     *
     * @return снятое значение.
     * @throws UvmException если стек пуст.
     */
    fun pop(): Int {
        if (isEmpty()) {
            throw UvmException("stack underflow")
        }
        top--
        return values[top]
    }

    companion object {

        /** Ёмкость стека по умолчанию. */
        const val DEFAULT_CAPACITY = 1024
    }
}
