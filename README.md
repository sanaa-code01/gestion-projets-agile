# Gestion de Projets Agile — API Spring Boot

> Projet réalisé en 4e année du cycle ingénieur (ENSA Agadir, 2025–2026), puis amélioré
> (design patterns, principes SOLID) et publié sur GitHub en 2026.


![CI](https://github.com/sanaa-code01/gestion-projets-agile/actions/workflows/ci.yml/badge.svg)

Application de gestion de projets Agile : Product Backlog, Epics, User Stories priorisées (MoSCoW, Valeur/Effort, WSJF), Sprints, Tasks, affectation des développeurs, burndown chart et tableaux de bord.

- Java 17, Spring Boot 4, Spring Data JPA, Spring Security + JWT, MySQL (H2 pour les tests)
- Documentation technique (architecture, patterns, SOLID, BD, API) : [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)
- Documentation interactive de l'API : http://localhost:8080/swagger-ui.html

## Lancer le projet

Prérequis : JDK 17+, MySQL 8 démarré.

```bash
# 1. (optionnel) configurer la base, sinon root sans mot de passe sur localhost:3306
export DB_USERNAME=root
export DB_PASSWORD=motdepasse
export JWT_SECRET=$(openssl rand -base64 48)   # en production

# 2. lancer les tests (base H2 en mémoire, MySQL inutile)
./mvnw test

# 3. démarrer l'application (la base agile_db est créée automatiquement)
./mvnw spring-boot:run
```

Sous Windows : `mvnw.cmd test` puis `mvnw.cmd spring-boot:run`.

## Lancer avec Docker (sans installer MySQL)

Prérequis : Docker Desktop démarré.

```bash
docker compose up --build
```

L'API et MySQL démarrent ensemble. Swagger : http://localhost:8081/swagger-ui.html
Arrêter : `Ctrl + C`, puis `docker compose down`.

## Intégration continue

À chaque `git push`, GitHub Actions compile le projet, lance tous les tests et construit l'image Docker
(fichier `.github/workflows/ci.yml`). Le badge en haut de cette page indique le résultat.

## Guide utilisateur

Toutes les requêtes (sauf inscription/connexion) demandent le header `Authorization: Bearer <token>`. Dans Swagger UI, cliquez sur **Authorize** et collez le token.

### 1. S'inscrire et se connecter

```http
POST /api/auth/register
{ "username": "sara", "email": "sara@mail.com", "password": "Password123",
  "fullName": "Sara", "role": "PRODUCT_OWNER" }
```

Rôles : `PRODUCT_OWNER`, `SCRUM_MASTER`, `DEVELOPER`. Un développeur peut indiquer ses compétences (`"skills": ["java", "angular"]`) puis sa disponibilité avec `PUT /api/users/me`.

```http
POST /api/auth/login
{ "username": "sara", "password": "Password123" }
```

La réponse contient le `token`.

### 2. Product Owner : construire et prioriser le backlog

1. Créer le Product Backlog : `POST /api/backlogs` `{ "name": "E-commerce" }`
2. Créer des Epics : `POST /api/backlogs/{id}/epics` `{ "title": "Paiement" }`
3. Créer des User Stories :
   ```http
   POST /api/backlogs/{id}/user-stories
   { "title": "Payer par carte", "description": "En tant que client je veux…",
     "epicId": 1, "moscow": "MUST_HAVE", "businessValue": 9, "urgency": 8,
     "riskReduction": 5, "storyPoints": 3,
     "acceptanceCriteria": ["Le paiement est refusé si la carte est expirée"],
     "dependsOnIds": [] }
   ```
4. Prioriser : `POST /api/backlogs/{id}/prioritize?technique=WSJF` (ou `MOSCOW`, `VALUE_EFFORT`), puis ajuster à la main avec `PATCH /api/user-stories/{id}/priority` `{ "priority": 1 }`.
5. Consulter le backlog filtré et trié : `GET /api/backlogs/{id}/user-stories?status=TODO&epicId=1&unplanned=true&sort=priority`
6. Valider les critères d'acceptation : `PATCH /api/user-stories/{id}/acceptance-criteria/0` `{ "satisfied": true }`

### 3. Scrum Master : planifier et suivre le sprint

1. Créer le sprint : `POST /api/backlogs/{id}/sprints` `{ "name": "Sprint 1", "goal": "...", "startDate": "2026-12-01", "endDate": "2026-12-14" }`
2. Sélectionner les stories : `POST /api/sprints/{id}/user-stories` `{ "userStoryIds": [1, 2] }`
3. Démarrer : `POST /api/sprints/{id}/start`
4. Affecter les tâches : `PUT /api/tasks/{id}/assignee` `{ "developerId": 3 }` ou automatiquement `POST /api/tasks/{id}/auto-assign`
5. Suivre : `GET /api/sprints/{id}/board`, `GET /api/sprints/{id}/progress`, `GET /api/sprints/{id}/burndown`
6. Clôturer : `POST /api/sprints/{id}/close` (les stories non terminées reviennent dans le backlog)

### 4. Développeur : réaliser les tâches

1. Créer les tâches d'une story : `POST /api/user-stories/{id}/tasks` `{ "title": "API paiement", "requiredSkill": "java", "estimatedHours": 4 }`
2. Voir mes tâches : `GET /api/tasks/me`
3. Avancer : `PATCH /api/tasks/{id}/status` `{ "status": "IN_PROGRESS" }` puis `DONE`

La User Story passe automatiquement à IN_PROGRESS quand une tâche démarre, et à DONE quand toutes ses tâches sont terminées et ses critères d'acceptation validés.

### 5. Reporting

- `GET /api/dashboard/me` : tableau de bord personnel (mes tâches, sprints actifs, mes backlogs)
- `GET /api/backlogs/{id}/history` : historique des sprints, vélocité moyenne, stories à venir
