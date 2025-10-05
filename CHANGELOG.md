# Changelog

All notable changes to this project will be documented in this file.

## [1.0.0] - 2024-01-15

### Added
- Initial project structure
- Schedule loading from CSV files
- Notification system for current and upcoming tasks
- Time tracking for active tasks
- Gradle build configuration
- Unit tests for core functionality
- Sample schedule CSV file

### Features
- Load schedule from CSV file with format: id, task, start_time, end_time, description
- Monitor current active tasks
- Send notifications every 5 minutes for active tasks
- Show time remaining and elapsed for current tasks
- Notify about upcoming tasks 5 minutes before they start
- Support for task descriptions

### Technical Details
- Built with Kotlin and Gradle
- Uses OpenCSV for CSV parsing
- Timer-based notification system
- Clean architecture with separate model, service, and main packages
