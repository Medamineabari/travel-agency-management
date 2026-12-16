<div align="center">

# ✈️ Travel Agency Management System

**Full-stack web application to manage travel agencies, clients, destinations, trips and reservations**

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![H2](https://img.shields.io/badge/H2-in--memory-09476B?style=for-the-badge)

[![CI](https://github.com/Medamineabari/travel-agency-management/actions/workflows/ci.yml/badge.svg)](https://github.com/Medamineabari/travel-agency-management/actions/workflows/ci.yml)

</div>

## Project Overview

A university mini-project developed **in collaboration by Tammem Ben Youssef and Mohamed Amine Abari**. A React interface consumes a Spring Boot REST API backed by an H2 database. The interface is in French.

## Main Features

- Create, read, update and delete agencies, clients, destinations, trips and reservations.
- Capacity control: confirmed reservations cannot exceed the seats of a trip.
- Date consistency: a return date cannot precede the departure date.
- Search in every list, summary cards and upcoming departures.
- Trips filtered by destination or departure date, reservations by client or trip (API).
- Input validation and structured JSON errors.
- Sample data loaded at startup.

## Technologies

| Layer | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 3.4.5, Spring Web, Spring Data JPA, Bean Validation, Maven |
| Database | H2 (in memory) |
| Frontend | React 18, Vite, Lucide icons |
| Testing | JUnit 5, MockMvc, Vitest, Testing Library, Postman |

## Architecture

```text
React UI ──HTTP/JSON──> Controllers ──> Services ──> Repositories ──> H2
```

```text
├── src/main/java/tn/agencevoyage/
│   ├── controller/  service/  repository/
│   ├── model/  dto/  exception/
├── src/main/resources/   # configuration and built frontend (static/)
├── src/test/             # API tests
├── frontend/             # React source and tests
├── postman/              # API collection
├── docs/                 # screenshots and report
└── pom.xml
```

## Database Model

```mermaid
erDiagram
    AGENCES ||--o{ VOYAGES : offers
    DESTINATIONS ||--o{ VOYAGES : hosts
    CLIENTS ||--o{ RESERVATIONS : makes
    VOYAGES ||--o{ RESERVATIONS : receives
    AGENCES { long id PK
              string nom
              string adresse
              string email UK
              string telephone }
    CLIENTS { long id PK
              string nom
              string prenom
              string email UK
              string telephone
              date dateInscription }
    DESTINATIONS { long id PK
              string nom
              string pays
              string description
              decimal prixBase }
    VOYAGES { long id PK
              string reference UK
              string titre
              date dateDepart
              date dateRetour
              decimal prix
              int capacite
              long agence_id FK
              long destination_id FK }
    RESERVATIONS { long id PK
              string numero UK
              date dateReservation
              int nombreVoyageurs
              string statut
              long client_id FK
              long voyage_id FK }
```

## API Endpoints

Base URL: `http://localhost:8080`. Each resource (`agences`, `clients`, `destinations`, `voyages`, `reservations`) provides:

| Method | Path | Success |
|---|---|---|
| GET | `/api/{resource}` | 200 |
| GET | `/api/{resource}/{id}` | 200 |
| POST | `/api/{resource}` | 201 |
| PUT | `/api/{resource}/{id}` | 200 |
| DELETE | `/api/{resource}/{id}` | 204 |

Additional queries:

| Method | Path |
|---|---|
| GET | `/api/voyages?dateDepartApres=YYYY-MM-DD` (on or after the date) |
| GET | `/api/voyages/destination/{destinationId}` |
| GET | `/api/reservations/client/{clientId}` |
| GET | `/api/reservations/voyage/{voyageId}` |

Errors: `400` invalid data, `404` not found, `409` business or integrity conflict.

## Installation Guide

**Requirements:** JDK 17+, Maven 3.6.3+, and Node.js 22.12+ (only for frontend work).

```bash
git clone https://github.com/Medamineabari/travel-agency-management.git
cd travel-agency-management
mvn spring-boot:run
```

Open http://localhost:8080. The built frontend is served by Spring Boot.

## Backend Configuration

Settings are in `src/main/resources/application.properties`. No environment variables are required.

- H2 console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:agencevoyage`, user `sa`, empty password

Data is **reset at every restart**. The open H2 console and empty password are for local development only.

## Frontend Configuration

```bash
cd frontend
npm ci
npm run dev     # http://127.0.0.1:5173, proxies /api to port 8080
npm run build   # writes to ../src/main/resources/static
```

## Running Tests

```bash
mvn test                      # backend API tests
cd frontend && npm ci && npm test   # frontend tests
```

## Postman Collection

Import `postman/Agence-Voyage.postman_collection.json`, start the backend, then run the collection in order on a freshly started application. The `baseUrl` variable defaults to `http://localhost:8080`.

## Screenshots

| Trips | Reservations |
|---|---|
| ![Trips](docs/screenshots/voyages.png) | ![Reservations](docs/screenshots/reservations.png) |
| **Destinations** | **Clients** |
| ![Destinations](docs/screenshots/destinations.png) | ![Clients](docs/screenshots/clients.png) |

![Agencies](docs/screenshots/agences.png)

*Sample data is fictitious.*

Full report (in French): [docs/compte_rendu.pdf](docs/compte_rendu.pdf)

## Known Limitations

- No authentication or authorization.
- In-memory database only.
- No online demo.

## Author

**Mohamed Amine Abari** · [GitHub](https://github.com/Medamineabari) · [Portfolio](https://medamineabari.github.io/)

Developed in collaboration with **Tammem Ben Youssef**.
