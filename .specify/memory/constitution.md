<!--
Sync Impact Report
- Version change: (template placeholders) → 1.0.0
- Modified principles:
  - [PRINCIPLE_1_NAME] → I. Architecture Hexagonale (Ports & Adapters)
  - [PRINCIPLE_2_NAME] → II. Bonnes Pratiques Spring Boot
  - [PRINCIPLE_3_NAME] → III. Test-First / TDD (NON-NÉGOCIABLE)
  - [PRINCIPLE_4_NAME] → IV. Tests d'Intégration et de Contrat
  - [PRINCIPLE_5_NAME] → V. Simplicité, Observabilité et Évolutivité
- Added sections:
  - Contraintes Techniques et Architecture
  - Workflow de Développement et Qualité
  - Governance (contenu concret)
- Removed sections: none (scaffold placeholders replaced)
- Follow-up TODOs: none
-->

# Commande Constitution

## Core Principles

### I. Architecture Hexagonale (Ports & Adapters)

Le domaine métier (commandes) est le centre de l'application. Il MUST rester
indépendant de Spring, de JPA, du HTTP et de toute infrastructure.

- **Domain** : entités, value objects, règles métier, ports (interfaces). Aucune
  annotation Spring/JPA, aucun import `org.springframework.*` ni `jakarta.persistence.*`.
- **Application** : use cases / services applicatifs qui orchestrent le domaine via
  les ports. Dépend uniquement du domaine.
- **Adapters (inbound)** : controllers REST, messaging, CLI — traduisent les
  entrées techniques vers les use cases.
- **Adapters (outbound)** : persistance JPA/Flyway, clients HTTP externes —
  implémentent les ports du domaine.
- Les dépendances pointent **toujours vers l'intérieur** (adapters → application →
  domain). Le domaine ne dépend jamais d'un adapter.
- Les DTOs d'API et les entités JPA MUST rester hors du domain ; le mapping se
  fait aux frontières (adapters).

**Rationale** : protéger le métier des changements techniques et rendre le domaine
testable sans conteneur Spring.

### II. Bonnes Pratiques Spring Boot

Spring Boot est un outil d'assemblage, pas le modèle métier.

- Configuration par `application.yaml` (et profils `dev` / `test` / `prod`) ;
  secrets et URLs MUST venir de l'environnement ou de Docker Compose, jamais en
  dur dans le code.
- Préférer la configuration type-safe (`@ConfigurationProperties`) aux
  `@Value` dispersés.
- Injection par constructeur (implicite avec un seul constructeur) ; éviter
  `@Autowired` sur les champs.
- Controllers minces : validation d'entrée, appel au use case, mapping de
  réponse. Aucune logique métier dans les controllers.
- Persistence : repositories Spring Data uniquement dans les adapters outbound ;
  migrations schema via Flyway (pas de `ddl-auto` en production).
- Gestion d'erreurs centralisée (`@ControllerAdvice`) avec réponses HTTP
  cohérentes ; exceptions métier explicites côté domain/application.
- Starters et dépendances limités au besoin réel (YAGNI technique).

**Rationale** : garder Spring aux frontières pour une application maintenable et
alignée sur l'écosystème Boot sans couplage excessif.

### III. Test-First / TDD (NON-NÉGOCIABLE)

Toute évolution du comportement métier suit le cycle **Red → Green → Refactor**.

- Écrire d'abord un test qui échoue et exprime le comportement attendu.
- Implémenter le minimum pour faire passer le test.
- Refactoriser en gardant la suite verte.
- Les règles du **domain** MUST être couvertes par des tests unitaires purs
  (JUnit, sans `@SpringBootTest`).
- Les use cases MUST être testés avec des doubles (fakes/stubs/mocks) des ports
  outbound — pas de base réelle dans les tests unitaires applicatifs.
- Interdiction d'ajouter du code de production « pour plus tard » sans test
  correspondant au comportement livré.

**Rationale** : le TDD guide le design hexagonal, documente le métier et empêche
les régressions silencieuses.

### IV. Tests d'Intégration et de Contrat

Les tests unitaires ne suffisent pas aux frontières techniques.

- Tests d'intégration adapters outbound : repository + base (Testcontainers
  PostgreSQL ou profil H2 dédié test) et migrations Flyway.
- Tests d'intégration adapters inbound : `@WebMvcTest` / MockMvc pour les
  controllers, avec use cases stubbés.
- Smoke / slice tests Spring limités (`@DataJpaTest`, `@WebMvcTest`) plutôt que
  `@SpringBootTest` systématique.
- Tout nouveau port ou changement de contrat (API JSON, schéma DB) MUST
  s'accompagner d'un test de contrat ou d'intégration mettant en évidence la
  régression.
- La CI MUST exécuter unitaires + intégration avant merge.

**Rationale** : valider que les adapters respectent réellement les ports et les
contrats externes.

### V. Simplicité, Observabilité et Évolutivité

Livrer le plus petit design correct ; instrumenter ce qui est livré.

- Appliquer YAGNI et KISS : pas de couche, abstraction ou framework
  supplémentaire sans besoin démontré par un test ou une contrainte explicite.
- Logs structurés aux frontières (correlation id sur les requêtes HTTP quand
  pertinent) ; pas de `System.out`.
- Les breaking changes d'API ou de schéma MUST être versionnés et migrés
  (Flyway) de façon reproductible.
- Complexité accidentelle (héritage profond, reflection, AOP custom) MUST être
  justifiée en revue.

**Rationale** : une base simple et observable évolue plus vite qu'une
architecture anticipée.

## Contraintes Techniques et Architecture

- **Stack** : Java 21+, Spring Boot 4.x, Spring Web MVC, Spring Data JPA,
  Flyway, PostgreSQL (runtime), H2 (dev/test local si besoin).
- **Package cible** (à respecter pour tout nouveau code) :
  - `com.gestion.commande.domain` — modèle et ports
  - `com.gestion.commande.application` — use cases
  - `com.gestion.commande.adapter.in.*` — HTTP et autres entrées
  - `com.gestion.commande.adapter.out.*` — persistance et sorties
  - `com.gestion.commande.config` — câblage Spring uniquement
- **Interdits dans `domain`** : Spring, JPA, Jackson annoté pour l'API,
  framework web, accès JDBC direct.
- **API** : REST JSON, codes HTTP sémantiques, validation des entrées aux
  adapters inbound.
- **Données** : schéma géré uniquement par Flyway ; une migration = un
  changement atomique et réversible autant que possible.

## Workflow de Développement et Qualité

1. Clarifier le comportement (spec / scénario) avant le code.
2. Écrire le(s) test(s) domain ou application (Red).
3. Implémenter domain → application → adapters (Green), puis Refactor.
4. Ajouter tests d'intégration aux frontières touchées.
5. Vérifier localement : `mvn test` (et tests d'intégration associés) verts.
6. Revue : conformité hexagonale, absence de logique métier dans les adapters,
   couverture TDD du changement.

Critères de refus en revue : dépendance domain → infrastructure ; logique métier
dans un controller/repository ; code de production sans test de comportement ;
migration absente pour un changement de schéma.

## Governance

Cette constitution prime sur les habitudes ad hoc et les exemples de starter
générés par défaut. Tout écart MUST être documenté (ADR courte ou note dans la
PR) avec justification et plan de retour à la conformité.

- **Amendements** : proposer le diff de `.specify/memory/constitution.md`,
  indiquer le bump de version (MAJOR / MINOR / PATCH), faire valider en revue.
- **Versioning** :
  - MAJOR : suppression ou redéfinition incompatible d'un principe
  - MINOR : nouveau principe ou section normative
  - PATCH : clarification rédactionnelle sans changer les règles
- **Conformité** : chaque PR MUST être relue au regard des principes I–V et des
  contraintes de packages. Les agents Spec Kit (`/speckit-specify`,
  `/speckit-plan`, `/speckit-tasks`, `/speckit-implement`) MUST s'aligner sur
  ce document.

**Version**: 1.0.0 | **Ratified**: 2026-12-05 | **Last Amended**: 2026-12-05
