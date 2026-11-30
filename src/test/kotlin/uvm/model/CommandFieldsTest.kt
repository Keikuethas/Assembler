package uvm.model

import kotlin.test.Test
import kotlin.test.assertEquals

class CommandFieldsTest {

    @Test
    fun `load_const uses field B bits 4-26`() {
        val fields = LoadConstCommand(479).fields
        assertEquals("A = 1 (bits 0-3)", fields[0].describe())
        assertEquals("B = 479 (bits 4-26)", fields[1].describe())
    }

    @Test
    fun `load_mem uses field B bits 4-24`() {
        val fields = LoadMemCommand(1004).fields
        assertEquals("A = 4 (bits 0-3)", fields[0].describe())
        assertEquals("B = 1004 (bits 4-24)", fields[1].describe())
    }

    @Test
    fun `store_mem uses field B bits 4-11`() {
        val fields = StoreMemCommand(191).fields
        assertEquals("A = 14 (bits 0-3)", fields[0].describe())
        assertEquals("B = 191 (bits 4-11)", fields[1].describe())
    }

    @Test
    fun `neg has only opcode field`() {
        val fields = NegCommand.fields
        assertEquals(1, fields.size)
        assertEquals("A = 11 (bits 0-3)", fields[0].describe())
    }

    @Test
    fun `bit ranges keep values inside their width`() {
        assertEquals(23, Layout.CONSTANT.width)
        assertEquals(21, Layout.MEMORY_ADDRESS.width)
        assertEquals(8, Layout.MEMORY_OFFSET.width)
        assertEquals((1 shl 23) - 1, Layout.CONSTANT.maxValue)
    }
}
