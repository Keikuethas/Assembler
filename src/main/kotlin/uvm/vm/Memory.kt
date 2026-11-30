package uvm.vm

import uvm.model.Layout
import uvm.model.UvmException

/**
 * Модель памяти УВМ.
 *
 * Память байтовая: команды и данные хранятся в одном массиве. Программа
 * загружается с адреса [PROGRAM_START], данные размещаются по любым адресам.
 * Многобайтовые значения хранятся в порядке little-endian.
 *
 * @param size размер памяти в байтах.
 */
class Memory(size: Int = DEFAULT_SIZE) {

    /** Размер памяти в байтах. */
    val sizeBytes: Int = size

    private val cells = ByteArray(size)

    init {
        if (size < Layout.WORD_BYTES) {
            throw UvmException("memory size must be at least ${Layout.WORD_BYTES} bytes")
        }
    }

    /**
     * Читает байт памяти.
     *
     * @param address адрес байта.
     * @return значение байта в диапазоне 0..255.
     */
    fun readByte(address: Int): Int {
        checkRange(address, ONE_BYTE)
        return cells[address].toInt() and BYTE_MASK
    }

    /**
     * Записывает байт памяти.
     *
     * @param address адрес байта.
     * @param value значение младших восьми бит.
     */
    fun writeByte(address: Int, value: Int) {
        checkRange(address, ONE_BYTE)
        cells[address] = value.toByte()
    }

    /**
     * Читает 32-битное значение.
     *
     * @param address адрес младшего байта значения.
     * @return значение со знаком.
     */
    fun readWord(address: Int): Int {
        checkRange(address, Layout.WORD_BYTES)
        return (0 until Layout.WORD_BYTES).fold(0) { word, place ->
            word or (readByte(address + place) shl (place * BYTE_BITS))
        }
    }

    /**
     * Записывает 32-битное значение.
     *
     * @param address адрес младшего байта значения.
     * @param value записываемое значение.
     */
    fun writeWord(address: Int, value: Int) {
        checkRange(address, Layout.WORD_BYTES)
        for (place in 0 until Layout.WORD_BYTES) {
            writeByte(address + place, (value ushr (place * BYTE_BITS)) and BYTE_MASK)
        }
    }

    /**
     * Загружает образ программы в память.
     *
     * @param image байты образа.
     * @param startAddress адрес загрузки.
     */
    fun loadImage(image: ByteArray, startAddress: Int = PROGRAM_START) {
        checkRange(startAddress, image.size)
        image.copyInto(cells, startAddress)
    }

    private fun checkRange(address: Int, length: Int) {
        if (address < 0 || address + length > sizeBytes) {
            throw UvmException("memory access out of range: address $address, length $length")
        }
    }

    companion object {

        /** Число бит в адресе, определяемое полем `B` команды чтения памяти. */
        const val ADDRESS_BITS = 21

        /** Размер памяти по умолчанию: полный адресный диапазон УВМ. */
        const val DEFAULT_SIZE = 1 shl ADDRESS_BITS

        /** Адрес, с которого загружается программа. */
        const val PROGRAM_START = 0

        private const val BYTE_BITS = 8
        private const val BYTE_MASK = 0xFF
        private const val ONE_BYTE = 1
    }
}
