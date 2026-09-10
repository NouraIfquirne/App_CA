# DamaneCash — Tableau de bord CA

Application web full-stack de suivi du chiffre d'affaires (React + Spring Boot + MySQL).

## Structure

- `frontend/` — React (Vite), graphiques Recharts, authentification JWT
- `backend/` — API REST Spring Boot, agrégations SQL
- `docs/uml/` — diagrammes PlantUML (conception)
- `backend/scripts/` — scripts SQL de test (données simulées)

## Prérequis

- Java 17+, Maven
- Node.js 18+
- MySQL (base `dc_data`)

## Démarrage rapide

### Backend

```bash
cd backend
mvn spring-boot:run
```

API : `http://localhost:8080`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

App : `http://localhost:5173`

Compte par défaut (premier démarrage) : `admin` / `damane123`

## Configuration

Copier `backend/src/main/resources/application.properties` et adapter :

- `spring.datasource.url`, `username`, `password`
- `jwt.secret` — **à changer en production** (ne pas exposer une clé réelle)

## Avertissement

Les scripts `backend/scripts/seed_*.sql` insèrent des données de test (`SIM2025_`, `SIM2026M…`). À utiliser uniquement en environnement de développement.
