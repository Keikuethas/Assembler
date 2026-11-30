package uvm.vm

import uvm.model.UvmException

/**
 * Диапазон адресов памяти для дампа.
 *
 * @property from начальный адрес, включительно.
 * @property to конечный адрес, включительно.
 */
data class AddressRange(val from: Int, val to: Int) {

    init {
        if (from < MIN_ADDRESS || to < from) {
            throw UvmException("invalid address range: $from:$to")
        }
    }

    companion object {

        /** Наименьший допустимый адрес памяти. */
        const val MIN_ADDRESS = 0

        private const val SEPARATOR = ":"
        private const val FROM_INDEX = 0
        private const val TO_INDEX = 1

        /**
         * Разбирает диапазон вида `1024:1044`.
         *
         * @param text текстовое представление диапазона.
         * @return разобранный диапазон.
         * @throws UvmException если формат неверен.
         */
        fun parse(text: String): AddressRange {
            val parts = text.split(SEPARATOR)
            if (parts.size != TO_INDEX + 1) {
                throw UvmException("range must have format <from>:<to>, got '$text'")
            }
            val from = parts[FROM_INDEX].trim().toIntOrNull()
            val to = parts[TO_INDEX].trim().toIntOrNull()
            if (from == null || to == null) {
                throw UvmException("range must contain numbers, got '$text'")
            }
            return AddressRange(from, to)
        }
    }
}
