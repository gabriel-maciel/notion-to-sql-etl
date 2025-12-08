# Notion to SQL ETL

ETL en Java / Spring Boot para sincronizar datos de entrenamiento desde una database de Notion hacia una base SQL
(PostgreSQL por defecto). Pensado para luego consumir esta data desde dashboards (Metabase, Grafana, etc.) o
aplicaciones propias.

## Stack

- Java 17
- Spring Boot 3
- Spring Web / WebFlux
- Spring Data JPA
- Flyway
- PostgreSQL (puede adaptarse a otros motores SQL)
- Notion API

## Configuración rápida

1. Crear base de datos SQL (PostgreSQL):
   - Crear schema vacío.
   - Configurar las variables de entorno:

   ```bash
   export JDBC_URL="jdbc:postgresql://localhost:5432/fitness"
   export DB_USER="fitness"
   export DB_PASSWORD="fitness"
   ```

2. Crear integración de Notion y una database para tus entrenamientos.
   Propiedades recomendadas:

   | Propiedad  | Tipo   | Descripción                         |
   |-----------|--------|-------------------------------------|
   | Fecha     | Date   | Fecha del entrenamiento             |
   | Día       | Select | Tipo de día (lunes_fb, jueves_torso, etc.) |
   | Ejercicio | Title  | Nombre del ejercicio                |
   | Serie     | Number | N° de serie (1, 2, 3...)            |
   | Peso      | Number | Peso usado (kg)                     |
   | Reps      | Number | Repeticiones                        |
   | RPE       | Number | Intensidad percibida (1–10)         |
   | Notas     | Text   | Comentarios opcionales              |

   Variables de entorno para Notion:

   ```bash
   export NOTION_API_KEY="secret_xxx"
   export NOTION_DATABASE_ID="xxxxxxxxxxxxxxxxxxxx"
   ```

3. Ejecutar migraciones Flyway y levantar la app:

   ```bash
   mvn clean package
   java -jar target/notion-to-sql-etl-0.1.0-SNAPSHOT.jar
   ```

   Flyway creará la tabla `workout_set` automáticamente.

## Uso

- ETL automático por scheduler (cron configurable mediante `etl.cron` en `application.properties`).
- ETL manual vía endpoint REST:

  ```bash
  curl -X POST http://localhost:8080/api/etl/run
  ```

## TODOs

- Implementar mapeo real de la respuesta cruda de Notion API hacia `NotionPageDto`.
- Añadir tests de unidad para `WorkoutSetService` y el pipeline ETL.
- Añadir Dockerfile / docker-compose para despliegues sencillos.
