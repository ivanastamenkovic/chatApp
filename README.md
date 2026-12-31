# chatApp

A full-stack real-time messaging application inspired by WhatsApp. It supports private and group conversations, voice messages, reactions and replies, along with an admin panel for account approval and usage analytics.

chatApp consists of an Angular client, a Spring Boot REST and WebSocket backend, and a separate Spring Boot microservice that stores and streams voice messages.

## Features

**Messaging.** One-to-one conversations with real-time delivery, sent / delivered / read indicators, unread counters, replies, forwarding, emoji reactions, starred messages and search within a conversation.

**Groups.** Group creation with member and admin roles, invite links that can be regenerated, editable group details, and system messages for membership and group changes.

**Voice messages.** In-browser recording, playback with HTTP range support, and forwarding to other conversations or groups.

**Accounts.** Registration with administrator approval, JWT authentication, profile editing, password change with email notification, and user search.

**Administration.** Approving, rejecting, blocking and unblocking users, plus an analytics dashboard with message trends by day, week, month or year, and rankings of the most active users and groups.

## Tech Stack

| Layer | Technologies |
|-------|--------------|
| Frontend | Angular 21, TypeScript, SCSS, RxJS, Chart.js |
| Backend | Java 17, Spring Boot 4, Spring Security, Spring Data JPA |
| Voice service | Java 17, Spring Boot 4, file system storage |
| Database | PostgreSQL, one database per service |
| Real-time | WebSocket with STOMP and SockJS |
| Authentication | JWT (JJWT), BCrypt password hashing |

## Architecture

```mermaid
flowchart LR
    Client["Angular client<br/>:4200"]
    Backend["Backend<br/>:8080"]
    Voice["Voice service<br/>:8081"]
    MainDB[("chatapp_db")]
    VoiceDB[("chatapp_voice")]
    Files[/"voice-storage"/]

    Client -->|"REST, WebSocket"| Backend
    Client -->|"Upload, stream"| Voice
    Voice -->|"Group access check"| Backend
    Backend -->|"Delete recording"| Voice
    Backend --> MainDB
    Voice --> VoiceDB
    Voice --> Files
```

The backend issues JWTs and the voice service validates them with the same secret, so `jwt.secret` must be identical in both services.

## Getting Started

### Prerequisites

You need JDK 17 or newer, Node.js 22 with npm, and Docker for running PostgreSQL. Maven does not have to be installed because the repository includes the Maven Wrapper.

If the Maven Wrapper reports that `JAVA_HOME` is not defined correctly, set it to your JDK installation directory.

### 1. Clone the repository

```bash
git clone https://github.com/ivanastamenkovic/chatApp.git
cd chatApp
```

### 2. Set up the databases

Start PostgreSQL in a Docker container:

```bash
docker run -d --name chatapp-postgres \
  -e POSTGRES_PASSWORD=password \
  -p 127.0.0.1:5433:5432 \
  -v chatapp-pgdata:/var/lib/postgresql/data \
  postgres:16
```

Wait a few seconds for PostgreSQL to start, then create one database per service:

```bash
docker exec chatapp-postgres psql -U postgres -c "CREATE DATABASE chatapp_db;"
docker exec chatapp-postgres psql -U postgres -c "CREATE DATABASE chatapp_voice;"
```

These values match the default configuration, and tables are created automatically on first startup. The data is kept in a Docker volume, so later you only need to run `docker start chatapp-postgres`.

You can also use an existing PostgreSQL installation. In that case, create the same two databases and adjust the connection settings in the next step.

### 3. Configure the services

Adjust the following properties in `backend/src/main/resources/application.properties` and `voice-service/src/main/resources/application.properties` to match your environment:

| Property | Used by | Description |
|----------|---------|-------------|
| `spring.datasource.url` | both | PostgreSQL connection URL |
| `spring.datasource.username`, `spring.datasource.password` | both | Database credentials |
| `jwt.secret` | both | Base64-encoded signing key, same value in both services |
| `spring.mail.username`, `spring.mail.password` | backend | SMTP account for password change notifications (optional) |
| `voice.storage.path` | voice service | Directory for recorded audio files |

Generate your own signing key instead of using the one in the repository, for example with `openssl rand -base64 64 | tr -d '\n'`.

An administrator account with the username `admin` is created from `backend/src/main/resources/data.sql`. Before the first run, replace the BCrypt hash in that file with a hash of your own password.

### 4. Start the backend

Make sure the database container is running and that port `8080` is free.

```bash
cd backend
sh mvnw spring-boot:run
```

The backend is ready when the log shows `Started BackendApplication`.

### 5. Start the voice service

The voice service runs on port `8081`. In a second terminal, from the project root:

```bash
cd voice-service
sh ../backend/mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` and `..\backend\mvnw.cmd` instead.

### 6. Start the frontend

In a third terminal, from the project root:

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200`. Newly registered users can sign in once an administrator approves their account.

## Project Structure

```text
chatApp/
├── backend/          Spring Boot application (REST API, WebSocket, security, analytics)
├── voice-service/    Spring Boot microservice for voice messages
└── frontend/         Angular application
```

## API Overview

Every endpoint except those under `/api/auth` requires an `Authorization: Bearer <token>` header. The voice service also accepts the token as a query parameter for audio playback.

| Base path | Service | Purpose |
|-----------|---------|---------|
| `/api/auth` | backend | Registration and login |
| `/api/users` | backend | Profiles, password change, user search |
| `/api/conversations` | backend | Private conversations |
| `/api/messages`, `/api/reactions` | backend | Private messages and reactions |
| `/api/groups`, `/api/group-reactions` | backend | Groups, members, group messages and reactions |
| `/api/admin` | backend | User moderation and analytics (admin only) |
| `/ws` | backend | STOMP endpoint for real-time messages |
| `/api/voice` | voice service | Upload, streaming, cloning and deletion of recordings |

## Academic Context

chatApp was developed for the Server-Side Web Technologies and Client-Side Web Technologies courses in the Software and Information Technologies program at the Faculty of Technical Sciences, University of Novi Sad, in the 2025/2026 academic year.