package io.github.kotplat.reusebench.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MoneyTest {
    @Test fun `formats with thousands separators`() =
        assertEquals("EGP 12,500.00", formatMoney(1_250_000))

    @Test fun `formats small amounts`() = assertEquals("EGP 0.05", formatMoney(5))

    @Test fun `parses whole and fractional amounts`() {
        assertEquals(1250, parseMoney("12.5"))
        assertEquals(1200, parseMoney("12"))
    }

    @Test fun `rejects zero and junk`() {
        assertNull(parseMoney("0"))
        assertNull(parseMoney("abc"))
        assertNull(parseMoney("1.234"))
    }

    @Test fun `validates transfer form`() {
        assertEquals(TransferError.InvalidPhone, validateTransfer("123", "10"))
        assertEquals(TransferError.InvalidAmount, validateTransfer("01012345678", "0"))
        assertNull(validateTransfer("01012345678", "10"))
    }
}
