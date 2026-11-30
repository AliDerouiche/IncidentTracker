# IncidentTracker - Examen TP DevSecOps

Application web de gestion d'incidents de securite (mini SOC) developpee pour l'examen DevSecOps.
Ali Derouiche - 5eme annee Genie Informatique - Specialite Cybersecurite - Groupe A.

Technologies : Java 21, Spring Boot, Maven, Git, GitHub, Docker, GitHub Actions.

## Fonctionnalites

- Interface web : tableau de bord, declaration, changement de statut et suppression d'incidents
- API REST `/api/incidents` (GET, POST, PATCH `/{id}/status`, DELETE `/{id}`) et `/api/incidents/stats`
- Metriques personnalisees Prometheus : `incidents_created_total` et `incidents_open`

## Pipeline DevSecOps (GitHub Actions)

Gitleaks, build Maven, SonarCloud, verification du JAR, build et test Docker,
Trivy (rapport JSON puis security gate), push Docker Hub.

## Lancer en local

    mvn clean package
    java -jar target/incidenttracker-0.0.1-SNAPSHOT.jar

- Interface : http://localhost:8080/
- Health : http://localhost:8080/actuator/health
- Metriques : http://localhost:8080/actuator/prometheus

## Docker

    docker build -t alidr369/incidenttracker:latest .
    docker run -p 8080:8080 alidr369/incidenttracker:latest

## Monitoring

    cd Monitoring
    docker compose up -d

Prometheus : http://localhost:9090 - Grafana : http://localhost:3001 (admin / admin)

## Secrets GitHub requis

SONAR_TOKEN, SONAR_ORGANIZATION, SONAR_PROJECT_KEY, DOCKERHUB_USERNAME, DOCKERHUB_TOKEN
