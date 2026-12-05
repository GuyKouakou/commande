---

description: "Task list for API de gestion de commandes"
---

# Tasks: API de gestion de commandes

**Input**: Design documents from `/specs/001-gestion-commandes/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/

**Tests**: Inclus — TDD non négociable (constitution III + plan.md). Écrire les
tests d'abord, vérifier qu'ils échouent, puis implémenter.

**Organization**: Tâches groupées par user story pour livraison incrémentale.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: parallélisable (fichiers distincts, pas de dépendance incomplète)
- **[Story]**: US1…US4 (uniquement phases user story)
- Chemins exacts obligatoires

## Path Conventions

Projet Maven unique — packages sous `src/main/java/com/gestion/commande/` et
tests sous `src/test/java/com/gestion/commande/` (cf. plan.md).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Préparer l'ossature hexagonale du projet Spring Boot existant

- [x] T001 Créer l'arborescence packages hexagonaux `domain/model`, `domain/port/out`, `application`, `adapter/in/web`, `adapter/out/persistence`, `config` sous `src/main/java/com/gestion/commande/` et miroirs de tests sous `src/test/java/com/gestion/commande/`
- [x] T002 [P] Aligner `src/main/resources/application.yaml` (profils, datasource Postgres/Docker Compose, Flyway enabled, `ddl-auto` none/validate) selon plan.md
- [x] T003 [P] Vérifier dépendances Maven dans `pom.xml` (webmvc, data-jpa, flyway, postgresql, h2 test, starters test) sans ajout inutile

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Socle domain + ports + persistance + erreurs HTTP partagés — BLOQUE toutes les user stories

**⚠️ CRITICAL**: Aucune user story avant fin de cette phase

- [x] T004 [P] Créer l'enum `StatutCommande` (`CREATED`, `CONFIRMED`, `CANCELLED`) dans `src/main/java/com/gestion/commande/domain/model/StatutCommande.java` — cite `data-model.md` `StatutCommande`
- [x] T005 [P] Créer le value object / entité enfant `LigneCommande` dans `src/main/java/com/gestion/commande/domain/model/LigneCommande.java` — cite `data-model.md` `LigneCommande.referenceArticle`, `LigneCommande.quantite`, `LigneCommande.prixUnitaire`, `LigneCommande.montantLigne`
- [x] T006 Créer l'agrégat `Commande` (factory création, calcul total, transitions) dans `src/main/java/com/gestion/commande/domain/model/Commande.java` — cite `data-model.md` `Commande.id`, `Commande.clientId`, `Commande.statut`, `Commande.lignes`, `Commande.montantTotal`, `Commande.creeeLe`, `Commande.confirmeeLe` (dépend T004, T005)
- [x] T007 Créer le port outbound `CommandeRepository` dans `src/main/java/com/gestion/commande/domain/port/out/CommandeRepository.java` (save, findById, findAll, findByClientId)
- [x] T008 [P] Créer les exceptions métier `CommandeNotFoundException`, `InvalidCommandeException`, `InvalidStatutTransitionException` dans `src/main/java/com/gestion/commande/domain/` (ou sous-package `domain/exception/`)
- [x] T009 [P] Ajouter la migration Flyway `src/main/resources/db/migration/V1__create_commandes.sql` (tables `commandes`, `lignes_commande`, index `client_id`, contraintes CHECK) selon `data-model.md`
- [x] T010 [P] Créer entités JPA + Spring Data dans `src/main/java/com/gestion/commande/adapter/out/persistence/` (`CommandeJpaEntity`, `LigneCommandeJpaEntity`, `SpringDataCommandeRepository`) — cite `data-model.md` `Commande.version` pour optimistic lock
- [x] T011 Implémenter l'adapter `CommandeRepositoryAdapter` dans `src/main/java/com/gestion/commande/adapter/out/persistence/CommandeRepositoryAdapter.java` (mapping domain ↔ JPA, dépend T007, T010)
- [x] T012 [P] Créer `ApiExceptionHandler` (`@ControllerAdvice`) dans `src/main/java/com/gestion/commande/adapter/in/web/ApiExceptionHandler.java` (400 / 404 / 409 + corps `ErrorResponse` aligné `contracts/openapi.yaml`)
- [x] T013 [P] Créer DTOs partagés `ErrorResponse`, `CommandeResponse`, `LigneResponse` dans `src/main/java/com/gestion/commande/adapter/in/web/dto/` selon `contracts/openapi.yaml`
- [x] T014 Câbler les beans (si besoin) dans `src/main/java/com/gestion/commande/config/CommandeConfig.java` (injection port → adapter)

**Checkpoint**: Foundation ready — user stories peuvent démarrer

---

## Phase 3: User Story 1 - Créer une commande (Priority: P1) 🎯 MVP

**Goal**: Enregistrer une commande valide (client + lignes), refuser les invalides, renvoyer la commande créée

**Independent Test**: `POST /api/commandes` valide → 201 + `CREATED` + total ; invalide → 400 sans persistance ; relecture possible via id (si GET pas encore là : assert via repository/fake en test application)

### Tests for User Story 1 ⚠️

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [x] T015 [P] [US1] Tests domain création / totaux / validation dans `src/test/java/com/gestion/commande/domain/model/CommandeTest.java` — cite `data-model.md` `Commande.clientId`, `Commande.lignes`, `LigneCommande.quantite`, `LigneCommande.prixUnitaire`, `Commande.montantTotal`
- [x] T016 [P] [US1] Tests use case `CreateCommande` avec fake repository dans `src/test/java/com/gestion/commande/application/CreateCommandeTest.java`
- [x] T017 [P] [US1] Tests `@WebMvcTest` `POST /api/commandes` (201/400) dans `src/test/java/com/gestion/commande/adapter/in/web/CommandeControllerCreateTest.java` (contrat `contracts/openapi.yaml` createCommande)
- [x] T018 [US1] Test persistence save/load agrégat dans `src/test/java/com/gestion/commande/adapter/out/persistence/CommandeRepositoryAdapterTest.java`

### Implementation for User Story 1

- [x] T019 [US1] Implémenter `CreateCommande` dans `src/main/java/com/gestion/commande/application/CreateCommande.java` (dépend T006, T007)
- [x] T020 [P] [US1] Créer `CreateCommandeRequest` / `LigneRequest` dans `src/main/java/com/gestion/commande/adapter/in/web/dto/` selon `contracts/openapi.yaml`
- [x] T021 [US1] Implémenter `POST /api/commandes` dans `src/main/java/com/gestion/commande/adapter/in/web/CommandeController.java` (mapping DTO → use case → `CommandeResponse`, 201)
- [x] T022 [US1] Mapper domain → `CommandeResponse` (helper ou méthode privée dans adapter web) dans `src/main/java/com/gestion/commande/adapter/in/web/`

**Checkpoint**: US1 fonctionnelle et testable indépendamment (MVP)

---

## Phase 4: User Story 2 - Consulter une commande et la liste (Priority: P1)

**Goal**: `GET` par id (200/404) et liste avec filtre optionnel `clientId`

**Independent Test**: Après création(s), `GET /api/commandes/{id}` et `GET /api/commandes?clientId=` renvoient les bons résultats ; id inconnu → 404

### Tests for User Story 2 ⚠️

- [x] T023 [P] [US2] Tests use cases `GetCommande` / `ListCommandes` avec fake dans `src/test/java/com/gestion/commande/application/GetCommandeTest.java` et `src/test/java/com/gestion/commande/application/ListCommandesTest.java`
- [x] T024 [P] [US2] Tests `@WebMvcTest` GET détail/liste/filtre/404 dans `src/test/java/com/gestion/commande/adapter/in/web/CommandeControllerReadTest.java` (contrat getCommande, listCommandes)

### Implementation for User Story 2

- [x] T025 [P] [US2] Implémenter `GetCommande` dans `src/main/java/com/gestion/commande/application/GetCommande.java`
- [x] T026 [P] [US2] Implémenter `ListCommandes` dans `src/main/java/com/gestion/commande/application/ListCommandes.java`
- [x] T027 [US2] Ajouter `GET /api/commandes/{id}` et `GET /api/commandes` dans `src/main/java/com/gestion/commande/adapter/in/web/CommandeController.java` (dépend T025, T026)
- [x] T028 [US2] Vérifier `findByClientId` / `findAll` dans `src/main/java/com/gestion/commande/adapter/out/persistence/CommandeRepositoryAdapter.java` + test si manquant

**Checkpoint**: US1 + US2 opérationnelles

---

## Phase 5: User Story 3 - Confirmer une commande (Priority: P2)

**Goal**: Transition `CREATED → CONFIRMED` avec `confirmeeLe` ; refus sinon (409)

**Independent Test**: Créer → confirmer → `CONFIRMED` ; re-confirmer ou confirmer annulée → 409

### Tests for User Story 3 ⚠️

- [x] T029 [P] [US3] Tests domain `Commande.confirm()` (succès / échec) dans `src/test/java/com/gestion/commande/domain/model/CommandeConfirmTest.java` — cite `data-model.md` `Commande.statut`, `Commande.confirmeeLe`
- [x] T030 [P] [US3] Tests use case `ConfirmCommande` dans `src/test/java/com/gestion/commande/application/ConfirmCommandeTest.java`
- [x] T031 [P] [US3] Tests `@WebMvcTest` `POST .../confirmations` (200/404/409) dans `src/test/java/com/gestion/commande/adapter/in/web/CommandeControllerConfirmTest.java`

### Implementation for User Story 3

- [x] T032 [US3] Compléter `Commande.confirm()` dans `src/main/java/com/gestion/commande/domain/model/Commande.java` si pas déjà couvert en fondation — cite `data-model.md` transitions `CREATED → CONFIRMED`
- [x] T033 [US3] Implémenter `ConfirmCommande` dans `src/main/java/com/gestion/commande/application/ConfirmCommande.java` (optimistic lock / conflit → exception)
- [x] T034 [US3] Ajouter `POST /api/commandes/{id}/confirmations` dans `src/main/java/com/gestion/commande/adapter/in/web/CommandeController.java`

**Checkpoint**: Confirmation disponible sans casser US1/US2

---

## Phase 6: User Story 4 - Annuler une commande (Priority: P2)

**Goal**: Transition `CREATED → CANCELLED` ; refus si `CONFIRMED` ou déjà `CANCELLED`

**Independent Test**: Annuler une `CREATED` → 200 ; annuler `CONFIRMED` → 409

### Tests for User Story 4 ⚠️

- [x] T035 [P] [US4] Tests domain `Commande.cancel()` dans `src/test/java/com/gestion/commande/domain/model/CommandeCancelTest.java` — cite `data-model.md` `Commande.statut` transitions `CREATED → CANCELLED`
- [x] T036 [P] [US4] Tests use case `CancelCommande` dans `src/test/java/com/gestion/commande/application/CancelCommandeTest.java`
- [x] T037 [P] [US4] Tests `@WebMvcTest` `POST .../annulations` (200/404/409) dans `src/test/java/com/gestion/commande/adapter/in/web/CommandeControllerCancelTest.java`

### Implementation for User Story 4

- [x] T038 [US4] Compléter `Commande.cancel()` dans `src/main/java/com/gestion/commande/domain/model/Commande.java`
- [x] T039 [US4] Implémenter `CancelCommande` dans `src/main/java/com/gestion/commande/application/CancelCommande.java`
- [x] T040 [US4] Ajouter `POST /api/commandes/{id}/annulations` dans `src/main/java/com/gestion/commande/adapter/in/web/CommandeController.java`

**Checkpoint**: Cycle de vie v1 complet

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Qualité transversale et validation quickstart

- [x] T041 [P] Ajouter logs structurés (SLF4J) aux use cases / controller dans les fichiers `application/*.java` et `adapter/in/web/CommandeController.java`
- [x] T042 [P] Nettoyage : retirer code starter inutilisé (`Calculatrice` si hors scope) et vérifier absence d'imports Spring dans `domain/`
- [x] T043 Exécuter la validation manuelle de `specs/001-gestion-commandes/quickstart.md` (curl create → get → list → confirm → cancel)
- [x] T044 Lancer `mvn test` et corriger les régressions éventuelles

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)** : immédiat
- **Foundational (Phase 2)** : après Setup — **BLOQUE** toutes les stories
- **US1 (Phase 3)** : après Phase 2 — MVP
- **US2 (Phase 4)** : après Phase 2 ; s'appuie sur données créées (US1 utile en démo mais testable avec fixtures)
- **US3 (Phase 5)** / **US4 (Phase 6)** : après Phase 2 ; typiquement après US1 pour parcours E2E
- **Polish (Phase 7)** : après les stories désirées

### User Story Dependencies

- **US1 (P1)** : aucune autre story
- **US2 (P1)** : indépendante avec fixtures ; en pratique après US1 pour démo
- **US3 (P2)** : nécessite une commande `CREATED` (US1)
- **US4 (P2)** : nécessite une commande `CREATED` (US1) ; orthogonal à US3

### Within Each User Story

- Tests d'abord (Red) → implémentation (Green) → refactor
- Domain/application avant adapter web
- Persistence adapter déjà en Phase 2

### Parallel Opportunities

- T002/T003 ; T004/T005/T008/T009/T010/T012/T013
- Au sein d'une story : tâches test `[P]` en parallèle
- Après Phase 2 : US2 tests/impl en parallèle de finitions US1 si staffing
- US3 et US4 en parallèle après US1 (fichiers use case / tests distincts ; attention au même `CommandeController.java` — séquencer les endpoints)

---

## Parallel Example: User Story 1

```bash
# Tests US1 en parallèle :
Task: "T015 CommandeTest.java"
Task: "T016 CreateCommandeTest.java"
Task: "T017 CommandeControllerCreateTest.java"

# Puis implémentation séquentielle T019 → T021
```

## Parallel Example: User Story 3 & 4

```bash
# Après US1, en parallèle (fichiers tests/use cases distincts) :
Task: "T029-T031 + T032-T033 Confirm"
Task: "T035-T037 + T038-T039 Cancel"
# Puis fusion endpoints T034 / T040 séquentiellement sur CommandeController.java
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup
2. Phase 2 Foundational
3. Phase 3 US1 (tests → create API)
4. **STOP** — valider `POST /api/commandes` + tests verts
5. Démo MVP

### Incremental Delivery

1. Setup + Foundational
2. US1 → MVP création
3. US2 → consultation / liste
4. US3 → confirmation
5. US4 → annulation
6. Polish + quickstart

### Parallel Team Strategy

1. Équipe : Setup + Foundational ensemble
2. Dev A : US1 puis US2
3. Dev B : US3 / US4 (après contrat domain transitions stables)

---

## Notes

- Citations `data-model.md` : ne pas restater les contraintes ; le modèle est source de vérité
- Pas d'auth (hors périmètre v1)
- Commit après chaque tâche ou groupe logique
- Vérifier échec des tests avant implémentation (TDD)
