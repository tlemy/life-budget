package com.lifebudget.service

import com.lifebudget.model.ScheduleItem
import com.opencsv.CSVReader
import java.io.FileReader
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

class ScheduleService {
    
    fun loadSchedule(filePath: String): List<ScheduleItem> {
        val scheduleItems = mutableListOf<ScheduleItem>()
        
        try {
            FileReader(filePath).use { fileReader ->
                CSVReader(fileReader).use { csvReader ->
                    val records = csvReader.readAll()
                    
                    if (records.isEmpty()) return emptyList()
                    
                    // First row contains day headers: Time, Sunday, Monday, etc.
                    val dayHeaders = records[0]
                    val dayColumns = dayHeaders.drop(1) // Skip "Time" column
                    
                    // Process each time slot row
                    for (i in 1 until records.size) {
                        val record = records[i]
                        if (record.size < 2) continue
                        
                        val timeSlot = record[0].trim()
                        if (timeSlot.isEmpty()) continue
                        
                        // Parse time slot (e.g., "06:00" to "07:00")
                        val (startTime, endTime) = parseTimeSlot(timeSlot)
                        
                        // Process each day column
                        for (j in 1 until minOf(record.size, dayColumns.size + 1)) {
                            val task = record[j].trim()
                            if (task.isNotEmpty()) {
                                val dayOfWeek = parseDayOfWeek(dayHeaders[j])
                                if (dayOfWeek != null) {
                                    // Check if this task continues from the previous slot
                                    val existingItem = scheduleItems.findLast { 
                                        it.task == task && it.dayOfWeek == dayOfWeek && 
                                        it.endTime == startTime 
                                    }
                                    
                                    if (existingItem != null) {
                                        // Extend the existing task
                                        val index = scheduleItems.indexOfLast { 
                                            it.task == task && it.dayOfWeek == dayOfWeek && 
                                            it.endTime == startTime 
                                        }
                                        scheduleItems[index] = existingItem.copy(endTime = endTime)
                                    } else {
                                        // Create new task
                                        val scheduleItem = ScheduleItem(
                                            task = task,
                                            dayOfWeek = dayOfWeek,
                                            startTime = startTime,
                                            endTime = endTime
                                        )
                                        scheduleItems.add(scheduleItem)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            throw RuntimeException("Failed to load schedule from $filePath: ${e.message}", e)
        }
        
        return scheduleItems
    }
    
    private fun parseTimeSlot(timeSlot: String): Pair<LocalTime, LocalTime> {
        // Assume 30-minute slots, so "06:00" means 06:00-06:30
        val startTime = LocalTime.parse(timeSlot)
        val endTime = startTime.plusMinutes(30)
        return Pair(startTime, endTime)
    }
    
    private fun parseDayOfWeek(dayHeader: String): DayOfWeek? {
        return when (dayHeader.trim().lowercase()) {
            "sunday" -> DayOfWeek.SUNDAY
            "monday" -> DayOfWeek.MONDAY
            "tuesday" -> DayOfWeek.TUESDAY
            "wednesday" -> DayOfWeek.WEDNESDAY
            "thursday" -> DayOfWeek.THURSDAY
            "friday" -> DayOfWeek.FRIDAY
            "saturday" -> DayOfWeek.SATURDAY
            else -> null
        }
    }
    
    fun getCurrentTask(schedule: List<ScheduleItem>, currentTime: LocalDateTime = LocalDateTime.now()): ScheduleItem? {
        return schedule.find { it.isActive(currentTime) }
    }
    
    fun getUpcomingTasks(schedule: List<ScheduleItem>, currentTime: LocalDateTime = LocalDateTime.now()): List<ScheduleItem> {
        return schedule.filter { 
            val nextOccurrence = it.getNextOccurrence(currentTime.toLocalDate())
            nextOccurrence.isAfter(currentTime)
        }.sortedBy { it.getTimeUntilNext(currentTime) }
    }
    
    fun getTasksForDay(schedule: List<ScheduleItem>, dayOfWeek: DayOfWeek): List<ScheduleItem> {
        return schedule.filter { it.dayOfWeek == dayOfWeek }.sortedBy { it.startTime }
    }
}
