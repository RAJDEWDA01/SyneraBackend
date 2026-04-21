# MY-FIRST-API Backend Documentation

This document explains the Spring Boot backend used by the Synera Lite Android chat app. The Android frontend lives in `D:\SyneraLite`; this backend lives in `D:\my-first-api`.

For the full frontend + backend architecture document, also see:

```text
D:\SyneraLite\PROJECT_DOCUMENTATION.md
```

## 1. Backend Purpose

`MY-FIRST-API` is the server for Synera Lite. It provides:

- User registration
- Username-based login
- User profile lookup
- Contact list API
- Chat history API
- Message persistence
- Real-time chat over STOMP WebSocket
- Typing events
- Health check endpoint

The backend runs locally on:

```text
http://127.0.0.1:8081
```

## 2. Tech Stack

- Java 25
- Spring Boot 4.0.4
- Spring Web MVC
- Spring Data JPA
- Hibernate ORM
- MySQL
- Spring WebSocket
- STOMP messaging
- Springdoc OpenAPI / Swagger UI
- Maven Wrapper

## 3. Main Folders

```text
D:\my-first-api
  pom.xml
  mvnw
  mvnw.cmd
  src\main\java\com\raj\my_first_api
  src\main\resources\application.properties
  src\test\java
```

Do not edit generated files in:

```text
D:\my-first-api\target\classes
```

Edit source files in:

```text
D:\my-first-api\src\main
```

## 4. Important Files

- `MyFirstApiApplication.java`: Spring Boot entry point.
- `HealthController.java`: health/status API.
- `UserController.java`: users, login, registration, profile lookup.
- `MessageController.java`: REST message save, inbox, chat history.
- `ChatController.java`: WebSocket/STOMP chat, typing, read receipts.
- `WebSocketConfig.java`: WebSocket endpoint and message broker setup.
- `User.java`: JPA entity for users.
- `Message.java`: JPA entity for messages.
- `UserRepository.java`: JPA access for users.
- `MessageRepository.java`: JPA access for messages.
- `UserResponse.java`: safe response object that hides passwords.
- `MessageResponse.java`: response object for messages.
- `CreateUserRequest.java`: JSON request model for user creation.
- `CreateMessageRequest.java`: JSON request model for message creation.

## 5. Configuration

Configuration file:

```text
src\main\resources\application.properties
```

Current important values:

```properties
spring.application.name=my-first-api
server.port=8081
spring.datasource.url=${SYNERA_DB_URL:jdbc:mysql://localhost:3306/apidb}
spring.datasource.username=${SYNERA_DB_USERNAME:root}
spring.datasource.password=${SYNERA_DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false
```

Environment variables can override database settings:

- `SYNERA_DB_URL`
- `SYNERA_DB_USERNAME`
- `SYNERA_DB_PASSWORD`

For local development, set your MySQL password before running the backend:

```powershell
$env:SYNERA_DB_PASSWORD="your_mysql_password"
```

For production or public sharing, do not store real database passwords in source files.

## 6. Database

Database name:

```text
apidb
```

Create database if missing:

```sql
CREATE DATABASE apidb;
```

Hibernate creates/updates tables because:

```properties
spring.jpa.hibernate.ddl-auto=update
```

## 7. Data Model

### User

Entity: `User.java`

Fields:

- `id`: primary key.
- `username`: unique login/contact name.
- `email`: unique email.
- `password`: database field hidden from JSON with `@JsonIgnore`.
- `createdAt`: created timestamp.

### Message

Entity: `Message.java`

Fields:

- `id`: primary key.
- `content`: message body.
- `sender`: user who sent the message.
- `receiver`: user who receives the message.
- `timestamp`: created timestamp.

Indexes:

- `idx_sender`
- `idx_receiver`

## 8. REST API Details

### Health

```http
GET /api/health
GET /
```

Checks if backend is running.

### Register User

```http
POST /api/users/register?username={username}
POST /api/users/signup?username={username}
POST /api/users?username={username}
```

Username rules:

```text
[A-Za-z0-9_]{3,24}
```

If user already exists, backend returns the existing user. If the username is invalid, backend returns `400`.

### Login User

```http
POST /api/users/login?username={username}
```

Current login model:

- Looks up user by username.
- Returns user if found.
- Returns `404` if not found.
- Does not check a password yet.
- Does not return a JWT yet.

This is a demo/simple session model. The Android app stores returned `userId` in `SharedPreferences`.

### List Users

```http
GET /api/users
```

Used by Android contact picker.

### Get Profile

```http
GET /api/users/{id}
```

Used by Android profile screen.

### Save Message

```http
POST /api/messages
```

Example:

```json
{
  "senderId": 1,
  "receiverId": 2,
  "content": "Hello"
}
```

The backend validates:

- Content is not blank.
- Sender exists.
- Receiver exists.

### Chat History

```http
GET /api/messages/{user1}/{user2}
```

Returns all messages between two users in oldest-to-newest order.

### Inbox

```http
GET /api/messages/inbox/{userId}?page=0&size=5
```

Returns paged received messages.

## 9. WebSocket/STOMP Details

WebSocket config:

```java
registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
registry.enableSimpleBroker("/topic", "/queue");
registry.setApplicationDestinationPrefixes("/app");
```

Android debug WebSocket URL:

```text
ws://127.0.0.1:8081/ws/websocket
```

The `/websocket` suffix is used because the backend enables SockJS.

### Chat Send

Android sends to:

```text
/app/chat
```

Backend method:

```text
ChatController.processMessage()
```

Backend saves message and sends it to:

```text
/queue/messages/user/{receiverId}
```

### Typing Send

Android sends to:

```text
/app/typing
```

Backend forwards to:

```text
/queue/typing/user/{receiverId}
```

Typing events are not saved.

### Read Receipts

Backend supports:

```text
/app/read-receipt
/queue/read-receipts/user/{peerId}
```

The simplified Android UI does not currently use read receipts.

## 10. Networking With Physical Phones

The backend runs on the Windows machine at:

```text
127.0.0.1:8081
```

The Android app also uses:

```text
http://127.0.0.1:8081/
ws://127.0.0.1:8081/ws/websocket
```

On a physical phone, `127.0.0.1` normally means the phone itself. To make it point to the laptop backend, use:

```powershell
adb reverse tcp:8081 tcp:8081
```

For a specific phone:

```powershell
adb -s DEVICE_SERIAL reverse tcp:8081 tcp:8081
```

This forwards phone traffic from `127.0.0.1:8081` to the laptop backend.

## 11. Run Backend

```powershell
cd D:\my-first-api
.\mvnw.cmd spring-boot:run
```

## 12. Test Backend

```powershell
cd D:\my-first-api
.\mvnw.cmd test
```

## 13. Health Check

```powershell
Invoke-RestMethod http://127.0.0.1:8081/api/health
```

Expected:

```json
{
  "status": "UP",
  "service": "Synera API"
}
```

## 14. Android Connection Summary

Frontend folder:

```text
D:\SyneraLite
```

Android uses:

- Retrofit for REST.
- STOMP client for WebSocket.
- `AppSession` for local user session.
- Contact picker from `GET /api/users`.
- Chat history from `GET /api/messages/{user1}/{user2}`.
- Live messages through `/app/chat`.

## 15. Troubleshooting

### Backend Not Reachable

```powershell
Get-NetTCPConnection -LocalPort 8081 -State Listen
```

If no process is listening, restart backend:

```powershell
cd D:\my-first-api
.\mvnw.cmd spring-boot:run
```

### Phone Says Cannot Reach Server

Check:

```powershell
adb devices -l
adb reverse --list
Invoke-RestMethod http://127.0.0.1:8081/api/health
```

Fix:

```powershell
adb reverse tcp:8081 tcp:8081
```

### MySQL Error

Check that MySQL is running and database exists:

```sql
CREATE DATABASE apidb;
```

## 16. Future Backend Improvements

Recommended next backend upgrades:

1. Add real password registration.
2. Hash passwords with BCrypt.
3. Add JWT authentication.
4. Add Spring Security filters.
5. Add controller integration tests.
6. Add API error response DTOs.
7. Add Swagger documentation examples.
8. Add deployment profile for production database and HTTPS.
