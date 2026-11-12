# Chapitre 9 — Affectation et Désaffectation avec Spring Data JPA

**Projet :** AutoLoc  
**Module :** Architecture des Systèmes d'Information  
**Technologies :** Java 17, Spring Boot, Spring Data JPA, Lombok, MySQL, Swagger UI, SonarQube for IDE

## A. Objectifs et règles de base

**Affectation :** Opération permettant de créer une association entre deux entités.

**Désaffectation :** Opération permettant de supprimer une association sans supprimer les entités.

Avant de réaliser une affectation ou une désaffectation, il faut identifier le type de relation JPA et le côté propriétaire.

| Relation | Côté propriétaire | Opération |
|---|---|---|
| Employe → Agence | Employe (`@ManyToOne`) | Affecter / Désaffecter |
| Vehicule → Agence | Vehicule (`@ManyToOne`) | Affecter |
| Vehicule ↔ Equipement | Vehicule (`@ManyToMany`) | Affecter / Désaffecter |

**Règles importantes :**

- Le côté propriétaire est responsable de l'enregistrement de la relation.
- `set()` permet de modifier une association.
- `add()` permet d'ajouter un élément à une collection.
- `remove()` permet de retirer un élément d'une collection.
- `@Transactional` garantit l'exécution des opérations dans une même transaction.

Dans AutoLoc, nous avons implémenté **5 méthodes d'affectation et de désaffectation**.

## B. Services et méthodes implémentées

### 1. Affectation et désaffectation Employe–Agence

**Relation :** `@ManyToOne`

**Scénario :** Le service RH mute un employé vers l'agence de Tunis. Un employé appartient à une seule agence à la fois.

**Méthodes ajoutées dans IEmployeService :**

```java
Employe desaffecterEmploye(Long idEmploye);
Employe affecterEmploye(Long idEmploye, Long idAgence);
```

**Désaffectation :**

```java
@Override
@Transactional
public Employe desaffecterEmploye(Long idEmploye) {
    Employe employe = employeRepository.findById(idEmploye)
            .orElseThrow(() -> new RuntimeException("Employé introuvable"));

    employe.setAgence(null);

    return employeRepository.save(employe);
}
```

**Affectation :**

```java
@Override
@Transactional
public Employe affecterEmploye(Long idEmploye, Long idAgence) {

    Employe employe = employeRepository.findById(idEmploye)
            .orElseThrow(() -> new RuntimeException("Employé introuvable"));

    Agence agence = agenceRepository.findById(idAgence)
            .orElseThrow(() -> new RuntimeException("Agence introuvable"));

    employe.setAgence(agence);

    return employeRepository.save(employe);
}
```

**Explication :**

- `findById()` : récupérer l'employé et l'agence.
- `setAgence(null)` : désaffecter l'employé.
- `setAgence(agence)` : affecter l'employé.
- `save()` : enregistrer la modification.

L'employé reste présent dans la base après désaffectation.

### 2. Affectation Vehicule–Agence

**Relation :** `@ManyToOne`

**Scénario :** Un nouveau véhicule arrive et doit être affecté à l'agence de Sfax.

**Méthode ajoutée dans IVehiculeService :**

```java
Vehicule affecterVehicule(Long idVehicule, Long idAgence);
```

**Implémentation :**

```java
@Override
@Transactional
public Vehicule affecterVehicule(Long idVehicule, Long idAgence) {

    Vehicule vehicule = vehiculeRepository.findById(idVehicule)
            .orElseThrow(() -> new RuntimeException(VEHICULE_INTROUVABLE));

    Agence agence = agenceRepository.findById(idAgence)
            .orElseThrow(() -> new RuntimeException("Agence introuvable"));

    vehicule.setAgence(agence);

    return vehiculeRepository.save(vehicule);
}
```

**Explication :**

- Récupérer le véhicule.
- Récupérer l'agence.
- Affecter l'agence avec `setAgence()`.
- Enregistrer avec `save()`.

La clé étrangère `agence_id` du véhicule est mise à jour.

### 3. Affectation et désaffectation Vehicule–Equipement

**Relation :** `@ManyToMany`

**Scénario :** Un client demande un siège bébé. L'agent l'installe dans le véhicule, puis le retire au retour.

**Méthodes ajoutées dans IVehiculeService :**

```java
Vehicule affecterEquipement(Long idVehicule, Long idEquipement);
Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);
```

**Affectation :**

```java
@Override
@Transactional
public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {

    Vehicule vehicule = vehiculeRepository.findById(idVehicule)
            .orElseThrow(() -> new RuntimeException(VEHICULE_INTROUVABLE));

    Equipement equipement = equipementRepository.findById(idEquipement)
            .orElseThrow(() -> new RuntimeException(EQUIPEMENT_INTROUVABLE));

    if (vehicule.getEquipements() == null) {
        vehicule.setEquipements(new java.util.ArrayList<>());
    }

    boolean dejaAffecte = vehicule.getEquipements().stream()
            .anyMatch(e -> e.getIdEquipement().equals(idEquipement));

    if (!dejaAffecte) {
        vehicule.getEquipements().add(equipement);
    }

    return vehiculeRepository.save(vehicule);
}
```

**Désaffectation :**

```java
@Override
@Transactional
public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {

    Vehicule vehicule = vehiculeRepository.findById(idVehicule)
            .orElseThrow(() -> new RuntimeException(VEHICULE_INTROUVABLE));

    Equipement equipement = equipementRepository.findById(idEquipement)
            .orElseThrow(() -> new RuntimeException(EQUIPEMENT_INTROUVABLE));

    if (vehicule.getEquipements() != null) {
        vehicule.getEquipements().removeIf(
                e -> e.getIdEquipement().equals(equipement.getIdEquipement())
        );
    }

    return vehiculeRepository.save(vehicule);
}
```

**Explication :**

- `getEquipements().add()` : ajouter l'équipement.
- `removeIf()` : retirer l'équipement selon son identifiant.
- `save()` : enregistrer l'association ou sa suppression.
- La vérification `dejaAffecte` évite les doublons.

**Table de jointure :**

```java
@ManyToMany
@JoinTable(
    name = "vehicule_equipement",
    joinColumns = @JoinColumn(name = "vehicule_id"),
    inverseJoinColumns = @JoinColumn(name = "equipement_id")
)
@JsonIgnoreProperties("vehicules")
private List<Equipement> equipements = new ArrayList<>();
```

La table `vehicule_equipement` enregistre les associations entre véhicules et équipements.

## C. Contrôleurs REST et Swagger

Les méthodes ont été ajoutées dans `EmployeController` et `VehiculeController`.

Les opérations CRUD existantes ont été conservées.

| Méthode | Endpoint | Description |
|---|---|---|
| PUT | `/employes/desaffecter/{idEmploye}` | Désaffecter un employé |
| PUT | `/employes/affecter/{idEmploye}/{idAgence}` | Affecter un employé |
| PUT | `/vehicules/affecter-agence/{idVehicule}/{idAgence}` | Affecter un véhicule |
| PUT | `/vehicules/affecter-equipement/{idVehicule}/{idEquipement}` | Affecter un équipement |
| PUT | `/vehicules/desaffecter-equipement/{idVehicule}/{idEquipement}` | Désaffecter un équipement |

**URL de base :** `http://localhost:8080/api`

**Annotations utilisées :**

- `@RestController` : déclarer un contrôleur REST.
- `@RequestMapping` : définir le chemin principal.
- `@PutMapping` : exposer une opération de modification.
- `@PathVariable` : récupérer les identifiants depuis l'URL.
- `@Operation` : documenter l'opération dans Swagger.
- `@ApiResponse` : documenter les réponses HTTP possibles.

**Conclusion :**

Swagger UI permet de tester les méthodes REST directement depuis le navigateur.

## D. Tests réalisés avec Swagger UI

### 1. Préparation des données

Nous avons créé les données nécessaires pour les tests.

| Entité | Identifiant | Données |
|---|---|---|
| Employe | 4 | Ben Ali Ahmed — AGENT |
| Agence Tunis | 1 | Agence Tunis Centre |
| Agence Sfax | 4 | Agence Sfax Centre |
| Vehicule | 2 | Peugeot 208 — 250-TUN-2026 |
| Equipement | 2 | Siège bébé |

Les opérations de création ont retourné **201 Created**.

### 2. Test d'affectation d'un employé

**Requête :**

`PUT /api/employes/affecter/4/1`

**Résultat :** `200 OK`

L'employé 4 est affecté à l'agence 1.

```json
{
  "idEmploye": 4,
  "nom": "Ben Ali",
  "prenom": "Ahmed",
  "role": "AGENT",
  "agence": {
    "idAgence": 1,
    "nom": "Agence Tunis Centre"
  }
}
```

**Conclusion :** L'association Employe–Agence fonctionne.

### 3. Test de désaffectation d'un employé

**Requête :**

`PUT /api/employes/desaffecter/4`

**Résultat :** `200 OK`

```json
{
  "idEmploye": 4,
  "nom": "Ben Ali",
  "prenom": "Ahmed",
  "role": "AGENT",
  "agence": null
}
```

**Conclusion :** L'employé est désaffecté sans être supprimé.

### 4. Test d'affectation d'un véhicule

**Requête :**

`PUT /api/vehicules/affecter-agence/2/4`

**Résultat :** `200 OK`

Le véhicule Peugeot 208 est associé à l'agence Sfax Centre.

```json
{
  "idVehicule": 2,
  "marque": "Peugeot",
  "model": "208",
  "agence": {
    "idAgence": 4,
    "nom": "Agence Sfax Centre",
    "ville": "Sfax"
  }
}
```

**Conclusion :** L'affectation Vehicule–Agence fonctionne.

### 5. Test d'affectation d'un équipement

**Requête :**

`PUT /api/vehicules/affecter-equipement/2/2`

**Résultat :** `200 OK`

```json
{
  "idVehicule": 2,
  "equipements": [
    {
      "idEquipement": 2,
      "libelle": "Siège bébé"
    }
  ]
}
```

**Conclusion :** Le siège bébé est associé au véhicule.

### 6. Test de désaffectation d'un équipement

**Requête :**

`PUT /api/vehicules/desaffecter-equipement/2/2`

**Résultat :** `200 OK`

```json
{
  "idVehicule": 2,
  "equipements": []
}
```

**Conclusion :** L'équipement est retiré du véhicule.

### 7. Vérification de la non-suppression

**Requête :**

`GET /api/equipements/2`

**Résultat :** `200 OK`

```json
{
  "idEquipement": 2,
  "libelle": "Siège bébé",
  "vehicules": []
}
```

**Conclusion :**

L'équipement existe toujours dans la base de données après désaffectation.

**Bilan des tests :**

Les cinq méthodes demandées ont été exécutées avec succès et ont retourné HTTP `200 OK`.

## E. Problèmes rencontrés et corrections

| Problème | Cause | Correction |
|---|---|---|
| `employeRepository already defined` | Repository déclaré deux fois | Supprimer la déclaration dupliquée |
| `cannot find symbol Agence` | Import manquant | Ajouter l'import de `Agence` |
| SonarQube : littéral dupliqué | Message répété trois fois | Utiliser une constante |
| Récursion JSON Employe–Agence | Relation bidirectionnelle | `@JsonIgnoreProperties` |
| Récursion JSON Vehicule–Agence | Relation bidirectionnelle | `@JsonIgnoreProperties` |
| Risque de récursion Vehicule–Equipement | Relation ManyToMany bidirectionnelle | Ignorer la référence inverse dans le JSON |

### 1. Correction du repository dupliqué

**Erreur :**

```java
private final IEmployeRepository employeRepository;
private final IEmployeRepository employeRepository;
```

**Correction :**

```java
private final IEmployeRepository employeRepository;
private final IAgenceRepository agenceRepository;
```

### 2. Correction de l'import manquant

**Erreur :** `cannot find symbol class Agence`

**Correction :**

```java
import tn.esprit.autoloc.Entities.Agence;
```

### 3. Correction SonarQube

**Anomalie :** Message `"Véhicule introuvable"` répété plusieurs fois.

**Correction :**

```java
private static final String VEHICULE_INTROUVABLE =
        "Véhicule introuvable";
```

Cette constante est réutilisée dans les méthodes concernées.

### 4. Correction de la récursion JSON

**Problème :**

`Employe → Agence → Employes → Employe ...`

`Vehicule → Agence → Vehicules → Vehicule ...`

**Correction dans Employe.java :**

```java
@ManyToOne
@JoinColumn(name = "agence_id")
@JsonIgnoreProperties({"employes", "vehicules"})
private Agence agence;
```

**Correction dans Vehicule.java :**

```java
@ManyToOne
@JoinColumn(name = "agence_id")
@JsonIgnoreProperties({"vehicules", "employes"})
private Agence agence;
```

**Correction de la relation Vehicule–Equipement :**

```java
@JsonIgnoreProperties("vehicules")
private List<Equipement> equipements = new ArrayList<>();
```

**Résultat :**

Les réponses JSON sont lisibles et ne contiennent plus de récursion infinie.

**Amélioration possible :** remplacer les `RuntimeException` génériques par `ResourceNotFoundException`, avec une gestion HTTP adaptée pour retourner réellement `404 Not Found`.

## F. Questions de compréhension

### 1. Quelle est la différence entre affectation et désaffectation ?

L'affectation crée un lien entre deux entités.

La désaffectation supprime ce lien sans supprimer les entités.

### 2. Pourquoi identifier le côté propriétaire ?

Parce que le côté propriétaire est responsable de la persistance de la relation dans la base de données.

Modifier uniquement le côté inverse peut ne pas enregistrer l'association.

### 3. Pourquoi utiliser @Transactional ?

Pour exécuter plusieurs opérations dans une seule transaction.

Cela garantit la cohérence des données et permet l'annulation de l'ensemble des modifications en cas d'échec entraînant un rollback.

### 4. Pourquoi utilise-t-on setAgence(null) ?

Pour supprimer l'association entre un employé et son agence sans supprimer l'employé.

### 5. Pourquoi utilise-t-on add() et remove() ?

`add()` ajoute une association dans une collection.

`remove()` retire une association existante.

Ces opérations permettent de gérer les relations `@ManyToMany`.

### 6. Pourquoi ne pas utiliser delete() pour désaffecter ?

Parce que `delete()` supprime une entité de la base de données.

Une désaffectation doit uniquement supprimer la relation.

### 7. Quel est le rôle de @JoinTable ?

`@JoinTable` permet de configurer la table de jointure utilisée pour enregistrer une relation `@ManyToMany`.

Dans AutoLoc, cette table s'appelle `vehicule_equipement`.

### 8. Pourquoi utiliser @JsonIgnoreProperties ?

Pour empêcher la sérialisation récursive des relations bidirectionnelles dans les réponses JSON.

Cette annotation ne supprime pas les associations JPA.

### 9. Pourquoi empêcher les doublons dans affecterEquipement() ?

Pour éviter d'associer plusieurs fois le même équipement au même véhicule.

La méthode vérifie si l'identifiant de l'équipement existe déjà dans la collection.

### 10. Comment vérifier qu'une désaffectation fonctionne ?

Exécuter l'opération de désaffectation, puis consulter les entités.

L'association doit avoir disparu, mais les deux entités doivent toujours exister.

---

## Conclusion

Ce chapitre nous a permis d'implémenter les **opérations d'affectation et de désaffectation** dans l'application AutoLoc avec Spring Data JPA.

Nous avons développé cinq méthodes dans la couche Service, créé les endpoints REST correspondants et testé leur fonctionnement avec Swagger UI.

Les tests ont confirmé la mise à jour des relations `@ManyToOne` et `@ManyToMany`, ainsi que la conservation des entités après désaffectation.

Nous avons également corrigé les erreurs de compilation, les avertissements SonarQube et les problèmes de récursion JSON.

**Les cinq méthodes demandées dans le fichier ServicesAffectation et désaffectations ont été implémentées et testées avec succès.**