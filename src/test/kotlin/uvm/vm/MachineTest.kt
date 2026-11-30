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

class MachineTest {

    private fun run(vararg commands: uvm.model.Command): Machine {
        val machine = Machine(Memory(STACK_OFFSET))
        machine.run(MachineCode.encode(commands.toList()))
        return machine
    }

    @Test
    fun `loads constant onto stack`() {
        val machine = run(LoadConstCommand(42))
        assertEquals(42, machine.operandStack.pop())
        assertEquals(1, machine.executedCommands)
    }

    @Test
    fun `writes value from stack to memory`() {
        val machine = run(LoadConstCommand(100), LoadConstCommand(7), StoreMemCommand(0))
        assertEquals(7, machine.memory.readWord(100))
        assertEquals(0, machine.operandStack.size)
    }

    @Test
    fun `write uses offset field`() {
        val machine = run(LoadConstCommand(100), LoadConstCommand(7), StoreMemCommand(8))
        assertEquals(0, machine.memory.readWord(100))
        assertEquals(7, machine.memory.readWord(108))
    }

    @Test
    fun `reads value from memory`() {
        val memory = Memory(STACK_OFFSET)
        memory.writeWord(64, -12)
        val machine = Machine(memory)
        machine.run(MachineCode.encode(listOf(LoadMemCommand(64))))
        assertEquals(-12, machine.operandStack.pop())
    }

    @Test
    fun `negates value on stack`() {
        val machine = run(LoadConstCommand(5), NegCommand)
        assertEquals(-5, machine.operandStack.pop())
    }

    @Test
    fun `reports stack underflow`() {
        assertFailsWith<UvmException> { run(StoreMemCommand(0)) }
        assertFailsWith<UvmException> { run(NegCommand) }
    }

    private companion object {
        const val STACK_OFFSET = 4096
    }
}
