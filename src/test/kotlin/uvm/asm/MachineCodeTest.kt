package uvm.asm

import uvm.model.LoadConstCommand
import uvm.model.LoadMemCommand
import uvm.model.NegCommand
import uvm.model.StoreMemCommand
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class MachineCodeTest {

    private fun bytes(vararg values: Int): ByteArray =
        ByteArray(values.size) { index -> values[index].toByte() }

    @Test
    fun `load_const matches specification test`() {
        val code = MachineCode.encode(listOf(LoadConstCommand(479)))
        assertContentEquals(bytes(0xF1, 0x1D, 0x00, 0x00), code)
    }

    @Test
    fun `load_mem matches specification test`() {
        val code = MachineCode.encode(listOf(LoadMemCommand(1004)))
        assertContentEquals(bytes(0xC4, 0x3E, 0x00, 0x00), code)
    }

    @Test
    fun `store_mem matches specification test`() {
        val code = MachineCode.encode(listOf(StoreMemCommand(191)))
        assertContentEquals(bytes(0xFE, 0x0B, 0x00, 0x00), code)
    }

    @Test
    fun `neg matches specification test`() {
        val code = MachineCode.encode(listOf(NegCommand))
        assertContentEquals(bytes(0x0B, 0x00, 0x00, 0x00), code)
    }

    @Test
    fun `specification program produces all test sequences`() {
        val commands = listOf(
            LoadConstCommand(479),
            LoadMemCommand(1004),
            StoreMemCommand(191),
            NegCommand,
        )
        val expected = bytes(
            0xF1, 0x1D, 0x00, 0x00,
            0xC4, 0x3E, 0x00, 0x00,
            0xFE, 0x0B, 0x00, 0x00,
            0x0B, 0x00, 0x00, 0x00,
        )
        assertContentEquals(expected, MachineCode.encode(commands))
    }

    @Test
    fun `word is restored from little endian bytes`() {
        val word = LoadConstCommand(479).encode()
        assertEquals(word, MachineCode.wordOf(MachineCode.bytesOf(word)))
    }

    @Test
    fun `program size grows by word per command`() {
        val code = MachineCode.encode(listOf(NegCommand, NegCommand, NegCommand))
        assertEquals(12, code.size)
    }
}
