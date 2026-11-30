package uvm.vm

import uvm.model.UvmException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AddressRangeTest {

    @Test
    fun `parses range`() {
        assertEquals(AddressRange(1024, 1044), AddressRange.parse("1024:1044"))
    }

    @Test
    fun `trims spaces`() {
        assertEquals(AddressRange(0, 8), AddressRange.parse(" 0 : 8 "))
    }

    @Test
    fun `rejects wrong format`() {
        assertFailsWith<UvmException> { AddressRange.parse("1024") }
        assertFailsWith<UvmException> { AddressRange.parse("a:b") }
    }

    @Test
    fun `rejects inverted range`() {
        assertFailsWith<UvmException> { AddressRange.parse("100:10") }
        assertFailsWith<UvmException> { AddressRange.parse("-4:10") }
    }
}
