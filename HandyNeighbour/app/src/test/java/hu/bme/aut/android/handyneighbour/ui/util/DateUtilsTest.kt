package hu.bme.aut.android.handyneighbour.ui.util

import hu.bme.aut.android.handyneighbour.ui.util.DateFormat.formatDividerDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class DateUtilsTest {

    @Test
    fun `formatTime Today stringet ad vissza az aktuális dátumra`() {
        val now = LocalDateTime.now()
        val result = formatDividerDate(now)
        assertEquals("Today", result)
    }

    @Test
    fun `formatTime visszaadja a helyes hónapot és napot a régi dátumoknál`() {
        val pastDate = LocalDateTime.of(2026, 5, 20, 10, 0)
        val result = formatDividerDate(pastDate)

        assert(result.contains("május"))
        assert(result.contains("20"))
    }
}