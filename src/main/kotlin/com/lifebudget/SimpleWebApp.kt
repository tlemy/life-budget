package com.lifebudget

import com.lifebudget.service.ScheduleService
import com.lifebudget.model.ScheduleItem
import java.time.LocalDateTime
import java.net.ServerSocket
import java.io.PrintWriter
import java.io.BufferedReader
import java.io.InputStreamReader

fun main() {
    val scheduleService = ScheduleService()
    val schedule = scheduleService.loadSchedule("schedule.csv")
    
    println("Starting Life Budget Web Server...")
    println("Open your phone browser and go to: http://[YOUR_IP]:8080")
    println("To find your IP, run: ip addr show")
    
    val server = ServerSocket(8080)
    println("Server running on port 8080")
    
    while (true) {
        val client = server.accept()
        Thread {
            handleRequest(client, schedule)
        }.start()
    }
}

fun handleRequest(client: java.net.Socket, schedule: List<ScheduleItem>) {
    val input = BufferedReader(InputStreamReader(client.getInputStream()))
    val output = PrintWriter(client.getOutputStream(), true)
    
    try {
        val request = input.readLine()
        
        if (request.startsWith("GET /")) {
            val currentTime = LocalDateTime.now()
            val currentTask = schedule.find { it.isActive(currentTime) }
            val timeRemaining = currentTask?.getTimeRemaining(currentTime) ?: 0
            val timeElapsed = currentTask?.getTimeElapsed(currentTime) ?: 0
            
            // Find upcoming task
            val upcomingTasks = schedule.filter { 
                val nextOccurrence = it.getNextOccurrence(currentTime.toLocalDate())
                nextOccurrence.isAfter(currentTime) && 
                nextOccurrence.toLocalDate() == currentTime.toLocalDate()
            }
            val nextTask = upcomingTasks.minByOrNull { it.getTimeUntilNext(currentTime) }
            val timeUntilNext = nextTask?.getTimeUntilNext(currentTime) ?: 0
            
            val html = """
<!DOCTYPE html>
<html>
<head>
    <title>Life Budget - Mobile</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <style>
        body { 
            font-family: Arial, sans-serif; 
            margin: 0; 
            padding: 20px; 
            background: #f0f0f0;
        }
        .container { 
            max-width: 400px; 
            margin: 0 auto; 
            background: white; 
            border-radius: 10px; 
            padding: 20px; 
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .status-bar { 
            background: #4CAF50; 
            color: white; 
            padding: 15px; 
            border-radius: 5px; 
            margin-bottom: 20px;
            text-align: center;
            font-size: 18px;
            font-weight: bold;
        }
        .task-info { 
            background: #e8f5e8; 
            padding: 15px; 
            border-radius: 5px; 
            margin-bottom: 15px;
        }
        .time-display { 
            font-size: 24px; 
            color: #2e7d32; 
            font-weight: bold;
            text-align: center;
            margin: 10px 0;
        }
        .refresh-btn { 
            background: #2196F3; 
            color: white; 
            border: none; 
            padding: 12px 24px; 
            border-radius: 5px; 
            font-size: 16px; 
            cursor: pointer;
            width: 100%;
        }
        .refresh-btn:hover { background: #1976D2; }
        .auto-refresh { 
            color: #666; 
            font-size: 12px; 
            text-align: center; 
            margin-top: 10px;
        }
        .upcoming-task { 
            background: #fff3e0; 
            padding: 15px; 
            border-radius: 5px; 
            margin-bottom: 15px;
            border-left: 4px solid #ff9800;
        }
        .free-time { 
            background: #e8f5e8; 
            padding: 15px; 
            border-radius: 5px; 
            margin-bottom: 15px;
            border-left: 4px solid #4caf50;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="status-bar">
            Life Budget - Mobile
        </div>
        
        ${if (currentTask != null) """
            <div class="task-info">
                <h3>Current Task</h3>
                <p><strong>${currentTask.task}</strong></p>
                <p>Day: ${currentTask.dayOfWeek}</p>
                <p>Time: ${currentTask.startTime} - ${currentTask.endTime}</p>
            </div>
            
            <div class="time-display">
                ${timeRemaining} minutes remaining
            </div>
            
            <div class="time-display">
                ${timeElapsed} minutes elapsed
            </div>
        """ else """
            <div class="task-info">
                <h3>No Current Task</h3>
                <p>You're not scheduled for anything right now.</p>
            </div>
        """}
        
        ${if (nextTask != null) """
            <div class="upcoming-task">
                <h3>Next Task</h3>
                <p><strong>${nextTask.task}</strong></p>
                <p>Day: ${nextTask.dayOfWeek}</p>
                <p>Time: ${nextTask.startTime} - ${nextTask.endTime}</p>
                <div class="time-display">
                    Starts in ${timeUntilNext} minutes
                </div>
            </div>
        """ else """
            <div class="free-time">
                <h3>Free Time</h3>
                <p><strong>No upcoming tasks</strong></p>
                <p>No upcoming tasks scheduled for today.</p>
                <div class="time-display">
                    Enjoy your free time! 🎉
                </div>
            </div>
        """}
        
        <button class="refresh-btn" onclick="location.reload()">
            Refresh
        </button>
        
        <div class="auto-refresh">
            Auto-refreshes every 30 seconds
        </div>
    </div>
    
    <script>
        // Auto-refresh every 30 seconds
        setTimeout(function() {
            location.reload();
        }, 30000);
        
        // Show notification if supported
        if ('Notification' in window) {
            if (Notification.permission === 'granted') {
                // Already granted
            } else if (Notification.permission !== 'denied') {
                Notification.requestPermission();
            }
        }
    </script>
</body>
</html>
            """.trimIndent()
            
            output.println("HTTP/1.1 200 OK")
            output.println("Content-Type: text/html")
            output.println("Content-Length: ${html.length}")
            output.println("")
            output.println(html)
        } else {
            output.println("HTTP/1.1 404 Not Found")
            output.println("Content-Type: text/plain")
            output.println("")
            output.println("Not Found")
        }
    } catch (e: Exception) {
        output.println("HTTP/1.1 500 Internal Server Error")
        output.println("Content-Type: text/plain")
        output.println("")
        output.println("Error: ${e.message}")
    } finally {
        client.close()
    }
}
