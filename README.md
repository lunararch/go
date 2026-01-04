<div align="center">

# ⚫ Go Game Platform

**A full-stack implementation of the ancient strategy board game Go**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19.x-blue?logo=react)](https://reactjs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.9-blue?logo=typescript)](https://www.typescriptlang.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?logo=postgresql)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue?logo=docker)](https://www.docker.com/)

*Team 19 - KdG Integration Project 2025-2026*

</div>

---

## 📋 Table of Contents

- [⚫ Go Game Platform](#-go-game-platform)
    - [📋 Table of Contents](#-table-of-contents)
    - [🎯 Overview](#-overview)
        - [Key Highlights](#key-highlights)
    - [✨ Features](#-features)
    - [🏗 Architecture](#-architecture)
    - [🛠 Tech Stack](#-tech-stack)
        - [Backend](#backend)
        - [Frontend](#frontend)
    - [🚀 Getting Started](#-getting-started)
        - [Prerequisites](#prerequisites)
        - [Quick Start with Docker](#quick-start-with-docker)
        - [Local Development](#local-development)
        - [Environment Configuration](#environment-configuration)
    - [📁 Project Structure](#-project-structure)
    - [📖 Game Rules](#-game-rules)
        - [Objective](#objective)
        - [Basic Rules](#basic-rules)
        - [Board Sizes](#board-sizes)
    - [📚 API Documentation](#-api-documentation)
        - [Main Endpoints](#main-endpoints)
        - [Health \& Monitoring](#health--monitoring)
    - [👥 Team](#-team)

---

## 🎯 Overview

**Go** (also known as Baduk in Korean or Weiqi in Chinese) is one of the oldest board games in the world, originating in
China over 2,500 years ago. Despite its simple rules, Go is a game of profound strategic complexity and is considered
one of the most challenging board games for AI.

This implementation integrates seamlessly with the **ARC platform** for authentication, game management, and multiplayer
functionality.

### Key Highlights

- ⚫ **Multiple Board Sizes** - Support for 9×9, 13×13, and 19×19 boards
- 🤖 **AI Opponents** - Play against computer-controlled opponents
- ⏱️ **Time Controls** - Configurable game timers for competitive play
- ☁️ **Cloud Ready** - Scalable, secure, and reliable deployment

---

## ✨ Features

| Feature                      | Description                                               |
|------------------------------|-----------------------------------------------------------|
| **⚫ Stone Placement**        | Intuitive click-to-place interface on board intersections |
| **🔄 Capture Detection**     | Automatic stone capture and removal                       |
| **🚫 Ko Rule**               | Proper implementation to prevent repetitive positions     |
| **📊 Territory Calculation** | End-game scoring with territory evaluation                |
| **⏱️ Game Timers**           | Configurable time controls per player                     |
| **📈 Score Tracking**        | Real-time territory and capture counting                  |
| **💬 Real-time Updates**     | Live game state synchronization via RabbitMQ              |
| **🔐 Authentication**        | Secure login via Keycloak SSO                             |
| **🌓 Theme Support**         | Light/dark mode with system preference detection          |
| **📱 Responsive Design**     | Works on desktop, tablet, and mobile                      |

---

## 🏗 Architecture

Go follows the standard game architecture pattern for ARC platform integration.

```
┌─────────────────────────────────────────────────────────────┐
│                     ARC Platform                            │
│            (Authentication, Lobby, Achievements)            │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      Go Game Service                        │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│   ┌──────────────┐              ┌──────────────┐           │
│   │   Frontend   │◄────────────►│   Backend    │           │
│   │   (React)    │    REST      │ (Spring Boot)│           │
│   └──────────────┘              └──────────────┘           │
│                                        │                    │
│                    ┌───────────────────┼───────────────┐   │
│                    ▼                   ▼               ▼   │
│            ┌────────────┐      ┌────────────┐  ┌─────────┐ │
│            │ PostgreSQL │      │   Redis    │  │RabbitMQ │ │
│            └────────────┘      └────────────┘  └─────────┘ │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 🛠 Tech Stack

### Backend

| Technology        | Purpose                |
|-------------------|------------------------|
| Java 21           | Programming language   |
| Spring Boot 3.5.7 | Backend framework      |
| Spring Security   | OAuth2 resource server |
| Spring Data JPA   | Database ORM           |
| PostgreSQL        | Primary database       |
| Redis             | Caching layer          |
| RabbitMQ          | Message broker         |
| Lombok            | Boilerplate reduction  |
| Testcontainers    | Integration testing    |

### Frontend

| Technology       | Purpose                 |
|------------------|-------------------------|
| React 19         | UI framework            |
| TypeScript 5.9   | Type-safe JavaScript    |
| Vite             | Build tool & dev server |
| Material-UI 7    | Component library       |
| TanStack Query 5 | Server state management |
| Axios            | HTTP client             |
| Keycloak JS      | Authentication          |

---

## 🚀 Getting Started

### Prerequisites

- **Docker** & **Docker Compose** installed
- **Node.js 20+** (for local frontend development)
- **Java 21+** (for local backend development)
- **Git**

### Quick Start with Docker

1. **Clone the repository**
   ```bash
   git clone https://gitlab.com/kdg-ti/integratieproject-j3/teams-25-26/team19/go.git
   cd go
   ```

2. **Start with Docker**
   ```bash
   docker-compose up -d
   ```

3. **Access the application**

   | Application | URL |
      |-------------|-----|
   | Frontend | http://localhost:5173 |
   | Backend API | http://localhost:8081 |
   | Health Check | http://localhost:8081/actuator/health |

### Local Development

**Frontend:**

```bash
cd frontend
npm install
npm run dev
```

**Backend:**

```bash
cd backend
./gradlew bootRun
```

### Environment Configuration

Create `frontend/.env`:

```env
VITE_API_BASE_URL=http://localhost:8081
VITE_KEYCLOAK_URL=http://localhost:8080
VITE_KEYCLOAK_REALM=arc
VITE_KEYCLOAK_CLIENT_ID=go-client
```

---

## 📁 Project Structure

```
go/
├── backend/                    # Spring Boot Backend
│   ├── src/main/java/
│   │   └── be/kdg/ip3/go/
│   │       ├── ai/             # AI opponent logic
│   │       ├── api/            # REST controllers
│   │       ├── application/    # Service layer
│   │       ├── config/         # Configuration
│   │       ├── domain/         # Domain models
│   │       ├── exceptions/     # Exception handling
│   │       ├── infrastructure/ # Repositories
│   │       ├── messaging/      # RabbitMQ integration
│   │       └── shared/         # Shared utilities
│   └── src/main/resources/
│       ├── application.yml
│       ├── achievements.json
│       └── rules.md
│
├── frontend/                   # React Frontend
│   ├── src/
│   │   ├── components/         # UI components
│   │   ├── context/            # React context
│   │   ├── hooks/              # Custom hooks
│   │   ├── pages/              # Page components
│   │   ├── services/           # API clients
│   │   └── types/              # TypeScript types
│   └── package.json
│
├── docker-compose.yml
└── README.md
```

---

## 📖 Game Rules

### Objective

Control more territory on the board than your opponent by surrounding empty intersections with your stones.

### Basic Rules

| Rule          | Description                                                      |
|---------------|------------------------------------------------------------------|
| **Placement** | Players alternate placing black or white stones on intersections |
| **Liberties** | A stone must have at least one empty adjacent point to survive   |
| **Capture**   | Surround opponent's stones completely to capture them            |
| **Ko Rule**   | Cannot immediately recapture a stone that just captured yours    |
| **Passing**   | A player may pass; two consecutive passes end the game           |
| **Scoring**   | Territory + captured stones = final score                        |

### Board Sizes

| Size  | Best For                 |
|-------|--------------------------|
| 9×9   | Beginners, quick games   |
| 13×13 | Intermediate play        |
| 19×19 | Standard tournament size |

---

## 📚 API Documentation

### Main Endpoints

| Endpoint                | Method | Description       |
|-------------------------|--------|-------------------|
| `/api/games`            | POST   | Create new game   |
| `/api/games/{id}`       | GET    | Get game state    |
| `/api/games/{id}/moves` | POST   | Place a stone     |
| `/api/games/{id}/pass`  | POST   | Pass turn         |
| `/api/games/{id}/score` | GET    | Get current score |
| `/api/games/{id}`       | DELETE | End game          |

### Health & Monitoring

| Endpoint           | Description              |
|--------------------|--------------------------|
| `/actuator/health` | Application health check |
| `/actuator/info`   | Application information  |

---

## 👥 Team

**Team 19** - KdG Integration Project J3 (2025-2026)

---

<div align="center">

**Made with ❤️ by Team 19**

*KdG - Karel de Grote Hogeschool*

</div>
