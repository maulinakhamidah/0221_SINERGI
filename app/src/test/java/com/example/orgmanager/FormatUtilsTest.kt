package com.example.orgmanager

import com.example.orgmanager.view.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {
    @Test
    fun formatRupiah_formatsIndonesianCurrencyWithoutDecimals() {
        val formatted = FormatUtils.formatRupiah(20000L)
        assertTrue(formatted.contains("20.000"))
        assertTrue(formatted.contains("Rp"))
    }

    @Test
    fun formatRupiah_handlesZeroAmount() {
        val formatted = FormatUtils.formatRupiah(0L)
        assertTrue(formatted.contains("0"))
    }

    @Test
    fun getInitials_returnsTwoLettersForMultiWordName() {
        assertEquals("MK", FormatUtils.getInitials("Maulina Khamidah"))
        assertEquals("RD", FormatUtils.getInitials("Rania Dewi Wicaksono"))
    }

    @Test
    fun getInitials_handlesSingleWordAndBlankName() {
        assertEquals("MA", FormatUtils.getInitials("Maulina"))
        assertEquals("", FormatUtils.getInitials("   "))
    }
}
