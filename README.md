# Scamino Casino

A simple casino website with **spin the wheel**, built as three cooperating microservices. This is a group project for the course Backend Programming Part 2 at YRGO.

## Contents

- [Architecture](#architecture)
- [Tech stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting started](#getting-started)
- [Start everything with the script](#start-everything-with-the-script)
- [Start the services manually](#start-the-services-manually)
- [Open the application](#open-the-application)
- [API overview](#api-overview)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)
- [Team](#team)

---

## Architecture

The system is split into three separate Spring Boot services. Each service has its own responsibility, its own database and its own port. The services talk to each other over REST and only share the **user id** (a `Long`). No service reads another service's database.

| Service | Folder | Responsibility | Port | Database |
|---|---|---|---|---|
| **user-service** | `User-Service/` | Players and roles: register, read, update, delete | `8081` | H2 (in memory) |
| **transaction-service** | `transaction-service/` | Balances and transactions (bets and winnings) | `8082` | H2 (in memory) |
| **game-service** | `game-service/` | The game itself: decides the result of the wheel | `8083` | PostgreSQL (Docker) |

How a game round works:

1. The player is registered in user-service and is identified by their id.
2. game-service asks transaction-service to deduct the bet.
3. game-service draws the result of the wheel.
4. If the player wins, the winnings are paid out through transaction-service.

## Tech stack

- Java 21 and Maven (the Maven Wrapper is included, you do not need to install Maven)
- Spring Boot 4, Spring Web (REST), Spring Data JPA / Hibernate
- Bean Validation, BCrypt for password hashing
- SQL databases: PostgreSQL (game-service, runs in Docker) and H2 in memory (user-service, transaction-service)
- Docker Compose for the database
- Frontend: HTML, CSS and JavaScript that call the services' REST APIs

## Prerequisites

- **Java 21** (check with `java -version`)
- **Git**
- **Docker** (Docker Desktop on Windows/macOS) for the PostgreSQL database
- Ports `8081`, `8082`, `8083` and `5432` must be free

## Getting started

```bash
git clone https://github.com/Alienoro/ScaminoCasino.git
cd ScaminoCasino
```

Make sure Docker is running before you start anything. On Windows and macOS this means starting Docker Desktop and waiting until it reports that it is ready.

## Start everything with the script

Run the script from the project root (`ScaminoCasino/`). It does the following:

1. Checks that Docker is installed and running.
2. Starts the PostgreSQL database with `docker compose` and waits until it is ready.
3. Starts the services one by one: user-service first, then transaction-service and game-service. It waits for each port to open before it continues.

### Windows (PowerShell)

```powershell
.\start.ps1
```

If PowerShell refuses to run the script (execution policy):

```powershell
powershell -ExecutionPolicy Bypass -File .\start.ps1
```

Each service opens in its own PowerShell window. Close the window, or press `Ctrl+C` in it, to stop that service.

### Linux, macOS, WSL and Git Bash

```bash
chmod +x start.sh   # only needed the first time
./start.sh
```

The services run in the background and write their logs to the `logs/` folder (for example `logs/game-service.log`). Press `Ctrl+C` to stop them.

Wait until each service reports `Started ...Application` (about 15-20 seconds) before you use the site.

### Stopping the database

The script does not stop the database. When you are done:

```bash
docker compose down
```

Add `-v` (`docker compose down -v`) to also delete the database data.

## Start the services manually

### 1. Start the database

From the project root:

```bash
docker compose up -d --wait
```

### 2. Start each service

Go into the service's folder and start it with the Maven Wrapper. Start **user-service first**, because the other services call it.

**Windows (PowerShell):**

```powershell
cd User-Service
.\mvnw.cmd spring-boot:run
```

**Linux, macOS, WSL:**

```bash
cd User-Service
./mvnw spring-boot:run
```

Repeat in a new terminal for `transaction-service` and `game-service`.

## Open the application

- user-service with the start page and player management: <http://localhost:8081/>


## API overview

### user-service (`http://localhost:8081`)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Create a user (201) |
| `GET` | `/api/users` | List all users |
| `GET` | `/api/users/{id}` | Get one user (404 if it does not exist) |
| `PUT` | `/api/users/{id}` | Update email and/or password |
| `DELETE` | `/api/users/{id}` | Delete a user (204) |

Example (PowerShell):

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/register `
  -ContentType "application/json" `
  -Body '{"username":"anna","email":"anna@test.se","password":"hemligt1"}'
```

Errors are returned as JSON with an `error` field: `404` when something is missing, `409` when the username is taken and `400` for invalid input.

### transaction-service (`http://localhost:8082`)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/transactions` | Create a transaction, for example a bet or a win (201) |
| `GET` | `/api/transactions` | List all transactions |
| `GET` | `/api/transactions/{id}` | Get one transaction |
| `GET` | `/api/transactions/user/{userId}` | List all transactions for a user |
| `GET` | `/api/transactions/session/{gameSessionId}` | List all transactions for a game session |
| `PUT` | `/api/transactions/{id}` | Update a transaction |
| `DELETE` | `/api/transactions/{id}` | Delete a transaction (204) |


### game-service (`http://localhost:8083`)


| Method | Path | Description |
|---|---|---|
| `GET` | `/api/games` | List all games |
| `GET` | `/api/games/{id}` | Get one game |
| `POST` | `/api/games` | Create a game (201) |
| `PUT` | `/api/games/{id}` | Update a game |
| `DELETE` | `/api/games/{id}` | Delete a game (204) |


## Configuration

| Setting | Value |
|---|---|
| user-service | port `8081`, H2 in memory |
| transaction-service | port `8082`, H2 in memory, calls user-service at `http://localhost:8081/api/users` |
| game-service | port `8083`, calls user-service at `http://localhost:8081` and transaction-service at `http://localhost:8082` |
| PostgreSQL (game-service) | `localhost:5432`, database `scamino_game_db`, user `postgres`, password `ditt_losenord` |

The database values are defined in `docker-compose.yml` and must match `game-service/src/main/resources/application.properties`. If you change one, change the other.

**Note:** user-service and transaction-service use H2 in memory, so their data is lost every time the service is stopped. Only the game-service data in PostgreSQL is kept between runs.

## Troubleshooting

| Problem | Solution |
|---|---|
| `Connection to localhost:5432 refused` in game-service | The database is not running. Start Docker, then run the start script or `docker compose up -d --wait`. |
| `Docker is not running` | Start Docker Desktop, wait until it is ready and run the script again. |
| `Port ... was already in use` | A service is already running. Stop it, or find the process: `netstat -ano \| findstr :8081` (Windows) or `lsof -i :8081` (Linux/macOS). |
| Port `5432` is already in use | Another PostgreSQL is running on your machine. Stop it, or change the port mapping in `docker-compose.yml` and the URL in game-service. |
| `Permission denied` on `mvnw` or `start.sh` | Run `chmod +x mvnw start.sh`. |
| `bad interpreter` or `^M` when running `start.sh` | The file has Windows line endings. Run `sed -i 's/\r$//' start.sh`. |
| `.\start.ps1 cannot be loaded` | Run it with `-ExecutionPolicy Bypass` as shown above. |
| `mvnw clean` fails on `target\classes` | The folder is often locked by OneDrive or IntelliJ. Keep the project outside OneDrive and stop the running app first. |
| Wrong Java version | Install Java 21 and check with `java -version`. |
| A service reports that user-service is missing | Start user-service first and wait until it has started. |
| Changed the database password and now the login fails | The old password is stored in the Docker volume. Run `docker compose down -v` once and start again. |
| `curl` from WSL cannot reach an app running on Windows | Use PowerShell (`Invoke-RestMethod` or `curl.exe`). |

## Team

This project was made by Vianca, Sebastian and Tobias.T . We split the work by service and worked in separate branches in a shared GitHub repository. At the end we pair-programmed together to connect the services and build the frontend.