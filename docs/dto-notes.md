# Chapitre 10 — Clean Code, SonarLint & DTO : tous les changements expliqués

**Projet :** AutoLoc
**Module :** Architecture des Systèmes d'Information
**Bilan :** 16 fichiers modifiés · 28 fichiers ajoutés (18 DTO + 9 mappers + 1 fichier de notes)

Ce document explique **fichier par fichier** ce qui a été fait pendant le chapitre 10, **pourquoi**,
et **comment le tester**.

---

## Sommaire

1. [Point de départ : ce que SonarQube a détecté](#1-point-de-départ--ce-que-sonarqube-a-détecté)
2. [Vue d'ensemble de l'architecture après refactoring](#2-vue-densemble-de-larchitecture-après-refactoring)
3. [Fichiers modifiés](#3-fichiers-modifiés-16)
   - 3.1 [pom.xml](#31-pomxml)
   - 3.2 [Services](#32-services--clean-code)
   - 3.3 [Contrôleurs](#33-contrôleurs--passage-aux-dto)
   - 3.4 [Entités](#34-entités--suppression-des-annotations-jackson)
4. [Fichiers ajoutés](#4-fichiers-ajoutés-28)
   - 4.1 [Package DTO](#41-package-dto--18-records)
   - 4.2 [Package Mappers](#42-package-mappers--9-interfaces-mapstruct)
   - 4.3 [Documentation](#43-documentation)
5. [Ce qui n'a PAS été modifié (et pourquoi)](#5-ce-qui-na-pas-été-modifié-et-pourquoi)
6. [Tests réalisés](#6-tests-réalisés)
7. [Comment vérifier soi-même](#7-comment-vérifier-soi-même)
8. [Questions possibles à l'oral](#8-questions-possibles-à-loral)

---

## 1. Point de départ : ce que SonarQube a détecté

Analyse avec **SonarQube for IDE** (clic droit sur le projet → *Analyze with SonarQube for IDE*) :

> **Found 16 issues in 8 files** — toutes de la règle `java:S4684`
> *"Replace this persistent entity with a simple POJO or DTO object."*

| Fichier | Lignes signalées |
|---|---|
| AgenceController | `create(@RequestBody Agence ...)`, `update(..., @RequestBody Agence ...)` |
| ClientController | idem avec `Client` |
| ContratController | idem avec `Contrat` |
| EmployeController | idem avec `Employe` |
| EquipementController | idem avec `Equipement` |
| MaintenanceController | idem avec `Maintenance` |
| ReservationController | idem avec `Reservation` |
| VehiculeController | idem avec `Vehicule` |

**Pourquoi c'est un problème ?** Une entité `@Entity` reçue directement depuis le JSON permet au client
d'envoyer **n'importe quel champ** de la table : un `id`, une agence, une liste de réservations...
(faille de type *mass assignment*). En plus, renvoyer les entités en JSON :

- expose des données sensibles (ex. `numPermis` du client) ;
- provoque des **boucles infinies** à cause des relations bidirectionnelles
  (`Agence → vehicules → agence → vehicules → ...`) ;
- lie le format de l'API à la structure de la base : changer une colonne casse le front.

En parallèle, une relecture **Clean Code** des services a montré que les méthodes d'affectation
lançaient des `RuntimeException` génériques → le client recevait une **erreur 500** au lieu d'un **404**.

---

## 2. Vue d'ensemble de l'architecture après refactoring

Schéma "sandwich" du cours, appliqué à AutoLoc :

```
          JSON (RequestDTO)                                 JSON (ResponseDTO)
Client ───────────────────▶ Controller ───────────────────────────────▶ Client
                               │  ▲
                 mapper.toEntity│  │mapper.toDto
                               ▼  │
                             Service  (inchangé : travaille toujours avec les entités)
                               │
                           Repository
                               │
                         Base MySQL (entités)
```

**Règle choisie :** les **services ne changent pas** (ils manipulent toujours des entités).
Seul le **contrôleur** fait la conversion, au "bord" de l'application. Avantages :

- moins de code à modifier → moins de risque de casser quelque chose (principe du refactoring :
  *changer la structure sans changer le comportement*) ;
- la logique métier (`verifier()`, affectations...) reste au même endroit.

Nouvelle arborescence :

```
src/main/java/tn/esprit/autoloc/
├── config/            (inchangé)
├── DTO/               ← NOUVEAU : 18 records
├── Entities/          (4 fichiers nettoyés)
├── Exception/         (inchangé)
├── Mappers/           ← NOUVEAU : 9 interfaces MapStruct
├── Repositories/      (inchangé)
├── RestController/    (9 contrôleurs modifiés)
└── Services/          (2 services nettoyés)
```

---

## 3. Fichiers modifiés (16)

### 3.1 `pom.xml`

**Ce qui a été ajouté :**

```xml
<properties>
    <java.version>17</java.version>
    <mapstruct.version>1.6.3</mapstruct.version>
    <lombok-mapstruct-binding.version>0.2.0</lombok-mapstruct-binding.version>
</properties>
```

```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>${mapstruct.version}</version>
</dependency>
```

Et dans **les deux** blocs `annotationProcessorPaths` (`default-compile` et `default-testCompile`) :

```xml
<path>  <!-- 1. déjà présent -->
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
</path>
<path>  <!-- 2. ajouté -->
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok-mapstruct-binding</artifactId>
    <version>${lombok-mapstruct-binding.version}</version>
</path>
<path>  <!-- 3. ajouté -->
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct-processor</artifactId>
    <version>${mapstruct.version}</version>
</path>
```

**Pourquoi :**

| Élément | Rôle |
|---|---|
| `mapstruct` | Les annotations `@Mapper`, `@Mapping`... utilisées dans le code |
| `mapstruct-processor` | Le générateur : à la compilation, il écrit les classes `XxxMapperImpl` |
| `lombok-mapstruct-binding` | Fait communiquer Lombok et MapStruct |

⚠️ **L'ordre compte** : Lombok doit d'abord générer les getters/setters des entités, sinon MapStruct
ne les "voit" pas et génère des mappers vides (tous les champs à `null`).
Les versions sont mises dans `<properties>` pour ne les changer qu'à un seul endroit.

---

### 3.2 Services — Clean Code

#### `Services/EmployeServiceImpl.java`

**Avant :**

```java
public Employe desaffecterEmploye(Long idEmploye) {
    Employe employe = employeRepository.findById(idEmploye)
            .orElseThrow(() -> new RuntimeException("Employé introuvable"));
    ...
}

public Employe affecterEmploye(Long idEmploye, Long idAgence) {
    Employe employe = employeRepository.findById(idEmploye)
            .orElseThrow(() -> new RuntimeException("Employé introuvable"));
    Agence agence = agenceRepository.findById(idAgence)
            .orElseThrow(() -> new RuntimeException("Agence introuvable"));
    ...
}
```

**Après :**

```java
public Employe desaffecterEmploye(Long idEmploye) {
    Employe employe = findById(idEmploye);
    ...
}

public Employe affecterEmploye(Long idEmploye, Long idAgence) {
    Employe employe = findById(idEmploye);
    Agence agence = agenceRepository.findById(idAgence)
            .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
    ...
}
```

**Pourquoi :**

1. **Mauvais code HTTP corrigé.** `GlobalExceptionHandler` ne gère que `ResourceNotFoundException` (→ 404)
   et `IllegalArgumentException` (→ 400). Une `RuntimeException` n'était gérée par personne
   → Spring renvoyait **500 Internal Server Error** pour un simple identifiant inexistant.
2. **Duplication supprimée (DRY).** La méthode `findById()` de la même classe fait déjà
   `findById + orElseThrow(ResourceNotFoundException)`. On la réutilise au lieu de réécrire la même chose.
3. **Message cohérent** avec le reste de l'API : `"Agence introuvable avec l'identifiant 999"`.

#### `Services/VehiculeServiceImpl.java`

**Avant :**

```java
private static final String VEHICULE_INTROUVABLE = "Véhicule introuvable";
private static final String EQUIPEMENT_INTROUVABLE = "Equipement introuvable";
...
public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
    Vehicule vehicule = vehiculeRepository.findById(idVehicule)
            .orElseThrow(() -> new RuntimeException(VEHICULE_INTROUVABLE));
    Equipement equipement = equipementRepository.findById(idEquipement)
            .orElseThrow(() -> new RuntimeException(EQUIPEMENT_INTROUVABLE));

    if (vehicule.getEquipements() == null) {
        vehicule.setEquipements(new java.util.ArrayList<>());
    }
    ...
}
```

**Après :**

```java
public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
    Vehicule vehicule = findById(idVehicule);
    Equipement equipement = findEquipement(idEquipement);
    ...
}

// METHODES UTILITAIRES
private Agence findAgence(Long idAgence) {
    return agenceRepository.findById(idAgence)
            .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
}

private Equipement findEquipement(Long idEquipement) {
    return equipementRepository.findById(idEquipement)
            .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
}
```

**Détail des changements :**

| Changement | Principe Clean Code |
|---|---|
| `RuntimeException` → `ResourceNotFoundException` dans les 3 méthodes (6 endroits) | Exceptions explicites, bon code HTTP (404) |
| `findById(...).orElseThrow(...)` répété 3 fois → `findById()`, `findAgence()`, `findEquipement()` | DRY — ne pas se répéter |
| Constantes `VEHICULE_INTROUVABLE` / `EQUIPEMENT_INTROUVABLE` supprimées | Code mort (plus utilisées) |
| Test `if (getEquipements() == null)` supprimé | Code inutile : la liste est déjà initialisée (`= new ArrayList<>()`) dans l'entité, et Hibernate ne renvoie jamais une collection `null` |
| `new java.util.ArrayList<>()` (nom complet dans le code) supprimé | Lisibilité |
| Dans `desaffecterEquipement` : comparaison directe avec `idEquipement` | Simplification (avant : `equipement.getIdEquipement()`, même valeur) |

Le **comportement métier est identique** (c'est la définition du refactoring) : même affectation,
même protection contre les doublons d'équipement — seul le code HTTP d'erreur change (500 → 404).

---

### 3.3 Contrôleurs — passage aux DTO

Les **9 contrôleurs** ont reçu exactement le même traitement :

| Contrôleur | Mapper injecté | Méthodes converties |
|---|---|---|
| `AgenceController` | `agenceMapper` | findAll, findById, create, update |
| `ClientController` | `mapper` | findAll, findById, create, update |
| `ContratController` | `contratMapper` | findAll, findById, create, update |
| `EmployeController` | `employeMapper` | findAll, findById, create, update, **affecterEmploye, desaffecterEmploye** |
| `EquipementController` | `mapper` | findAll, findById, create, update |
| `MaintenanceController` | `mapper` | findAll, findById, create, update |
| `PaiementController` | `paiementMapper` | findAll, findById (pas de create : consultation seule) |
| `ReservationController` | `mapper` | findAll, findById, create, update |
| `VehiculeController` | `vehiculeMapper` | findAll, findById, create, update, **affecterVehicule, affecterEquipement, desaffecterEquipement** |

(Le nom de la variable `mapper` / `xxxMapper` suit le nom déjà utilisé pour le service dans chaque
contrôleur : `service` → `mapper`, `employeService` → `employeMapper`.)

`deleteById` n'a pas changé : il renvoie `void` (HTTP 204), donc rien à convertir.

#### Les 4 modifications faites dans chaque contrôleur (exemple : Employe)

**1. Imports** — l'entité est remplacée par les DTO et le mapper :

```java
// Avant
import tn.esprit.autoloc.Entities.Employe;

// Après
import tn.esprit.autoloc.DTO.EmployeRequestDTO;
import tn.esprit.autoloc.DTO.EmployeResponseDTO;
import tn.esprit.autoloc.Mappers.EmployeMapper;
```

**2. Injection du mapper** (injection par constructeur grâce à `@RequiredArgsConstructor`, comme pour le service) :

```java
private final IEmployeService employeService;
private final EmployeMapper employeMapper;   // ajouté
```

**3. Types de retour et de paramètre :**

```java
// Avant
public List<Employe> findAll()
public Employe findById(@PathVariable Long id)
public Employe create(@RequestBody Employe employe)
public Employe update(@PathVariable Long id, @RequestBody Employe employe)
public Employe affecterEmploye(...)

// Après
public List<EmployeResponseDTO> findAll()
public EmployeResponseDTO findById(@PathVariable Long id)
public EmployeResponseDTO create(@RequestBody EmployeRequestDTO employe)
public EmployeResponseDTO update(@PathVariable Long id, @RequestBody EmployeRequestDTO employe)
public EmployeResponseDTO affecterEmploye(...)
```

**4. Corps des méthodes** — conversion à l'entrée et à la sortie :

```java
// Avant
return employeService.findAll();
return employeService.create(employe);
return employeService.affecterEmploye(idEmploye, idAgence);

// Après
return employeMapper.toDtoList(employeService.findAll());
return employeMapper.toDto(employeService.create(employeMapper.toEntity(employe)));
return employeMapper.toDto(employeService.affecterEmploye(idEmploye, idAgence));
```

Lecture de `create` de l'intérieur vers l'extérieur :
`RequestDTO` → **toEntity** → `Employe` → **service.create** → `Employe` sauvegardé → **toDto** → `ResponseDTO`.

Les annotations Swagger (`@Tag`, `@Operation`, `@ApiResponse`) et les URL n'ont **pas** changé :
le front qui appelle l'API garde les mêmes routes.

---

### 3.4 Entités — suppression des annotations Jackson

| Fichier | Supprimé |
|---|---|
| `Entities/Vehicule.java` | `@JsonIgnoreProperties({"vehicules", "employes"})` sur `agence`, `@JsonIgnoreProperties("vehicules")` sur `equipements`, `@ToString` sur la classe, l'import Jackson |
| `Entities/Employe.java` | `@JsonIgnoreProperties({"employes", "vehicules"})` sur `agence`, l'import Jackson |
| `Entities/Contrat.java` | `@JsonManagedReference("contrat-paiements")` sur `paiements`, l'import Jackson |
| `Entities/Paiement.java` | `@JsonBackReference("contrat-paiements")` sur `contrat`, l'import Jackson |

**Pourquoi :** ces annotations étaient des **"rustines"** pour empêcher les boucles infinies quand
Jackson transformait les entités en JSON. Maintenant **plus aucune entité n'est envoyée en JSON**
(ce sont les DTO qui le sont), donc elles ne servent plus à rien → c'est du code mort.

Bénéfice : les entités ne s'occupent plus que de la **persistance** (JPA), plus du format JSON
→ application du **SRP** (une classe = une responsabilité).

`@ToString` (Lombok) sur `Vehicule` a été retiré car il génère un `toString()` qui parcourt **toutes**
les relations (`agence`, `reservations`, `maintenances`, `equipements`) : risque de récursion infinie
(`StackOverflowError`) et de chargement de toute la base dans un simple log.

Les **annotations JPA** (`@ManyToOne`, `@OneToMany`, `cascade`, `orphanRemoval`...) n'ont **pas** été
touchées → les tables de la base restent identiques.

---

## 4. Fichiers ajoutés (28)

### 4.1 Package `DTO` — 18 records

Chaque entité a **deux** DTO :

- **`XxxRequestDTO`** : ce que le client **envoie** (POST / PUT). Jamais d'`id` (c'est la base qui le
  génère) et jamais d'associations (elles se gèrent avec les endpoints d'affectation).
- **`XxxResponseDTO`** : ce que l'API **renvoie**. Contient l'`id`, et les associations sont
  **aplaties** : un simple champ (`nomAgence`) au lieu de l'objet complet (`Agence`).

**Pourquoi des `record` ?** Un `record` Java 17 est une classe immuable qui génère automatiquement
constructeur, accesseurs, `equals`, `hashCode` et `toString`. Un DTO ne fait que transporter des
données → c'est exactement le cas d'usage. Une ligne de déclaration au lieu d'une classe avec
Lombok. Jackson (JSON) et MapStruct savent lire et créer des records.

#### Tableau complet

| Fichier | Champs | Remarque |
|---|---|---|
| `AgenceRequestDTO` | nom, ville, adresse, telephone | |
| `AgenceResponseDTO` | **idAgence**, nom, ville, adresse, telephone | Pas de listes `vehicules` / `employes` → plus de boucle |
| `EmployeRequestDTO` | nom, prenom, role | L'agence se gère via `/affecter` et `/desaffecter` |
| `EmployeResponseDTO` | **idEmploye**, nom, prenom, role, **nomAgence** | `nomAgence` vient de `employe.agence.nom` |
| `EquipementRequestDTO` | libelle | |
| `EquipementResponseDTO` | **idEquipement**, libelle | Pas de liste `vehicules` → plus de boucle ManyToMany |
| `VehiculeRequestDTO` | immatriculation, marque, model, categorie, tarifJournalier, statut | Agence et équipements via les endpoints d'affectation |
| `VehiculeResponseDTO` | **idVehicule**, immatriculation, marque, model, categorie, tarifJournalier, statut, **nomAgence**, **equipements** (`List<EquipementResponseDTO>`) | Pas de `reservations` ni `maintenances` |
| `ClientRequestDTO` | nom, prenom, email, telephone, numPermis, dateInscription | |
| `ClientResponseDTO` | **idClient**, nom, prenom, email, telephone, dateInscription | 🔒 **`numPermis` masqué** (donnée sensible, comme `coutProvisoire` dans le cours) |
| `ReservationRequestDTO` | dateDebut, dateFin, statut | |
| `ReservationResponseDTO` | **idReservation**, dateDebut, dateFin, statut, **nomClient**, **immatriculationVehicule**, **idContrat** | 3 champs venant de 3 entités différentes |
| `ContratRequestDTO` | dateSignature, montantTotal, valide, **paiements** (`List<PaiementRequestDTO>`) | Permet de créer un contrat avec ses paiements (composition) |
| `ContratResponseDTO` | **idContrat**, dateSignature, montantTotal, valide, **paiements** (`List<PaiementResponseDTO>`) | |
| `PaiementRequestDTO` | montant, datePaiement, modePaiement | Utilisé à l'intérieur de `ContratRequestDTO` |
| `PaiementResponseDTO` | **idPaiement**, montant, datePaiement, modePaiement, **idContrat** | Juste l'id du contrat, pas l'objet |
| `MaintenanceRequestDTO` | dateDebut, dateFin, description | |
| `MaintenanceResponseDTO` | **idMaintenance**, dateDebut, dateFin, description, **immatriculationVehicule** | |

#### Exemple : `DTO/EmployeResponseDTO.java`

```java
public record EmployeResponseDTO(
        Long idEmploye,
        String nom,
        String prenom,
        RoleEmploye role,
        String nomAgence
) {
}
```

#### Cas particulier : `DTO/ContratRequestDTO.java`

```java
public record ContratRequestDTO(
        LocalDate dateSignature,
        BigDecimal montantTotal,
        boolean valide,
        List<PaiementRequestDTO> paiements
) {
    public ContratRequestDTO {
        // Jamais de liste null : le contrat garde une liste vide si aucun paiement n'est envoye
        paiements = paiements == null ? List.of() : paiements;
    }
}
```

C'est un **constructeur compact** de record : il s'exécute à la création du DTO. Si le client n'envoie
pas de `paiements` dans le JSON, on met une liste vide au lieu de `null`. Raison : `Contrat.paiements`
a `orphanRemoval = true`, et Hibernate n'aime pas qu'une collection de ce type devienne `null`.

---

### 4.2 Package `Mappers` — 9 interfaces MapStruct

Fichiers : `AgenceMapper`, `ClientMapper`, `ContratMapper`, `EmployeMapper`, `EquipementMapper`,
`MaintenanceMapper`, `PaiementMapper`, `ReservationMapper`, `VehiculeMapper`.

Chaque mapper déclare **3 méthodes** :

| Méthode | Sens | Utilisée dans |
|---|---|---|
| `toEntity(XxxRequestDTO)` | DTO → Entité | `create`, `update` |
| `toDto(Xxx)` | Entité → DTO | toutes les méthodes qui renvoient un seul objet |
| `toDtoList(List<Xxx>)` | Liste d'entités → liste de DTO | `findAll` |

#### Exemple complet : `Mappers/EmployeMapper.java`

```java
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface EmployeMapper {

    Employe toEntity(EmployeRequestDTO dto);

    @Mapping(source = "agence.nom", target = "nomAgence")
    EmployeResponseDTO toDto(Employe employe);

    List<EmployeResponseDTO> toDtoList(List<Employe> employes);
}
```

**Explication ligne par ligne :**

| Élément | Signification |
|---|---|
| `@Mapper` | Dit à MapStruct : "génère une implémentation de cette interface" |
| `componentModel = SPRING` | La classe générée est annotée `@Component` → c'est un **bean Spring**, injectable dans le contrôleur (IoC / DI du chapitre 5) |
| `unmappedTargetPolicy = IGNORE` | Ne pas avertir pour les champs cibles non remplis. Normal : dans `toEntity`, l'`id` et les associations (`agence`, `reservations`...) ne viennent **jamais** du DTO |
| Champs de même nom | Copiés **automatiquement** (`nom` → `nom`, `role` → `role`...) |
| `@Mapping(source = "agence.nom", target = "nomAgence")` | Noms différents → on indique le chemin. `agence.nom` = `employe.getAgence().getNom()`. MapStruct gère le cas `agence == null` (→ `nomAgence = null`, pas de `NullPointerException`) |
| `toDtoList` | MapStruct génère la boucle qui appelle `toDto` sur chaque élément |

#### Les `@Mapping` de chaque mapper

| Mapper | `@Mapping` (source → target) | `uses` |
|---|---|---|
| AgenceMapper | — (tous les noms identiques) | — |
| ClientMapper | — (`numPermis` n'existe pas dans la réponse → simplement ignoré) | — |
| EquipementMapper | — | — |
| EmployeMapper | `agence.nom` → `nomAgence` | — |
| VehiculeMapper | `agence.nom` → `nomAgence` | `EquipementMapper` |
| ReservationMapper | `client.nom` → `nomClient`, `vehicule.immatriculation` → `immatriculationVehicule`, `contrat.idContrat` → `idContrat` | — |
| PaiementMapper | `contrat.idContrat` → `idContrat` | — |
| ContratMapper | — | `PaiementMapper` |
| MaintenanceMapper | `vehicule.immatriculation` → `immatriculationVehicule` | — |

**`uses = EquipementMapper.class`** : pour convertir `List<Equipement>` en `List<EquipementResponseDTO>`
à l'intérieur d'un véhicule, `VehiculeMapper` **réutilise** `EquipementMapper` au lieu de réécrire la
conversion. Même chose pour `ContratMapper` qui réutilise `PaiementMapper` (dans les deux sens :
`PaiementRequestDTO → Paiement` pour la création, `Paiement → PaiementResponseDTO` pour la réponse).

#### Où est le code de conversion ?

On n'écrit **que l'interface**. À la compilation (`mvn compile`), MapStruct génère la classe :

```
target/generated-sources/annotations/tn/esprit/autoloc/Mappers/EmployeMapperImpl.java
```

Extrait réel de ce qui est généré pour `VehiculeMapper.toEntity` :

```java
public Vehicule toEntity(VehiculeRequestDTO dto) {
    if ( dto == null ) {
        return null;
    }
    Vehicule vehicule = new Vehicule();
    vehicule.setImmatriculation( dto.immatriculation() );
    vehicule.setMarque( dto.marque() );
    vehicule.setModel( dto.model() );
    vehicule.setCategorie( dto.categorie() );
    vehicule.setTarifJournalier( dto.tarifJournalier() );
    vehicule.setStatut( dto.statut() );
    return vehicule;
}
```

C'est exactement le code qu'on aurait écrit à la main avec la **conversion manuelle** du cours —
mais généré automatiquement pour les 9 entités, sans risque d'oublier un champ.
Ces fichiers sont dans `target/` → ils ne sont **pas** versionnés dans Git (régénérés à chaque build).

---

### 4.3 Documentation

| Fichier | Contenu |
|---|---|
| `dto-notes.md` | Ce document : détail de chaque fichier modifié / ajouté |

---

## 5. Ce qui n'a PAS été modifié (et pourquoi)

| Élément | Raison |
|---|---|
| **Services** (`IxxxService` et 7 des 9 `ServiceImpl`) | La conversion est faite dans le contrôleur ; les services continuent à travailler avec des entités. Seuls Employe et Vehicule ont été retouchés (Clean Code) |
| **Repositories** | Aucun lien avec les DTO dans cette approche |
| **Annotations JPA des entités** | Les tables MySQL restent identiques |
| **URL des endpoints / annotations Swagger** | Le contrat d'URL de l'API ne change pas |
| **`GlobalExceptionHandler`, `ResourceNotFoundException`** | Déjà corrects ; ils sont maintenant simplement utilisés partout |
| **Champ `model` de `Vehicule`** | Le diagramme dit `modele`. Le renommer ajouterait une nouvelle colonne `modele` dans la base (avec `ddl-auto=update`) et l'ancienne colonne `model` resterait → décision laissée pour plus tard |
| **DTO en JPQL** (3ᵉ méthode du cours) | Utile pour des requêtes spécifiques (projection directe dans `@Query`) ; pas nécessaire pour transformer les endpoints CRUD existants |

---

## 6. Tests réalisés

Application lancée sur une base de test séparée (pour ne pas toucher `autoloc_db`), puis appels avec `curl` :

| Requête | Résultat obtenu | Ce que ça prouve |
|---|---|---|
| `POST /agences` avec `"idAgence": 99` dans le corps | 201, `idAgence: 1` | L'`id` envoyé par le client est ignoré (plus de mass assignment) |
| `POST /employes` | 201, `nomAgence: null` | DTO de réponse OK, pas d'agence encore |
| `PUT /employes/affecter/1/1` | 200, `nomAgence: "AutoLoc Tunis"` | `@Mapping(agence.nom → nomAgence)` fonctionne |
| `PUT /employes/affecter/1/999` | **404** `"Agence introuvable avec l'identifiant 999"` | Clean Code : avant c'était **500** |
| `POST /vehicules` | 201, `equipements: []` | |
| `PUT /vehicules/affecter-agence/1/1` | 200, `nomAgence` rempli | |
| `PUT /vehicules/affecter-equipement/1/1` (×2) | 200, un seul équipement dans la liste | Protection contre les doublons conservée, `uses = EquipementMapper` OK |
| `GET /vehicules` | Liste sans boucle infinie | Les annotations Jackson ne sont plus nécessaires |
| `PUT /vehicules/desaffecter-equipement/1/1` | 200, `equipements: []` | Désaffectation OK |
| `PUT /vehicules/desaffecter-equipement/1/77` | **404** `"Equipement introuvable..."` | Clean Code : avant c'était **500** |
| `POST /clients` avec `numPermis` | 201, **pas de `numPermis`** dans la réponse | Donnée sensible masquée |
| `POST /contrats` avec 1 paiement | 201, paiement avec `idPaiement` et `idContrat: 1` | Composition + cascade toujours OK |
| `POST /contrats` sans `paiements` | 201, `paiements: []` | Constructeur compact du record OK |
| `GET /paiements` | `idContrat: 1` au lieu de l'objet Contrat | |
| `POST /reservations`, `POST /maintenances` | 201 | |
| `PUT /agences/1` | 200, valeurs modifiées | `update` avec RequestDTO OK |
| `GET /agences/42` | 404 | |
| `GET /v3/api-docs` | 200, 18 schémas `...RequestDTO` / `...ResponseDTO` | Swagger documente les DTO |

---

## 7. Comment vérifier soi-même

1. **Recompiler** pour générer les mappers :
   ```powershell
   ./mvnw clean compile
   ```
   puis ouvrir `target/generated-sources/annotations/tn/esprit/autoloc/Mappers/` pour voir le code généré.
2. **SonarQube for IDE** : clic droit sur le projet → *Analyze with SonarQube for IDE*
   → les 16 issues `java:S4684` doivent avoir disparu. Faire une capture avant / après.
3. **Swagger** : lancer l'application puis ouvrir `http://localhost:8080/api/swagger-ui/index.html`.
   - Dans un `POST`, le schéma proposé ne contient plus d'`id` ni d'associations.
   - Tester `PUT /employes/affecter/{idEmploye}/{idAgence}` avec un `idAgence` inexistant → 404.
   - En bas de la page, section **Schemas** : les 18 DTO apparaissent.

---

## 8. Questions possibles à l'oral

**Pourquoi ne pas renvoyer directement les entités ?**
Sécurité (données sensibles, mass assignment), boucles infinies JSON, et couplage fort entre la base
et l'API. Règle SonarQube `java:S4684`.

**Pourquoi deux DTO par entité (Request / Response) ?**
Ce que le client a le droit d'envoyer n'est pas ce qu'on lui renvoie : il ne doit jamais envoyer
d'`id`, mais il doit en recevoir un. C'est l'**ISP** : chaque usage a un objet adapté.

**Pourquoi MapStruct plutôt que la conversion manuelle ?**
9 entités × 3 méthodes = beaucoup de code répétitif. MapStruct génère ce code **à la compilation**
(aucun coût à l'exécution, pas de réflexion), et la compilation échoue si un `@Mapping` pointe vers un
champ qui n'existe pas → moins d'erreurs.

**Pourquoi la conversion est dans le contrôleur et pas dans le service ?**
Le DTO est le format de l'**API** (couche présentation). Les services gardent la logique métier sur
les entités et pourraient être réutilisés par une autre interface. Et le refactoring reste limité.

**Lien avec SOLID ?**
- **SRP** : l'entité = persistance, le DTO = contrat de l'API, le mapper = conversion.
- **ISP** : des DTO fins, chacun avec seulement les champs utiles.
- **DIP** : le contrôleur reçoit le mapper par injection, il ne fait pas `new EmployeMapperImpl()`.

**Lien avec les Design Patterns ?**
- **Transfer Object** (Martin Fowler) : le DTO lui-même.
- **Adapter** : le mapper adapte l'entité au format attendu par le client.
- **Assembler** : le mapper qui assemble un DTO à partir de plusieurs entités
  (ex. `ReservationResponseDTO` = Reservation + Client + Vehicule + Contrat).

**Pourquoi 404 et pas 500 pour un identifiant inexistant ?**
500 = erreur du serveur (bug). Un identifiant inexistant est une erreur du **client** → 404 Not Found.
`ResourceNotFoundException` est interceptée par `GlobalExceptionHandler` qui renvoie le bon code.
