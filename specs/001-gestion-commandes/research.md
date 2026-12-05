# Research: API de gestion de commandes

## R1 — Architecture hexagonale avec Spring Boot

**Decision**: Packages `domain` / `application` / `adapter.in.web` /
`adapter.out.persistence` / `config` ; ports outbound pour la persistance ;
use cases dans `application` ; controllers HTTP minces.

**Rationale**: Imposé par la constitution v1.0.0 ; permet TDD du domaine sans
conteneur Spring et isole JPA/Flyway.

**Alternatives considered**:
- Couches classiques controller → service → repository Spring : rejetée
  (couplage domain/Spring).
- Hexagonale multi-module Maven : rejetée pour v1 (YAGNI, projet formation).

## R2 — Identifiant de commande

**Decision**: UUID (chaîne/UUID Java) généré à la création côté application /
domaine.

**Rationale**: Pas de séquence exposée ; stable pour API ; simple en tests.

**Alternatives considered**:
- Long auto-incrément DB : possible mais couple l'id métier à la persistance.
- Code métier humain (CMD-YYYY-…) : hors besoin v1.

## R3 — Modèle de persistance

**Decision**: Tables `commandes` + `lignes_commande` ; entités JPA distinctes du
modèle domain ; mapping dans l'adapter outbound ; Flyway `V1__create_commandes.sql`.

**Rationale**: Constitution — JPA hors domain, schéma uniquement Flyway ;
agrégat Commande chargé avec ses lignes (relation parent/enfant).

**Alternatives considered**:
- Document JSON unique en colonne : moins adapté aux filtres client et totaux.
- `ddl-auto=update` : interdit en prod par constitution.

## R4 — Style d'API REST

**Decision**:
- `POST /api/commandes` — créer (201 + body)
- `GET /api/commandes/{id}` — détail (200 / 404)
- `GET /api/commandes?clientId=` — liste (200, tableau)
- `POST /api/commandes/{id}/confirmations` — confirmer (200 / 404 / 409)
- `POST /api/commandes/{id}/annulations` — annuler (200 / 404 / 409)

Statuts sérialisés en anglais technique stables : `CREATED`, `CONFIRMED`,
`CANCELLED` (libellés métier FR dans la spec uniquement).

**Rationale**: Actions de transition en sous-ressources POST (évite PATCH
ambigu) ; codes 409 pour transitions invalides ; 404 pour id inconnu.

**Alternatives considered**:
- `PATCH /api/commandes/{id}` avec `{ "status": "..." }` : plus fragile.
- Verbes RPC dans le path (`/confirm`) : acceptable ; sous-ressources plus
  REST.

## R5 — Validation

**Decision**: Règles métier (quantité > 0, ≥1 ligne, client non blank, max 100
lignes, transitions) dans le **domain**. Validation de forme JSON
(`@Valid` / Bean Validation) sur DTOs inbound uniquement (champs requis,
types).

**Rationale**: Constitution — logique métier hors controllers ; Bean Validation
complète sans dupliquer les règles de transition.

**Alternatives considered**:
- Toute validation dans le controller : rejetée.
- Toute validation uniquement Bean Validation : insuffisant pour transitions.

## R6 — Concurrence sur transitions

**Decision**: Mise à jour conditionnelle sur statut courant (optimistic :
version JPA `@Version` ou `UPDATE ... WHERE statut = 'CREATED'`). Si 0 ligne
mise à jour → traiter comme transition invalide (409).

**Rationale**: Couvre l'edge case « accès concurrent » de la spec sans
verrouillage pessimiste.

**Alternatives considered**:
- Pessimistic lock : trop lourd pour v1.
- Ignorer la concurrence : non conforme à la spec.

## R7 — Stratégie de tests

**Decision**:
1. Domain : JUnit pur (création, totaux, transitions).
2. Application : use cases + fake `CommandeRepository`.
3. Web : `@WebMvcTest` + use case mocké.
4. Persistence : `@DataJpaTest` + H2 (ou Testcontainers si disponible) +
   Flyway.

**Rationale**: Aligné principes III et IV de la constitution.

**Alternatives considered**:
- Uniquement `@SpringBootTest` bout-en-bout : trop lent / trop couplé pour TDD
  du domaine.
