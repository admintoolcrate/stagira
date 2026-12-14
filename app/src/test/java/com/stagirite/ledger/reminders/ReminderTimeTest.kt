package com.stagirite.ledger.reminders

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** Reminders stay at the hour chosen, through clock changes and across time zones. */
class ReminderTimeTest {
    private val london = ZoneId.of("Europe/London")
    private val sydney = ZoneId.of("Australia/Sydney")
    private fun at(zone: ZoneId, y: Int, m: Int, d: Int, h: Int, min: Int = 0) =
        ZonedDateTime.of(LocalDateTime.of(y, m, d, h, min), zone)

    @Test
    fun laterTodayOrTomorrow() {
        val nine = 21 * 60
        assertEquals(at(london, 2026, 6, 1, 21), Reminder.nextDaily(at(london, 2026, 6, 1, 8), nine))
        assertEquals(at(london, 2026, 6, 2, 21), Reminder.nextDaily(at(london, 2026, 6, 1, 21), nine))
        assertEquals(at(london, 2026, 6, 2, 21), Reminder.nextDaily(at(london, 2026, 6, 1, 22), nine))
    }

    @Test
    fun theHourHoldsAcrossTheClocksGoingForwardAndBack() {
        val eight = 8 * 60
        // Clocks go forward in the early hours of 29 March 2026 and back on 25 October.
        val spring = Reminder.nextDaily(at(london, 2026, 3, 28, 9), eight)
        assertEquals(LocalDateTime.of(2026, 3, 29, 8, 0), spring.toLocalDateTime())
        assertEquals(23L, java.time.Duration.between(at(london, 2026, 3, 28, 8), spring).toHours())
        val autumn = Reminder.nextDaily(at(london, 2026, 10, 24, 9), eight)
        assertEquals(LocalDateTime.of(2026, 10, 25, 8, 0), autumn.toLocalDateTime())
        assertEquals(25L, java.time.Duration.between(at(london, 2026, 10, 24, 8), autumn).toHours())
    }

    @Test
    fun aTimeInsideTheSpringGapMovesOnRatherThanFailing() {
        // 01:30 doesn't exist in London on 29 March 2026; the reminder comes at 02:30 BST.
        val next = Reminder.nextDaily(at(london, 2026, 3, 28, 12), 90)
        assertEquals(LocalDateTime.of(2026, 3, 29, 2, 30), next.toLocalDateTime())
    }

    @Test
    fun theSouthernHemisphereToo() {
        // Sydney's clocks go back on 5 April 2026.
        val next = Reminder.nextDaily(at(sydney, 2026, 4, 4, 20), 7 * 60)
        assertEquals(LocalDateTime.of(2026, 4, 5, 7, 0), next.toLocalDateTime())
    }

    @Test
    fun weeklyOnTheChosenDay() {
        // 1 June 2026 is a Monday; 7 is Sunday.
        val six = 18 * 60
        assertEquals(at(london, 2026, 6, 7, 18), Reminder.nextWeekly(at(london, 2026, 6, 1, 9), 7, six))
        assertEquals(at(london, 2026, 6, 1, 18), Reminder.nextWeekly(at(london, 2026, 6, 1, 9), 1, six))
        assertEquals(at(london, 2026, 6, 8, 18), Reminder.nextWeekly(at(london, 2026, 6, 1, 19), 1, six))
        // The Sunday the clocks go back is still at six.
        assertEquals(at(london, 2026, 10, 25, 18), Reminder.nextWeekly(at(london, 2026, 10, 20, 9), 7, six))
    }

    @Test
    fun outOfRangeSettingsDontCrash() {
        assertEquals(LocalDateTime.of(2026, 6, 2, 0, 0), Reminder.nextDaily(at(london, 2026, 6, 1, 9), 24 * 60).toLocalDateTime())
        assertEquals(at(london, 2026, 6, 7, 18), Reminder.nextWeekly(at(london, 2026, 6, 1, 9), 9, 18 * 60))
    }
}
