# Chapitre — Spring Validators (Bean Validation) : changements et tests

**Projet :** AutoLoc
**Module :** Architecture des Systèmes d'Information
**Bilan :** 18 fichiers Java modifiés (9 DTO + 8 contrôleurs + GlobalExceptionHandler) · aucun fichier Java ajouté · SonarQube : 0 issue · 15/15 tests Swagger OK

---

## 1. Pourquoi valider ?

L'API reçoit des données d'un client (Angular, mobile, Swagger, Postman...) qu'elle ne contrôle pas.
La validation côté client est contournable → **le serveur doit tout vérifier avant d'enregistrer en base**.
Spring s'appuie sur **Bean Validation (JSR 380)**, implémentée par **Hibernate Validator**.

Les 4 étapes du cours et où on en est :

| Étape | Statut |
|---|---|
| 1. Dépendance `spring-boot-starter-validation` dans `pom.xml` | ✅ déjà présente depuis l'atelier 1 → **pom.xml inchangé** |
| 2. Annoter les **DTO** (pas les entités) avec les contraintes | ✅ 9 `XxxRequestDTO` |
| 3. `@Valid` devant `@RequestBody` dans les contrôleurs | ✅ 16 méthodes (create + update × 8 contrôleurs) |
| 4. Gestion globale des erreurs (`@RestControllerAdvice`) | ✅ `GlobalExceptionHandler` |

**Pourquoi sur les DTO et pas sur les entités ?** Le DTO est l'objet réellement reçu par le contrôleur
(chapitre précédent). Les règles de saisie font partie du **contrat de l'API**, pas de la persistance (SRP).

---

## 2. Fichiers modifiés

### 2.1 Les 9 `XxxRequestDTO` (package `DTO`)

Seuls les DTO de **requête** sont annotés : ce sont eux qui arrivent du client.
Les `XxxResponseDTO` sont produits par notre code → rien à valider.

| DTO | Champ | Contraintes |
|---|---|---|
| **AgenceRequestDTO** | nom | `@NotBlank`, `@Size(min=2, max=50)` |
| | ville | `@NotBlank` |
| | adresse | `@Size(max=100)` (optionnelle) |
| | telephone | `@Pattern("^\\d{8}$")` (optionnel, mais 8 chiffres s'il est fourni) |
| **EmployeRequestDTO** | nom, prenom | `@NotBlank`, `@Size(min=2, max=50)` |
| | role | `@NotNull` |
| **EquipementRequestDTO** | libelle | `@NotBlank`, `@Size(min=2, max=50)` |
| **VehiculeRequestDTO** | immatriculation | `@NotBlank`, `@Pattern("^\\d{1,3}TU\\d{1,4}$")` (format tunisien, ex. `123TU4567`) |
| | marque, model | `@NotBlank` |
| | categorie, statut | `@NotNull` |
| | tarifJournalier | `@NotNull`, `@Positive` |
| **ClientRequestDTO** | nom, prenom | `@NotBlank`, `@Size(min=2, max=50)` |
| | email | `@NotBlank`, `@Email` |
| | telephone | `@Pattern("^\\d{8}$")` |
| | numPermis | `@NotBlank` |
| | dateInscription | `@PastOrPresent` |
| **ReservationRequestDTO** | dateDebut, dateFin | `@NotNull`, `@FutureOrPresent` |
| | statut | `@NotNull` |
| **ContratRequestDTO** | dateSignature | `@NotNull`, `@PastOrPresent` |
| | montantTotal | `@NotNull`, `@PositiveOrZero` |
| | paiements | `List<@Valid PaiementRequestDTO>` → **validation en cascade** de chaque paiement |
| **PaiementRequestDTO** | montant | `@NotNull`, `@Positive` |
| | datePaiement | `@NotNull`, `@PastOrPresent` |
| | modePaiement | `@NotNull` |
| **MaintenanceRequestDTO** | dateDebut | `@NotNull` |
| | dateFin | aucune (une maintenance en cours n'a pas encore de date de fin) |
| | description | `@NotBlank`, `@Size(min=5, max=255)` |

Chaque annotation a un **message en français** (`message = "..."`) au lieu du message anglais par défaut.

Exemple :

```java
public record ClientRequestDTO(

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Le format de l'email est invalide")
        String email,
        ...
) { }
```

Sur un `record`, les annotations se placent directement sur les composants : Hibernate Validator
les lit sur les champs générés.

**Cascade (`@Valid` dans une liste)** — dans `ContratRequestDTO` :

```java
List<@Valid PaiementRequestDTO> paiements
```

Sans ce `@Valid`, seules les contraintes du contrat sont vérifiées et un paiement avec un montant
négatif passerait. Avec, l'erreur indique même la position : `paiements[0].montant`.

**Ce qui reste dans les services :** les règles qui comparent **plusieurs champs** ou dépendent de la base
(ex. `dateFin` avant `dateDebut` dans `ReservationServiceImpl.verifier()`) restent dans les services
et renvoient toujours un 400 via `IllegalArgumentException`. Bean Validation = format de chaque champ ;
service = règles métier.

### 2.2 Les 8 contrôleurs (package `RestController`)

Agence, Client, Contrat, Employe, Equipement, Maintenance, Reservation, Vehicule
(Paiement n'a pas de `@RequestBody` → inchangé).

```java
// Avant
public AgenceResponseDTO create(@RequestBody AgenceRequestDTO agence)

// Après
import jakarta.validation.Valid;
...
public AgenceResponseDTO create(@Valid @RequestBody AgenceRequestDTO agence)
```

Même chose pour `update`. **Sans `@Valid`, les annotations des DTO ne servent à rien** : c'est lui qui
déclenche la validation avant même d'entrer dans la méthode.

### 2.3 `GlobalExceptionHandler`

| Exception | Quand | Réponse |
|---|---|---|
| `ResourceNotFoundException` | id inexistant | 404 (inchangé) |
| `IllegalArgumentException` | règle métier d'un service | 400 (inchangé) |
| **`MethodArgumentNotValidException`** (nouveau) | un DTO `@Valid` ne respecte pas ses contraintes | 400 + liste `erreurs` champ → message |
| **`HttpMessageNotReadableException`** (nouveau) | JSON mal formé, enum inconnu (`"role":"DIRECTEUR"`), date impossible | 400 + message clair |

On a choisi la **gestion globale** (`@RestControllerAdvice`) plutôt que `BindingResult` dans chaque
méthode : un seul endroit pour les 16 méthodes, et les contrôleurs restent simples.

Le code de construction de la réponse a été factorisé dans une méthode privée `construireReponse()`
(avant, il était copié dans chaque handler — Clean Code / DRY). Toutes les erreurs de l'API ont
désormais le même format :

```json
{
  "statut": 400,
  "message": "Données invalides",
  "erreurs": {
    "email": "Le format de l'email est invalide",
    "numPermis": "Le numéro de permis est obligatoire"
  },
  "horodatage": "2026-12-03T21:42:40.250603300"
}
```

(`erreurs` n'apparaît que pour les erreurs de validation.)
Si un champ viole plusieurs contraintes (ex. `nom` vide → `@NotBlank` + `@Size`), les messages sont
réunis avec ` ; `.

---

## 3. Tests à faire dans Swagger

Lancer l'application, puis ouvrir **http://localhost:8080/api/swagger-ui/index.html**.
Pour chaque test : ouvrir l'endpoint → **Try it out** → coller le JSON → **Execute**.
Faire une capture du **Response body** pour le rapport.

> Les dates ci-dessous sont écrites pour décembre 2026. Si tu testes plus tard, adapte les dates
> "futures" / "passées".

### Test 1 — Agence invalide → 400

`POST /agences`
```json
{ "nom": "", "ville": "Tunis", "telephone": "123" }
```
Attendu : **400**, erreurs sur `nom` (obligatoire + taille) et `telephone` (8 chiffres).

### Test 2 — Agence valide → 201

`POST /agences`
```json
{ "nom": "AutoLoc Tunis", "ville": "Tunis", "adresse": "Av. Habib Bourguiba", "telephone": "71000000" }
```
Attendu : **201** avec `idAgence`.

### Test 3 — Client invalide (plusieurs erreurs d'un coup) → 400

`POST /clients`
```json
{ "nom": "T", "prenom": "Ines", "email": "pas-un-email", "telephone": "22000000",
  "numPermis": "", "dateInscription": "2030-01-01" }
```
Attendu : **400** avec 4 erreurs : `nom` (taille), `email` (format), `numPermis` (obligatoire),
`dateInscription` (futur).

### Test 4 — Client valide → 201 (et `numPermis` toujours masqué)

`POST /clients`
```json
{ "nom": "Trabelsi", "prenom": "Ines", "email": "ines@test.tn", "telephone": "22000000",
  "numPermis": "P123456", "dateInscription": "2026-12-01" }
```
Attendu : **201**, pas de `numPermis` dans la réponse.

### Test 5 — Employé sans rôle → 400 (@NotNull)

`POST /employes`
```json
{ "nom": "Ben Ali", "prenom": "Sami" }
```
Attendu : **400**, `"role": "Le rôle est obligatoire (AGENT ou MANAGER)"`.

### Test 6 — Employé avec un rôle inexistant → 400 (JSON illisible)

`POST /employes`
```json
{ "nom": "Ben Ali", "prenom": "Sami", "role": "DIRECTEUR" }
```
Attendu : **400**, `"Corps de la requête illisible : ..."` (géré par `HttpMessageNotReadableException`,
car Jackson ne peut pas convertir `DIRECTEUR` en `RoleEmploye`).

### Test 7 — Véhicule invalide → 400 (@Pattern + @Positive)

`POST /vehicules`
```json
{ "immatriculation": "ABC", "marque": "Peugeot", "model": "208",
  "categorie": "CITADINE", "tarifJournalier": -5, "statut": "DISPONIBLE" }
```
Attendu : **400**, erreurs sur `immatriculation` (format tunisien) et `tarifJournalier` (positif).

### Test 8 — Véhicule valide → 201

`POST /vehicules`
```json
{ "immatriculation": "123TU4567", "marque": "Peugeot", "model": "208",
  "categorie": "CITADINE", "tarifJournalier": 90, "statut": "DISPONIBLE" }
```

### Test 9 — Réservation dans le passé → 400 (@FutureOrPresent)

`POST /reservations`
```json
{ "dateDebut": "2020-01-01", "dateFin": "2020-01-03", "statut": "EN_ATTENTE" }
```
Attendu : **400**, erreurs sur `dateDebut` et `dateFin`.

### Test 10 — Réservation fin avant début → 400 (règle métier du service)

`POST /reservations`
```json
{ "dateDebut": "2027-01-10", "dateFin": "2027-01-05", "statut": "EN_ATTENTE" }
```
Attendu : **400**, `"Reservation : la date de fin precede la date de debut"`.
Montre la différence : ici ce n'est **pas** Bean Validation (chaque date est valide seule),
c'est `verifier()` dans le service.

### Test 11 — Contrat avec un paiement invalide → 400 (validation en cascade)

`POST /contrats`
```json
{ "dateSignature": "2026-12-03", "montantTotal": 450, "valide": true,
  "paiements": [ { "montant": 0, "datePaiement": "2030-01-01" } ] }
```
Attendu : **400**, erreurs `paiements[0].montant`, `paiements[0].datePaiement`, `paiements[0].modePaiement`.

### Test 12 — Contrat valide avec paiement → 201

`POST /contrats`
```json
{ "dateSignature": "2026-12-03", "montantTotal": 450, "valide": true,
  "paiements": [ { "montant": 200, "datePaiement": "2026-12-03", "modePaiement": "CARTE" } ] }
```

### Test 13 — Maintenance incomplète → 400

`POST /maintenances`
```json
{ "description": "abc" }
```
Attendu : **400**, `dateDebut` obligatoire + `description` trop courte.

### Test 14 — Validation aussi sur la modification (PUT)

`PUT /agences/{id}` avec l'id de l'agence du test 2
```json
{ "nom": "", "ville": "" }
```
Attendu : **400**, erreurs sur `nom` et `ville`. L'agence n'est pas modifiée.

### Test 15 — JSON mal formé → 400

`POST /equipements`
```json
{ "libelle": "Siège bébé",
```
Attendu : **400**, `"Corps de la requête illisible : ..."`.
Puis avec le JSON correct `{ "libelle": "Siège bébé" }` → **201** (les accents passent).

### Résumé

| # | Endpoint | Cas | Code attendu |
|---|---|---|---|
| 1 | POST /agences | nom vide, téléphone 3 chiffres | 400 |
| 2 | POST /agences | valide | 201 |
| 3 | POST /clients | 4 erreurs | 400 |
| 4 | POST /clients | valide, `numPermis` masqué | 201 |
| 5 | POST /employes | rôle manquant | 400 |
| 6 | POST /employes | rôle inexistant | 400 |
| 7 | POST /vehicules | immatriculation + tarif invalides | 400 |
| 8 | POST /vehicules | valide | 201 |
| 9 | POST /reservations | dates passées | 400 |
| 10 | POST /reservations | fin avant début (service) | 400 |
| 11 | POST /contrats | paiement invalide (cascade) | 400 |
| 12 | POST /contrats | valide | 201 |
| 13 | POST /maintenances | incomplet | 400 |
| 14 | PUT /agences/{id} | modification invalide | 400 |
| 15 | POST /equipements | JSON mal formé puis valide | 400 puis 201 |

---

## 4. Analyse SonarQube for IDE

Analyse de **tout le projet** (onglet SonarQube for IDE → icône *Analyze All Project Files*, 98 fichiers).

### Première analyse : 4 issues

| Fichier | Ligne | Règle | Message |
|---|---|---|---|
| AgenceRequestDTO | 22 | `java:S6353` | Use concise character class syntax '\d' instead of '[0-9]' |
| ClientRequestDTO | 28 | `java:S6353` | idem |
| VehiculeRequestDTO | 19 (×2) | `java:S6353` | idem |

Capture : `screenshots/validators-sonar-avant.jpg`

**Correction :** dans les `@Pattern`, `[0-9]` remplacé par `\d` (classe de caractères prédéfinie = chiffre).

```java
// Avant
@Pattern(regexp = "^[0-9]{8}$", ...)
// Après
@Pattern(regexp = "^\d{8}$", ...)
```

En Java, le `\` doit être doublé dans une chaîne : `"\d"` dans le code = `\d` pour l'expression régulière.
Le comportement est identique (8 chiffres), seule l'écriture est plus concise (Clean Code).

### Deuxième analyse : 0 issue

> No issues to display · No Security Hotspots to display · No Taint Vulnerabilities to display

Capture : `screenshots/validators-sonar-apres.jpg`

---

## 5. Résultats des tests dans Swagger

Tests exécutés le 03/12/2026 sur l'application lancée avec une **base de test séparée**
(`autoloc_valid_test`, supprimée après les tests), depuis la page Swagger UI
`http://localhost:8081/api/swagger-ui/index.html`.
Le test 3 a été fait avec le bouton **Try it out → Execute** (capture :
`screenshots/validators-swagger-client-400.jpg`), les autres avec les mêmes requêtes envoyées depuis la page.

**Résultat : 15 / 15 conformes.**

| # | Requête | Attendu | Obtenu | Réponse obtenue (résumé) |
|---|---|---|---|---|
| 1 | POST /agences (nom vide, tél. "123") | 400 | ✅ 400 | `nom` : obligatoire ; entre 2 et 50 caractères — `telephone` : exactement 8 chiffres |
| 2 | POST /agences (valide) | 201 | ✅ 201 | `idAgence: 1` |
| 3 | POST /clients (4 erreurs) | 400 | ✅ 400 | `nom` : entre 2 et 50 caractères — `email` : format invalide — `numPermis` : obligatoire — `dateInscription` : ne peut pas être dans le futur |
| 4 | POST /clients (valide) | 201 | ✅ 201 | `idClient: 1`, **pas de `numPermis`** dans la réponse |
| 5 | POST /employes (sans rôle) | 400 | ✅ 400 | `role` : Le rôle est obligatoire (AGENT ou MANAGER) |
| 6 | POST /employes (`role: "DIRECTEUR"`) | 400 | ✅ 400 | Corps de la requête illisible : JSON mal formé ou valeur invalide |
| 7 | POST /vehicules (immat. "ABC", tarif -5) | 400 | ✅ 400 | `immatriculation` : format tunisien attendu — `tarifJournalier` : strictement positif |
| 8 | POST /vehicules (valide) | 201 | ✅ 201 | `idVehicule: 1`, `nomAgence: null`, `equipements: []` |
| 9 | POST /reservations (dates 2020) | 400 | ✅ 400 | `dateDebut` et `dateFin` : aujourd'hui ou dans le futur |
| 10 | POST /reservations (fin avant début) | 400 | ✅ 400 | "Reservation : la date de fin precede la date de debut" (**règle du service**, pas de liste `erreurs`) |
| 11 | POST /contrats (paiement invalide) | 400 | ✅ 400 | `paiements[0].montant`, `paiements[0].datePaiement`, `paiements[0].modePaiement` (**cascade**) |
| 12 | POST /contrats (valide) | 201 | ✅ 201 | `idContrat: 1` avec le paiement `idPaiement: 1`, `idContrat: 1` |
| 13 | POST /maintenances (`description: "abc"`) | 400 | ✅ 400 | `dateDebut` : obligatoire — `description` : entre 5 et 255 caractères |
| 14 | PUT /agences/1 (nom et ville vides) | 400 | ✅ 400 | `nom` et `ville` en erreur ; un `GET /agences/1` juste après montre l'agence **inchangée** |
| 15 | POST /equipements (JSON coupé, puis valide) | 400 puis 201 | ✅ 400 puis 201 | JSON illisible, puis `libelle: "Siège bébé"` enregistré avec les accents |

Exemple de réponse complète (test 3) :

```json
{
  "statut": 400,
  "message": "Données invalides",
  "erreurs": {
    "nom": "Le nom doit contenir entre 2 et 50 caractères",
    "numPermis": "Le numéro de permis est obligatoire",
    "dateInscription": "La date d'inscription ne peut pas être dans le futur",
    "email": "Le format de l'email est invalide"
  },
  "horodatage": "2026-12-03T21:52:26.828044"
}
```

### Ce qu'on a constaté pendant les tests

1. **Toutes les erreurs d'un DTO arrivent en une seule fois** (test 3 : 4 erreurs) : le client corrige
   tout d'un coup au lieu de renvoyer la requête 4 fois.
2. **Deux niveaux de validation bien séparés** : Bean Validation (tests 1–9, 11, 13, 14) renvoie
   `"Données invalides"` + `erreurs` ; la règle métier du service (test 10) renvoie un simple `message`.
3. **La validation en cascade fonctionne** : l'erreur d'un paiement indique sa position (`paiements[0]`).
4. **Une requête invalide ne modifie rien** : la validation a lieu *avant* d'entrer dans le contrôleur
   (test 14 : l'agence est restée intacte).
5. **Un `nom` vide déclenche 2 messages** (`@NotBlank` + `@Size`) : c'est normal, une chaîne vide viole
   les deux contraintes ; le handler les réunit avec ` ; `.
6. **Un enum inconnu n'est pas une erreur de validation** mais une erreur de lecture du JSON (test 6) :
   Jackson échoue avant que Bean Validation ne s'exécute → géré par `HttpMessageNotReadableException`.
7. **Swagger lit les annotations** : dans *Schemas*, `ClientRequestDTO` affiche les champs obligatoires
   (`required: nom, prenom, email, numPermis`), `minLength` / `maxLength`, `format: email` et le
   `pattern` du téléphone. L'exemple généré par Swagger respecte même le pattern (téléphone à 8 chiffres).
8. Avec **curl sous Windows**, les accents (`"Siège bébé"`) donnaient un faux « JSON illisible » à cause
   de l'encodage du terminal ; depuis Swagger (UTF-8) ils passent sans problème.

---

## 6. Questions possibles à l'oral

**Différence `@NotNull` / `@NotEmpty` / `@NotBlank` ?**
`@NotNull` : pas `null` (`""` accepté). `@NotEmpty` : pas `null` et longueur > 0 (`" "` accepté).
`@NotBlank` : pas `null` et au moins un caractère non blanc → le bon choix pour les `String` obligatoires.

**Pourquoi le téléphone n'est pas `@NotBlank` ?**
Il est optionnel. `@Pattern` ignore les valeurs `null` : il ne vérifie le format **que si** le champ est envoyé.

**`@Valid` ou `BindingResult` ?**
`BindingResult` gère les erreurs dans chaque méthode (répétitif). `@RestControllerAdvice` centralise
tout dans `GlobalExceptionHandler` → un seul format de réponse pour toute l'API.

**Pourquoi un 400 et pas un 500 ?**
Les données invalides sont une erreur du **client** (4xx). Sans handler, l'erreur serait quand même 400,
mais avec un corps peu lisible ; avec le handler, le front sait quel champ corriger.

**Bean Validation remplace-t-elle `verifier()` dans les services ?**
Non, elles se complètent : Bean Validation contrôle **chaque champ** à l'entrée de l'API ;
les services gardent les **règles métier** (comparaison de deux dates, règles liées à la base),
qui s'appliquent même si le service est appelé par autre chose qu'un contrôleur.
