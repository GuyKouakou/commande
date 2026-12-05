# Quickstart: API de gestion de commandes

Guide de validation bout-en-bout après implémentation. Détails de contrat :
[contracts/openapi.yaml](./contracts/openapi.yaml). Modèle :
[data-model.md](./data-model.md).

## Prerequisites

- Java 21+
- Maven 3.8+
- Docker (OrbStack/Docker Desktop) pour PostgreSQL via `compose.yaml`
- Port 8080 libre

## Setup

```bash
cd /Users/guymathieukouakou/projets/Formation-spring-boot/session2/commande
# S'assurer que Docker est démarré, puis :
mvn spring-boot:run
```

Attendre le log `Started CommandeApplication`. Spring Boot Docker Compose
doit démarrer Postgres automatiquement.

## Validation manuelle (curl)

### 1. Créer une commande (P1)

```bash
curl -s -X POST http://localhost:8080/api/commandes \
  -H 'Content-Type: application/json' \
  -d '{
    "clientId": "CLI-42",
    "lignes": [
      { "referenceArticle": "SKU-ABC", "quantite": 2, "prixUnitaire": 19.99 }
    ]
  }'
```

**Attendu** : HTTP 201, `statut=CREATED`, `montantTotal=39.98`, `id` UUID.
Conserver `ID` pour la suite.

### 2. Création invalide

```bash
curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8080/api/commandes \
  -H 'Content-Type: application/json' \
  -d '{"clientId":"","lignes":[]}'
```

**Attendu** : HTTP 400 ; aucune commande créée.

### 3. Consulter (P1)

```bash
curl -s http://localhost:8080/api/commandes/$ID
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/commandes/00000000-0000-0000-0000-000000000000
```

**Attendu** : 200 avec détail ; 404 pour UUID inconnu.

### 4. Lister / filtrer (P1)

```bash
curl -s http://localhost:8080/api/commandes
curl -s 'http://localhost:8080/api/commandes?clientId=CLI-42'
```

**Attendu** : tableaux JSON ; le filtre ne renvoie que les commandes du client.

### 5. Confirmer (P2)

```bash
curl -s -X POST http://localhost:8080/api/commandes/$ID/confirmations
curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8080/api/commandes/$ID/confirmations
```

**Attendu** : premier appel 200 / `CONFIRMED` + `confirmeeLe` ; second 409.

### 6. Annuler (P2) — sur une nouvelle commande CREATED

Créer une seconde commande, puis :

```bash
curl -s -X POST http://localhost:8080/api/commandes/$ID2/annulations
```

**Attendu** : 200 / `CANCELLED`. Une annulation sur commande `CONFIRMED` → 409.

## Automated checks

```bash
mvn test
```

**Attendu** : tests domain, application, web et persistence verts (cf. plan /
constitution TDD).

## Mapping scénarios → endpoints

| User story | Endpoints |
|------------|-----------|
| US1 Créer | `POST /api/commandes` |
| US2 Consulter / lister | `GET /api/commandes/{id}`, `GET /api/commandes` |
| US3 Confirmer | `POST /api/commandes/{id}/confirmations` |
| US4 Annuler | `POST /api/commandes/{id}/annulations` |
