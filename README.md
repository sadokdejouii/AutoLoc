# AutoLoc — Gestion de location de véhicules

## 1. Présentation du projet

**AutoLoc** est une application backend de gestion de location de véhicules multi-agences, développée dans le cadre du module **Architecture des Systèmes d'Information (ASI)** à ESPRIT, année universitaire 2026–2027.

L'objectif est de mettre en place progressivement une application Java utilisant Spring Boot, Spring Data JPA, Spring MVC et une base de données relationnelle MySQL.

Le projet applique une architecture en couches afin de séparer la logique métier, la persistance des données et l'exposition des API REST.

## 2. Objectifs du projet

- Centraliser la gestion des agences de location.
- Gérer les véhicules, leurs catégories et leurs disponibilités.
- Gérer les clients et les employés.
- Permettre le suivi des réservations et des contrats de location.
- Gérer les paiements associés aux contrats.
- Assurer le suivi des maintenances des véhicules.
- Organiser l'application selon une architecture en couches.
- Exposer les fonctionnalités à travers des API REST.
- Tester les API avec Postman et Swagger UI.
- Vérifier la qualité du code avec SonarQube for IDE.

## 3. Acteurs identifiés

| Acteur | Rôle |
|---|---|
| Client | Consulter les véhicules, effectuer des réservations et suivre ses locations |
| Agent d'agence | Gérer les réservations, les contrats et les opérations de location |
| Responsable d'agence | Superviser les véhicules, les employés et l'activité de son agence |
| Administrateur | Administrer l'ensemble des agences et les paramètres du système |

Ces acteurs constituent une première identification fonctionnelle. Leur authentification et leurs autorisations ne sont pas encore implémentées dans les API actuelles.

## 4. Environnement de développement

| Outil | Utilisation |
|---|---|
| Java JDK 17 | Développement Java |
| IntelliJ IDEA | Environnement de développement |
| Maven | Gestion des dépendances et compilation |
| Spring Boot | Framework backend |
| Spring Web / Spring MVC | Développement des contrôleurs REST |
| Spring Data JPA / Hibernate | Persistance des données |
| MySQL / MariaDB via XAMPP | Base de données |
| phpMyAdmin | Consultation et vérification des données |
| Lombok | Réduction du code répétitif |
| SpringDoc OpenAPI | Génération de la documentation des API |
| Swagger UI | Visualisation et test interactif des API REST |
| Postman | Tests HTTP, scénarios CRUD et assertions automatisées |
| SonarQube for IDE | Analyse statique et qualité du code |
| Git / GitHub | Gestion de versions |

## 5. Architecture du projet

L'application suit une architecture en couches :

**Client HTTP (Postman / Swagger UI) → RestController → Service → Repository → MySQL**

### Couche Entities

Contient les classes Java annotées avec `@Entity` représentant les tables de la base de données.

### Couche Repositories

Contient les interfaces Spring Data JPA héritant de `JpaRepository`.

Elles fournissent les opérations de persistance : sauvegarde, recherche, modification et suppression.

### Couche Services

Contient les interfaces métier et leurs implémentations.

Les services sont annotés avec `@Service` et utilisent l'injection de dépendances par constructeur avec Lombok `@RequiredArgsConstructor`.

Ils assurent les validations métier et communiquent avec les repositories.

### Couche RestController

Contient les contrôleurs Spring MVC annotés avec `@RestController`.

Ces contrôleurs exposent les endpoints HTTP et délèguent les opérations aux services.

### Package Exception

Contient notamment `ResourceNotFoundException`, utilisé lorsqu'une ressource demandée n'existe pas.

### GlobalExceptionHandler

Classe annotée avec `@RestControllerAdvice` qui centralise la gestion des exceptions et retourne des réponses JSON.

Elle gère notamment :

- HTTP 404 — Ressource introuvable.
- HTTP 400 — Données ou arguments invalides.

### Package config

Contient `OpenApiConfig`, responsable de la personnalisation de la documentation OpenAPI.

## 6. Modèle de données

Le projet contient neuf entités principales :

1. Agence
2. Client
3. Employe
4. Vehicule
5. Equipement
6. Reservation
7. Contrat
8. Paiement
9. Maintenance

### Principales associations JPA

| Association | Cardinalité |
|---|---|
| Agence — Vehicule | OneToMany / ManyToOne |
| Agence — Employe | OneToMany / ManyToOne |
| Client — Reservation | OneToMany / ManyToOne |
| Vehicule — Reservation | OneToMany / ManyToOne |
| Vehicule — Maintenance | OneToMany / ManyToOne |
| Vehicule — Equipement | ManyToMany |
| Reservation — Contrat | OneToOne |
| Contrat — Paiement | OneToMany / ManyToOne |

### Particularité de Contrat et Paiement

Un contrat peut posséder plusieurs paiements.

L'association utilise :

- `@OneToMany(mappedBy = "contrat")`
- `cascade = CascadeType.ALL`
- `orphanRemoval = true`

Lors de la création d'un contrat contenant des paiements, chaque paiement doit référencer son contrat.

La suppression du contrat entraîne également la suppression des paiements associés grâce à la configuration JPA.

Des annotations Jackson permettent de gérer la sérialisation de cette relation bidirectionnelle.

## 7. Avancement des ateliers

| Atelier | Travail réalisé | État |
|---|---|---|
| Atelier 0 | Installation et configuration de l'environnement | Réalisé |
| Atelier 1 | Spring Boot, Maven, JPA et premières entités | Réalisé |
| Atelier 2 | Associations JPA, Fetch et Cascade | Réalisé |
| Atelier 3 | Repositories Spring Data JPA | Réalisé |
| Atelier 4 | IoC, injection de dépendances et couche Service | Implémenté |
| Atelier 5 | Contrôleurs REST, Postman, Swagger UI et SonarQube for IDE | Implémenté et testé |

## 8. Configuration du projet

### 8.1 Configuration de la base de données

Fichier : `src/main/resources/application.properties`

```properties
spring.application.name=AutoLoc

# Connexion MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/autoloc_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=

# Hibernate / JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Logs
logging.level.org.hibernate.SQL=DEBUG
logging.level.tn.esprit.autoloc=INFO

# Prefixe des API REST
server.servlet.context-path=/api
```

Le paramètre `ddl-auto=update` permet à Hibernate de mettre à jour le schéma pendant le développement.

### 8.2 Dépendances Maven

Le fichier `pom.xml` contient notamment les dépendances nécessaires à :

- Spring Boot.
- Spring Web.
- Spring Data JPA.
- MySQL Connector/J.
- Lombok.
- Spring Boot Test.
- SpringDoc OpenAPI.

Pour SpringDoc, la dépendance utilisée dans l'Atelier 5 est :

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.1.1</version>
</dependency>
```

## 9. Exécution de l'application

**Prérequis :** Java 17, Maven et un serveur MySQL/MariaDB opérationnel.

1. Ouvrir le projet AutoLoc dans IntelliJ IDEA.
2. Démarrer MySQL depuis XAMPP.
3. Vérifier `application.properties`.
4. Vérifier l'accès à la base de données `autoloc_db`.
5. Exécuter la classe `AutolocApplication`.
6. Vérifier le démarrage de Spring Boot et Tomcat.
7. Tester les endpoints avec Postman ou Swagger UI.

L'application utilise le port **8080** par défaut.

### Adresses utiles

| Service | URL |
|---|---|
| API REST | `http://localhost:8080/api` |
| Swagger UI | `http://localhost:8080/api/swagger-ui/index.html` |
| Documentation OpenAPI JSON | `http://localhost:8080/api/v3/api-docs` |
| Liste des contrats | `http://localhost:8080/api/contrats` |
| Liste des paiements | `http://localhost:8080/api/paiements` |

## 10. Atelier 5 — API REST

### 10.1 Contrôleurs développés

Les contrôleurs suivants ont été implémentés :

| Contrôleur | Endpoint |
|---|---|
| AgenceController | `/api/agences` |
| ClientController | `/api/clients` |
| EmployeController | `/api/employes` |
| VehiculeController | `/api/vehicules` |
| EquipementController | `/api/equipements` |
| ReservationController | `/api/reservations` |
| ContratController | `/api/contrats` |
| PaiementController | `/api/paiements` |
| MaintenanceController | `/api/maintenances` |

### 10.2 Opérations CRUD

Pour les entités disposant d'un CRUD complet :

| Méthode HTTP | Endpoint | Fonction | Réponse attendue |
|---|---|---|---|
| GET | `/api/{ressource}` | Lister les éléments | 200 OK |
| GET | `/api/{ressource}/{id}` | Consulter un élément | 200 OK |
| POST | `/api/{ressource}` | Créer un élément | 201 Created |
| PUT | `/api/{ressource}/{id}` | Modifier un élément | 200 OK |
| DELETE | `/api/{ressource}/{id}` | Supprimer un élément | 204 No Content |

Un élément inexistant retourne une erreur **404 Not Found**.

Des données invalides peuvent déclencher une erreur **400 Bad Request**.

### 10.3 Particularité des paiements

Le contrôleur `PaiementController` expose uniquement les opérations de consultation :

- `GET /api/paiements`
- `GET /api/paiements/{id}`

Les paiements associés à un contrat peuvent être créés dans le cadre de la création de celui-ci.

Leur suppression est également prise en charge lors de la suppression du contrat, grâce au mécanisme de cascade JPA.

## 11. Tests Postman

Une collection nommée **AutoLoc** a été créée dans Postman.

Elle contient les dossiers suivants :

- Contrats
- Paiements
- Agences
- Employes
- Vehicules
- Equipements
- Clients
- Reservations
- Maintenances

### 11.1 Environnement local

Un environnement Postman nommé `local` contient les variables nécessaires aux tests.

| Variable | Exemple de valeur |
|---|---|
| `baseUrl` | `http://localhost:8080` |
| `contratId` | Identifiant du contrat créé |
| `agenceId` | Identifiant de l'agence créée |
| `employeId` | Identifiant de l'employé créé |
| `vehiculeId` | Identifiant du véhicule créé |
| `equipementId` | Identifiant de l'équipement créé |
| `clientId` | Identifiant du client créé |
| `reservationId` | Identifiant de la réservation créée |
| `maintenanceId` | Identifiant de la maintenance créée |

Les identifiants sont récupérés dynamiquement après les requêtes de création.

### 11.2 Tests des contrats

Onze requêtes ont été préparées pour tester les principaux scénarios.

| N° | Scénario | Résultat attendu |
|---|---|---|
| 01 | Lister les contrats | 200 |
| 02 | Consulter un contrat inexistant | 404 |
| 03 | Créer un contrat | 201 |
| 04 | Consulter le contrat créé | 200 |
| 05 | Créer avec un identifiant déjà renseigné | 400 |
| 06 | Créer un contrat avec ses paiements | 201 |
| 07 | Modifier un contrat | 200 |
| 08 | Modifier un contrat inexistant | 404 |
| 09 | Modifier avec un montant négatif | 400 |
| 10 | Supprimer un contrat | 204 |
| 11 | Vérifier la suppression | 404 |

Les tests ont permis de vérifier les règles métier implémentées dans `ContratServiceImpl`.

### 11.3 Tests des paiements

Quatre requêtes ont été préparées :

| N° | Scénario | Résultat attendu |
|---|---|---|
| 01 | Lister les paiements | 200 |
| 02 | Consulter un paiement inexistant | 404 |
| 03 | Vérifier la suppression du paiement 5 | 404 |
| 04 | Vérifier la suppression du paiement 6 | 404 |

Les deux dernières requêtes ont servi à vérifier la suppression en cascade des paiements associés au contrat supprimé.

### 11.4 Tests des autres entités

Pour les agences, employés, véhicules, équipements, clients, réservations et maintenances, les scénarios suivants ont été préparés :

| N° | Scénario | Résultat attendu |
|---|---|---|
| 01 | Lister | 200 |
| 02 | Consulter un élément inexistant | 404 |
| 03 | Créer | 201 |
| 04 | Consulter l'élément créé | 200 |
| 05 | Modifier | 200 |
| 06 | Supprimer | 204 |
| 07 | Vérifier la suppression | 404 |

Ces tests ont été exécutés pour valider les opérations CRUD.

### 11.5 Scripts de validation Postman

Des scripts Post-response permettent d'automatiser la vérification des résultats.

Exemple de vérification du statut HTTP :

```javascript
pm.test("Statut 200", function () {
    pm.response.to.have.status(200);
});
```

Exemple de vérification du format de réponse :

```javascript
pm.test("Réponse est une liste", function () {
    pm.expect(pm.response.json()).to.be.an("array");
});
```

Exemple d'enregistrement d'un identifiant après création :

```javascript
pm.test("Contrat créé", function () {
    pm.response.to.have.status(201);

    const contrat = pm.response.json();
    pm.expect(contrat.idContrat).to.be.a("number");

    pm.environment.set("contratId", contrat.idContrat);
});
```

Ces scripts facilitent l'exécution successive des opérations de création, consultation, modification et suppression.

## 12. Swagger UI et OpenAPI

La dépendance SpringDoc permet de générer automatiquement la documentation OpenAPI.

La classe `OpenApiConfig` personnalise les informations de l'API :

- Titre : **AutoLoc - API REST**
- Version : **1.0.0**
- Description : API de gestion des ressources AutoLoc.
- Contact : Équipe AutoLoc.

Les contrôleurs utilisent les annotations :

- `@Tag`
- `@Operation`
- `@ApiResponse`
- `@ApiResponses`

Swagger UI affiche les endpoints regroupés par domaine métier.

Des tests interactifs ont été réalisés avec **Try it out** et **Execute**, notamment pour consulter des ressources, effectuer des opérations CRUD et vérifier les erreurs HTTP.

## 13. Gestion des exceptions

La classe `GlobalExceptionHandler` utilise l'annotation `@RestControllerAdvice`.

Elle intercepte notamment les exceptions suivantes :

| Exception | Statut HTTP |
|---|---|
| `ResourceNotFoundException` | 404 Not Found |
| `IllegalArgumentException` | 400 Bad Request |

Exemple de réponse JSON :

```json
{
  "statut": 404,
  "message": "Client introuvable avec l'identifiant 999999",
  "horodatage": "2026-10-28T23:27:32"
}
```

Les horodatages sont générés en utilisant le fuseau horaire `Africa/Tunis`.

Cette centralisation évite de répéter la gestion des exceptions dans chaque contrôleur.

## 14. Analyse de qualité — SonarQube for IDE

SonarQube for IDE a été utilisé pour analyser les classes Java du projet.

### 14.1 Analyses réalisées

Les analyses ont notamment porté sur :

- Les contrôleurs REST.
- Les services et repositories.
- Les classes du modèle.
- `GlobalExceptionHandler`.
- Les classes de configuration.

### 14.2 Corrections effectuées

Les corrections ont notamment concerné :

- La gestion des identifiants générés automatiquement.
- La correction d'erreurs de création et de sérialisation des entités.
- La configuration des associations entre contrats et paiements.
- La gestion centralisée des réponses HTTP.
- La précision du fuseau horaire dans `GlobalExceptionHandler`.

### 14.3 Résultat de la dernière analyse

La dernière analyse globale affichait :

- **16 problèmes dans 8 fichiers.**
- **Aucun Security Hotspot signalé.**
- **Aucune Taint Vulnerability signalée.**

Les problèmes restants concernent la règle `java:S4684`, qui recommande de ne pas exposer directement les entités persistantes dans les paramètres des contrôleurs REST.

L'introduction de DTO (Data Transfer Objects) constitue une amélioration possible pour les prochaines étapes du projet.

## 15. Difficultés rencontrées et solutions

### Erreurs HTTP 404 et 500

La gestion des ressources inexistantes a été centralisée avec `ResourceNotFoundException` et `GlobalExceptionHandler`.

### Création d'un véhicule

L'identifiant `idVehicule` a été adapté au type objet `Long` afin de permettre une valeur initiale `null` avant la génération automatique de l'identifiant.

### Association contrat-paiements

Lors de la création d'un contrat contenant plusieurs paiements, la relation côté paiement a été renseignée afin d'assurer la cohérence de la clé étrangère.

### Problème de connexion MySQL

Une opération de suppression a échoué pendant une interruption du serveur MySQL.

Le redémarrage de MySQL depuis XAMPP a permis de rétablir la connexion.

### Vérification des opérations CRUD

Postman a permis de confirmer les différents statuts HTTP et de vérifier les données retournées.

Swagger UI a servi de deuxième moyen de test des endpoints.

## 16. Documentation du projet

Le dossier `docs` rassemble les documents techniques associés aux ateliers.

| Fichier | Contenu |
|---|---|
| `docs/repository-notes.md` | Spring Data JPA, interfaces Repository et Atelier 3 |
| `docs/service-notes.md` | IoC, injection de dépendances et couche Service — Atelier 4 |
| `docs/api-notes.md` | Contrôleurs REST, Postman, Swagger UI, exceptions et SonarQube — Atelier 5 |

Les captures d'écran des validations et des tests peuvent être conservées dans le dossier `screenshots`.

## 17. Améliorations futures

- Introduire des DTO pour séparer les API REST des entités JPA.
- Améliorer les validations des données.
- Renforcer la gestion des associations entre entités.
- Ajouter des tests unitaires et des tests d'intégration.
- Améliorer la documentation Swagger.
- Implémenter l'authentification et les autorisations selon les rôles métier.

## 18. Conclusion

Le projet AutoLoc a progressivement évolué d'une application Spring Boot connectée à MySQL vers un backend organisé en couches et exposant des API REST.

Les ateliers réalisés ont permis de mettre en pratique :

- La modélisation des entités JPA.
- Les associations et les mécanismes de cascade.
- Les repositories Spring Data JPA.
- L'inversion de contrôle et l'injection de dépendances.
- La séparation de la logique métier dans les services.
- Les contrôleurs REST avec Spring MVC.
- Les tests automatisés avec Postman.
- La documentation des API avec Swagger UI.
- L'analyse de la qualité du code avec SonarQube for IDE.

Ce travail constitue une base pour les prochaines évolutions de l'application.

---

**Projet :** AutoLoc — Gestion de location de véhicules  
**Module :** Architecture des Systèmes d'Information  
**Établissement :** ESPRIT  
**Année universitaire :** 2026–2027  
**Technologies principales :** Java 17, Spring Boot, Spring Data JPA, MySQL, Spring MVC, Maven