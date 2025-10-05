package com.lifebudget

import com.lifebudget.service.ScheduleService
import com.lifebudget.service.NotificationService
import com.lifebudget.model.ScheduleItem
import java.time.LocalDateTime

fun main() {
    println("Life Budget - Schedule App")
    println("Starting application...")
    
    val scheduleService = ScheduleService()
    val notificationService = NotificationService()
    
    try {
        val schedule = scheduleService.loadSchedule("schedule.csv")
        println("Loaded ${schedule.size} schedule items")
        
        // Start monitoring the schedule
        notificationService.startMonitoring(schedule)
        
    } catch (e: Exception) {
        println("Error: ${e.message}")
    }
}
