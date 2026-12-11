# Chapitre 14 — Mesure de qualité : métriques quantitatives et qualitatives

**Module :** Architecture des Systèmes d'Information
**Sources :** `Chapitre 14. Mesure de qualité – Métriques quantitatives & qualitatives.pdf` (cours), `Activité Qualité.docx` (sujet), `Qualité logicielle.pdf` (consigne : « Activité par groupe sur la dette technique, métrique qualitative et métrique quantitative »)

**Type de travail :** activité **par groupe** sur une étude de cas (application *Project Management* : entreprises, équipes, projets, détails des projets). Ce n'est pas un développement sur AutoLoc.
4 missions + une présentation orale de 3 minutes.

---

## Rapport fourni dans le sujet

| Indicateur | Résultat |
|---|---|
| Couverture des tests | 35 % |
| Complexité cyclomatique maximale | 18 |
| Complexité cognitive | 22 |
| Duplication du code | 12 % |
| Bugs détectés | 15 |
| Dette technique | 25 % |
| Temps de réponse moyen | 4 secondes |
| Nombre de classes | 85 |

**Observations qualitatives :**
- conditions imbriquées dans plusieurs méthodes ;
- classes avec plusieurs responsabilités ;
- noms de variables peu explicites ;
- documentation insuffisante ;
- package `utils` qui mélange des responsabilités très différentes ;
- méthodes de plus de 100 lignes.

---

## Mission 1 — Détective des métriques

Une métrique **quantitative** est un chiffre mesuré par un outil (JaCoCo, SonarQube, JMeter).
Une métrique **qualitative** n'est pas directement chiffrable : on l'évalue par une revue de code.

### Métriques quantitatives

| Indicateur | Ce qu'il évalue | Outil |
|---|---|---|
| Couverture des tests (35 %) | La part du code réellement exécutée par les tests | JaCoCo |
| Complexité cyclomatique (18) | Le nombre de chemins possibles dans une méthode (décisions + 1) : la difficulté à la **tester** | SonarQube |
| Complexité cognitive (22) | L'effort pour **lire et comprendre** une méthode (pénalise surtout les imbrications) | SonarQube |
| Duplication (12 %) | Le pourcentage de lignes copiées-collées | SonarQube |
| Bugs détectés (15) | Le nombre de défauts identifiés : la fiabilité | SonarQube |
| Dette technique (25 %) | Le temps estimé pour corriger les problèmes, comparé au temps de développement : la maintenabilité | SonarQube |
| Temps de réponse (4 s) | La performance perçue par l'utilisateur | JMeter / Micrometer |
| Nombre de classes (85) | La taille du projet (avec LOC, NCLOC, méthodes) | SonarQube |

### Métriques qualitatives

| Observation | Critère évalué |
|---|---|
| Conditions imbriquées | **Lisibilité / maintenabilité** (c'est ce qui fait monter la complexité cognitive) |
| Classes à plusieurs responsabilités | **Respect de SOLID** (S : responsabilité unique) |
| Noms de variables peu explicites | **Lisibilité, conventions de codage** |
| Documentation insuffisante | **Documentation** |
| Package `utils` hétérogène | **Cohésion** de l'architecture |
| Méthodes de plus de 100 lignes | **Maintenabilité** (et taille) |

> Remarque : le cours classe la cohésion et le couplage dans les métriques quantitatives (mesurables avec JDepend). Ici, le sujet la donne comme une **observation**, donc on l'évalue de façon qualitative.

---

## Mission 2 — Diagnostic qualité

**1. La couverture des tests est-elle satisfaisante ?**
Non. 35 % est **faible** : moins de 40 % dans la grille du cours, qui recommande plus de 80 %. Près des deux tiers du code ne sont jamais exécutés par un test : une régression peut y apparaître sans que personne ne la voie. Cela explique en partie les bugs réguliers.

**2. Que signifie une complexité cyclomatique de 18 ?**
La méthode la plus complexe a **18 chemins d'exécution possibles** (17 décisions + 1). Dans le cours, plus de 15 signifie « très élevée : refactoring fortement recommandé ». Il faudrait au moins 18 tests pour couvrir tous ses chemins, et chaque modification risque de casser un cas oublié.

**3. Pourquoi une duplication de 12 % est-elle problématique ?**
Le seuil recommandé est inférieur à 5 %, donc on est à plus du double. Une même correction doit être appliquée à chaque copie : si on en oublie une, on crée un bug ou une incohérence. Cela ralentit aussi chaque évolution.

**4. Quels risques présente une dette technique de 25 % ?**
Une dette entre 20 et 50 % donne une note **D : « difficile à maintenir, refactoring prioritaire »**. Corriger les problèmes existants coûterait le quart du temps de développement. Les risques :
- les ajouts de fonctionnalités deviennent de plus en plus lents (c'est le symptôme décrit dans le sujet) ;
- les bugs augmentent ;
- si rien n'est fait, la dette grossit jusqu'à la note E (refonte à envisager).

**5. Pourquoi le package `utils` peut-il présenter un problème de cohésion ?**
Une forte cohésion veut dire que les classes d'un package partagent la **même responsabilité**. Un `utils` qui regroupe des classes sans rapport a une **faible cohésion** :
- on ne sait pas où trouver ni où ajouter du code ;
- le package devient un « fourre-tout » dont beaucoup de classes dépendent, ce qui augmente le **couplage** ;
- une modification peut avoir des effets inattendus ailleurs.

**6. Quelles conséquences peut avoir un temps de réponse de 4 secondes ?**
- Mauvaise expérience utilisateur : abandon et perte de confiance.
- Sous charge (beaucoup d'utilisateurs en même temps), le temps augmente encore et peut entraîner des timeouts.
- Le serveur consomme plus de ressources.

Causes probables, selon le cours : des `findAll()` ou `SELECT *` sur de grosses tables au lieu de requêtes ciblées (keywords Spring Data JPA, JPQL).

### Synthèse du diagnostic

| Métrique | Valeur | Seuil du cours | Verdict |
|---|---|---|---|
| Couverture | 35 % | > 80 % | 🔴 Faible |
| Complexité cyclomatique | 18 | ≤ 10 | 🔴 Très élevée |
| Complexité cognitive | 22 | ≤ 15 (seuil SonarQube par défaut) | 🔴 Trop élevée |
| Duplication | 12 % | < 5 % | 🔴 Trop élevée |
| Bugs | 15 | 0 | 🔴 |
| Dette technique | 25 % | ≤ 5 % (A) | 🔴 Note D |
| Temps de réponse | 4 s | à optimiser selon le besoin | 🟠 Lent |

---

## Mission 3 — Le défi du développeur : améliorer le code

### Code fourni

```java
public String verifierProjet(Projet p) {
    String resultat = "";

    if (p != null) {
        if (p.getEquipe() != null) {
            if (p.getDetails() != null) {
                if (p.getEquipe().size() > 2) {
                    resultat = "Projet valide";
                } else {
                    resultat = "Equipe insuffisante";
                }
            } else {
                resultat = "Details manquants";
            }
        } else {
            resultat = "Equipe absente";
        }
    } else {
        resultat = "Projet inexistant";
    }

    return resultat;
}
```

### Problèmes de lisibilité et de maintenabilité

| Problème | Explication |
|---|---|
| **4 `if` imbriqués** (« code en flèche ») | Il faut garder 4 conditions en tête pour comprendre une ligne |
| **`else` éloignés de leur `if`** | Le message « Projet inexistant » est tout en bas, loin du test `p != null` qui le déclenche |
| **Variable intermédiaire inutile** `resultat` | Initialisée à `""`, puis réaffectée ; on pourrait retourner directement |
| **Nom peu explicite** `p` | `projet` est plus clair |
| **Nombre magique** `2` | Pourquoi 2 ? La règle métier (« au moins 3 membres ») n'est pas nommée |
| **Messages en dur** | Des chaînes répétées et non typées, faciles à mal orthographier |

### Imbrications qui augmentent la complexité cognitive

Calcul selon les règles du cours : +1 par structure de contrôle, +1 par niveau d'imbrication, +1 par `else`.

| Ligne | Calcul | Total |
|---|---|---|
| `if (p != null)` | +1 (niveau 0) | 1 |
| `if (p.getEquipe() != null)` | +1 +1 imbrication (niveau 1) | 2 |
| `if (p.getDetails() != null)` | +1 +2 (niveau 2) | 3 |
| `if (p.getEquipe().size() > 2)` | +1 +3 (niveau 3) | 4 |
| 4 × `else` | +1 chacun | 4 |
| **Complexité cognitive** | | **14** |
| **Complexité cyclomatique** | 4 décisions + 1 | **5** |

### Version refactorisée

```java
private static final int TAILLE_MIN_EQUIPE = 3;

public String verifierProjet(Projet projet) {
    if (projet == null) {
        return "Projet inexistant";
    }
    if (projet.getEquipe() == null) {
        return "Equipe absente";
    }
    if (projet.getDetails() == null) {
        return "Details manquants";
    }
    if (projet.getEquipe().size() < TAILLE_MIN_EQUIPE) {
        return "Equipe insuffisante";
    }
    return "Projet valide";
}
```

**Techniques utilisées :**
- **clauses de garde** (sortie anticipée) : on traite chaque cas d'erreur tout de suite, puis on sort ;
- **suppression de la variable inutile** ;
- **nom explicite** (`projet`) ;
- **constante nommée** au lieu du nombre magique. `size() > 2` devient `size() < TAILLE_MIN_EQUIPE`, avec `TAILLE_MIN_EQUIPE = 3` (même règle). La valeur pourrait aussi être externalisée dans `application.properties`, comme le montre le cours.

### Pourquoi la nouvelle version est meilleure

| Critère | Avant | Après |
|---|---|---|
| Complexité cognitive | 14 | **4** (4 `if` au niveau 0, sans imbrication ni `else`) |
| Complexité cyclomatique | 5 | 5 (le nombre de cas métier ne change pas) |
| Profondeur d'imbrication | 4 niveaux | **0** |
| Lignes | 22 | 15 |
| Lien condition ↔ message | éloigné | sur deux lignes consécutives |

- **Lecture de haut en bas** : chaque règle se lit seule, dans l'ordre où elle est vérifiée.
- **Ajouter une règle** (ex. « le projet doit avoir une date de début ») = ajouter un bloc `if` de plus, sans toucher aux autres ni réindenter.
- **Plus facile à tester** : un test par clause de garde, 5 tests au total.
- **Même comportement**, vérifié en exécutant les deux versions sur les mêmes cas :

| Cas | Avant | Après |
|---|---|---|
| projet `null` | Projet inexistant | Projet inexistant ✅ |
| sans équipe | Equipe absente | Equipe absente ✅ |
| sans détails | Details manquants | Details manquants ✅ |
| équipe de 2 | Equipe insuffisante | Equipe insuffisante ✅ |
| équipe de 3 | Projet valide | Projet valide ✅ |
| sans équipe ni détails | Equipe absente | Equipe absente ✅ |

**Pour aller plus loin :**
- retourner une `enum` (`StatutProjet.VALIDE`, `EQUIPE_ABSENTE`…) plutôt qu'une `String`, pour un résultat typé et sans faute de frappe ;
- dans une API Spring, lever une exception métier (comme `ResourceNotFoundException` d'AutoLoc) gérée par un `@RestControllerAdvice`.

---

## Mission 4 — Plan d'amélioration

| # | Action concrète | Problème visé | Métrique attendue |
|---|---|---|---|
| 1 | **Extraire les méthodes trop longues** (> 100 lignes) en petites méthodes nommées ; remplacer les `if` imbriqués par des clauses de garde (Mission 3) et les boucles imbriquées par des Streams | Lisibilité, méthodes géantes | Complexité cyclomatique ≤ 10, cognitive ≤ 15 |
| 2 | **Centraliser le code dupliqué** dans des composants réutilisables : Mapper (MapStruct) pour les conversions DTO, `@RestControllerAdvice` pour les erreurs, Bean Validation (`@NotNull`, `@Size`) pour les contrôles | Duplication | Duplication < 5 % |
| 3 | **Organiser les packages selon leurs responsabilités** : vider `utils` vers `mapper`, `validation`, `config`, `exception`… ; découper les « god classes » (principe S de SOLID) ; dépendre des interfaces (principe D) | Cohésion, couplage | Forte cohésion, faible couplage |
| 4 | **Écrire des tests unitaires** (JUnit + Mockito) pour chaque chemin des services, en commençant par le code le plus complexe ; mesurer avec **JaCoCo** (`mvn clean test` → `target/site/jacoco/index.html`) | Couverture, bugs | Couverture > 80 % |
| 5 | **Corriger les 15 bugs** puis analyser à chaque commit avec **SonarQube** (Quality Gate qui bloque si la dette ou la couverture se dégradent) | Bugs, dette technique | 0 bug, dette ≤ 5 % (note A) |
| 6 | **Optimiser les requêtes lentes** : remplacer `findAll()` / `SELECT *` par des requêtes ciblées (keywords, JPQL), ajouter la pagination et des index ; mesurer avant/après avec **JMeter** | Performance | Temps de réponse < 1 s |
| 7 | **Améliorer le nommage et la documentation** : noms explicites, constantes à la place des nombres magiques, Swagger (`@Tag`, `@Operation`) sur tous les contrôleurs | Lisibilité, documentation | Revue de code positive |

**Ordre conseillé :** les tests (4) d'abord, pour pouvoir refactorer (1, 2, 3) sans régression ; puis les bugs et la qualité continue (5), la performance (6) et la documentation (7).

---

## Présentation du diagnostic (3 minutes)

| # | Problème critique | Métriques qui l'ont détecté | Solution | Résultat attendu |
|---|---|---|---|---|
| 1 | **Code trop complexe et difficile à maintenir** | Cyclomatique 18, cognitive 22, dette 25 % (note D), méthodes > 100 lignes, conditions imbriquées | Clauses de garde, extraction de méthodes, découpage des classes (SOLID) | Cyclomatique ≤ 10, cognitive ≤ 15, dette ≤ 5 % (A) |
| 2 | **Application mal testée, donc instable** | Couverture 35 %, 15 bugs | Tests JUnit/Mockito par scénario, JaCoCo, SonarQube Quality Gate | Couverture > 80 %, 0 bug, moins de régressions |
| 3 | **Code dupliqué et mal organisé** | Duplication 12 %, package `utils` peu cohésif, classes multi-responsabilités | Mappers, `@RestControllerAdvice`, Bean Validation, packages par responsabilité | Duplication < 5 %, forte cohésion, faible couplage |

**Phrase de conclusion :** « L'application fonctionne, mais elle n'est pas de qualité : elle n'est ni maintenable ni évolutive. En combinant les métriques quantitatives (SonarQube, JaCoCo, JMeter) et qualitatives (revue de code), on corrige les causes, pas seulement les symptômes. »

*Point de performance (4 s) :* à citer en bonus si le temps le permet (requêtes ciblées, pagination, test JMeter avant/après).

---

## Lien avec AutoLoc

Plusieurs actions du plan ont déjà été appliquées dans AutoLoc au fil des chapitres :

| Action | Dans AutoLoc |
|---|---|
| Centraliser les conversions | Mappers MapStruct (chapitre DTO) |
| Centraliser les erreurs | `GlobalExceptionHandler` (`@RestControllerAdvice`) + `ExceptionHandlingAspect` (AOP) |
| Contrôles sans duplication | Bean Validation sur les DTO (chapitre Validators) |
| Requêtes ciblées | Keywords Spring Data JPA + JPQL |
| Documentation | Swagger / springdoc |
| Analyse continue | SonarQube for IDE à chaque chapitre (0 issue) |
| Packages par responsabilité | `Entities`, `DTO`, `Mappers`, `Repositories`, `Services`, `RestController`, `Exception`, `config` |

---

## Application du chapitre dans AutoLoc

### 1. Couverture des tests avec JaCoCo

**Étape 1 — plugin dans `pom.xml` :** `jacoco-maven-plugin` 0.8.13, avec les goals `prepare-agent` et `report` (phase `test`).
**Étape 2 — lancer les tests :** `./mvnw clean test`
**Étape 3 — lire le rapport :** `target/site/jacoco/index.html`

Avant ce chapitre, AutoLoc n'avait **aucun test** : couverture de 0 %.

Tests ajoutés dans `src/test/java`, soit **81 tests, tous verts** :

| Classe de test | Ce qui est vérifié | Tests |
|---|---|---|
| `VehiculeServiceImplTest` | création, tarif nul ou négatif, 404, affectation agence/équipement (sans doublon), keywords, `count()` | 22 |
| `ReservationServiceImplTest` | règle « date de fin avant date de début », 404 client, keywords, `count()` | 13 |
| `AgenceServiceImplTest` | nom obligatoire, 404 (message exact), keywords, JPQL | 9 |
| `ClientServiceImplTest` | nom et email obligatoires, 404, JPQL | 8 |
| `EmployeServiceImplTest` | nom et rôle obligatoires, affecter/désaffecter à une agence | 9 |
| `EquipementEtPaiementServiceTest` | libellé obligatoire, lecture des paiements | 4 |
| `MaintenanceEtContratServiceTest` | règle des dates, intervalle de recherche, montant négatif, rattachement des paiements au contrat | 7 |
| `AgenceControllerTest` (MockMvc) | codes 200/201/204/400/404, `@Valid`, format d'erreur du `GlobalExceptionHandler` | 9 |

Les services sont testés avec **JUnit 5 + Mockito** : les repositories sont simulés, donc les tests n'ont pas besoin de base de données. Il y a un test par scénario, c'est-à-dire par chemin d'exécution.

Résultat JaCoCo (capture : `captures/qualite-jacoco.png`) :

| Package | Couverture des instructions | Couverture des branches |
|---|---|---|
| **Services** (logique métier) | **100 %** | **91 %** |
| Exception | 100 % | – |
| Entities | 81 % | – |
| RestController | 22 % | 100 % |
| DTO / Mappers / config / Scheduler | 0 à 13 % | – |
| **Total** | **43 %** | **46 %** |

**Interprétation selon la grille du cours :**
- La couche métier (Services) est à 100 %, donc « très bon » (> 80 %).
- Le total de 43 % est « moyen » (40–60 %), car les contrôleurs, les mappers générés par MapStruct et les aspects ne sont pas encore tous testés.
- Prochaine étape pour dépasser 60 % : un test MockMvc par contrôleur, sur le modèle de `AgenceControllerTest`.

### 2. Test de performance avec JMeter

- Outil : **Apache JMeter 5.6.3**, `bin/jmeter.bat`.
- Plan de test : `jmeter/autoloc-charge.jmx`. Il contient un Thread Group, deux HTTP Requests (`GET /api/vehicules` = getAll et `GET /api/vehicules/1` = getById), un Summary Report et un View Results Tree, désactivé pendant la charge.
- Données de test : une base temporaire avec 3 agences et 100 véhicules, supprimée après le test.
- Lancement en mode ligne de commande, qui produit aussi un rapport HTML :

```
jmeter -n -t jmeter/autoloc-charge.jmx -Jutilisateurs=10 -Jmontee=1 -Jboucles=10 -l resultats.jtl -e -o rapport
```

**Dans l'interface graphique de JMeter, comme dans le cours** (plan `jmeter/autoloc-cours.jmx`, 1 requête GET `/api/vehicules` par utilisateur, montée en 1 s) :

| Scénario (GUI) | Requêtes | Average | Min | Max | Erreurs |
|---|---|---|---|---|---|
| **10 utilisateurs** | 10 | **97 ms** | 49 ms | 195 ms | **0 %** |
| **10 000 utilisateurs** | 10 000 (+10 du test précédent) | **4 061 ms** | 1 ms | 26 980 ms | **74,66 %** |

Avec 10 000 utilisateurs lancés en 1 seconde, le serveur ne suit plus. Tomcat accepte 200 requêtes en parallèle et 100 en attente, et refuse les autres connexions. JMeter avertit d'ailleurs dans sa console : « Don't use GUI mode for load testing ». Le cours obtient 133 ms : le résultat dépend du matériel, de la quantité de données renvoyées et de la configuration du serveur.

**En ligne de commande** (plan `jmeter/autoloc-charge.jmx`, getAll + getById, 10 boucles par utilisateur) :

| Scénario | Requêtes | Average | Médiane | 90e centile | Max | Erreurs | Débit |
|---|---|---|---|---|---|---|---|
| **10 utilisateurs**, montée 1 s (cours) | 200 | **53 ms** | 50 ms | 115 ms | 199 ms | **0 %** | 121 req/s |
| – dont getAll (100 véhicules) | 100 | 83 ms | 74 ms | 136 ms | 199 ms | 0 % | |
| – dont getById | 100 | 22 ms | 14 ms | 54 ms | 109 ms | 0 % | |
| **1000 utilisateurs**, montée 10 s | 10 000 | **1 386 ms** | 1 528 ms | 1 963 ms | 3 253 ms | **2,58 %** | 466 req/s |

Captures : `captures/qualite/10…19-jmeter-*.jpg` (GUI) et `captures/qualite-jmeter-1000.png` (rapport HTML).

**Analyse :**
- Avec 10 utilisateurs, les temps sont très bons (≈ 50 ms) et il n'y a aucune erreur.
- `getAll` est environ 4 fois plus lent que `getById`. C'est la remarque du cours : `findAll()` charge et sérialise toute la table. Avec beaucoup de véhicules, il faudrait **paginer** (`Pageable`).
- Avec 1000 utilisateurs, le temps moyen monte à 1,4 s.
- Les 2,58 % d'erreurs ne sont **pas des erreurs de l'application** : aucune exception n'apparaît dans les logs. Ce sont des refus de connexion (`HttpHostConnectException`), parce que la file d'attente de Tomcat est pleine (200 threads et 100 connexions en attente par défaut).
- Pistes d'amélioration : pagination, cache, augmentation de `server.tomcat.threads.max` et `server.tomcat.accept-count`.

### 3. Autres points du cours appliqués

| Point du cours | Avant | Après |
|---|---|---|
| **Éviter `findAll()`** | Le Scheduler comptait avec `findAll().size()`, ce qui charge toute la table toutes les 30 s | `count()` ajouté dans `IVehiculeService` et `IReservationService` → `SELECT COUNT(*)` |
| **Nombres magiques** (diapo 30) | `@Scheduled(fixedRate = 30000)`, `initialDelay = 1, fixedDelay = 5`, `SEUIL_LENT_MS = 1000` écrits dans le code | Valeurs déplacées dans `application.properties` (`autoloc.scheduler.*`, `autoloc.performance.seuil-lent-ms`), lues avec `fixedRateString = "${...}"` et `@Value` |
| **Couplage faible** | Déjà en place | Les services dépendent des **interfaces** `I*Repository` et les contrôleurs des interfaces `I*Service`. C'est ce qui permet de les remplacer par des mocks dans les tests. |
| **Documentation** | Déjà en place | Swagger : `@Tag`, `@Operation` et `@ApiResponse` sur tous les contrôleurs (78 annotations) |

### 4. Résultat Swagger

Aucune route n'a été ajoutée ni modifiée dans ce chapitre (`count()` n'est utilisé que par le Scheduler). Swagger (`/api/swagger-ui/index.html`) reste donc identique : toutes les routes sont toujours documentées.

### 5. Résultat SonarQube

SonarQube for IDE → *Analyze All Project Files* (153 fichiers analysés) :

- **Avant :** 1 problème, dans `MaintenanceEtContratServiceTest` (règle **java:S5778**, maintenabilité). La lambda de `assertThatThrownBy(() -> contratService.create(contrat("-10")))` contient deux appels pouvant lever une exception, donc on ne sait pas lequel est testé. Capture : `captures/qualite/50-sonarqube-avant-1-issue.jpg`.
- **Correction :** construire les objets **avant** la lambda (`Contrat montantNegatif = contrat("-10");`). Même correction dans deux autres tests.
- **Après :** **0 issue**, 0 security hotspot. Les 81 tests passent toujours. Capture : `captures/qualite/51-sonarqube-apres-0-issue.jpg`.

Le pas-à-pas pour ouvrir chaque outil est dans `docs/outils-qualite-notes.md`.
