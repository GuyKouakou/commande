# Data Model: API de gestion de commandes

## Entities (domain)

### Commande (aggregate root)

| Field | Type | Rules |
|-------|------|-------|
| id | UUID | Attribué à la création ; immuable |
| clientId | String | Obligatoire ; non blank après trim |
| statut | StatutCommande | Initial `CREATED` |
| lignes | List\<LigneCommande\> | 1..100 ; immuable après création |
| montantTotal | Decimal | Somme des montants de ligne ; dérivé |
| creeeLe | Instant | Horodatage création |
| confirmeeLe | Instant? | Renseigné uniquement à la confirmation |
| version | long | Optimistic locking (infrastructure / porté si besoin) |

**Invariants**:
- Au moins une ligne à la création.
- Au plus 100 lignes.
- `montantTotal == Σ (quantite × prixUnitaire)`.
- Transitions autorisées uniquement : `CREATED → CONFIRMED`, `CREATED → CANCELLED`.

### LigneCommande (value object / entity enfant)

| Field | Type | Rules |
|-------|------|-------|
| referenceArticle | String | Obligatoire ; non blank |
| quantite | int | Strictement > 0 |
| prixUnitaire | Decimal (≥ 0, scale monétaire 2) | ≥ 0 |
| montantLigne | Decimal | `quantite × prixUnitaire` |

### StatutCommande (enum)

| Valeur | Libellé métier |
|--------|----------------|
| CREATED | créée |
| CONFIRMED | confirmée |
| CANCELLED | annulée |

## State transitions

```text
        confirm
CREATED ──────► CONFIRMED
   │
   │ cancel
   └──────► CANCELLED

CONFIRMED ──✖──► (aucune transition v1)
CANCELLED ──✖──► (aucune transition v1)
```

## Persistence mapping (adapter outbound)

### Table `commandes`

| Column | SQL | Notes |
|--------|-----|-------|
| id | UUID PK | |
| client_id | VARCHAR(64) NOT NULL | index |
| statut | VARCHAR(32) NOT NULL | CREATED / CONFIRMED / CANCELLED |
| montant_total | NUMERIC(19,2) NOT NULL | |
| creee_le | TIMESTAMPTZ NOT NULL | |
| confirmee_le | TIMESTAMPTZ NULL | |
| version | BIGINT NOT NULL | optimistic lock |

### Table `lignes_commande`

| Column | SQL | Notes |
|--------|-----|-------|
| id | BIGSERIAL PK | technique |
| commande_id | UUID FK → commandes(id) ON DELETE CASCADE | |
| reference_article | VARCHAR(128) NOT NULL | |
| quantite | INT NOT NULL CHECK (quantite > 0) | |
| prix_unitaire | NUMERIC(19,2) NOT NULL CHECK (prix_unitaire >= 0) | |
| montant_ligne | NUMERIC(19,2) NOT NULL | |

Index recommandé : `commandes(client_id)`.

## Validation summary (from FR)

| Rule | Source |
|------|--------|
| Client obligatoire | FR-001, FR-010 |
| ≥ 1 ligne | FR-001, FR-010 |
| Quantité > 0 | FR-002 |
| Prix unitaire ≥ 0 | FR-002 |
| Total calculé | FR-003 |
| Statut initial CREATED | FR-004 |
| Max 100 lignes | Assumptions |
| Transitions restreintes | FR-007, FR-008, FR-009 |
