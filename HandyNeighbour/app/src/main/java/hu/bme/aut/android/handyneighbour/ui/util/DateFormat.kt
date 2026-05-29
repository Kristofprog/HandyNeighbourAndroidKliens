package hu.bme.aut.android.handyneighbour.ui.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateFormat {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val monthDayFormatter = DateTimeFormatter.ofPattern("MMM d")
    private val fullDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    
    fun formatTime(input: LocalDateTime?): String {
        if (input == null) return ""

        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val inputDate = input.toLocalDate()

        return when {
            // It's today
            inputDate == today -> {
                input.format(timeFormatter)
            }
            // It's this year
            inputDate.year == now.year -> {
                input.format(monthDayFormatter)
            }
            // Older
            else -> {
                input.format(fullDateFormatter)
            }
        }
    }
    
    fun formatLastSeen(input: LocalDateTime?): String {
        println("Last seen: ${input}")
        if (input == null) return "-"

        val now = LocalDateTime.now()
        val diffMins = ChronoUnit.MINUTES.between(input, now)

        return when {
            diffMins < 1 -> "Just now"
            diffMins < 60 -> "${diffMins}m ago"
            input.toLocalDate() == LocalDate.now() -> {
                "at ${input.format(timeFormatter)}"
            }
            else -> {
                "on ${input.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))}"
            }
        }
    }

    fun formatDividerDate(dateTime: LocalDateTime?): String {
        if (dateTime == null) return ""

        val today = LocalDate.now()
        val inputDate = dateTime.toLocalDate()

        return if (inputDate == today) {
            "Today"
        } else {
            val formatter = DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault())
            dateTime.format(formatter)
        }
    }
}
