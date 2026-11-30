package uvm.vm

import uvm.model.UvmException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class OperandStackTest {

    @Test
    fun `pushes and pops in reverse order`() {
        val stack = OperandStack(4)
        stack.push(1)
        stack.push(2)
        stack.push(3)
        assertEquals(3, stack.size)
        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
        assertTrue(stack.isEmpty())
    }

    @Test
    fun `reports underflow`() {
        val stack = OperandStack(2)
        assertFailsWith<UvmException> { stack.pop() }
    }

    @Test
    fun `reports overflow`() {
        val stack = OperandStack(1)
        stack.push(1)
        assertFailsWith<UvmException> { stack.push(2) }
    }
}
