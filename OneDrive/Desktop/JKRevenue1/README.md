# 🏢 JKRevenue — Jamabandi & Mutation Portal (JKRL)

An advanced, spatial-enabled Land Records Management and Mutation Workflow portal engineered for the Jammu & Kashmir Revenue Department by **BISAG-N** (Bhaskaracharya National Institute for Space Applications and Geo-informatics).

---

[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.9-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![React 19](https://img.shields.io/badge/React-19.0-61DAFB?style=for-the-badge&logo=react&logoColor=black)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Tailwind CSS v4](https://img.shields.io/badge/Tailwind_CSS-v4.0-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white)](https://tailwindcss.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-PostGIS-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Elasticsearch](https://img.shields.io/badge/Elasticsearch-9200-005571?style=for-the-badge&logo=elasticsearch&logoColor=white)](https://www.elastic.co/)
[![Redis](https://img.shields.io/badge/Redis-6379-DC382D?style=for-the-badge&logo=redis&logoColor=white)](https://redis.io/)

---

## 📖 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [System Architecture](#-system-architecture)
- [Tech Stack](#-tech-stack)
- [Project Directory Structure](#-project-directory-structure)
- [Prerequisites](#-prerequisites)
- [Installation \& Setup](#-installation--setup)
  - [Backend Setup (Spring Boot)](#1-backend-setup-spring-boot)
  - [Frontend Setup (React + Vite)](#2-frontend-setup-react--vite)
- [Environment Configurations](#-environment-configurations)
  - [Server Properties](#server-properties)
  - [Client Env Variables](#client-env-variables)
- [Deployment & Production Build](#-deployment--production-build)

---

## 🌟 Overview

**JKRevenue** is a modern, enterprise-grade Jamabandi (Record of Rights) and Mutation management portal. The system digitizes, processes, and manages land revenue records across Jammu & Kashmir with spatial mapping and workflow-based approvals. It automates complex revenue tasks such as ownership mutations, Khewat amendments, and record locking, ensuring high security, searchability, and transparency.

Developed by **BISAG-N**, the platform combines high-performance micro-caches, full-text Elasticsearch indexing, precise geospatial mappings through GeoServer, and a responsive, beautiful web interface.

---

## ⚡ Key Features

The application is structured into modular feature blocks:

*   **📋 Jamabandi (Record of Rights - RoR):** Comprehensive management, generation, search, and history tracking of Jamabandi registers and land records.
*   **🔄 Mutation Workflow:** Multi-stage mutation process (Patwari initiation $\rightarrow$ Girdawar verification $\rightarrow$ Tehsildar / Naib-Tehsildar approval). Supports document attachments, digital signing, and Intikhab exports.
*   **🛠️ Khewat Amendment:** Structured modifications and corrections to Khewat numbers and sharing structures.
*   **🔒 Hierarchy Locking:** Strict access control mechanisms and status locking at various revenue tiers (District $\rightarrow$ Sub-Division $\rightarrow$ Tehsil $\rightarrow$ Niabat $\rightarrow$ Patwar Halqa $\rightarrow$ Revenue Village).
*   **💬 Internal Chats:** Real-time channel and direct communication mechanism for official verification discussion.
*   **✅ Task Management:** Workflow checklist, notification center, and task dashboard for officers to monitor pending files and deadlines.
*   **📊 Dynamic Reports:** Advanced statistical dashboard, report generation, and exports in Excel (`.xlsx`) and PDF formats with detailed data summaries.
*   **👥 User & Role Management:** Strict RBAC (Role-Based Access Control) for admins, Patwaris, Quality Checkers, and revenue officers.

---

## 📐 System Architecture

JKRevenue operates on a highly decoupled client-server architecture with spatial data extensions:

```mermaid
graph TD
    Client[React + Vite Frontend] -->|REST APIs / JWT| Server[Spring Boot Backend]
    Server -->|SQL / Spatial Queries| DB[(PostgreSQL + PostGIS)]
    Server -->|Full-Text Search| ES[(Elasticsearch)]
    Server -->|Caching & Sessions| Redis[(Redis)]
    Server -->|Map Layer WMS| GS[GeoServer]
    Server -->|JSON Transliteration| TA[GIST Transliteration Server]
    Server -->|Local storage| FS[File System / Uploads]
```

---

## 🛠️ Tech Stack

### Frontend (Client)
*   **Core:** React 19, TypeScript, Vite, React Router v7
*   **State Management & API Calls:** TanStack Query (React Query) v5, Axios
*   **Styling & Components:** Tailwind CSS v4, Radix UI Primitives, Lucide Icons, Framer Motion
*   **Forms & Validation:** React Hook Form, Zod
*   **Charts & Exports:** Recharts, SheetJS (XLSX), jsPDF, jsPDF-AutoTable

### Backend (Server)
*   **Framework:** Spring Boot 3.5.9, Spring Security (JWT-based stateful/stateless auth)
*   **Database & Geospatial:** PostgreSQL, Spring Data JPA, Hibernate Spatial, LocationTech JTS (JTS Topology Suite)
*   **Search & Caching:** Spring Data Elasticsearch, Spring Data Redis, Caffeine Cache
*   **Document Processing:** Apache POI (OOXML), iText PDF, Apache Tika (MIME type verification)
*   **Lombok:** Extensively used for boilerplate code reduction
*   **Java Version:** 21 (Long-Term Support)

---

## 📂 Project Directory Structure

```
JKRevenue/
├── client/                     # React Single Page Application (SPA)
│   ├── src/
│   │   ├── features/           # Modularized UI features
│   │   │   ├── jamabandi/      # RoR management
│   │   │   ├── mutation/       # Mutation workflow
│   │   │   ├── tasks/          # Patwari tasklist
│   │   │   └── ...             # Other core features
│   │   ├── components/         # Shared Radix / Tailwind UI components
│   │   ├── hooks/              # Custom React hooks
│   │   └── App.tsx             # Routing & entry layouts
│   ├── package.json
│   └── vite.config.ts
│
├── server/                     # Spring Boot Application (WAR packaging)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/           # Java controllers, services, repositories
│   │   │   └── resources/      # Application properties & config profiles
│   ├── pom.xml                 # Maven configuration
│   └── mvnw                    # Maven wrapper scripts
```

---

## 📋 Prerequisites

Ensure you have the following installed on your machine:
1.  **JDK 21** or higher
2.  **Node.js 18.x** or higher (with npm)
3.  **PostgreSQL 15+** with **PostGIS** extension enabled
4.  **Elasticsearch 8.x** running locally or accessible remotely
5.  **Redis Server** (port 6379)
6.  *Optional:* **GeoServer** (for loading and rendering spatial layers)

---

## 🚀 Installation & Setup

### 1. Backend Setup (Spring Boot)
1.  Navigate into the `server` directory:
    ```bash
    cd server
    ```
2.  Create your PostgreSQL database (e.g., `JKLR24032026`).
3.  Configure database credentials, Redis, and Elasticsearch endpoints in `src/main/resources/application-dev.properties` (or set the relevant system environment variables).
4.  Build and run the server using the Maven wrapper:
    ```bash
    ./mvnw spring-boot:run
    ```
    *The API will start running on port `5001`.*

---

### 2. Frontend Setup (React + Vite)
1.  Navigate into the `client` directory:
    ```bash
    cd client
    ```
2.  Install dependencies:
    ```bash
    npm install
    ```
3.  Create or check your environment file (e.g., `.env.development` or `.env`):
    ```env
    VITE_API_URL=http://localhost:5001
    ```
4.  Start the development server:
    ```bash
    npm run dev
    ```
    *The client app will launch at `http://localhost:5173/`.*

---

## ⚙️ Environment Configurations

### Server Properties
Key parameters configurable in `application-dev.properties` or `application-prod.properties`:

| Property | Default Value | Description |
| :--- | :--- | :--- |
| `server.port` | `5001` | Server port number |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/JKLR24032026` | PostgreSQL JDBC connection URL |
| `spring.datasource.username` | `postgres` | DB Username |
| `spring.datasource.password` | `postgres` | DB Password |
| `spring.data.redis.host` | `localhost` | Redis Server IP |
| `spring.elasticsearch.uris` | `http://localhost:9200` | Elasticsearch URI |
| `geoserverURL` | `http://localhost:8080/geoserver/cite/wms` | GeoServer Map WMS Endpoint |
| `mediaPath` | `C:/Users/.../uploads` | Path for uploaded mutation documents |

### Client Env Variables
Configured in `client/.env.development` or `client/.env.production`:

*   `VITE_API_BASE_URL` - Root API server url.
*   `VITE_DEV_API_URL` - Endpoint for development API requests.

---

## 📦 Deployment & Production Build

### Backend WAR Package
The backend is configured for WAR deployment to Tomcat or other servlet containers. To package:
```bash
cd server
./mvnw clean package -DskipTests
```
This generates `jklr-api.war` under the `server/target/` directory.

### Frontend Production Assets
To build the frontend SPA:
```bash
cd client
npm run build
```
This compile/tree-shakes assets and outputs static production files in the `client/dist/` folder, and automatically packages them into a production zip file using the integrated `zip.ts` utility.

---

*Engineered with ❤️ by **BISAG-N** for the advancement of land governance and digitization.*
