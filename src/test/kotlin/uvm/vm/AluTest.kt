package uvm.vm

import uvm.model.UvmException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AluTest {

    @Test
    fun `negates positive value`() {
        assertEquals(-5, Alu.negate(5))
    }

    @Test
    fun `negates negative value`() {
        assertEquals(5, Alu.negate(-5))
    }

    @Test
    fun `keeps zero`() {
        assertEquals(0, Alu.negate(0))
    }

    @Test
    fun `double negation returns source value`() {
        assertEquals(1234, Alu.negate(Alu.negate(1234)))
    }

    @Test
    fun `rejects overflow of minimum value`() {
        assertFailsWith<UvmException> { Alu.negate(Int.MIN_VALUE) }
    }
}
