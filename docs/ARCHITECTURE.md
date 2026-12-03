# Documentation technique — Gestion de Projets Agile

## 1. Architecture en couches

```
controller/        API REST (Spring MVC) — reçoit/valide les DTO, vérifie les rôles (@PreAuthorize)
   │  dépend des interfaces
service/facade/    Interfaces des services (contrats)
service/impl/      Implémentations (@Transactional) — orchestration des cas d'utilisation
service/prioritization/  Stratégies de priorisation (MoSCoW, Valeur/Effort, WSJF)
service/assignment/      Politique d'affectation des tâches (compétences + disponibilité)
event/             Événements métier + listeners (Observer)
entity/            Modèle du domaine JPA (règles métier dans les entités)
repository/        Spring Data JPA + Specifications
mapper/            Conversion Entité -> DTO
dto/request|response  Objets échangés par l'API (records Java + Bean Validation)
security/          JWT, filtre d'authentification, adaptateur UserDetails
exception/         Exceptions métier + GlobalExceptionHandler (RFC 7807)
config/            OpenAPI (Swagger), Clock
```

Flux d'une requête : `Client → JwtAuthenticationFilter → Controller (@Valid, @PreAuthorize) → Service (@Transactional) → Entité (règles) → Repository → BD`, puis `Entité → Mapper → DTO → JSON`.

Les entités ne sortent jamais de la couche service (`spring.jpa.open-in-view=false`) : l'API n'expose que des DTO.

## 2. Design patterns utilisés

| Pattern | Où | Pourquoi |
|---|---|---|
| **Strategy** | `PrioritizationStrategy` + `MoscowPrioritizationStrategy`, `ValueEffortPrioritizationStrategy`, `WsjfPrioritizationStrategy` | Chaque technique de priorisation (section 4.2) est interchangeable |
| **Factory / Registry** | `PrioritizationStrategyFactory` | Choisit la stratégie selon `PrioritizationTechnique` ; Spring injecte toutes les implémentations |
| **Strategy** (bis) | `TaskAssignmentPolicy` / `SkillAndAvailabilityAssignmentPolicy` | Règle d'affectation des tâches remplaçable sans toucher `TaskService` |
| **State** (enum) | `Status.canTransitionTo`, `SprintStatus.canTransitionTo` | Les transitions autorisées (TODO → IN_PROGRESS → DONE, PLANNED → ACTIVE → CLOSED) sont définies en un seul endroit |
| **Observer** | `TaskStatusChangedEvent` + `UserStoryProgressListener` | Quand une tâche change d'état, la User Story se met à jour automatiquement, sans couplage entre les services |
| **Adapter** | `SecurityUser` | Adapte l'entité `User` à l'interface `UserDetails` de Spring Security |
| **Chain of Responsibility** | `JwtAuthenticationFilter` dans la chaîne de filtres Spring Security | Authentification JWT à chaque requête |
| **Specification** | `UserStorySpecifications` | Filtres dynamiques du Product Backlog exécutés en base |
| **Repository** | `repository/*` | Accès aux données abstrait |
| **DTO + Mapper** | `dto/*`, `mapper/*` | Découple l'API du modèle de persistance |
| **Facade** | `service/facade/*` | Le contrôleur voit une interface simple par cas d'utilisation |

## 3. Principes SOLID

| Principe | Application |
|---|---|
| **S** — Responsabilité unique | Contrôleur = HTTP ; service = cas d'utilisation ; entité = règles métier ; mapper = conversion ; `PrioritizationService`, `AcceptanceCriteriaService` et `UserStoryService` sont séparés |
| **O** — Ouvert/fermé | Nouvelle technique de priorisation = nouvelle classe `@Component implements PrioritizationStrategy`, sans modifier le code existant. Idem pour les politiques d'affectation et les listeners d'événements |
| **L** — Substitution de Liskov | Toutes les stratégies respectent le même contrat (`score` : plus grand = plus prioritaire) et sont interchangeables |
| **I** — Ségrégation des interfaces | Interfaces de services petites et ciblées (pas de « CrudService » générique) ; `CurrentUserProvider` n'expose qu'une méthode |
| **D** — Inversion des dépendances | Injection par constructeur ; contrôleurs → interfaces de services ; services → interfaces (`TaskAssignmentPolicy`, `CurrentUserProvider`, `Clock`, repositories) ; tout est mockable dans les tests |

## 4. Modèle de données

```mermaid
erDiagram
    USERS ||--o{ PRODUCT_BACKLOGS : "owner"
    PRODUCT_BACKLOGS ||--o{ EPICS : contient
    PRODUCT_BACKLOGS ||--o{ USER_STORIES : contient
    PRODUCT_BACKLOGS ||--o{ SPRINT_BACKLOGS : planifie
    EPICS |o--o{ USER_STORIES : regroupe
    SPRINT_BACKLOGS |o--o{ USER_STORIES : "sélectionne"
    USER_STORIES ||--o{ TASKS : "découpée en"
    USER_STORIES ||--o{ ACCEPTANCE_CRITERIA : "critères"
    USER_STORIES }o--o{ USER_STORIES : "dépend de"
    USERS |o--o{ TASKS : "assignee"
    USERS ||--o{ USER_SKILLS : "compétences"
```

| Table | Champs principaux |
|---|---|
| `users` | username, email, password (BCrypt), full_name, role, available, max_active_tasks |
| `user_skills` | user_id, skill |
| `product_backlogs` | name, description, owner_id |
| `epics` | title, description, product_backlog_id |
| `user_stories` | title, description, priority (rang), priority_score, moscow, business_value, urgency, risk_reduction, story_points, status, completed_at, epic_id, product_backlog_id, sprint_backlog_id |
| `acceptance_criteria` | user_story_id, criterion, satisfied, criterion_order |
| `user_story_dependencies` | user_story_id, depends_on_id |
| `sprint_backlogs` | name, goal, start_date, end_date, status, committed_points, completed_points, closed_at, product_backlog_id |
| `tasks` | title, description, status, required_skill, estimated_hours, completed_at, user_story_id, assignee_id |

Toutes les tables héritent de `id`, `created_at`, `updated_at` (`BaseEntity`). Des index sont posés sur les clés étrangères, `status` et `priority`.

## 5. Règles métier

- **Workflow** : TODO → IN_PROGRESS → DONE (retour possible IN_PROGRESS → TODO et DONE → IN_PROGRESS). Passer directement de TODO à DONE est interdit.
- **Definition of Done** : une User Story ne passe à DONE que si toutes ses tâches sont DONE et tous ses critères d'acceptation sont satisfaits.
- **Synchronisation automatique** (Observer) : la première tâche démarrée fait passer la story à IN_PROGRESS ; la story passe à DONE quand la Definition of Done est remplie ; une tâche réouverte fait revenir une story DONE à IN_PROGRESS.
- **Sprints** : PLANNED → ACTIVE → CLOSED ; un seul sprint actif par Product Backlog ; on ne démarre pas un sprint vide ; à la clôture, la vélocité est enregistrée et les stories non terminées retournent dans le Product Backlog.
- Une story, son Epic, son sprint et ses dépendances appartiennent au même Product Backlog.
- **Affectation** : uniquement à un développeur disponible, ayant la compétence requise et sous sa capacité (`maxActiveTasks`). L'auto-affectation choisit le développeur éligible le moins chargé.
- Un développeur ne peut pas modifier une tâche affectée à un autre développeur.

## 6. Priorisation (section 4.2)

Facteurs stockés sur chaque User Story : valeur métier, urgence, réduction de risque (1–10), story points (complexité/coût), dépendances, catégorie MoSCoW.

| Technique | Score |
|---|---|
| `MOSCOW` | poids catégorie × 1000 + valeur + urgence + risque + nb de stories débloquées |
| `VALUE_EFFORT` | (valeur + nb de stories débloquées) / story points |
| `WSJF` | Cost of Delay / Job Size = (valeur + urgence + risque + nb de stories débloquées) / story points |

`POST /api/backlogs/{id}/prioritize?technique=WSJF` recalcule le rang (`priority`) de toutes les stories ouvertes ; les stories terminées restent en bas. Le rang peut ensuite être ajusté à la main (`PATCH /api/user-stories/{id}/priority`).

## 7. Sécurité

- Authentification stateless par **JWT** (HMAC-SHA256, `jjwt`), header `Authorization: Bearer <token>`. Le secret et la durée se configurent dans `application.properties` ou par variables d'environnement (`JWT_SECRET`, `JWT_EXPIRATION_MINUTES`).
- Mots de passe hachés avec **BCrypt**.
- **HTTPS** : bloc `server.ssl.*` prêt à activer dans `application.properties`.
- 401 sans token valide, 403 si le rôle ne permet pas l'action.

| Action | PRODUCT_OWNER | SCRUM_MASTER | DEVELOPER |
|---|:-:|:-:|:-:|
| Product Backlog, Epics, User Stories (création/modif./suppression), priorisation, critères d'acceptation | ✅ | | |
| Sprints (création, sélection des stories, démarrage, clôture) | | ✅ | |
| Tasks (création, modification, statut, affectation) | | ✅ | ✅ |
| Auto-affectation / désaffectation d'une tâche | | ✅ | |
| Statut d'une User Story | ✅ | ✅ | ✅ |
| Consultation et reporting | ✅ | ✅ | ✅ |

## 8. API REST

Documentation interactive : **`/swagger-ui.html`** (bouton *Authorize* pour coller le JWT).

| Méthode | URL | Description |
|---|---|---|
| POST | `/api/auth/register` | Inscription (choix du rôle) → JWT |
| POST | `/api/auth/login` | Connexion → JWT |
| GET/PUT | `/api/users/me` | Mon profil (compétences, disponibilité, capacité) |
| GET | `/api/users?role=DEVELOPER` | Liste des utilisateurs |
| POST/GET | `/api/backlogs` | Créer / lister (paginé) les Product Backlogs |
| GET/PUT/DELETE | `/api/backlogs/{id}` | Consulter / modifier / supprimer |
| POST/GET | `/api/backlogs/{id}/epics` | Epics d'un backlog |
| GET/PUT/DELETE | `/api/epics/{id}` | Gestion d'un Epic |
| GET | `/api/epics/{id}/user-stories` | Stories liées à un Epic |
| POST | `/api/backlogs/{id}/user-stories` | Créer une User Story |
| GET | `/api/backlogs/{id}/user-stories?status=&epicId=&moscow=&sprintId=&unplanned=&search=&page=&size=&sort=` | Product Backlog filtré, trié, paginé |
| POST | `/api/backlogs/{id}/prioritize?technique=MOSCOW\|VALUE_EFFORT\|WSJF` | Prioriser le backlog |
| GET/PUT/DELETE | `/api/user-stories/{id}` | Gestion d'une story |
| PATCH | `/api/user-stories/{id}/status` | Changer le statut |
| PATCH | `/api/user-stories/{id}/priority` | Changer le rang à la main |
| PUT/DELETE | `/api/user-stories/{id}/epic/{epicId}` , `/api/user-stories/{id}/epic` | Lier / délier un Epic |
| POST | `/api/user-stories/{id}/acceptance-criteria` | Ajouter un critère |
| PATCH/DELETE | `/api/user-stories/{id}/acceptance-criteria/{index}` | Valider / supprimer un critère |
| POST/GET | `/api/backlogs/{id}/sprints` | Sprints d'un backlog |
| GET/PUT/DELETE | `/api/sprints/{id}` | Gestion d'un sprint |
| POST | `/api/sprints/{id}/user-stories` | Sélectionner des stories pour le sprint |
| DELETE | `/api/sprints/{id}/user-stories/{usId}` | Retirer une story du sprint |
| POST | `/api/sprints/{id}/start` , `/api/sprints/{id}/close` | Démarrer / clôturer |
| GET | `/api/sprints/{id}/board` | Sprint Backlog : stories + état des tâches |
| POST/GET | `/api/user-stories/{id}/tasks` | Tâches d'une story |
| GET/PUT/DELETE | `/api/tasks/{id}` | Gestion d'une tâche |
| PATCH | `/api/tasks/{id}/status` | Changer le statut |
| PUT/DELETE | `/api/tasks/{id}/assignee` | Affecter / désaffecter |
| POST | `/api/tasks/{id}/auto-assign` | Affectation automatique |
| GET | `/api/tasks/me` | Mes tâches |
| GET | `/api/sprints/{id}/burndown` | Données du burndown chart |
| GET | `/api/sprints/{id}/progress` | Progression du sprint |
| GET | `/api/backlogs/{id}/history` | Historique des sprints + vélocité + stories à venir |
| GET | `/api/dashboard/me` | Tableau de bord personnel |

Les erreurs sont renvoyées au format `application/problem+json` : 400 (validation), 401, 403, 404, 409 (règle métier).

## 9. Performance et scalabilité

- Pagination et filtres exécutés en base (Specification) pour le Product Backlog.
- Index sur les clés étrangères, `status` et `priority`.
- Relations `LAZY`, `hibernate.default_batch_fetch_size=50` contre le problème N+1, `@Transactional(readOnly = true)` pour les lectures.
- API stateless (JWT) : plusieurs instances peuvent tourner derrière un load balancer.

## 10. Tests

`./mvnw test` lance :
- des tests unitaires du domaine (workflow, Definition of Done, sprint) ;
- des tests unitaires JUnit 5 + Mockito des stratégies, de la politique d'affectation, de l'Observer, des services de priorisation, de sprint et de reporting ;
- un test d'intégration (`AgileApiIntegrationTest`) qui joue un scénario complet PO → SM → Dev via l'API avec JWT, sur une base H2 en mémoire.
