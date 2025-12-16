# Notion to SQL ETL

ETL in Java / Spring Boot to synchronize workout data from a Notion database to an SQL database
(PostgreSQL by default). Designed to later consume this data from dashboards (Metabase, Grafana, etc.) or
custom applications.

## Stack

- Java 21
- Spring Boot 3.5
- Spring Web / WebFlux
- Spring Data JPA
- Flyway
- PostgreSQL (can be adapted to other SQL engines)
- Notion API

## Quick Setup

1. Create SQL database (PostgreSQL):
   - Create empty schema.
   - Configure environment variables:

   ```bash
   export JDBC_URL="jdbc:postgresql://localhost:5432/fitness"
   export DB_USER="fitness"
   export DB_PASSWORD="fitness"
   ```

2. Create Notion integration and a database for your workouts.
   Recommended properties:

   | Property  | Type   | Description                         |
   |-----------|--------|-------------------------------------|
   | Date      | Date   | Workout date                        |
   | Day       | Select | Day type (monday_fb, thursday_torso, etc.) |
   | Exercise  | Title  | Exercise name                       |
   | Set       | Number | Set number (1, 2, 3...)             |
   | Weight    | Number | Weight used (kg)                    |
   | Reps      | Number | Repetitions                         |
   | RPE       | Number | Perceived intensity (1–10)          |
   | Notes     | Text   | Optional comments                   |

   Environment variables for Notion:

   ```bash
   export NOTION_API_KEY="secret_xxx"
   export NOTION_DATABASE_ID="xxxxxxxxxxxxxxxxxxxx"
   ```

3. Run Flyway migrations and start the app:

   ```bash
   mvn clean package
   java -jar target/notion-to-sql-etl-0.1.0-SNAPSHOT.jar
   ```

   Flyway will create the `workout_set` table automatically.

## Usage

- Automatic ETL via scheduler (configurable cron through `etl.cron` in `application.properties`).
- Manual ETL via REST endpoint:

  ```bash
  curl -X POST http://localhost:8080/api/etl/run
  ```

## TODOs

- Implement real mapping from raw Notion API response to `NotionPageDto`.
- Add unit tests for `WorkoutSetService` and ETL pipeline.
- Add Dockerfile / docker-compose for simple deployments.
