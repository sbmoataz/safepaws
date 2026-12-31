# SafePaws : adoption, familles d'accueil et registre de vaccination

Spring Boot 4.2.0, Spring Cloud 2026.0.0, Java 21.

| Service | Port | Rôle |
|---|---|---|
| config-service | 8888 | configuration (`config-repo/`) |
| discovery-service | 8761 | Eureka |
| gateway-service | 8080 | routage dynamique + JWT |
| auth-service | 8081 | inscription, connexion, JWT |
| animal-service | 8082 | animaux, cages, dossiers médicaux, vaccins (DTO, @Scheduled) |
| adoption-service | 8083 | demandes, accueil, matching (OpenFeign) |
| notification-service | 8084 | consommateur RabbitMQ, e-mails |

## Lancement (JDK 21, Maven 3.9+, Docker)

    docker compose up -d
    mvn clean install

Un terminal par service, dans cet ordre : `mvn -pl <service> spring-boot:run` avec config, discovery, auth,
animal, adoption, notification puis gateway (noms complets : `config-service`, etc.).

Attendre environ 30 s (http://localhost:8761), puis exécuter `requests.http` dans l'ordre.
E-mails : http://localhost:8025. RabbitMQ : http://localhost:15672 (guest / guest).
Compte personnel : `admin` / `Admin123!` (développement uniquement).
