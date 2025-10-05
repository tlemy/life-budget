package com.lifebudget.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class ScheduleItem(
    val task: String,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val description: String? = null
) {
    fun isActive(currentTime: LocalDateTime = LocalDateTime.now()): Boolean {
        val currentDay = currentTime.dayOfWeek
        val currentTimeOnly = currentTime.toLocalTime()
        return currentDay == dayOfWeek && 
               currentTimeOnly.isAfter(startTime) && 
               currentTimeOnly.isBefore(endTime)
    }
    
    fun getTimeRemaining(currentTime: LocalDateTime = LocalDateTime.now()): Long {
        if (!isActive(currentTime)) return 0
        return java.time.Duration.between(currentTime.toLocalTime(), endTime).toMinutes()
    }
    
    fun getTimeElapsed(currentTime: LocalDateTime = LocalDateTime.now()): Long {
        if (!isActive(currentTime)) return 0
        return java.time.Duration.between(startTime, currentTime.toLocalTime()).toMinutes()
    }
    
    fun getNextOccurrence(currentDate: LocalDate = LocalDate.now()): LocalDateTime {
        val daysUntilNext = (dayOfWeek.value - currentDate.dayOfWeek.value + 7) % 7
        val nextDate = currentDate.plusDays(if (daysUntilNext == 0 && LocalTime.now().isAfter(endTime)) 7L else daysUntilNext.toLong())
        return LocalDateTime.of(nextDate, startTime)
    }
    
    fun getTimeUntilNext(currentTime: LocalDateTime = LocalDateTime.now()): Long {
        val nextOccurrence = getNextOccurrence(currentTime.toLocalDate())
        return java.time.Duration.between(currentTime, nextOccurrence).toMinutes()
    }
}
