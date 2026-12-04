# Chapitre 12 — Spring Data JPA : JPQL (`@Query`)

**Projet :** AutoLoc
**Module :** Architecture des Systèmes d'Information
**Atelier :** `atelierJPQL.docx` — 4 méthodes à écrire avec des requêtes JPQL

**Bilan :** 4 requêtes `@Query` · 16 fichiers Java modifiés · 2 DTO créés · 4 endpoints · 4/4 tests Swagger OK (+ 2 cas 404) · SonarQube : 0 issue
**Captures :** dossier `captures/` (fichiers `jpql-*`)

---

## 1. L'atelier

| N° | Besoin | Signature imposée |
|---|---|---|
| 1 | Afficher les véhicules appartenant à une agence donnée | `List<Vehicule> getVehiculesByAgence(Long idAgence)` |
| 2 | Afficher les réservations effectuées par un client | `List<Reservation> getReservationsByClient(Long idClient)` |
| 3 | Compter le nombre de véhicules de chaque agence | `List<Object[]> countVehiculesByAgence()` |
| 4 | Compter le nombre de réservations effectuées par chaque client | `List<Object[]> countReservationsByClient()` |

---

## 2. JPQL en bref

JPQL (*Java Persistence Query Language*) ressemble au SQL mais travaille sur les **classes et attributs Java**,
pas sur les tables et colonnes :

| SQL (tables) | JPQL (entités) |
|---|---|
| `FROM vehicule` | `FROM Vehicule v` |
| `WHERE agence_id = ?` | `WHERE v.agence.idAgence = :idAgence` |
| `JOIN vehicule ON ...agence_id = ...id_agence` | `JOIN a.vehicules v` (on suit la relation) |

- La requête est écrite dans `@Query("...")` au-dessus de la méthode du Repository.
- `:idAgence` est un **paramètre nommé**, relié à l'argument par `@Param("idAgence")`.
- Hibernate traduit le JPQL en SQL MySQL (visible dans les logs).

**Keywords (chapitre 11) vs JPQL :** les Keywords suffisent pour des filtres simples ; JPQL devient nécessaire
pour les **agrégations (`COUNT`, `SUM`…), `GROUP BY`, jointures explicites (`LEFT JOIN`)**, sous-requêtes, ou quand
le nom de méthode deviendrait illisible. Les méthodes 3 et 4 de l'atelier sont **impossibles** en Keywords.

---

## 3. Les 4 requêtes et le SQL généré

### JPQL 1 — `IVehiculeRepository`

```java
@Query("SELECT v FROM Vehicule v WHERE v.agence.idAgence = :idAgence")
List<Vehicule> getVehiculesByAgence(@Param("idAgence") Long idAgence);
```
SQL généré :
```sql
select v1_0.id_vehicule, ... from vehicule v1_0 where v1_0.agence_id=?
```
`v.agence.idAgence` suit la relation `@ManyToOne` ; Hibernate compare directement la clé étrangère `agence_id`.

### JPQL 2 — `IReservationRepository`

```java
@Query("SELECT r FROM Reservation r WHERE r.client.idClient = :idClient")
List<Reservation> getReservationsByClient(@Param("idClient") Long idClient);
```
SQL généré :
```sql
select r1_0.id_reservation, ... from reservation r1_0 where r1_0.client_id=?
```

### JPQL 3 — `IAgenceRepository`

```java
@Query("SELECT a.idAgence, a.nom, COUNT(v) FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom")
List<Object[]> countVehiculesByAgence();
```
SQL généré :
```sql
select a1_0.id_agence, a1_0.nom, count(v1_0.id_vehicule)
from agence a1_0 left join vehicule v1_0 on a1_0.id_agence=v1_0.agence_id
group by a1_0.id_agence, a1_0.nom
```

### JPQL 4 — `IClientRepository`

```java
@Query("SELECT c.idClient, c.nom, c.prenom, COUNT(r) FROM Client c LEFT JOIN c.reservations r GROUP BY c.idClient, c.nom, c.prenom")
List<Object[]> countReservationsByClient();
```
SQL généré :
```sql
select c1_0.id_client, c1_0.nom, c1_0.prenom, count(r1_0.id_reservation)
from client c1_0 left join reservation r1_0 on c1_0.id_client=r1_0.client_id
group by c1_0.id_client, c1_0.nom, c1_0.prenom
```

### Choix de conception

- **Requêtes 3 et 4 dans le Repository de l'entité « groupée »** (`IAgenceRepository`, `IClientRepository`) :
  on part de l'agence / du client et on compte ce qui y est rattaché.
- **`LEFT JOIN` et pas `JOIN`** : une agence sans véhicule (ou un client sans réservation) **apparaît quand même
  avec 0**. Avec un `JOIN` simple, elle disparaîtrait du résultat.
- **`COUNT(v)` et pas `COUNT(*)`** : `COUNT(*)` n'est pas du JPQL ; et avec un `LEFT JOIN`, `COUNT(v)` ne compte
  pas la ligne « vide » → 0 pour une agence sans véhicule.
- **Tout ce qui est dans le `SELECT` est dans le `GROUP BY`** (sinon MySQL refuse la requête en mode strict).
- **404 si l'identifiant n'existe pas** (méthodes 1 et 2) : sinon un id inconnu renverrait une liste vide,
  impossible à distinguer de « agence sans véhicule ». Le Service vérifie avec `existsById` avant d'appeler la requête.
- **`Object[]` converti en DTO dans le Controller** : renvoyer `Object[]` tel quel donnerait un JSON du type
  `[[1,"AutoLoc Tunis",3]]` sans noms de champs. On garde la signature imposée par l'atelier (`List<Object[]>`)
  dans le Repository et le Service, et le Controller construit un `record` lisible.

---

## 4. Fichiers modifiés et créés

### 4.1 Repositories (4 modifiés)

| Fichier | Ajout |
|---|---|
| `Repositories/IVehiculeRepository.java` | `getVehiculesByAgence` (`@Query`, `@Param`) |
| `Repositories/IReservationRepository.java` | `getReservationsByClient` |
| `Repositories/IAgenceRepository.java` | `countVehiculesByAgence` |
| `Repositories/IClientRepository.java` | `countReservationsByClient` |

Imports ajoutés : `org.springframework.data.jpa.repository.Query`, et `org.springframework.data.repository.query.Param`
seulement là où il y a un paramètre (1 et 2) — un import inutilisé serait signalé par Sonar.

### 4.2 Services (8 modifiés)

| Interface / Implémentation | Méthode |
|---|---|
| `IVehiculeService` / `VehiculeServiceImpl` | `getVehiculesByAgence` — 404 si l'agence n'existe pas |
| `IReservationService` / `ReservationServiceImpl` | `getReservationsByClient` — 404 si le client n'existe pas (nouveau champ `IClientRepository clientRepository`, injecté par `@RequiredArgsConstructor`) |
| `IAgenceService` / `AgenceServiceImpl` | `countVehiculesByAgence` — délègue au repository |
| `IClientService` / `ClientServiceImpl` | `countReservationsByClient` — délègue au repository |

```java
@Override
public List<Vehicule> getVehiculesByAgence(Long idAgence) {
    if (!agenceRepository.existsById(idAgence)) {
        throw new ResourceNotFoundException("Agence", idAgence);
    }
    return vehiculeRepository.getVehiculesByAgence(idAgence);
}
```

### 4.3 DTO (2 créés)

```java
public record NombreVehiculesParAgenceDTO(Long idAgence, String nomAgence, Long nombreVehicules) { }

public record NombreReservationsParClientDTO(Long idClient, String nom, String prenom, Long nombreReservations) { }
```

### 4.4 Controllers (4 modifiés)

| N° | Controller | Endpoint | Réponse |
|---|---|---|---|
| 1 | `VehiculeController` | `GET /vehicules/agence/{idAgence}` | `List<VehiculeResponseDTO>` (404 si agence inconnue) |
| 2 | `ReservationController` | `GET /reservations/client/{idClient}` | `List<ReservationResponseDTO>` (404 si client inconnu) |
| 3 | `AgenceController` | `GET /agences/stats/nombre-vehicules` | `List<NombreVehiculesParAgenceDTO>` |
| 4 | `ClientController` | `GET /clients/stats/nombre-reservations` | `List<NombreReservationsParClientDTO>` |

`@PathVariable` pour les identifiants (ressource précise), et `@Operation(summary = "JPQL n : ...")` pour les retrouver dans Swagger.

Conversion `Object[]` → DTO (chaque case du tableau = une colonne du `SELECT`, dans l'ordre) :
```java
return agenceService.countVehiculesByAgence().stream()
        .map(ligne -> new NombreVehiculesParAgenceDTO(
                (Long) ligne[0], (String) ligne[1], (Long) ligne[2]))
        .toList();
```

---

## 5. Tests dans Swagger

**Environnement :** application sur le port 8081 avec une **base de test séparée** (`autoloc_jpql_test`,
supprimée après les tests — `autoloc_db` n'est pas touchée).

> ⚠️ `ReservationRequestDTO` n'a pas de champ client : on ne peut pas lier une réservation à un client depuis
> Swagger. Les `client_id` des réservations ont été renseignés directement en SQL pour les tests.

### Jeu de données

| Agence | Véhicules |
|---|---|
| 1 – AutoLoc Tunis | 208, 3008, 508 (3) |
| 2 – AutoLoc Sfax | Clio, Sportage (2) |
| 3 – Location Sousse | **aucun** (pour tester le 0) |

| Client | Réservations |
|---|---|
| 1 – Ben Salah Amine | n° 1, 2, 3 (3) |
| 2 – Trabelsi Sarra | n° 4 (1) |
| 3 – Gharbi Youssef | **aucune** (pour tester le 0) |

### Résultats

| N° | Requête | Code | Résultat | Capture |
|---|---|---|---|---|
| 1 | `GET /vehicules/agence/1` | 200 | 3 véhicules (208, 3008, 508), `nomAgence` = AutoLoc Tunis | `jpql-1-getVehiculesByAgence.png` |
| 1 | `GET /vehicules/agence/99` | **404** | `"Agence introuvable avec l'identifiant 99"` | `jpql-1-getVehiculesByAgence-erreur-404.png` |
| 2 | `GET /reservations/client/1` | 200 | réservations 1, 2, 3, `nomClient` = Ben Salah | `jpql-2-getReservationsByClient.png` |
| 2 | `GET /reservations/client/99` | **404** | `"Client introuvable avec l'identifiant 99"` | `jpql-2-getReservationsByClient-erreur-404.png` |
| 3 | `GET /agences/stats/nombre-vehicules` | 200 | Tunis **3**, Sfax **2**, Sousse **0** | `jpql-3-countVehiculesByAgence.png` |
| 4 | `GET /clients/stats/nombre-reservations` | 200 | Ben Salah **3**, Trabelsi **1**, Gharbi **0** | `jpql-4-countReservationsByClient.png` |

### Ce qu'on a constaté

1. Le JPQL est bien traduit : `v.agence.idAgence` → `agence_id=?`, `LEFT JOIN a.vehicules` → `left join vehicule ... on`.
2. Grâce au **`LEFT JOIN`**, l'agence sans véhicule et le client sans réservation sont présents avec **0**.
3. Le **404** distingue clairement « id inexistant » de « liste vide ».
4. Les statistiques sortent en JSON lisible (`nomAgence`, `nombreVehicules`) grâce aux DTO, au lieu de tableaux anonymes.

---

## 6. Analyse SonarQube for IDE

Analyse de **tout le projet** (*Analyze All Project Files*).

**Avant correction (rapport 10:02) : 2 issues**, capture `captures/jpql-sonar-avant.jpg`

| Fichier | Règle | Cause | Correction |
|---|---|---|---|
| `AgenceController.java` | java:S125 — *commented-out lines of code* | commentaire `// chaque ligne Object[] = {idAgence, nom, COUNT(v)}` ressemblant à du code | reformulé en phrase : `// chaque ligne contient : identifiant de l agence, nom, nombre de vehicules` |
| `ClientController.java` | java:S125 | même chose | même correction |

**Après correction (rapport 10:04) : 0 issue**, 0 security hotspot, 0 taint vulnerability — capture `captures/jpql-sonar-apres.jpg`.

---

## 7. Questions possibles à l'oral

**Différence entre JPQL et SQL ?**
JPQL interroge les **entités** (classe `Vehicule`, attribut `agence`), SQL interroge les **tables** (`vehicule`,
colonne `agence_id`). JPQL est indépendant de la base ; Hibernate le traduit dans le SQL de MySQL.

**Pourquoi `LEFT JOIN` dans les comptages ?**
Pour garder les agences/clients qui n'ont aucun élément lié : ils apparaissent avec 0. Un `JOIN` (interne) les supprime.

**Que contient un `Object[]` ?**
Une ligne de résultat : une case par expression du `SELECT`, dans le même ordre. Ici `[0]` = id (Long),
`[1]` = nom (String), dernière case = `COUNT` (Long). Il faut caster chaque case.

**Pourquoi ne pas renvoyer directement `Object[]` au client ?**
Le JSON n'aurait pas de noms de champs (`[[1,"AutoLoc Tunis",3]]`). Un `record` DTO donne
`{"idAgence":1,"nomAgence":"AutoLoc Tunis","nombreVehicules":3}`. Variante vue en cours :
`SELECT new tn.esprit.autoloc.DTO.NombreVehiculesParAgenceDTO(a.idAgence, a.nom, COUNT(v)) ...` pour que la
requête construise directement le DTO (mais l'atelier impose `List<Object[]>`).

**À quoi sert `@Param` ?**
À relier le paramètre nommé `:idAgence` de la requête à l'argument Java de la méthode.

**Pourquoi `GROUP BY a.idAgence, a.nom` et pas seulement `a.nom` ?**
Deux agences pourraient avoir le même nom ; on groupe par l'identifiant. Et toute colonne non agrégée du `SELECT`
doit figurer dans le `GROUP BY`.

**Quand préférer les Keywords ?**
Pour les filtres simples (`findByMarque`, `findByTarifJournalierGreaterThan`) : plus court, vérifié au démarrage.
JPQL dès qu'il faut des agrégations, des `GROUP BY`, des jointures choisies ou des sous-requêtes.
