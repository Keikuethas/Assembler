package uvm.vm

import java.nio.file.Path
import uvm.asm.Assembler
import uvm.asm.MachineCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProgramExecutionTest {

    private val assembler = Assembler()

    private fun executeProgram(file: String, memory: Memory = Memory()): Machine {
        val commands = assembler.assembleFile(Path.of(EXAMPLES, file))
        val machine = Machine(memory)
        machine.run(MachineCode.encode(commands))
        return machine
    }

    private fun words(machine: Machine, from: Int, count: Int): List<Int> =
        (0 until count).map { index -> machine.memory.readWord(from + index * WORD) }

    @Test
    fun `copy array program duplicates data`() {
        val machine = executeProgram("copy-array.csv")
        val source = words(machine, 1024, VECTOR_SIZE)
        val copy = words(machine, 2048, VECTOR_SIZE)
        assertEquals(listOf(10, 20, 30, 40, 50, 60), source)
        assertEquals(source, copy)
    }

    @Test
    fun `copy array program leaves stack empty`() {
        val machine = executeProgram("copy-array.csv")
        assertTrue(machine.operandStack.isEmpty())
    }

    @Test
    fun `program does not touch memory outside data area`() {
        val machine = executeProgram("copy-array.csv")
        assertEquals(0, machine.memory.readWord(3072))
    }

    @Test
    fun `negate program stores opposite values`() {
        val machine = executeProgram("negate-values.csv")
        assertEquals(-5, machine.memory.readWord(1024))
        assertEquals(-12, machine.memory.readWord(1028))
        assertEquals(0, machine.memory.readWord(1032))
    }

    @Test
    fun `negate program works with value read from memory`() {
        val machine = executeProgram("negate-values.csv")
        assertEquals(5, machine.memory.readWord(1040))
        assertEquals(-5, machine.memory.readWord(1044))
        assertTrue(machine.operandStack.isEmpty())
    }

    private companion object {
        const val EXAMPLES = "examples"
        const val VECTOR_SIZE = 6
        const val WORD = 4
    }
}
