# Chapitre 11 — Spring Data JPA : Keywords (méthodes dérivées)

**Projet :** AutoLoc
**Module :** Architecture des Systèmes d'Information
**Atelier :** `Atelier_Keyword.docx` — 18 scénarios en 6 parties
**Consigne minimale du prof (Keyword.pdf) :** *« Vous faites la première méthode de chaque partie et une capture sur l'output Postman ou Swagger. »*
→ Nous avons fait **l'atelier complet : les 18 scénarios** (les 6 « premières méthodes » demandées + les 12 autres).

**Bilan :** 18 méthodes dérivées · 4 Repositories · 17 fichiers Java modifiés · 0 fichier Java ajouté · 18/18 tests Swagger OK · SonarQube : 0 issue
**Captures :** dossier `captures/` (une capture par scénario + SonarQube)

---

## 1. Les deux cours reçus

| Cours | Travail demandé ? |
|---|---|
| **Chapitre 11 – Spring Data JPA – Keywords** | ✅ Oui : atelier `Atelier_Keyword.docx` + consigne `Keyword.pdf` |
| **Chapitre 12 – Spring Data JPA – JPQL** | ❌ Pas d'atelier fourni → rien à rendre pour l'instant (cours uniquement : `@Query`, `@Param`, `SELECT NEW` DTO, JOIN, sous-requêtes, `MEMBER OF`, agrégations, `GROUP BY / HAVING`, `@Modifying`) |

---

## 2. Principe des Keywords

Spring Data JPA **lit le nom de la méthode** déclarée dans le Repository et **génère la requête** tout seul
(*Query Derivation*). Pas de SQL, pas de JPQL.

```
[find]By[Attribut][Keyword][And/Or][Attribut][Keyword][OrderBy][Attribut][Asc/Desc](paramètres)
```

Contraintes de l'atelier respectées :
- ❌ aucune requête JPQL (`@Query`) ;
- ❌ aucune requête SQL native ;
- ✅ uniquement des méthodes dérivées ;
- ✅ type de retour adapté : `List<...>` partout, car chaque recherche peut renvoyer 0, 1 ou plusieurs résultats
  (`Optional` serait pour une recherche qui renvoie au plus un résultat, ex. par champ unique).

Démarche suivie pour chaque scénario : **entité → attributs → keyword → Repository → Service → Controller → test Swagger**.

---

## 3. Les 18 scénarios

### Partie I – Recherches simples

| N° | Entité | Attribut(s) | Keyword | Méthode du Repository | SQL généré (Hibernate) |
|---|---|---|---|---|---|
| 1 | Vehicule | `marque` | *(égalité)* | `findByMarque(String marque)` | `where v1_0.marque=?` |
| 2 | Vehicule | `categorie` | *(égalité)* | `findByCategorie(CategorieVehicule categorie)` | `where v1_0.categorie=?` |
| 3 | Vehicule | `statut` | *(égalité)* | `findByStatut(StatutVehicule statut)` | `where v1_0.statut=?` |
| 4 | Agence | `ville` | *(égalité)* | `findByVille(String ville)` | `where a1_0.ville=?` |

### Partie II – Recherches partielles

| N° | Entité | Attribut | Keyword | Méthode du Repository | SQL généré |
|---|---|---|---|---|---|
| 5 | Vehicule | `marque` | `Containing` | `findByMarqueContaining(String chaine)` | `where v1_0.marque like ? escape '\'` (`%ot%`) |
| 6 | Vehicule | `model` | `StartingWith` | `findByModelStartingWith(String chaine)` | `where v1_0.model like ? escape '\'` (`20%`) |
| 7 | Agence | `nom` | `EndingWith` | `findByNomEndingWith(String chaine)` | `where a1_0.nom like ? escape '\'` (`%Tunis`) |

### Partie III – Comparaisons numériques

| N° | Entité | Attribut | Keyword | Méthode du Repository | SQL généré |
|---|---|---|---|---|---|
| 8 | Vehicule | `tarifJournalier` | `GreaterThan` | `findByTarifJournalierGreaterThan(BigDecimal tarif)` | `where v1_0.tarif_journalier>?` |
| 9 | Vehicule | `tarifJournalier` | `LessThan` | `findByTarifJournalierLessThan(BigDecimal tarif)` | `where v1_0.tarif_journalier<?` |
| 10 | Vehicule | `tarifJournalier` | `GreaterThanEqual` | `findByTarifJournalierGreaterThanEqual(BigDecimal tarif)` | `where v1_0.tarif_journalier>=?` |

### Partie IV – Combinaison de plusieurs critères

| N° | Entité | Attributs | Keyword | Méthode du Repository | SQL généré |
|---|---|---|---|---|---|
| 11 | Vehicule | `marque`, `statut` | `And` | `findByMarqueAndStatut(String marque, StatutVehicule statut)` | `where v1_0.marque=? and v1_0.statut=?` |
| 12 | Vehicule | `categorie` (×2) | `Or` | `findByCategorieOrCategorie(CategorieVehicule c1, CategorieVehicule c2)` | `where v1_0.categorie=? or v1_0.categorie=?` |
| 13 | Vehicule | `marque`, `tarifJournalier` | `And` + `LessThan` | `findByMarqueAndTarifJournalierLessThan(String marque, BigDecimal tarif)` | `where v1_0.marque=? and v1_0.tarif_journalier<?` |

### Partie V – Dates

| N° | Entité | Attribut | Keyword | Méthode du Repository | SQL généré |
|---|---|---|---|---|---|
| 14 | Reservation | `dateDebut` | `After` | `findByDateDebutAfter(LocalDate date)` | `where r1_0.date_debut>?` |
| 15 | Reservation | `dateFin` | `Before` | `findByDateFinBefore(LocalDate date)` | `where r1_0.date_fin<?` |
| 16 | Maintenance | `dateFin` | `Between` | `findByDateFinBetween(LocalDate debut, LocalDate fin)` | `where m1_0.date_fin between ? and ?` |

### Partie VI – Tri des résultats

| N° | Entité | Attributs | Keyword | Méthode du Repository | SQL généré |
|---|---|---|---|---|---|
| 17 | Vehicule | `statut`, `tarifJournalier` | `OrderBy…Asc` | `findByStatutOrderByTarifJournalierAsc(StatutVehicule statut)` | `where v1_0.statut=? order by v1_0.tarif_journalier` |
| 18 | Vehicule | `tarifJournalier` | `findAllBy` + `OrderBy…Desc` | `findAllByOrderByTarifJournalierDesc()` | `order by v1_0.tarif_journalier desc` |

Le SQL de la dernière colonne a été relevé dans les logs Hibernate pendant les tests : il confirme que
Spring a bien traduit chaque nom de méthode.

### Choix de conception

- **Les noms viennent des attributs Java**, pas des colonnes SQL : `findByModelStartingWith` car l'attribut
  de `Vehicule` s'appelle `model` (pas `modele`), `TarifJournalier` et non `tarif_journalier`.
- **Les valeurs « métier » ne sont pas dans le Repository** : les scénarios 3, 11 et 17 demandent les
  véhicules **DISPONIBLES** → le Repository reste générique (`findByStatut`, `findByMarqueAndStatut`, …)
  et c'est le **Service** qui passe `StatutVehicule.DISPONIBLE`.
- **Les seuils ne sont pas écrits en dur** : 100 DT, 50 DT, 80 DT sont des **valeurs par défaut** des
  endpoints (`@RequestParam(defaultValue = "100")`), modifiables dans Swagger. Même chose pour SUV/BERLINE (scénario 12).
- **Scénario 12** : `findByCategorieOrCategorie` (keyword `Or` demandé en Partie IV) ; `findByCategorieIn(List)`
  aurait aussi marché mais n'utilise pas le keyword `Or`.
- **Scénario 18** : sans critère de recherche, on écrit `findAllBy` + `OrderBy…` (un `findBy` vide n'est pas accepté).
- **Scénario 16** : le Service vérifie que `fin` n'est pas avant `debut` → sinon 400 avec un message clair.
- Types des paramètres = types des attributs : `BigDecimal` (tarif), `LocalDate` (dates), enums (`CategorieVehicule`, `StatutVehicule`).

---

## 4. Fichiers modifiés (17 : 4 Repositories, 8 Services, 4 Controllers, GlobalExceptionHandler) — fichier par fichier

### 4.1 Repositories (4)

| Fichier | Méthodes ajoutées | Scénarios |
|---|---|---|
| `Repositories/IVehiculeRepository.java` | 13 méthodes | 1, 2, 3, 5, 6, 8, 9, 10, 11, 12, 13, 17, 18 |
| `Repositories/IAgenceRepository.java` | `findByVille`, `findByNomEndingWith` | 4, 7 |
| `Repositories/IReservationRepository.java` | `findByDateDebutAfter`, `findByDateFinBefore` | 14, 15 |
| `Repositories/IMaintenanceRepository.java` | `findByDateFinBetween` | 16 |

Chaque méthode est précédée d'un commentaire avec la partie, le scénario et la requête JPQL équivalente :

```java
// Scenario 6 : vehicules dont le modele commence par une chaine
// SELECT v FROM Vehicule v WHERE v.model LIKE :chaine%
List<Vehicule> findByModelStartingWith(String chaine);
```

### 4.2 Services (8)

| Interface / Implémentation | Méthodes ajoutées |
|---|---|
| `IVehiculeService` / `VehiculeServiceImpl` | `findByMarque`, `findByCategorie`, `findDisponibles`, `findByMarqueContenant`, `findByModeleCommencantPar`, `findByTarifSuperieurA`, `findByTarifInferieurA`, `findByTarifSuperieurOuEgalA`, `findDisponiblesByMarque`, `findByCategorieOu`, `findByMarqueEtTarifInferieurA`, `findDisponiblesTriesParTarif`, `findAllTriesParTarifDecroissant` |
| `IAgenceService` / `AgenceServiceImpl` | `findByVille`, `findByNomSeTerminantPar` |
| `IReservationService` / `ReservationServiceImpl` | `findByDateDebutApres`, `findByDateFinAvant` |
| `IMaintenanceService` / `MaintenanceServiceImpl` | `findByDateFinEntre` |

Exemples :

```java
// Scenario 3 : la regle "DISPONIBLE" est dans le service
@Override
public List<Vehicule> findDisponibles() {
    return vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE);
}

// Scenario 16 : controle des bornes avant d'appeler le repository
@Override
public List<Maintenance> findByDateFinEntre(LocalDate debut, LocalDate fin) {
    if (fin.isBefore(debut)) {
        throw new IllegalArgumentException("Recherche : la date 'fin' doit etre posterieure ou egale a la date 'debut'");
    }
    return maintenanceRepository.findByDateFinBetween(debut, fin);
}
```

### 4.3 Controllers (4) — 18 endpoints GET

Toutes les recherches sont des **GET** avec **paramètres de requête** (`@RequestParam`), regroupées sous
`/recherche/...`, et renvoient des **DTO** via le mapper (jamais les entités). Chaque `@Operation` Swagger
commence par `Keywords - S<n°>` pour retrouver le scénario facilement.

| N° | Endpoint | Paramètres (défaut) |
|---|---|---|
| 1 | `GET /vehicules/recherche/marque` | `marque` |
| 2 | `GET /vehicules/recherche/categorie` | `categorie` (liste déroulante enum) |
| 3 | `GET /vehicules/recherche/disponibles` | — |
| 4 | `GET /agences/recherche/ville` | `ville` |
| 5 | `GET /vehicules/recherche/marque-contient` | `chaine` |
| 6 | `GET /vehicules/recherche/modele-commence` | `chaine` |
| 7 | `GET /agences/recherche/nom-termine-par` | `chaine` |
| 8 | `GET /vehicules/recherche/tarif-superieur` | `tarif` (100) |
| 9 | `GET /vehicules/recherche/tarif-inferieur` | `tarif` (50) |
| 10 | `GET /vehicules/recherche/tarif-superieur-ou-egal` | `tarif` (80) |
| 11 | `GET /vehicules/recherche/disponibles-par-marque` | `marque` |
| 12 | `GET /vehicules/recherche/categorie-ou` | `categorie1` (SUV), `categorie2` (BERLINE) |
| 13 | `GET /vehicules/recherche/marque-tarif-inferieur` | `marque`, `tarif` (100) |
| 14 | `GET /reservations/recherche/date-debut-apres` | `date` (yyyy-MM-dd) |
| 15 | `GET /reservations/recherche/date-fin-avant` | `date` (yyyy-MM-dd) |
| 16 | `GET /maintenances/recherche/date-fin-entre` | `debut`, `fin` (yyyy-MM-dd) |
| 17 | `GET /vehicules/recherche/disponibles-tries-par-tarif` | — |
| 18 | `GET /vehicules/recherche/tries-par-tarif-decroissant` | — |

Fichiers : `VehiculeController.java` (13 endpoints), `AgenceController.java` (2), `ReservationController.java` (2),
`MaintenanceController.java` (1). Pour les dates : `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)`.

### 4.4 `RestController/GlobalExceptionHandler.java`

Deux handlers ajoutés pour que les erreurs des paramètres de recherche aient le même format JSON que le reste de l'API :

| Exception | Exemple | Réponse |
|---|---|---|
| `MissingServletRequestParameterException` | `GET /vehicules/recherche/marque` sans `?marque=` | 400 `"Paramètre obligatoire manquant : marque"` |
| `MethodArgumentTypeMismatchException` | `?date=hier`, `?tarif=abc`, `?categorie=CAMION` | 400 `"Valeur invalide pour le paramètre 'date' : hier"` |

---

## 5. Tests dans Swagger

**Environnement :** application lancée sur le port 8081 avec une **base de test séparée**
(`autoloc_keywords_test`, supprimée après les tests — la vraie base `autoloc_db` n'est pas touchée) ;
chaque test fait dans Swagger UI (**Try it out → Execute**).

### Jeu de données

**Agences**

| id | Nom | Ville |
|---|---|---|
| 1 | AutoLoc Tunis | Tunis |
| 2 | AutoLoc Sfax | Sfax |
| 3 | AutoLoc Tunis Nord | Tunis |
| 4 | Location Sousse | Sousse |

**Véhicules**

| id | Immatriculation | Marque | Modèle | Catégorie | Tarif | Statut |
|---|---|---|---|---|---|---|
| 1 | 101TU1001 | Peugeot | 208 | CITADINE | 45 | DISPONIBLE |
| 2 | 102TU1002 | Peugeot | 3008 | SUV | 120 | DISPONIBLE |
| 3 | 103TU1003 | Peugeot | 508 | BERLINE | 95 | **LOUE** |
| 4 | 104TU1004 | Renault | Clio | CITADINE | 60 | DISPONIBLE |
| 5 | 105TU1005 | Renault | Kangoo | UTILITAIRE | **80** | **MAINTENANCE** |
| 6 | 106TU1006 | Kia | Sportage | SUV | 150 | DISPONIBLE |
| 7 | 107TU1007 | Toyota | Yaris | CITADINE | 40 | DISPONIBLE |
| 8 | 108TU1008 | Peugeot | 2008 | SUV | **100** | DISPONIBLE |

Le véhicule à **exactement 100 DT** et celui à **exactement 80 DT** servent à vérifier les bornes
(`GreaterThan` strict vs `GreaterThanEqual`).

**Réservations :** 1 (2026-12-05 → 12-07), 2 (2026-12-15 → 12-20), 3 (2027-01-10 → 01-15), 4 (2027-02-01 → 02-03).

**Maintenances :** 1 (fin 2026-10-25), 2 (fin 2026-12-02), 3 (fin 2026-12-18), 4 (fin 2027-01-06).

### Résultats (18/18 ✅)

| N° | Requête | Code | Résultat obtenu | Capture |
|---|---|---|---|---|
| 1 | `marque=Peugeot` | 200 | 208, 3008, 508, 2008 (le 508 LOUE est inclus : pas de filtre statut) | `keywords-s01-findByMarque.png` |
| 2 | `categorie=SUV` | 200 | 3008, Sportage, 2008 | `keywords-s02-findByCategorie.png` |
| 3 | — | 200 | 6 véhicules DISPONIBLES (508 LOUE et Kangoo MAINTENANCE exclus) | `keywords-s03-findByStatut.png` |
| 4 | `ville=Tunis` | 200 | AutoLoc Tunis, AutoLoc Tunis Nord | `keywords-s04-findByVille.png` |
| 5 | `chaine=ot` | 200 | les 4 Peugeot + Toyota (« Peugeot » et « Toyota » contiennent « ot ») | `keywords-s05-findByMarqueContaining.png` |
| 6 | `chaine=20` | 200 | 208, 2008 (pas 3008 : « 3008 » contient « 00 » mais ne commence pas par « 20 ») | `keywords-s06-findByModelStartingWith.png` |
| 7 | `chaine=Tunis` | 200 | AutoLoc Tunis seulement (« AutoLoc Tunis Nord » contient Tunis mais ne se termine pas par Tunis) | `keywords-s07-findByNomEndingWith.png` |
| 8 | `tarif=100` | 200 | 3008 (120), Sportage (150) — **le 2008 à 100 exclu** (strict) | `keywords-s08-findByTarifJournalierGreaterThan.png` |
| 9 | `tarif=50` | 200 | 208 (45), Yaris (40) | `keywords-s09-findByTarifJournalierLessThan.png` |
| 10 | `tarif=80` | 200 | 3008, 508, **Kangoo (80 inclus)**, Sportage, 2008 | `keywords-s10-findByTarifJournalierGreaterThanEqual.png` |
| 11 | `marque=Peugeot` | 200 | 208, 3008, 2008 — **508 LOUE exclu** | `keywords-s11-findByMarqueAndStatut.png` |
| 12 | `SUV`, `BERLINE` | 200 | 3008, 508, Sportage, 2008 | `keywords-s12-findByCategorieOrCategorie.png` |
| 13 | `marque=Peugeot`, `tarif=100` | 200 | 208 (45), 508 (95) — 2008 (100) et 3008 (120) exclus | `keywords-s13-findByMarqueAndTarifJournalierLessThan.png` |
| 14 | `date=2026-12-31` | 200 | réservations 3 et 4 (début en 2027) | `keywords-s14-findByDateDebutAfter.png` |
| 15 | `date=2026-12-31` | 200 | réservations 1 et 2 (fin en décembre 2026) | `keywords-s15-findByDateFinBefore.png` |
| 16 | `debut=2026-12-01`, `fin=2026-12-31` | 200 | maintenances 2 (fin 12-02) et 3 (fin 12-18) | `keywords-s16-findByDateFinBetween.png` |
| 17 | — | 200 | 40 → 45 → 60 → 100 → 120 → 150 (DISPONIBLES seulement) | `keywords-s17-findByStatutOrderByTarifJournalierAsc.png` |
| 18 | — | 200 | 150 → 120 → 100 → 95 → 80 → 60 → 45 → 40 (les 8 véhicules) | `keywords-s18-findAllByOrderByTarifJournalierDesc.png` |

Cas d'erreur testés en plus :

| Requête | Code | Réponse | Capture |
|---|---|---|---|
| `GET /maintenances/recherche/date-fin-entre?debut=2026-12-31&fin=2026-12-01` | 400 | `"Recherche : la date 'fin' doit etre posterieure ou egale a la date 'debut'"` | `keywords-s16-erreur-400-dates-inversees.png` |
| `GET /vehicules/recherche/marque` (sans paramètre) | 400 | `"Paramètre obligatoire manquant : marque"` | — |
| `GET /reservations/recherche/date-debut-apres?date=hier` | 400 | `"Valeur invalide pour le paramètre 'date' : hier"` | — |

Chaque capture montre l'en-tête de l'opération (GET + URL + résumé), les paramètres saisis, la commande curl,
la Request URL, le code de réponse, le corps JSON complet et les en-têtes de réponse.

### Ce qu'on a constaté

1. **Le nom de la méthode suffit** : le SQL des logs correspond exactement au keyword
   (`Containing`/`StartingWith`/`EndingWith` → `like`, `GreaterThan` → `>`, `GreaterThanEqual` → `>=`,
   `LessThan`/`Before` → `<`, `After` → `>`, `Between` → `between`, `And`/`Or` → `and`/`or`, `OrderBy` → `order by`).
2. **`GreaterThan` et `LessThan` sont stricts** (le 2008 à 100 DT n'est ni dans S8 ni dans S13) ;
   **`GreaterThanEqual` inclut la borne** (le Kangoo à 80 DT est dans S10).
3. **`Between` inclut les deux bornes** (`BETWEEN` SQL).
4. **`Containing` / `StartingWith` / `EndingWith`** ajoutent eux-mêmes les `%` au bon endroit — S5, S6 et S7
   montrent bien la différence entre « contient », « commence par » et « se termine par ».
5. **`findByMarque` ne filtre pas le statut** (S1 renvoie le 508 LOUE) alors que **`And`** le fait (S11 l'exclut).
6. **Le tri est fait par la base** (`order by` dans le SQL), pas en Java.
7. Les réponses sont des **DTO** : `nomAgence` / `immatriculationVehicule` au lieu des objets, pas de boucle JSON.
8. Les réservations de test n'ont ni client ni véhicule associés → `nomClient`, `immatriculationVehicule`
   et `idContrat` valent `null` ; c'est normal pour ce jeu de données.

---

## 6. Analyse SonarQube for IDE

Analyse de **tout le projet** (onglet SonarQube for IDE → *Analyze All Project Files*, 145 fichiers,
rapport du 03/12 22:33) après l'atelier complet :

> No issues to display · No Security Hotspots to display · No Taint Vulnerabilities to display

**0 issue.** Capture : `captures/keywords-sonar.jpg`

---

## 7. Questions possibles à l'oral

**Comment Spring sait-il quelle requête exécuter ?**
Il découpe le nom : `find` (sujet) + `By` + `Marque` (attribut) + `And` + `Statut` + … Les noms doivent
correspondre **exactement** aux attributs Java de l'entité (pas aux colonnes SQL), sinon l'application
refuse de démarrer (`No property 'xxx' found`).

**Pourquoi `List` et pas `Optional` ?**
`Optional` est pour 0 ou 1 résultat (ex. recherche par identifiant unique). Une recherche par marque, ville,
tarif… peut renvoyer plusieurs lignes → `List` (vide si aucun résultat, jamais `null`).

**`GreaterThan` vs `GreaterThanEqual` ? `Before` vs `Between` ?**
`GreaterThan` = `>` (strict), `GreaterThanEqual` = `>=`. `Before` = `<` sur une date, `Between` = bornes incluses.

**`Containing` vs `Like` ?**
`Containing` ajoute automatiquement `%valeur%` ; avec `Like`, c'est à l'appelant d'écrire les `%`.

**Pourquoi « DISPONIBLE » est passé par le Service et pas écrit dans le nom de méthode ?**
Le Repository reste réutilisable (`findByStatut` marche pour LOUE, MAINTENANCE…) ; « on veut les disponibles »
est une règle métier → couche Service.

**Pourquoi `findAllByOrderBy…` pour le scénario 18 ?**
Il n'y a aucun critère de filtre ; Spring a besoin d'un sujet avant `OrderBy`, d'où `findAllBy`.

**Limites des Keywords (→ chapitre 12 JPQL) ?**
Pas d'agrégations (`SUM`, `AVG` par groupe), pas de `GROUP BY / HAVING`, pas de sous-requêtes, pas de
`UPDATE/DELETE` en masse, et des noms illisibles quand les critères s'accumulent → on passe à `@Query` (JPQL).
