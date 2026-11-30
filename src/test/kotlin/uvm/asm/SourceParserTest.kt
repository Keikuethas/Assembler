package uvm.asm

import uvm.model.LoadConstCommand
import uvm.model.LoadMemCommand
import uvm.model.NegCommand
import uvm.model.StoreMemCommand
import uvm.model.UvmException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SourceParserTest {

    private val parser = SourceParser()

    @Test
    fun `parses commands from specification`() {
        val text = "load_const,479\nload_mem,1004\nstore_mem,191\nneg\n"
        val commands = parser.parse(text, "spec.csv")
        assertEquals(
            listOf(
                LoadConstCommand(479),
                LoadMemCommand(1004),
                StoreMemCommand(191),
                NegCommand,
            ),
            commands,
        )
    }

    @Test
    fun `skips comments and blank lines`() {
        val text = "# комментарий\n\n  load_const , 5 \n\nneg,"
        val commands = parser.parse(text)
        assertEquals(listOf(LoadConstCommand(5), NegCommand), commands)
    }

    @Test
    fun `accepts hexadecimal operand`() {
        val commands = parser.parse("load_const,0x1DF1")
        assertEquals(listOf(LoadConstCommand(0x1DF1)), commands)
    }

    @Test
    fun `is case insensitive`() {
        val commands = parser.parse("LOAD_CONST,7\nNEG")
        assertEquals(listOf(LoadConstCommand(7), NegCommand), commands)
    }

    @Test
    fun `reports unknown command with position`() {
        val error = assertFailsWith<UvmException> { parser.parse("jump,1", "prog.csv") }
        assertTrue(error.message!!.startsWith("prog.csv:1:"))
        assertTrue(error.message!!.contains("unknown command"))
    }

    @Test
    fun `requires operand`() {
        assertFailsWith<UvmException> { parser.parse("load_mem") }
    }

    @Test
    fun `rejects operand of neg`() {
        assertFailsWith<UvmException> { parser.parse("neg,1") }
    }

    @Test
    fun `rejects value outside field`() {
        assertFailsWith<UvmException> { parser.parse("store_mem,256") }
        assertFailsWith<UvmException> { parser.parse("load_const,8388608") }
    }

    @Test
    fun `rejects negative operand`() {
        assertFailsWith<UvmException> { parser.parse("load_const,-1") }
    }
}
