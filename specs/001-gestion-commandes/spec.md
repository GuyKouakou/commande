# Feature Specification: API de gestion de commandes

**Feature Branch**: `001-gestion-commandes`

**Created**: 2026-12-05

**Status**: Draft

**Input**: User description: "Nous voulons mettre une API de gestion de commande"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Créer une commande (Priority: P1)

En tant qu'opérateur ou système client, je veux enregistrer une nouvelle commande
avec un client et une ou plusieurs lignes d'articles, afin de capturer une
intention d'achat de façon fiable.

**Why this priority**: Sans création, aucune autre opération de gestion n'a de
sens ; c'est le MVP minimal.

**Independent Test**: Envoyer une demande de création valide et vérifier qu'une
commande est créée avec un identifiant, un statut initial et le détail des
lignes ; une demande invalide est refusée avec un message compréhensible.

**Acceptance Scenarios**:

1. **Given** aucune commande existante pour cette demande, **When** un opérateur
   soumet une commande avec un identifiant client et au moins une ligne
   (référence article, quantité > 0, prix unitaire ≥ 0), **Then** le système
   enregistre la commande, lui attribue un identifiant unique, un statut
   « créée », calcule le montant total et renvoie la commande complète.
2. **Given** une demande sans ligne, avec quantité ≤ 0, ou sans identifiant
   client, **When** la création est tentée, **Then** le système refuse
   l'opération et indique clairement les règles non respectées.
3. **Given** une demande valide, **When** la création réussit, **Then** la
   commande créée peut être relue immédiatement via son identifiant.

---

### User Story 2 - Consulter une commande et la liste (Priority: P1)

En tant qu'opérateur, je veux retrouver une commande par son identifiant et
parcourir la liste des commandes (éventuellement filtrée par client), afin de
suivre l'activité.

**Why this priority**: La consultation est indispensable dès qu'une commande
existe ; elle complète le MVP avec la création.

**Independent Test**: Créer au moins une commande, la récupérer par id, lister
toutes les commandes et filtrer par client ; un id inconnu renvoie une absence
claire.

**Acceptance Scenarios**:

1. **Given** une commande existante, **When** un opérateur demande cette
   commande par identifiant, **Then** le système renvoie tous les détails
   (client, lignes, totaux, statut, dates).
2. **Given** un identifiant inconnu, **When** la consultation est demandée,
   **Then** le système indique que la commande n'existe pas.
3. **Given** plusieurs commandes de clients différents, **When** un opérateur
   demande la liste sans filtre, **Then** toutes les commandes sont renvoyées ;
   **When** il filtre par identifiant client, **Then** seules les commandes de
   ce client apparaissent.

---

### User Story 3 - Confirmer une commande (Priority: P2)

En tant qu'opérateur, je veux confirmer une commande créée afin de valider
qu'elle peut être honorée.

**Why this priority**: La confirmation matérialise le cycle de vie métier après
la création ; utile dès le premier incrément au-delà du CRUD de base.

**Independent Test**: Créer une commande, la confirmer, vérifier le nouveau
statut ; tenter une confirmation invalide (déjà confirmée / annulée) et
vérifier le refus.

**Acceptance Scenarios**:

1. **Given** une commande au statut « créée », **When** un opérateur la
   confirme, **Then** le statut devient « confirmée » et la date de
   confirmation est enregistrée.
2. **Given** une commande déjà « confirmée » ou « annulée », **When** une
   confirmation est tentée, **Then** le système refuse et explique que la
   transition n'est pas autorisée.

---

### User Story 4 - Annuler une commande (Priority: P2)

En tant qu'opérateur, je veux annuler une commande encore annulable afin
d'éviter un traitement inutile.

**Why this priority**: L'annulation est une action métier critique mais
secondaire à la création/consultation.

**Independent Test**: Annuler une commande « créée » avec succès ; vérifier
qu'une commande « confirmée » ou déjà « annulée » ne peut pas être annulée
selon les règles retenues.

**Acceptance Scenarios**:

1. **Given** une commande au statut « créée », **When** un opérateur l'annule,
   **Then** le statut devient « annulée ».
2. **Given** une commande « confirmée », **When** une annulation est tentée,
   **Then** le système refuse (l'annulation après confirmation est hors
   périmètre de cette version).
3. **Given** une commande déjà « annulée », **When** une nouvelle annulation
   est tentée, **Then** le système refuse comme transition invalide.

---

### Edge Cases

- Quantité non entière ou prix négatif : refus avec message explicite.
- Commande avec un très grand nombre de lignes : acceptée dans la limite
  raisonnable documentée en hypothèses (max 100 lignes).
- Identifiant client vide ou composé uniquement d'espaces : refus.
- Accès concurrent à la même commande pour confirmation/annulation : une seule
  transition réussit ; l'autre est refusée si le statut a changé.
- Liste vide : réponse de succès avec une collection vide, pas une erreur.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Le système MUST permettre de créer une commande avec un
  identifiant client et au moins une ligne d'article.
- **FR-002**: Chaque ligne MUST comporter une référence article, une quantité
  strictement positive et un prix unitaire supérieur ou égal à zéro.
- **FR-003**: Le système MUST calculer et exposer le montant total de la
  commande (somme quantité × prix unitaire de chaque ligne).
- **FR-004**: Toute commande nouvellement créée MUST démarrer au statut
  « créée » et recevoir un identifiant unique.
- **FR-005**: Le système MUST permettre de consulter une commande par
  identifiant.
- **FR-006**: Le système MUST permettre de lister les commandes, avec filtre
  optionnel par identifiant client.
- **FR-007**: Le système MUST permettre de confirmer une commande au statut
  « créée » uniquement (passage à « confirmée »).
- **FR-008**: Le système MUST permettre d'annuler une commande au statut
  « créée » uniquement (passage à « annulée »).
- **FR-009**: Le système MUST refuser toute transition de statut non autorisée
  avec un message métier clair.
- **FR-010**: Le système MUST refuser les créations invalides sans enregistrer
  de commande partielle.
- **FR-011**: Le système MUST indiquer clairement lorsqu'une commande demandée
  n'existe pas.
- **FR-012**: Les détails renvoyés d'une commande MUST inclure client, lignes,
  total, statut et horodatages pertinents (création ; confirmation si
  applicable).

### Key Entities

- **Commande** : agrégat représentant une intention d'achat ; possède un
  identifiant, un client, un statut (créée / confirmée / annulée), un montant
  total, des horodatages et une collection de lignes.
- **Ligne de commande** : élément de la commande ; référence article, quantité,
  prix unitaire, montant de ligne.
- **Client (référence)** : identifiant métier du client fourni par l'appelant ;
  le référentiel client complet est hors périmètre (pas de fiche client gérée
  ici).
- **Statut de commande** : état du cycle de vie limité à créée → confirmée |
  créée → annulée.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un opérateur peut créer une commande valide et obtenir une
  confirmation avec identifiant en moins de 1 minute (parcours manuel
  nominal).
- **SC-002**: 100 % des créations invalides (sans client, sans ligne, quantité
  invalide) sont rejetées sans créer d'enregistrement.
- **SC-003**: 100 % des consultations d'identifiant inconnu renvoient une
  indication d'absence claire (pas de succès trompeur).
- **SC-004**: 100 % des transitions de statut non autorisées sont refusées ;
  seules créée→confirmée et créée→annulée aboutissent.
- **SC-005**: Après création de N commandes (N ≥ 10), la liste complète et le
  filtre par client renvoient exactement les commandes attendues (aucune
  omission / doublon).
- **SC-006**: Un nouvel utilisateur technique de l'API peut réaliser le
  parcours créer → consulter → confirmer (ou annuler) du premier coup en
  suivant la documentation des scénarios d'acceptation.

## Assumptions

- Périmètre **v1** : création, consultation, liste (filtre client),
  confirmation et annulation ; pas de paiement, facturation, stock, livraison
  ni catalogue produits.
- Le « client » est une référence (identifiant texte) fournie par l'appelant ;
  aucune validation d'existence dans un référentiel externe.
- Les références article sont des libellés / codes libres ; pas de contrôle
  contre un catalogue.
- Authentification / autorisation hors périmètre v1 (contexte formation /
  environnement de confiance).
- Une commande contient au maximum 100 lignes.
- Devise unique implicite (pas de multi-devise).
- Pas de modification des lignes après création ; seuls les changements de
  statut sont autorisés après coup.
- L'annulation après confirmation est hors périmètre v1.
