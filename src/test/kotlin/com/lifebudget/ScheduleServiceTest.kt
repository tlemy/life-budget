package com.lifebudget

import com.lifebudget.service.ScheduleService
import com.lifebudget.model.ScheduleItem
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

class ScheduleServiceTest {
    
    private val scheduleService = ScheduleService()
    
    @Test
    fun `should create schedule item with correct properties`() {
        val scheduleItem = ScheduleItem(
            task = "Test Task",
            dayOfWeek = DayOfWeek.MONDAY,
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(10, 0),
            description = "Test Description"
        )
        
        assertEquals("Test Task", scheduleItem.task)
        assertEquals(DayOfWeek.MONDAY, scheduleItem.dayOfWeek)
        assertEquals("Test Description", scheduleItem.description)
    }
    
    @Test
    fun `should determine if task is active`() {
        val now = LocalDateTime.of(2024, 1, 15, 9, 30) // Monday
        val scheduleItem = ScheduleItem(
            task = "Test Task",
            dayOfWeek = DayOfWeek.MONDAY,
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(10, 0)
        )
        
        assertTrue(scheduleItem.isActive(now))
    }
    
    @Test
    fun `should calculate time remaining correctly`() {
        val now = LocalDateTime.of(2024, 1, 15, 9, 30) // Monday
        val scheduleItem = ScheduleItem(
            task = "Test Task",
            dayOfWeek = DayOfWeek.MONDAY,
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(10, 0)
        )
        
        assertEquals(30, scheduleItem.getTimeRemaining(now))
    }
}
