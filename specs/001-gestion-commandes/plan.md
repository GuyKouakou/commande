# Implementation Plan: API de gestion de commandes

**Branch**: `001-gestion-commandes` | **Date**: 2026-12-05 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-gestion-commandes/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

Mettre en place une API REST de gestion de commandes (créer, consulter, lister,
confirmer, annuler) selon l'architecture hexagonale et le TDD définis par la
constitution. Le domaine porte les règles de validation et de transition de
statut ; Spring Boot (Web MVC, JPA, Flyway, PostgreSQL) reste aux adapters.

## Technical Context

**Language/Version**: Java 21

**Primary Dependencies**: Spring Boot 4.x, Spring Web MVC, Spring Data JPA,
Flyway, Lombok (optionnel, limité aux adapters)

**Storage**: PostgreSQL (runtime via Docker Compose) ; H2 acceptable pour tests
unitaires de slice / profil local si besoin

**Testing**: JUnit 5, AssertJ, Mockito (use cases), `@WebMvcTest` / MockMvc
(adapters in), `@DataJpaTest` ou Testcontainers PostgreSQL (adapters out)

**Target Platform**: Service JVM / serveur Linux ou macOS (formation)

**Project Type**: web-service (API REST JSON)

**Performance Goals**: Parcours nominal création/consultation < 1 s en local
(aligné SC-001) ; pas d'objectif de charge production en v1

**Constraints**: Auth hors périmètre v1 ; max 100 lignes / commande ; schéma
uniquement via Flyway ; domain sans dépendances Spring/JPA

**Scale/Scope**: MVP formation — un agrégat Commande, 5 opérations HTTP, ~1
module hexagonal

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| I. Hexagonale — packages domain / application / adapter.in\|out / config | PASS | Structure source planifiée ci-dessous |
| I. Domain sans Spring/JPA | PASS | Entités métier + ports purs ; JPA dans `adapter.out.persistence` |
| II. Controllers minces, DI constructeur, Flyway, erreurs centralisées | PASS | Contrats REST + `@ControllerAdvice` prévus |
| III. TDD Red-Green-Refactor | PASS | Tests domain/application avant implémentation |
| IV. Tests intégration / contrat aux frontières | PASS | WebMvcTest + persistence tests prévus |
| V. YAGNI / KISS | PASS | Pas d'auth, catalogue, paiement, CQRS, events |

**Post-design re-check**: PASS — data-model, contracts OpenAPI et packages
respectent les gates ; aucune violation à justifier.

## Project Structure

### Documentation (this feature)

```text
specs/001-gestion-commandes/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── openapi.yaml
└── tasks.md             # (/speckit-tasks — pas créé ici)
```

### Source Code (repository root)

```text
src/main/java/com/gestion/commande/
├── CommandeApplication.java
├── domain/
│   ├── model/           # Commande, LigneCommande, StatutCommande
│   ├── port/in/         # use case interfaces (optionnel) ou ports out only
│   └── port/out/        # CommandeRepository (port)
├── application/         # CreateCommande, GetCommande, ListCommandes,
│                        # ConfirmCommande, CancelCommande
├── adapter/
│   ├── in/web/          # CommandeController, DTOs, ExceptionHandler
│   └── out/persistence/ # JPA entities, Spring Data repo, adapter port
└── config/              # Beans câblage (si nécessaire)

src/main/resources/
├── application.yaml
├── db/migration/        # Flyway V1__commandes.sql
└── compose.yaml         # (existant — Postgres)

src/test/java/com/gestion/commande/
├── domain/              # tests unitaires purs
├── application/         # tests use cases + fakes
├── adapter/in/web/      # @WebMvcTest
└── adapter/out/persistence/  # @DataJpaTest / Testcontainers
```

**Structure Decision**: Projet Maven unique (existant `commande`) réorganisé en
packages hexagonaux imposés par la constitution. Pas de multi-module.

## Complexity Tracking

> Aucune violation constitutionnelle — section vide volontairement.
