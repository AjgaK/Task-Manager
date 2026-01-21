# Task Manager (Spring Boot + MongoDB)
A web-based task management system built with **Spring Boot**, **Thymeleaf** and **MongoDB**, featuring support for various task types including chores, habits, meetings, projects, and study tasks.

## Features
-   Multiple task types: Chore, Habit, Meeting, Project, Study, Miscellaneous
-   Task priority management (Low, Medium, High)
-   Task status tracking (To-do, In progress, Completed)
-   Task statistics and analytics
-   MongoDB for data persistence
-   RESTful API

## Architecture
### Project Structure

```
TaskManager/
├── src/main/java/com/example/nbd_projekt/
│   ├── config/          # Configuration classes (DataSeeder)
│   ├── controller/      # REST API controllers
│   ├── dto/             # Data Transfer Objects
│   ├── exception/       # Custom exceptions
│   ├── model/           # Domain models (Task hierarchy)
│   │   ├── Task.java              # Base task entity
│   │   ├── ChoreTask.java         # Household chores
│   │   ├── HabitTask.java         # Recurring habits
│   │   ├── MeetingTask.java       # Meetings with participants
│   │   ├── OtherTask.java         # Miscellaneous tasks
│   │   ├── ProjectTask.java       # Project-based tasks
│   │   ├── StudyTask.java         # Study/learning tasks
│   │   ├── TaskPriority.java      # Priority enum
│   │   ├── TaskStatus.java        # Status enum
│   │   ├── TaskType.java          # Task type enum
│   │   └── TaskStatistics.java    # Statistics model
│   ├── repository/      # MongoDB repositories
│   └── service/         # Business logic layer
└── src/main/resources/
    └── application.properties     # Application configuration
```
## Database Structure

### Collections

The application uses a single MongoDB collection: **`tasks`**

### Data Model

#### Base Task Schema

```json
{
  "id": "String",
  "title": "String",
  "priority": "LOW | MEDIUM | HIGH",
  "status": "TODO | IN_PROGRESS | COMPLETED",
  "taskType": "CHORE | HABIT | MEETING | PROJECT | STUDY | OTHER",
  "deadline": "LocalDateTime",
  "tags": "List<String>",
  "lastUpdated": "LocalDateTime"
}

```

#### Specialized Task Types

**ChoreTask** - Household chores

```json
{
  "choreType": "String",
  "estimatedEffort": "String",
  "frequency": "Integer"
}

```

**HabitTask** - Recurring habits

```json
{
  "habitType": "String (DAILY, WEEKLY, etc.)"
}

```

**MeetingTask** - Meetings

```json
{
  "location": "String",
  "agenda": "String",
  "meetingType": "String"
}

```

**ProjectTask** - Projects

```json
{
  "projectName": "String",
  "estimatedHours": "Integer"
}

```

**StudyTask** - Study tasks

```json
{
  "subject": "String",
  "examDate": "LocalDateTime"
}
```
**OtherTask** - Miscellaneous tasks

```json
{
  "customLabel": "String"
}
```

### Database Seeding

The application includes a `DataSeeder` component that automatically populates the database with sample data on startup.

#### Sample Data Volume

-   **Total Tasks**: 18 tasks
-   **2–3** per task type
-   **Mixed**: priorities, statuses, deadlines
-   Includes overdue tasks


## Prerequisites

-   Java 17 or higher
-   Docker and Docker Compose
-   Maven (if running without Docker)

## Launch Instructions

### Using Docker Compose

1.  **Clone the repository**

    ```bash
    git clone <repository-url>
    cd TaskManager
    
    ```

2.  **Build and run with Docker Compose**

    ```bash
    docker-compose up --build
    
    ```

3.  **Access the application**

    -   Application: http://localhost:8080
    -   MongoDB: localhost:27017

### Running Locally

1.  **Start MongoDB**

    ```bash
    docker run -d \
      --name mongodb \
      -p 27017:27017 \
      -e MONGO_INITDB_ROOT_USERNAME=admin \
      -e MONGO_INITDB_ROOT_PASSWORD=password123 \
      mongo:7.0
    
    ```

2.  **Build the application**

    ```bash
    mvn clean package
    
    ```

3.  **Run the application**

    ```bash
    java -jar target/TaskManager-0.0.1-SNAPSHOT.jar
    
    ```