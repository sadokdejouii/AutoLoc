# AutoLoc — Atelier 5 : journal complet de l'API REST, Postman, Swagger et SonarQube

**Projet :** AutoLoc — Architecture des Systèmes d'Information (ASI 2026–2027)  
**Période des manipulations :** 22–28 octobre 2026  
**Stack observée :** Java 17 (Temurin), Spring Boot 4.1.1, Maven, Spring MVC, Spring Data JPA, Hibernate, MySQL, Lombok, SpringDoc OpenAPI, Postman, SonarQube for IDE, IntelliJ IDEA.

> **Portée et traçabilité.** Ce document consigne les modifications et validations effectivement rapportées dans les échanges et captures. Pour `pom.xml`, certaines dépendances préexistantes ne sont pas visibles : seule la dépendance ajoutée pour SpringDoc est reproduite exactement. Il ne s'agit pas d'une copie exhaustive du dépôt Git local. Les exemples de JSON sont des requêtes de test, pas des fichiers du projet. Les identifiants générés en base peuvent différer après de nouveaux essais.

## 0. Organisation du projet et enchaînement des ateliers

- Atelier 1/2 : entités JPA et relations (Agence, Client, Contrat, Employe, Equipement, Maintenance, Paiement, Reservation, Vehicule).
- Atelier 3 : interfaces Repository, toutes basées sur `JpaRepository<Entite, Long>` ; réglages JPA et test en base.
- Atelier 4 : interfaces `I...Service` et classes `...ServiceImpl`, règles métier, injection par constructeur avec Lombok `@RequiredArgsConstructor` et exception `ResourceNotFoundException`.
- **Atelier 5** : contrôleurs REST, gestion centralisée des erreurs, tests Postman, documentation SpringDoc/Swagger, revue SonarQube, puis généralisation à toutes les entités.

**Arborescence réelle du projet (différente de l'exemple générique du sujet) :**

```text
src/main/java/tn/esprit/autoloc/
├── AutolocApplication.java
├── config/
│   └── OpenApiConfig.java
├── Entities/
│   ├── Agence.java, Client.java, Contrat.java, Employe.java
│   ├── Equipement.java, Maintenance.java, Paiement.java
│   ├── Reservation.java, Vehicule.java et énumérations
├── Exception/
│   └── ResourceNotFoundException.java
├── Repositories/
│   └── IAgenceRepository.java, IClientRepository.java, IContratRepository.java,
│       IEmployeRepository.java, IEquipementRepository.java,
│       IMaintenanceRepository.java, IPaiementRepository.java,
│       IReservationRepository.java, IVehiculeRepository.java
├── Services/
│   └── interfaces I...Service + implémentations ...ServiceImpl
└── RestController/
    ├── AgenceController.java
    ├── ClientController.java
    ├── ContratController.java
    ├── EmployeController.java
    ├── EquipementController.java
    ├── GlobalExceptionHandler.java
    ├── MaintenanceController.java
    ├── PaiementController.java
    ├── ReservationController.java
    └── VehiculeController.java
src/main/resources/application.properties
pom.xml
docs/api-notes.md
```

Il y a **9 contrôleurs correspondant aux 9 entités** ; le dixième fichier du package `RestController` est le gestionnaire d'erreurs. `PaiementController` est volontairement en lecture seule.

## 1. Tout ce qui a été modifié dans `application.properties`

```properties
spring.application.name=AutoLoc

# MySQL : création de la base si nécessaire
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

# Ajout essentiel de l'Atelier 5 : préfixe global des routes
server.servlet.context-path=/api
```

**Effets :** MySQL local sur le port 3306 ; `ddl-auto=update` met à jour le schéma ; le SQL est journalisé ; le contexte `/api` s'applique à **toutes** les routes. Exemple : le contrôleur portant `@RequestMapping("/contrats")` est accessible à `http://localhost:8080/api/contrats` ; il ne faut pas écrire `/api` une seconde fois dans le contrôleur. `spring.datasource.password=` est vide dans la configuration locale de test, non recommandé pour la production.

**Incident vérifié :** un `DELETE /contrats/4` a renvoyé une erreur 500 de transaction (`Unable to rollback against JDBC Connection`) lorsque MySQL était arrêté ; après redémarrage de MySQL, le DELETE a répondu **204**. Le problème n'était pas l'annotation REST ni la cascade.

## 2. Tout ce qui a été modifié dans `pom.xml`

**Dépendance ajoutée pour SpringDoc, compatible avec l'environnement Boot 4 utilisé :**

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.1.1</version>
</dependency>
```

Elle fournit la génération de la spécification OpenAPI 3.1, les annotations `io.swagger.v3.oas.annotations.*` et Swagger UI. Après actualisation Maven et relance de l'application, les URL vérifiées sont :

- **Swagger UI :** `http://localhost:8080/api/swagger-ui/index.html`
- **OpenAPI JSON :** `http://localhost:8080/api/v3/api-docs`

**Déjà présents dans le projet et nécessaires au fonctionnement :** Spring Boot, Spring Web MVC, Spring Data JPA, MySQL Connector/J, Lombok et tests Maven/Spring éventuels. Leurs versions exactes et leurs blocs `pom.xml` d'origine n'ont pas été tous reproduits dans les captures ; ne pas inventer un `pom.xml` complet. La version **Spring Boot 4.1.1** et Java 17 est confirmée par les sorties de lancement partagées.

## 3. Entités JPA — modifications et raison des changements

### 3.1 `Contrat.java`

Champs utilisés : `Long idContrat` généré (`IDENTITY`), `LocalDate dateSignature`, `BigDecimal montantTotal`, `boolean valide`, association facultative `Reservation reservation`, liste de `Paiement paiements`.

**Association déterminante dans le TP :**

```java
@OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, orphanRemoval = true)
@JsonManagedReference("contrat-paiements")
private List<Paiement> paiements = new ArrayList<>();
```

`mappedBy="contrat"` indique que la clé étrangère est portée par le côté `Paiement` ; `cascade=ALL` propage la persistance et la suppression ; `orphanRemoval=true` autorise la suppression des paiements devenus orphelins via la collection gérée. `@JsonManagedReference` garde les paiements dans le JSON du contrat, sans boucle récursive avec `Paiement.contrat`.

La relation **Reservation ↔ Contrat** est la relation inverse du `@OneToOne` porté par `Reservation` (`@OneToOne(mappedBy="contrat")` côté Contrat).

### 3.2 `Paiement.java`

Champs utilisés : `Long idPaiement` généré, `BigDecimal montant`, `LocalDate datePaiement`, `ModePaiement modePaiement` et `Contrat contrat`. L'énumération `ModePaiement` comprend notamment `CARTE`, `VIREMENT`, `ESPECES`.

```java
@ManyToOne
@JoinColumn(name = "contrat_id")
@JsonBackReference("contrat-paiements")
private Contrat contrat;
```

`contrat_id` est la clé étrangère de la table paiement. `@JsonBackReference` coupe le retour de Paiement vers Contrat **dans la sérialisation JSON**, contrairement à `@JsonManagedReference` côté Contrat.

### 3.3 `Vehicule.java` — anomalie rencontrée et correction

Initialement, `idVehicule` avait été défini en `long` primitif. L'envoi d'un corps JSON avec `idVehicule: null` provoquait une **400** (impossible de mapper `null` vers `long`). Après certains changements intermédiaires, la méthode `create()` a aussi produit une **500 NullPointerException** parce qu'elle comparait un `Long` potentiellement `null` avec `0` via déballage implicite.

**Version harmonisée et validée :**

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long idVehicule;
```

Et dans le service :

```java
if (entite.getIdVehicule() != null) {
    throw new IllegalArgumentException("Nouveau Vehicule : identifiant deja renseigne");
}
```

Autres attributs : `immatriculation`, `marque`, `model` (**nom exact du champ : `model`**), `CategorieVehicule categorie` (énumération en `STRING`), `BigDecimal tarifJournalier`, `StatutVehicule statut` (énumération en `STRING`). Associations : `@ManyToOne Agence agence`, `@OneToMany Reservation reservations`, `@OneToMany Maintenance maintenances`, `@ManyToMany Equipement equipements` via table `vehicule_equipement`.

**Test confirmé après correction :** POST `{"immatriculation":"123TU4567","marque":"Peugeot","model":"208","tarifJournalier":120.00}` → **201**, `idVehicule=1` ; GET → **200** ; PUT (nouvelle immatriculation `123TU9999`, modèle `308`, tarif `150`) → **200** ; DELETE → **204** ; GET après suppression → **404**.

### 3.4 Autres entités utilisées dans l'Atelier 5

- **Equipement :** `Long idEquipement`, `String libelle`, `@ManyToMany(mappedBy="equipements") List<Vehicule> vehicules`.
- **Client :** `Long idClient`, `nom`, `prenom`, `email`, `telephone`, `numPermis`, `LocalDate dateInscription`, `@OneToMany(mappedBy="client") reservations`.
- **Reservation :** `Long idReservation`, `LocalDate dateDebut/dateFin`, `StatutReservation statut`, `@ManyToOne Client`, `@ManyToOne Vehicule`, `@OneToOne Contrat` avec `@JoinColumn(name="contrat_id", unique=true)`.
- **Maintenance :** `Long idMaintenance`, `LocalDate dateDebut/dateFin`, `String description`, `@ManyToOne Vehicule`.
- **Agence :** CRUD utilisé dans le TP ; JSON vu : `idAgence`, `nom`, `ville`, `adresse`, `telephone`, `vehicules`, `employes`.
- **Employe :** CRUD utilisé ; JSON vu : `idEmploye`, `nom`, `prenom`, `role`, `agence`.

**Attention aux associations bidirectionnelles :** une entité exposée directement peut provoquer de la récursion ou un chargement non souhaité. Les références Jackson ont été traitées explicitement pour Contrat/Paiement. Pour les autres associations, ne pas supposer que tous les cas imbriqués ont été exercés : la majorité des tests des quatre derniers contrôleurs ont été faits sans objet lié (`null`).

## 4. Couche `Exception/` et traitement centralisé des erreurs

`ResourceNotFoundException` est utilisée par les services lorsqu'un `findById` ne trouve aucun enregistrement ; elle contient le type de ressource et l'identifiant pour produire par exemple « Contrat introuvable avec l'identifiant 9999 ».

Le fichier effectivement créé/complété est **`tn.esprit.autoloc.RestController.GlobalExceptionHandler`** (le package réel n'est pas `web.controller`). `@RestControllerAdvice` intercepte les exceptions dans les contrôleurs :

```java
package tn.esprit.autoloc.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
            "statut", 404,
            "message", ex.getMessage(),
            "horodatage", LocalDateTime.now(ZoneId.of("Africa/Tunis")).toString()
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
            "statut", 400,
            "message", ex.getMessage(),
            "horodatage", LocalDateTime.now(ZoneId.of("Africa/Tunis")).toString()
        ));
    }
}
```

**Modifications successives :** sans gestionnaire, GET sur un contrat inexistant remontait initialement en **500** ; avec le gestionnaire, il renvoie **404** et un JSON homogène. Les validations `IllegalArgumentException` renvoient **400**. SonarQube avait détecté `java:S8688` sur deux `LocalDateTime.now()` sans zone ; une première occurrence a été corrigée, puis la seconde : la dernière analyse ne signale **plus aucun problème** dans `GlobalExceptionHandler.java`.

## 5. Repositories — interfaces et usage

Les 9 repositories existaient depuis l'Atelier 3 : `IAgenceRepository`, `IClientRepository`, `IContratRepository`, `IEmployeRepository`, `IEquipementRepository`, `IMaintenanceRepository`, `IPaiementRepository`, `IReservationRepository`, `IVehiculeRepository` dans `tn.esprit.autoloc.Repositories`.

Ils héritent du modèle Spring Data :

```java
public interface IContratRepository extends JpaRepository<Contrat, Long> {}
public interface IPaiementRepository extends JpaRepository<Paiement, Long> {}
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {}
```

**Opérations utilisées :** `findAll`, `findById`, `save`, `existsById`, `deleteById`. **Aucune modification supplémentaire de ces interfaces pendant l'Atelier 5 n'est documentée** ; elles ont été réutilisées via la couche Service, jamais injectées directement dans les contrôleurs.

## 6. Services — Contrat, Paiement, Vehicule

### 6.1 `IContratService` / `ContratServiceImpl`

L'interface expose `create`, `findById`, `findAll`, `update`, `deleteById` et travaille sur `Contrat`. L'implémentation est `@Service` et `@RequiredArgsConstructor` avec injection de `private final IContratRepository contratRepository`.

**`create()`** : refuse un identifiant déjà renseigné, refuse un `montantTotal` négatif, **rétablit le côté propriétaire de la relation avant la sauvegarde** :

```java
if (entite.getPaiements() != null) {
    entite.getPaiements().forEach(p -> p.setContrat(entite));
}
return contratRepository.save(entite);
```

**Pourquoi la correction était indispensable :** au premier POST d'un contrat avec deux paiements imbriqués, les paiements avaient été insérés avec `contrat_id = NULL` (paiements de test n° 1–4). Après ajout de `setContrat(entite)` sur chaque paiement, un nouveau Contrat **id=4** a été créé avec paiements **id=5 et id=6**, et `contrat_id=4` pour chacun.

**`findById()`** : `findById(id).orElseThrow(() -> new ResourceNotFoundException("Contrat", id))`.

**`update()`** : retrouve le contrat existant, valide le montant et modifie `dateSignature`, `montantTotal`, `valide` ; **conserve les associations et les paiements**. Le PUT du contrat n° 4 a fait passer le montant de **480 à 520** sans perdre les paiements 5 et 6.

**`deleteById()`** : vérifie l'existence avant `deleteById`. La suppression du contrat n° 4 a supprimé aussi les paiements 5 et 6 par cascade ; GET sur ces identifiants donne 404.

### 6.2 `IPaiementService` / `PaiementServiceImpl`

`IPaiementService` expose uniquement :

```java
List<Paiement> findAll();
Paiement findById(Long id);
```

Les paiements sont **consultables mais non créés, modifiés ou supprimés directement** par API. Leur création et leur destruction suivent le Contrat et sa cascade JPA. Le sujet demande aussi un test POST `/api/paiements` devant donner **405 Method Not Allowed** ; ce test n'est pas explicitement confirmé par les captures examinées et reste à exécuter si nécessaire.

### 6.3 `IVehiculeService` / `VehiculeServiceImpl`

Opérations : `create`, `findById`, `findAll`, `update`, `deleteById`. La classe utilise `@Service`, `@RequiredArgsConstructor` et `IVehiculeRepository`.

- **Création :** contrôle `getIdVehicule() != null` (la correction du NPE) ; appelle `verifier(entite)` puis `save`.
- **Validation :** rejette un `tarifJournalier` absent ou négatif : `getTarifJournalier() == null || getTarifJournalier().signum() < 0`, levée d'`IllegalArgumentException`.
- **Lecture :** `findAll`, et `findById` avec `ResourceNotFoundException`.
- **Mise à jour :** modifie `immatriculation`, `marque`, `model`, `categorie`, `tarifJournalier`, `statut`, mais **pas l'identifiant ni les associations**.
- **Suppression :** `existsById` puis `deleteById`, sinon 404.

### 6.4 Autres services généralisés

- **EquipementServiceImpl** : `libelle` obligatoire et non blanc ; update sur `libelle` ; conserve associations.
- **ClientServiceImpl** : `nom` et `email` obligatoires ; update des attributs simples, sans modifier les réservations.
- **ReservationServiceImpl** : `dateFin` ne peut précéder `dateDebut` (400) ; update des dates et du statut, sans remplacer `client`, `vehicule` ni `contrat`.
- **MaintenanceServiceImpl** : même validation chronologique ; update `dateDebut`, `dateFin`, `description`, sans remplacer le véhicule.
- **AgenceServiceImpl et EmployeServiceImpl** : utilisés par leurs contrôleurs ; tests CRUD validés dans Postman ; le texte intégral de ces deux implémentations n'est pas reproduit dans les sources de cette note.

## 7. Package `config` — `OpenApiConfig.java`

Création du package **`tn.esprit.autoloc.config`** et de la classe de configuration OpenAPI :

```java
package tn.esprit.autoloc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
            .title("AutoLoc - API REST")
            .version("1.0.0")
            .description("API REST de gestion des agences, véhicules, clients, réservations, contrats et paiements.")
            .contact(new Contact().name("Équipe AutoLoc")));
    }
}
```

Résultat : la page Swagger UI affiche le titre, la version, la description et les catégories documentées de l'API.

## 8. Package `RestController` — création, annotations et comportement

Le contrôleur reçoit la requête HTTP, appelle **l'interface du Service** injectée par constructeur, retourne la donnée sérialisée en JSON. On a utilisé `@RestController`, `@RequestMapping("/ressources")`, `@RequiredArgsConstructor`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestBody`, `@ResponseStatus`.

**Swagger/OpenAPI :** `@Tag` décrit un groupe ; `@Operation(summary="...")` résume chaque opération ; `@ApiResponse`/`@ApiResponses` donnent les succès et erreurs documentés.

### 8.1 `ContratController.java`

- Package réel : `tn.esprit.autoloc.RestController` (dans des passages anciens, le package était appelé `Controller` ; la capture d'arborescence finale montre `RestController`).
- Classe : `@Tag(name="Contrats",description="Gestion des contrats de location AutoLoc")`, `@RestController`, `@RequestMapping("/contrats")`, `@RequiredArgsConstructor`.
- Champ : `private final IContratService contratService;`.
- `findAll()` → GET `/contrats` → `List<Contrat>`, **200**.
- `findById(Long id)` → GET `/contrats/{id}` → `Contrat`, **200** ou **404**.
- `create(@RequestBody Contrat contrat)` → POST `/contrats` → **201** ou **400**.
- `update(Long id,@RequestBody Contrat contrat)` → PUT `/contrats/{id}` → **200**, **400**, **404**.
- `deleteById(Long id)` → DELETE `/contrats/{id}` → **204**, **404**.

### 8.2 `PaiementController.java`

- Classe : `@Tag(name="Paiements", description="Consultation des paiements des contrats AutoLoc")` et injection `private final IPaiementService paiementService;`.
- GET `/paiements` → 200, GET `/paiements/{id}` → 200 ou 404.
- **Pas de POST, PUT, DELETE :** création/suppression pilotée par contrat.

### 8.3 Les sept autres contrôleurs

Même modèle REST et Swagger, avec cinq endpoints chacun : `AgenceController`, `EmployeController`, `VehiculeController`, `EquipementController`, `ClientController`, `ReservationController`, `MaintenanceController`.

**Fichiers Java des quatre derniers contrôleurs** fournis/ajoutés via l'archive AutoLoc_4Controllers_Java.zip : `EquipementController.java`, `ClientController.java`, `ReservationController.java`, `MaintenanceController.java`. Chacun utilise l'interface `I...Service`, `@RequiredArgsConstructor`, des annotations Swagger et des codes 200/201/204/400/404 selon l'opération.

### A. Tableau complet des endpoints (section A demandée par le TP)

| Contrôleur | Verbe et route (préfixer par `/api`) | Méthode Service | Succès | Erreur(s) documentée(s) |
|---|---|---|---|---|
| Contrat | GET `/contrats` | `findAll()` | 200 | — |
| Contrat | GET `/contrats/{id}` | `findById(id)` | 200 | 404 |
| Contrat | POST `/contrats` | `create(body)` | 201 | 400 |
| Contrat | PUT `/contrats/{id}` | `update(id,body)` | 200 | 400, 404 |
| Contrat | DELETE `/contrats/{id}` | `deleteById(id)` | 204 | 404 |
| Paiement | GET `/paiements` | `findAll()` | 200 | — |
| Paiement | GET `/paiements/{id}` | `findById(id)` | 200 | 404 |
| Agence | GET `/agences` | `findAll()` | 200 | — |
| Agence | GET `/agences/{id}` | `findById(id)` | 200 | 404 |
| Agence | POST `/agences` | `create(body)` | 201 | 400 |
| Agence | PUT `/agences/{id}` | `update(id,body)` | 200 | 400,404 |
| Agence | DELETE `/agences/{id}` | `deleteById(id)` | 204 | 404 |
| Employe | GET `/employes` | `findAll()` | 200 | — |
| Employe | GET `/employes/{id}` | `findById(id)` | 200 | 404 |
| Employe | POST `/employes` | `create(body)` | 201 | 400 |
| Employe | PUT `/employes/{id}` | `update(id,body)` | 200 | 400,404 |
| Employe | DELETE `/employes/{id}` | `deleteById(id)` | 204 | 404 |
| Vehicule | GET `/vehicules` | `findAll()` | 200 | — |
| Vehicule | GET `/vehicules/{id}` | `findById(id)` | 200 | 404 |
| Vehicule | POST `/vehicules` | `create(body)` | 201 | 400 |
| Vehicule | PUT `/vehicules/{id}` | `update(id,body)` | 200 | 400,404 |
| Vehicule | DELETE `/vehicules/{id}` | `deleteById(id)` | 204 | 404 |
| Equipement | GET `/equipements` | `findAll()` | 200 | — |
| Equipement | GET `/equipements/{id}` | `findById(id)` | 200 | 404 |
| Equipement | POST `/equipements` | `create(body)` | 201 | 400 |
| Equipement | PUT `/equipements/{id}` | `update(id,body)` | 200 | 400,404 |
| Equipement | DELETE `/equipements/{id}` | `deleteById(id)` | 204 | 404 |
| Client | GET `/clients` | `findAll()` | 200 | — |
| Client | GET `/clients/{id}` | `findById(id)` | 200 | 404 |
| Client | POST `/clients` | `create(body)` | 201 | 400 |
| Client | PUT `/clients/{id}` | `update(id,body)` | 200 | 400,404 |
| Client | DELETE `/clients/{id}` | `deleteById(id)` | 204 | 404 |
| Reservation | GET `/reservations` | `findAll()` | 200 | — |
| Reservation | GET `/reservations/{id}` | `findById(id)` | 200 | 404 |
| Reservation | POST `/reservations` | `create(body)` | 201 | 400 |
| Reservation | PUT `/reservations/{id}` | `update(id,body)` | 200 | 400,404 |
| Reservation | DELETE `/reservations/{id}` | `deleteById(id)` | 204 | 404 |
| Maintenance | GET `/maintenances` | `findAll()` | 200 | — |
| Maintenance | GET `/maintenances/{id}` | `findById(id)` | 200 | 404 |
| Maintenance | POST `/maintenances` | `create(body)` | 201 | 400 |
| Maintenance | PUT `/maintenances/{id}` | `update(id,body)` | 200 | 400,404 |
| Maintenance | DELETE `/maintenances/{id}` | `deleteById(id)` | 204 | 404 |

**Total : 42 endpoints** (8 contrôleurs CRUD × 5 = 40, plus 2 GET de Paiement). Les codes 400 sont documentés sur POST/PUT ; ils ne signifient pas que tous les cas de validation ont été testés individuellement pour chacune des huit entités.

### B. Annotations Jackson (section B demandée par le TP)

| Association | Annotation retenue | Pourquoi |
|---|---|---|
| `Contrat.paiements` | `@JsonManagedReference("contrat-paiements")` | Sérialiser les paiements à l'intérieur du contrat |
| `Paiement.contrat` | `@JsonBackReference("contrat-paiements")` | Éviter la boucle Contrat → Paiement → Contrat |
| D'autres collections, selon l'entité (ex. `Agence.vehicules`) | `@JsonIgnore` lorsqu'utilisée | Masquer complètement une relation dans le JSON |

**Différence :** `@JsonBackReference` est le côté arrière d'une paire gérée, généralement omis du JSON tandis que l'objet parent conserve sa collection. `@JsonIgnore` exclut directement une propriété de la sérialisation/désérialisation selon sa configuration, sans notion de paire parent/enfant. Il ne faut pas utiliser ces annotations comme substitut à un vrai modèle DTO lors d'une API de production.

## 9. Postman — environnement et collection (section C)

### 9.1 Installation logique et environnement

- Workspace Postman : **mohamed sadek's Workspace** (nom affiché dans les captures).
- Collection : **AutoLoc**.
- Environnement actif : **`local`**.
- Variables : `baseUrl = http://localhost:8080` ; `contratId`, `agenceId`, `employeId`, `vehiculeId`, `equipementId`, `clientId`, `reservationId`, `maintenanceId` sont mémorisées après les créations selon le dossier ; leurs valeurs dépendent des créations en base.
- Les requêtes utilisent `{{baseUrl}}/api/...` ; **ne pas mettre `/api` dans la variable `baseUrl`** si on le conserve déjà dans les URL.
- Pour POST et PUT : **Body > raw > JSON** ; pour GET et DELETE : corps non nécessaire.
- Pour les contrôles automatisés : **Scripts > Post-response** ; `pm.test`, `pm.response.to.have.status(...)`, `pm.expect(...)` ; `pm.environment.set(...)` dans les créations.

**Important :** les captures montrent parfois `REMP[L]IR BODY` dans les noms des requêtes importées ; ce sont des intitulés de modèle et non des tâches encore à faire après validation. Les variables en orange/rouge dans Postman signalent un identifiant non défini ; elles ont été corrigées en sauvegardant l'ID obtenu dans la réponse du POST. Des POST et PUT ont échoué tant que le body ou la variable était absent.

### 9.2 Dossier « Contrats » — toutes les 11 requêtes

| N° | Nom final | Requête | Résultat / vérification |
|---|---|---|---|
| 01 | Lister (200) | GET `{{baseUrl}}/api/contrats` | 200, tableau JSON ; au début avant le contrôleur : 404 attendu |
| 02 | Inexistant (404) | GET `.../contrats/9999` | 404, message « Contrat introuvable » |
| 03 | Créer (201) | POST `.../contrats` | 201, identifiant généré, valeur stockée dans `contratId` |
| 04 | Consulter (200) | GET `.../contrats/{{contratId}}` | 200, ID retourné égal à la variable |
| 05 | Créer avec identifiant (400) | POST `.../contrats` avec `idContrat` | 400 car identifiant fourni dans une création |
| 06 | Créer avec paiements (201) | POST `.../contrats` avec liste `paiements` | 201 ; liaison FK `contrat_id` corrigée |
| 07 | Modifier (200) | PUT `.../contrats/{{contratId}}` | 200, montant changé |
| 08 | Modifier inexistant (404) | PUT `.../contrats/9999` | 404 |
| 09 | Modifier montant négatif (400) | PUT `.../contrats/{{contratId}}` | 400, montant négatif rejeté |
| 10 | Supprimer (204) | DELETE `.../contrats/{{contratId}}` | 204, réponse vide |
| 11 | Vérifier suppression (404) | GET `.../contrats/{{contratId}}` | 404 après DELETE |

**Corps JSON employés (exemples des essais) :**

```json
{"dateSignature":"2026-11-02","montantTotal":480.00,"valide":true}
```

```json
{"idContrat":5,"dateSignature":"2026-11-02","montantTotal":480.00,"valide":true}
```

```json
{
  "dateSignature":"2026-11-02",
  "montantTotal":480.00,
  "valide":true,
  "paiements":[
    {"montant":150.00,"datePaiement":"2026-11-02","modePaiement":"CARTE"},
    {"montant":330.00,"datePaiement":"2026-11-02","modePaiement":"VIREMENT"}
  ]
}
```

```json
{"dateSignature":"2026-11-02","montantTotal":520.00,"valide":true}
```

```json
{"dateSignature":"2026-11-02","montantTotal":-100.00,"valide":true}
```

**Exemples de scripts Post-response (certains étaient adaptés par requête) :**

```javascript
pm.test("Statut 201", function () {
    pm.response.to.have.status(201);
});
pm.test("Identifiant du contrat généré", function () {
    const contrat = pm.response.json();
    pm.expect(contrat.idContrat).to.be.a("number");
    pm.environment.set("contratId", contrat.idContrat);
});
```

```javascript
pm.test("Statut 200", () => pm.response.to.have.status(200));
pm.test("Identifiant correct", function () {
    const contrat = pm.response.json();
    pm.expect(contrat.idContrat).to.eql(Number(pm.environment.get("contratId")));
});
```

```javascript
pm.test("Statut 204", () => pm.response.to.have.status(204));
pm.test("Réponse vide", () => pm.expect(pm.response.text()).to.eql(""));
```

```javascript
pm.test("Statut 404", () => pm.response.to.have.status(404));
pm.test("Contrat introuvable", function () {
    pm.expect(pm.response.json().message.toLowerCase()).to.include("introuvable");
});
```

**Piège corrigé pendant les essais :** éviter de placer un `pm.test(...)` à l'intérieur d'un autre `pm.test(...)` ; écrire des tests indépendants.

### 9.3 Dossier « Paiements » — les 4 requêtes de suivi

| N° | Nom final | Requête | Résultat |
|---|---|---|---|
| 01 | Lister (200) | GET `{{baseUrl}}/api/paiements` | 200, tableau (dont les premiers orphelins en base pendant les essais) |
| 02 | Inexistant (404) | GET `.../paiements/9999` | 404 |
| 03 | Vérifier suppression paiement 5 (404) | GET `.../paiements/5` | 404 après suppression du contrat 4 |
| 04 | Vérifier suppression paiement 6 (404) | GET `.../paiements/6` | 404 après suppression du contrat 4 |

**Scénario de cascade réellement observé :**

1. Premier essai de création avec paiements → paiements n° 1–4 enregistrés avec `contrat_id=NULL` ; anomalie de liaison côté propriétaire.
2. Modification de `ContratServiceImpl.create()` avec `p.setContrat(entite)` pour chaque paiement.
3. Nouvelle création du contrat n° 4 : paiements n° 5 et 6, tous deux avec `contrat_id=4` dans MySQL/phpMyAdmin.
4. Modification du montant du contrat de **480** à **520**, paiements toujours associés.
5. DELETE `/api/contrats/4` → 204, après rétablissement de la connexion MySQL.
6. GET `/api/contrats/4`, GET `/api/paiements/5` et GET `/api/paiements/6` → 404. **Cascade confirmée.**

### 9.4 Les autres dossiers Postman et tous leurs tests

Sept dossiers CRUD additionnels contiennent chacun **7 requêtes** numérotées :

`01 - Lister (200)`, `02 - Inexistant (404)`, `03 - Créer (201) - REMPLIR BODY`, `04 - Consulter (200)`, `05 - Modifier (200) - REMPLIR BODY`, `06 - Supprimer (204)`, `07 - Vérifier suppression (404)`.

La plupart des réponses de validation affichent **Test Results (2/2)** ; les 404 initiaux de certains dossiers ont un seul test `(1/1)`.

| Dossier | POST utilisé / observation | PUT utilisé / observation | DELETE + GET |
|---|---|---|---|
| Agences | Agence « Agence Tunis Lac » créée, id=3 observé | `nom="Agence Tunis Lac"`, `ville="Tunis"`, `adresse="Les Berges du Lac 2"`, `telephone="71234567"` → 200 | 204, puis GET id=3 → 404 |
| Employes | `{"nom":"Ben Ali","role":"AGENT"}` → 201, id=1 | `{"nom":"Ben Ali Modifié","prenom":"Mohamed","role":"AGENT"}` → 200 | 204, puis 404 |
| Vehicules | `{"immatriculation":"123TU4567","marque":"Peugeot","model":"208","tarifJournalier":120.00}` → 201, id=1 | `{"immatriculation":"123TU9999","marque":"Peugeot","model":"308","tarifJournalier":150.00}` → 200 | 204, puis 404 |
| Equipements | `{"libelle":"GPS"}` → 201, id=1 | `{"libelle":"GPS Premium"}` → 200 | 204, puis 404 |
| Clients | `nom="Ben Ali"`, `prenom="Mohamed"`, `email="mohamed@example.com"`, `telephone="22123456"`, `numPermis="TN123456"`, `dateInscription="2026-10-28"` → 201, id=1 | `email="mohamed.new@example.com"`, `telephone="22987654"` → 200 | 204, puis 404 |
| Reservations | `{"dateDebut":"2026-11-01","dateFin":"2026-11-05"}` → 201, id=1 | dates `2026-11-02` → `2026-11-08` → 200 | 204, puis 404 |
| Maintenances | `{"dateDebut":"2026-11-01","dateFin":"2026-11-03","description":"Vidange et contrôle technique"}` → 201, id=1 | dates `2026-11-02` → `2026-11-05`, description « Réparation moteur et vidange complète » → 200 | 204, puis 404 |

**Remarque :** les tests de Reservation et Maintenance ont utilisé des relations `client`, `vehicule`, `contrat` à `null` dans les réponses ; ils valident bien le CRUD de base, **pas** la persistance des relations imbriquées entre ces entités. Les contrôles négatifs métier (dateFin avant dateDebut) existent dans les Services mais n'ont pas de capture de test 400 confirmée pour ces deux dossiers.

## 10. Swagger UI — tout ce qui a été essayé

### 10.1 Contrats / Paiements (tests interactifs détaillés)

Depuis `http://localhost:8080/api/swagger-ui/index.html`, utilisation de **Try it out → Execute**, observation des URLs/cURL générés, des codes de réponse et du JSON :

1. GET `/contrats` → 200 et liste JSON.
2. GET `/contrats/9999` → 404 et message d'erreur ; au départ Swagger l'affichait comme réponse « Undocumented » avant l'ajout des `@ApiResponses`.
3. GET `/paiements` → 200, avec les paiements orphelins historiques encore présents pendant les essais.
4. POST `/contrats` avec `dateSignature=2026-11-05`, `montantTotal=650`, `valide=true` → 201, **contrat id=6**.
5. GET `/contrats/6` → 200.
6. PUT `/contrats/6` montant **750** → 200 ; GET a confirmé la nouvelle valeur.
7. DELETE `/contrats/6` → 204.
8. GET `/contrats/6` après suppression → 404.
9. Ajout `OpenApiConfig` puis vérification du titre **« AutoLoc - API REST »** et de la version **1.0.0**.
10. Ajout des annotations `@Tag`, `@Operation`, `@ApiResponse(s)` : groupes **Contrats** et **Paiements**, titres d'opération et codes de réponses documentés.

### 10.2 Autres contrôleurs, vérifiés dans Swagger

- **Agences** : GET `/agences` → 200, liste de deux agences restantes (`idAgence=1` et `2` sur la capture) ; GET `/agences/3` après suppression → 404.
- **Employes** : GET `/employes` → 200, liste vide après suppression ; GET `/employes/1` → 404.
- **Vehicules** : GET `/vehicules` → 200, `[]` après suppression ; GET `/vehicules/1` → 404.
- **Equipements** : GET `/equipements` → 200, `[]` ; GET `/equipements/1` → 404.
- **Clients** : GET `/clients` → 200, `[]` ; GET `/clients/1` → 404.
- **Reservations** : GET `/reservations` → 200, `[]` ; GET `/reservations/1` → 404.
- **Maintenances** : section visible, GET `/maintenances` et GET `/maintenances/1` ont été préparés/exécutés dans Swagger ; les dernières captures affichent les écrans avec paramètres, sans toujours laisser visible la partie « Server response » : le résultat précis Swagger pour ces deux appels n'est pas entièrement observable. Le CRUD Maintenance complet est, lui, confirmé par Postman.

**Différence Postman/Swagger :** Postman permet d'enregistrer des suites de requêtes reproductibles et des scripts d'assertion, notamment le scénario de cascade ; Swagger UI sert de documentation interactive et vérifie que la spécification OpenAPI suit les contrôleurs et annotations. Les deux outils sont complémentaires.

## 11. SonarQube for IDE — analyses, problèmes et corrections (section D)

Nous avons lancé plusieurs analyses ciblées puis une analyse **sur le package contrôleur / projet** (interface SonarQube for IDE d'IntelliJ). L'objectif était d'examiner code smells, hotspots et vulnérabilités, sans confondre les recommandations de conception et les erreurs HTTP.

| Phase | Résultat observé | Action / interprétation |
|---|---|---|
| Atelier 3 (ancien état du projet) | 0 problème / hotspot sur le périmètre alors analysé | Repositories/JPA avaient été validés dans leur état d'alors |
| Contrôleurs Agence/Employe/Vehicule/Equipement/Client/Reservation/Maintenance, etc. | 2 messages `java:S4684` par contrôleur | Entrées `@RequestBody` sont des entités JPA, Sonar recommande des DTO/POJO indépendants |
| Analyse complète le 28 oct., **23:39** | **18 issues dans 9 fichiers** | 16 × `java:S4684` (8 contrôleurs CRUD) + 2 × `java:S8688` (GlobalExceptionHandler) |
| Correction intermédiaire | `GlobalExceptionHandler` passe de 2 à 1 problème | `LocalDateTime.now()` remplacé par `LocalDateTime.now(ZoneId.of("Africa/Tunis"))` sur un handler |
| Correction finale | `GlobalExceptionHandler` : 0 issue | Même changement appliqué au second handler |
| Analyse complète le 28 oct., **23:46** | **16 issues dans 8 fichiers** | Restent 2 × S4684 pour chacun des 8 contrôleurs CRUD, aucune issue dans GlobalExceptionHandler |

**Deux règles mises en évidence :**

- `java:S8688` — « Explicitly specify the time zone by passing a ZoneId or a Clock to the .now() method. » Problème : `LocalDateTime.now()` dépend implicitement de la zone du système. **Correction effectuée** : `LocalDateTime.now(ZoneId.of("Africa/Tunis"))` dans les deux gestionnaires 404/400.
- `java:S4684` — « Replace this persistent entity with a simple POJO or DTO object. » Problème : utiliser directement `@RequestBody Contrat`, `@RequestBody Client`, etc. lie l'API au modèle JPA, permet potentiellement la modification de champs imprévus et rend les relations délicates. **Non corrigé durant l'Atelier 5** : transition vers des DTO prévue au chapitre DTO/validation ; les méthodes et les tests CRUD fonctionnent malgré l'avertissement.

**Bilan final exact :** 16 findings dans 8 fichiers (`AgenceController`, `ClientController`, `ContratController`, `EmployeController`, `EquipementController`, `MaintenanceController`, `ReservationController`, `VehiculeController`), **0 Security Hotspots** et **0 Taint Vulnerabilities** affichés dans le rapport. Ce résultat ne signifie pas « zéro faille démontrée » ni « zéro problème Sonar » : les 16 avertissements DTO restent ouverts.

**Autres problèmes réellement résolus pendant les manipulations (non nécessairement des findings Sonar) :**

- `ResourceNotFoundException` retournait 500 sans le gestionnaire : `GlobalExceptionHandler` ajouté → **404**.
- Mauvaise liaison `Contrat` ↔ `Paiement` : `p.setContrat(entite)` avant `save` → FK `contrat_id` renseignée.
- `Vehicule.idVehicule` primitif/nullable et `Long` auto-déballé : passage à `Long` et condition `!= null` → fin des erreurs de parsing 400/NPE 500.
- Suppression d'un contrat impossible lorsque MySQL arrêté : redémarrage du serveur MySQL → 204.
- Variables Postman non initialisées : capture de l'ID généré dans l'environnement `local` → GET/PUT/DELETE exécutés correctement.

## 12. E. Questions de compréhension du sujet — réponses

**1. Quel composant reçoit les requêtes et retrouve le bon contrôleur ?**  
`DispatcherServlet` (Spring MVC) est le contrôleur frontal. Il consulte les mappings des contrôleurs (`@RequestMapping`, `@GetMapping`, etc.), résout le corps JSON/les paramètres puis invoque la méthode correspondante.

**2. Pourquoi injecter `IContratService` plutôt que le Repository ou l'implémentation ?**  
L'interface du Service sépare l'API HTTP des règles métier et de la persistance, simplifie les tests et permet de changer l'implémentation sans réécrire le contrôleur.

**3. Pourquoi POST=201, DELETE=204 et absent=404 ?**  
201 indique qu'une ressource vient d'être créée ; 204 signifie que la suppression a réussi sans corps ; 404 est l'absence normale d'une ressource recherchée, traduite par `ResourceNotFoundException` + `GlobalExceptionHandler`, et non une erreur interne 500.

**4. Pourquoi Paiement n'expose que des GET ? Que ferait un POST `/api/paiements` ?**  
Pour garantir la cohérence du Contrat et de ses paiements via la cascade JPA, la création et suppression de paiements ne sont pas proposées directement. Un POST sur cette route, sans mapping correspondant, doit recevoir **405 Method Not Allowed** si la ressource de route existe avec des méthodes GET.

**5. Pourquoi ne pas exposer directement des entités JPA ? Pourquoi ManagedReference ici mais Ignore ailleurs ?**  
Exposition des relations, récursion JSON, chargement paresseux, dépendance à la structure de la base et risque de modifier des champs non prévus. `@JsonManagedReference` côté Contrat permet d'inclure ses paiements et `@JsonBackReference` bloque la remontée inverse ; `@JsonIgnore` cache totalement une propriété, par exemple une collection non nécessaire dans une réponse d'agence. À terme : DTO et validation.

## 13. Éléments restants / état de livraison

**Validé dans les captures :** 9 ressources exposées, CRUD de 8 ressources et lecture Paiement ; tests Postman nominaux et 404 ; 400 sur Contrat et certaines validations métier ; cascade Contrat-Paiement ; documentation Swagger ; revue Sonar ; correction des deux avertissements de fuseau horaire.

**Non démontré dans les captures / amélioration possible :** POST Paiement attendu 405 ; cas négatifs 400 supplémentaires pour les 7 contrôleurs généralisés ; relations réelles imbriquées Reservation–Client–Vehicule et Maintenance–Vehicule ; migration DTO pour 16 avertissements S4684 ; absence de vérification finale d'un commit/push Git de cet atelier.

**Actions Git à exécuter dans la copie locale du projet après avoir ajouté ce fichier sous `docs/api-notes.md` :**

```bash
git status
git add pom.xml src/main/resources/application.properties src/main/java docs/api-notes.md
git commit -m "Atelier 5 : API REST, tests Postman et documentation Swagger"
git push origin main
```

La collection Postman doit **également être exportée depuis Postman** en JSON et enregistrée dans le dépôt si l'enseignant attend les scénarios : les collections importables utilisées ne sont pas automatiquement intégrées par `git add src/main/java`.
