package com.lifebudget.service

import com.lifebudget.model.ScheduleItem
import java.time.LocalDateTime
import java.util.Timer
import java.util.TimerTask

class NotificationService {
    
    private var timer: Timer? = null
    private var lastNotificationTime: LocalDateTime? = null
    private var lastActiveTask: String? = null
    
    fun startMonitoring(schedule: List<ScheduleItem>) {
        println("Starting weekly schedule monitoring...")
        println("Current day: ${LocalDateTime.now().dayOfWeek}")
        println("Current time: ${LocalDateTime.now().toLocalTime()}")
        
        timer = Timer()
        timer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                checkAndNotify(schedule)
            }
        }, 0, 60000) // Check every minute
    }
    
    fun stopMonitoring() {
        timer?.cancel()
        timer = null
        println("Schedule monitoring stopped.")
    }
    
    private fun checkAndNotify(schedule: List<ScheduleItem>) {
        val currentTime = LocalDateTime.now()
        val currentTask = schedule.find { it.isActive(currentTime) }
        
        if (currentTask != null) {
            val timeRemaining = currentTask.getTimeRemaining(currentTime)
            val timeElapsed = currentTask.getTimeElapsed(currentTime)
            
            // Send notification every 5 minutes or when task changes
            val taskChanged = lastActiveTask != currentTask.task
            val shouldNotify = lastNotificationTime == null || 
                             lastNotificationTime!!.isBefore(currentTime.minusMinutes(5)) ||
                             taskChanged
            
            if (shouldNotify) {
                sendNotification(currentTask, timeRemaining, timeElapsed)
                lastNotificationTime = currentTime
                lastActiveTask = currentTask.task
            }
        } else {
            // Check for upcoming tasks today
            val upcomingTasks = schedule.filter { 
                val nextOccurrence = it.getNextOccurrence(currentTime.toLocalDate())
                nextOccurrence.isAfter(currentTime) && 
                nextOccurrence.toLocalDate() == currentTime.toLocalDate()
            }
            
            if (upcomingTasks.isNotEmpty()) {
                val nextTask = upcomingTasks.minByOrNull { it.getTimeUntilNext(currentTime) }
                if (nextTask != null) {
                    val timeUntilNext = nextTask.getTimeUntilNext(currentTime)
                    
                    if (timeUntilNext <= 5 && (lastNotificationTime == null || 
                        lastNotificationTime!!.isBefore(currentTime.minusMinutes(1)))) {
                        sendUpcomingNotification(nextTask, timeUntilNext)
                        lastNotificationTime = currentTime
                    }
                }
            } else {
                // No more tasks today, show tomorrow's first task
                val tomorrowTasks = schedule.filter { 
                    val nextOccurrence = it.getNextOccurrence(currentTime.toLocalDate().plusDays(1))
                    nextOccurrence.toLocalDate() == currentTime.toLocalDate().plusDays(1)
                }
                
                if (tomorrowTasks.isNotEmpty() && (lastNotificationTime == null || 
                    lastNotificationTime!!.isBefore(currentTime.minusMinutes(30)))) {
                    val firstTomorrowTask = tomorrowTasks.minByOrNull { it.startTime }
                    if (firstTomorrowTask != null) {
                        sendTomorrowNotification(firstTomorrowTask)
                        lastNotificationTime = currentTime
                    }
                }
            }
        }
    }
    
    private fun sendNotification(task: ScheduleItem, timeRemaining: Long, timeElapsed: Long) {
        println("\n=== CURRENT TASK NOTIFICATION ===")
        println("Task: ${task.task}")
        println("Day: ${task.dayOfWeek}")
        println("Time: ${task.startTime} - ${task.endTime}")
        println("Time Remaining: ${timeRemaining} minutes")
        println("Time Elapsed: ${timeElapsed} minutes")
        println("===============================\n")
        
        // Send desktop notification
        sendDesktopNotification("Life Budget", "${task.task} - ${timeRemaining} minutes remaining")
    }
    
    private fun sendUpcomingNotification(task: ScheduleItem, timeUntilStart: Long) {
        println("\n=== UPCOMING TASK NOTIFICATION ===")
        println("Next Task: ${task.task}")
        println("Day: ${task.dayOfWeek}")
        println("Starting in: ${timeUntilStart} minutes")
        println("Time: ${task.startTime} - ${task.endTime}")
        println("==================================\n")
        
        // Send desktop notification
        sendDesktopNotification("Life Budget - Upcoming", "${task.task} starts in ${timeUntilStart} minutes")
    }
    
    private fun sendTomorrowNotification(task: ScheduleItem) {
        println("\n=== TOMORROW'S FIRST TASK ===")
        println("Tomorrow's first task: ${task.task}")
        println("Day: ${task.dayOfWeek}")
        println("Time: ${task.startTime} - ${task.endTime}")
        println("=============================\n")
        
        // Send desktop notification
        sendDesktopNotification("Life Budget - Tomorrow", "Tomorrow: ${task.task} at ${task.startTime}")
    }
    
    private fun sendDesktopNotification(title: String, message: String) {
        try {
            val os = System.getProperty("os.name").lowercase()
            
            when {
                os.contains("linux") -> {
                    // Linux - using notify-send
                    Runtime.getRuntime().exec(arrayOf("notify-send", title, message))
                }
                os.contains("mac") -> {
                    // macOS - using osascript
                    val script = "display notification \"$message\" with title \"$title\""
                    Runtime.getRuntime().exec(arrayOf("osascript", "-e", script))
                }
                os.contains("windows") -> {
                    // Windows - using PowerShell
                    val psCommand = "[System.Windows.Forms.MessageBox]::Show('$message', '$title')"
                    Runtime.getRuntime().exec(arrayOf("powershell", "-Command", psCommand))
                }
                else -> {
                    println("Desktop notifications not supported on this OS: $os")
                }
            }
        } catch (e: Exception) {
            println("Failed to send desktop notification: ${e.message}")
        }
    }
}
