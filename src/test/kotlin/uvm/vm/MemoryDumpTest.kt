package uvm.vm

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MemoryDumpTest {

    @Test
    fun `dumps words of requested range`() {
        val memory = Memory(64)
        memory.writeWord(0, 5)
        memory.writeWord(4, -1)
        val json = MemoryDump.toJson(memory, AddressRange(0, 7))
        assertTrue(json.contains("\"address\": 0, \"value\": 5"))
        assertTrue(json.contains("\"address\": 4, \"value\": -1"))
        assertFalse(json.contains("\"address\": 8"))
    }

    @Test
    fun `aligns range start to word boundary`() {
        val memory = Memory(64)
        memory.writeWord(4, 9)
        val json = MemoryDump.toJson(memory, AddressRange(2, 7))
        assertTrue(json.contains("\"address\": 4, \"value\": 9"))
    }

    @Test
    fun `clamps range to memory size`() {
        val memory = Memory(16)
        val json = MemoryDump.toJson(memory, AddressRange(0, 64))
        assertTrue(json.contains("\"address\": 12, \"value\": 0"))
        assertFalse(json.contains("\"address\": 16"))
    }

    @Test
    fun `dump is valid JSON structure`() {
        val json = MemoryDump.toJson(Memory(8), AddressRange(0, 8))
        assertTrue(json.startsWith("{"))
        assertTrue(json.trimEnd().endsWith("}"))
        assertTrue(json.contains("\"wordSize\": 4"))
        assertTrue(json.contains("\"from\": 0"))
    }
}
