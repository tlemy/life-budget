# Life Budget - Schedule App

This project is a schedule app written in Kotlin that helps you manage your daily tasks and stay on track with your schedule.

## Features

- Load schedule from CSV files
- Real-time notifications for current tasks
- Time tracking (remaining and elapsed time)
- Upcoming task notifications
- Clean, simple interface

## Project Structure

```
life-budget/
├── src/
│   ├── main/
│   │   ├── kotlin/com/lifebudget/
│   │   │   ├── Main.kt
│   │   │   ├── model/
│   │   │   │   └── ScheduleItem.kt
│   │   │   └── service/
│   │   │       ├── ScheduleService.kt
│   │   │       └── NotificationService.kt
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── kotlin/com/lifebudget/
│           └── ScheduleServiceTest.kt
├── schedule.csv
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Gradle 8.5 or higher

### Running the Application

1. Clone the repository
2. Update the `schedule.csv` file with your tasks
3. Run the application:
   ```bash
   ./gradlew run
   ```

### Schedule CSV Format

The schedule should be a CSV file with the following format:
```csv
id,task,start_time,end_time,description
1,Morning Workout,2024-01-15 07:00,2024-01-15 08:00,30 minutes cardio + 30 minutes strength training
2,Breakfast,2024-01-15 08:00,2024-01-15 08:30,Healthy breakfast with protein
```

- `id`: Unique identifier for the task
- `task`: Name of the task
- `start_time`: Start time in format "yyyy-MM-dd HH:mm"
- `end_time`: End time in format "yyyy-MM-dd HH:mm"
- `description`: Optional description of the task

## Development

### Building
```bash
./gradlew build
```

### Testing
```bash
./gradlew test
```

### Running Tests
```bash
./gradlew test
```

## License

This project is open source and available under the MIT License.