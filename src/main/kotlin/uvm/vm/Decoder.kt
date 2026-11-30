package uvm.vm

import uvm.model.Command
import uvm.model.Layout
import uvm.model.LoadConstCommand
import uvm.model.LoadMemCommand
import uvm.model.NegCommand
import uvm.model.Opcode
import uvm.model.StoreMemCommand
import uvm.model.UvmException
import uvm.model.WordCodec

/**
 * Разбор машинного кода в промежуточное представление.
 */
object Decoder {

    /**
     * Разбирает одно машинное слово.
     *
     * @param word машинное слово команды.
     * @return команда в промежуточном представлении.
     * @throws UvmException если код команды неизвестен.
     */
    fun decode(word: Int): Command = when (Opcode.fromCode(Layout.OPCODE.extract(word))) {
        Opcode.LOAD_CONST -> LoadConstCommand(Layout.CONSTANT.extract(word))
        Opcode.LOAD_MEM -> LoadMemCommand(Layout.MEMORY_ADDRESS.extract(word))
        Opcode.STORE_MEM -> StoreMemCommand(Layout.MEMORY_OFFSET.extract(word))
        Opcode.NEG -> NegCommand
    }

    /**
     * Разбирает последовательность байт в список команд.
     *
     * @param code машинный код программы.
     * @return команды в порядке следования.
     * @throws UvmException если длина кода не кратна размеру слова.
     */
    fun decodeAll(code: ByteArray): List<Command> {
        if (code.size % Layout.WORD_BYTES != 0) {
            throw UvmException("machine code length ${code.size} is not a multiple of 4")
        }
        return (0 until code.size step Layout.WORD_BYTES).map { offset ->
            decode(WordCodec.fromBytes(code.copyOfRange(offset, offset + Layout.WORD_BYTES)))
        }
    }
}
