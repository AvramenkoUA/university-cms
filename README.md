
# University CMS

## Project Overview

University CMS is a web-based university management and scheduling application developed using Java and Spring Boot.

The application is designed to manage university entities, including students, teachers, administrators, groups,
faculties, courses, buildings, rooms, and lessons.

The project follows a layered architecture and integrates database persistence, role-based access control,
database migrations, server-side rendering, and automated testing.

This project is being developed as part of my Java Backend Development training to gain practical experience
in building modern web applications.

## Development Status

This project is currently under active development. I continuously improve the existing functionality,
implement new features, refactor the codebase, and expand automated test coverage.

The project is developed incrementally, with regular code reviews and feedback from an experienced mentor.

## Technology Stack

- Java
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- Flyway
- Thymeleaf
- Bootstrap
- Maven
- JUnit 5
- Mockito
- Testcontainers
- Git


## Architecture

The application follows a layered architecture with
separation of responsibilities between components.

- Controller Layer — handles HTTP requests and responses.
- Service Layer — implements business logic.
- Repository Layer — provides database access.
- Entity Layer — represents the database domain model.
- DTO Layer — transfers data between application layers.
- Mapper Layer — converts entities into DTOs and vice versa.
- Security Layer — handles authentication and authorization.

## Implemented Features

### University Management

- Management of university entities: students, teachers,
  administrators, groups, faculties, courses, buildings,
  rooms, and lessons.
- CRUD operations for courses.
- Assignment and removal of teachers and faculties
  to and from courses.
- Web-based user interface with Thymeleaf and Bootstrap.

### Security

- User authentication with Spring Security.
- Role-based authorization (ADMIN, TEACHER, STUDENT).
- Method-level security using @PreAuthorize.
- Password hashing using BCrypt.

### Database

- PostgreSQL database integration.
- Object-relational mapping with Hibernate and Spring Data JPA.
- Database schema management with Flyway.
- Automatic sample data generation using the dev profile.
- Database configuration through environment variables.

### Testing

- Unit testing with JUnit and Mockito.
- Integration testing with Testcontainers.
- Controller testing with MockMvc.

## University Structure

The university consists of students, teachers, groups, courses, and lessons.

Students belong to groups. Teachers conduct lessons. Each lesson is connected with a course, a group, a teacher, date,
and time.

## UML Class Diagram

The UML class diagram is stored as a PNG image in this repository.

## Main User Stories

### Student can view own schedule

Given user is logged on as Student

- User can see and navigate to `My Schedule` menu
- User can select a day or month
- User should see own group schedule according to the selected date or for whole month

### Teacher can view own schedule

Given user is logged on as Teacher

- User can see and navigate to `My Schedule` menu
- User can select a day or month
- User should see own Teacher schedule according to the selected date or whole month


## Screenshots

### Login Page

![login page](screenshots/login_page.png)

### Home Page

![Home Page](screenshots/home_page.png)

### Courses

![Courses](screenshots/all_courses_view.png)

### Course Details

![Course Details](screenshots/courses_details_and_edit_panel.png)

## Getting Started

### Prerequisites

- Java (compatible with the version specified in pom.xml)
- PostgreSQL
- Maven or Maven Wrapper
- Docker (required for Testcontainers-based tests)

### Database Setup

1. Create a PostgreSQL database named `university_cms`.
2. Create a schema named `schedule`.
3. Ensure that your database user has the required permissions.

The database tables are automatically created and managed
by Flyway migrations.

### Environment Variables

Configure the following environment variables before
starting the application:

 Variable     |    Description

 DB_URL       |    PostgreSQL JDBC connection URL
 DB_USERNAME  |    Database username
 DB_PASSWORD  |    Database password

Example JDBC URL:

`jdbc:postgresql://localhost:5432/university_cms?currentSchema=schedule`

Adjust the database name and port to match your local setup.

### Running with Maven

For the initial startup, activate the `dev` profile
to populate the database with sample data:

bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev


For subsequent startups without data seeding:

bash
./mvnw spring-boot:run


### Running with IntelliJ IDEA

1. Open the project as a Maven project.
2. Open Run → Edit Configurations.
3. Configure the required environment variables.
4. For initial data seeding, add:
   `SPRING_PROFILES_ACTIVE=dev`
5. Run the application.

### Authentication

During data seeding, sample users are generated with
different roles: ADMIN, TEACHER, and STUDENT.

Generated login credentials are stored locally in
the `users.txt` file in the working directory.

This file is excluded from version control.

The data seeding mechanism is intended for local
development and demonstration purposes only.

### Accessing the Application

Open the following URL in your browser:

http://localhost:8080

### Running Tests

Ensure Docker is running before executing
Testcontainers-based integration tests.

bash
./mvnw test

