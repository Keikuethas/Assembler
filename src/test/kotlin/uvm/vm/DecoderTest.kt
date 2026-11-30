package uvm.vm

import uvm.asm.MachineCode
import uvm.model.LoadConstCommand
import uvm.model.LoadMemCommand
import uvm.model.NegCommand
import uvm.model.StoreMemCommand
import uvm.model.UvmException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DecoderTest {

    private fun decodeWord(vararg bytes: Int): uvm.model.Command =
        Decoder.decode(MachineCode.wordOf(ByteArray(bytes.size) { bytes[it].toByte() }))

    @Test
    fun `decodes specification test words`() {
        assertEquals(LoadConstCommand(479), decodeWord(0xF1, 0x1D, 0x00, 0x00))
        assertEquals(LoadMemCommand(1004), decodeWord(0xC4, 0x3E, 0x00, 0x00))
        assertEquals(StoreMemCommand(191), decodeWord(0xFE, 0x0B, 0x00, 0x00))
        assertEquals(NegCommand, decodeWord(0x0B, 0x00, 0x00, 0x00))
    }

    @Test
    fun `decodes whole program`() {
        val commands = listOf(
            LoadConstCommand(1),
            LoadConstCommand(2),
            StoreMemCommand(0),
            NegCommand,
        )
        assertEquals(commands, Decoder.decodeAll(MachineCode.encode(commands)))
    }

    @Test
    fun `rejects unknown opcode`() {
        assertFailsWith<UvmException> { decodeWord(0x00, 0x00, 0x00, 0x00) }
    }

    @Test
    fun `rejects incomplete word`() {
        assertFailsWith<UvmException> { Decoder.decodeAll(ByteArray(3)) }
    }
}
