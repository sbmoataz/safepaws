# SafePaws

**SafePaws** est une plateforme backend microservices développée avec Spring Boot, destinée aux refuges et aux réseaux de familles d'accueil pour animaux. Elle centralise l'admission des animaux, la gestion de la capacité des cages, les dossiers médicaux, les rappels automatisés de vaccination, les placements en famille d'accueil et le processus d'adoption en plusieurs étapes.

---

## Aperçu de l'architecture

Le projet repose sur une architecture microservices distribuée propulsée par Spring Boot et Spring Cloud :

* **`discovery-service`** (`8761`) — Registre de services Eureka pour la découverte dynamique des services.
* **`config-service`** (`8888`) — Serveur de configuration centralisée Spring Cloud Config lisant depuis `config-repo/`.
* **`gateway-service`** (`8080`) — Passerelle API (API Gateway) gérant la validation JWT et le routage des requêtes.
* **`auth-service`** — Inscription, connexion et génération de jetons JWT HS256 (rôles `ADMIN` et `USER`).
* **`animal-service`** — Gestion des cages du refuge, admissions, dossiers médicaux et rappels de vaccination planifiés (`@Scheduled`).
* **`adoption-service`** — Familles d'accueil, placements, recherche de compatibilité (matching) et machine à états d'adoption (`SUBMITTED` → `UNDER_REVIEW` → `HOME_CHECK` → `APPROVED` / `REJECTED` → `COMPLETED`).
* **`notification-service`** — Consommateur RabbitMQ asynchrone qui enregistre les notifications et envoie des e-mails via Mailpit.
* **`common`** — Bibliothèque partagée contenant les utilitaires JWT et les DTO d'événements.

### Modes de communication
* **Synchrone :** `adoption-service` appelle `animal-service` via **OpenFeign** (avec propagation du JWT) pour vérifier la disponibilité, alimenter le matching et finaliser les adoptions.
* **Asynchrone :** Les services publient des événements métier via `@TransactionalEventListener` (après le commit en base de données) vers **RabbitMQ**, où `notification-service` les traite sans bloquer les opérations métier.

---

## Outils principaux et stack technique

| Catégorie | Technologies |
| :--- | :--- |
| **Langage & Build** | Java 21, Maven |
| **Frameworks** | Spring Boot, Spring Cloud (Eureka, Gateway, Config, OpenFeign) |
| **Base de données & Migrations** | PostgreSQL, Spring Data JPA, Flyway |
| **Sécurité** | Spring Security (OAuth2 Resource Server), JWT (HS256), BCrypt |
| **Messagerie & E-mail** | RabbitMQ (`spring-boot-starter-rabbitmq`), Mailpit |
| **Conteneurisation** | Docker, Docker Compose |
| **IDE & Tests** | IntelliJ IDEA, Postman / `requests.http` |

---

## Comment ouvrir et exécuter le projet

### 1. Prérequis
* **Java 21** (JDK)
* **Maven**
* **Docker Desktop** (pour PostgreSQL, RabbitMQ et Mailpit)
* **IntelliJ IDEA** (recommandé)

### 2. Cloner le dépôt
```bash
git clone [https://github.com/sbmoataz/safepaws.git](https://github.com/sbmoataz/safepaws.git)
cd safepaws
