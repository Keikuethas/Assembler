package uvm.vm

import uvm.model.UvmException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MemoryTest {

    @Test
    fun `stores and reads words in little endian order`() {
        val memory = Memory(64)
        memory.writeWord(8, 0x01020304)
        assertEquals(0x04, memory.readByte(8))
        assertEquals(0x03, memory.readByte(9))
        assertEquals(0x01020304, memory.readWord(8))
    }

    @Test
    fun `keeps negative values`() {
        val memory = Memory(64)
        memory.writeWord(0, -7)
        assertEquals(-7, memory.readWord(0))
        assertEquals(0xF9, memory.readByte(0))
    }

    @Test
    fun `overwrites previous value`() {
        val memory = Memory(16)
        memory.writeWord(0, 100)
        memory.writeWord(0, 200)
        assertEquals(200, memory.readWord(0))
    }

    @Test
    fun `loads program image from zero`() {
        val memory = Memory(16)
        memory.loadImage(byteArrayOf(0x0B, 0x00, 0x00, 0x00))
        assertEquals(11, memory.readWord(Memory.PROGRAM_START))
    }

    @Test
    fun `rejects access outside memory`() {
        val memory = Memory(8)
        assertFailsWith<UvmException> { memory.readWord(6) }
        assertFailsWith<UvmException> { memory.writeByte(-1, 0) }
        assertFailsWith<UvmException> { memory.writeWord(8, 0) }
    }

    @Test
    fun `rejects too small memory`() {
        assertFailsWith<UvmException> { Memory(2) }
    }

    @Test
    fun `default size covers whole address space`() {
        assertEquals(1 shl 21, Memory().sizeBytes)
    }
}
