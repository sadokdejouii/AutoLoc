# Chapitre 12 — Spring Scheduler (tâches planifiées)

**Projet :** AutoLoc
**Module :** Architecture des Systèmes d'Information
**Cours :** `Spring Scheduler.pptx` — pas d'atelier fourni ; seul exercice : interpréter des expressions Cron (slide 13)

**Bilan :** 1 fichier Java modifié · 1 fichier Java créé · 4 tâches planifiées (les 4 modes du cours) · testées au lancement de l'application

---

## 1. Principe

Spring Scheduler exécute **automatiquement** des méthodes à des moments précis ou à intervalles réguliers,
sans action de l'utilisateur (envoi d'e-mails, rapports, sauvegardes, nettoyage…).

- Fait partie de **Spring Core** → **aucune dépendance** à ajouter dans le `pom.xml`.
- Deux annotations :
  - `@EnableScheduling` : active la planification (sur la classe principale) ;
  - `@Scheduled` : indique quelle méthode exécuter et quand.
- Règles d'une méthode `@Scheduled` : **type de retour `void`** et **aucun paramètre**.
- La méthode doit être dans un **bean Spring** (`@Component`, `@Service`…).
- Les tâches tournent sur un thread dédié : `scheduling-1` dans les logs.

---

## 2. Les 4 modes du cours

| Paramètre | Point de départ de l'intervalle | Exemple |
|---|---|---|
| `fixedRate` | **début** de l'exécution précédente | `@Scheduled(fixedRate = 5000)` → débuts à 10:00:00, :05, :10 |
| `fixedDelay` | **fin** de l'exécution précédente | `@Scheduled(fixedDelay = 5000)` → si la tâche dure 10 s, un début toutes les 15 s |
| `initialDelay` + `timeUnit` | attente **avant la 1ʳᵉ** exécution ; unité au choix | `@Scheduled(initialDelay = 10, fixedDelay = 5, timeUnit = TimeUnit.MINUTES)` |
| `cron` (+ `zone`) | **calendrier** | `@Scheduled(cron = "0 0 8 * * ?", zone = "Africa/Tunis")` → tous les jours à 08:00 |

Sans `timeUnit`, les valeurs sont en **millisecondes**. Sans `zone`, le cron utilise le fuseau horaire du serveur.

### Expression Cron Spring : 6 champs

```
seconde  minute  heure  jour-du-mois  mois  jour-de-semaine
 0-59     0-59   0-23      1-31       1-12    0-7 (0 et 7 = dimanche)
                                    ou JAN-DEC  ou MON-SUN
```

| Caractère | Sens |
|---|---|
| `*` | toutes les valeurs |
| `?` | aucune valeur précise (dans jour-du-mois **ou** jour-de-semaine) |
| `,` | liste (`MON,WED,FRI`) |
| `-` | intervalle (`MON-FRI`) |
| `/` | pas (`0/10` = toutes les 10 unités) |
| `L` | dernier jour du mois |
| `W` | jour ouvrable le plus proche |
| `#` | n-ième occurrence (`MON#2` = 2ᵉ lundi) |

---

## 3. Exercice du cours (slide 13) — interpréter les expressions

| Expression | Exécution |
|---|---|
| `0 * * * * *` | Chaque minute, à la seconde 0 |
| `0 */15 * * * *` | Toutes les 15 minutes (à :00, :15, :30, :45) |
| `0 0 8 * * ?` | Tous les jours à 08:00 |
| `0 30 9 ? * MON-FRI` | Du lundi au vendredi à 09:30 |
| `0 0 8 L * ?` | Le dernier jour de chaque mois à 08:00 |
| `0 0 8 15W * ?` | Le jour ouvrable le plus proche du 15 de chaque mois, à 08:00 |
| `0 0 8 ? * MON#2` | Le 2ᵉ lundi de chaque mois à 08:00 |
| `0/10 * * * * *` | Toutes les 10 secondes (secondes 0, 10, 20 … 50) |

---

## 4. Fichiers modifiés et créés

### 4.1 `AutolocApplication.java` (modifié)

```java
@EnableScheduling   // active la planification des taches
@SpringBootApplication
public class AutolocApplication { ... }
```

### 4.2 `Scheduler/AutolocScheduler.java` (créé)

Classe dédiée aux tâches planifiées (`@Component`), qui utilise les services existants.

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class AutolocScheduler {

    private final IVehiculeService vehiculeService;
    private final IReservationService reservationService;

    // fixedRate : toutes les 30 s, comptees a partir du DEBUT de l'execution precedente
    @Scheduled(fixedRate = 30000)
    public void fixedRateMethod() {
        log.info("[fixedRate] Nombre total de vehicules : {}", vehiculeService.findAll().size());
    }

    // fixedDelay : 30 s d'attente apres la FIN de l'execution precedente
    @Scheduled(fixedDelay = 30000)
    public void fixedDelayMethod() {
        log.info("[fixedDelay] Nombre total de reservations : {}", reservationService.findAll().size());
    }

    // initialDelay + timeUnit : premiere execution 1 minute apres le demarrage, puis toutes les 5 minutes
    @Scheduled(initialDelay = 1, fixedDelay = 5, timeUnit = TimeUnit.MINUTES)
    public void initialDelayMethod() {
        log.info("[initialDelay] Rapport periodique : l'application AutoLoc fonctionne");
    }

    // cron : au debut de chaque minute (seconde 0), heure de Tunis
    @Scheduled(cron = "0 * * * * *", zone = "Africa/Tunis")
    public void cronMethod() {
        log.info("[cron] Vehicules disponibles a la location : {}", vehiculeService.findDisponibles().size());
    }
}
```

### Choix de conception

- **Classe dédiée** plutôt qu'une méthode dans `EmployeServiceImpl` (première version) : un service CRUD
  ne doit pas contenir de tâches planifiées sans rapport avec lui.
- **Intervalles de 30 s / 1 min / 5 min** au lieu de 5 s : on voit les tâches tourner sans noyer la console.
- **Tâches utiles** : chacune lit une donnée réelle d'AutoLoc via les services (et pas juste un texte fixe).
- **`zone = "Africa/Tunis"`** sur le cron : l'heure ne dépend pas du fuseau du serveur.

---

## 5. Test

Application lancée sur une base de test (3 véhicules dont 2 DISPONIBLES, 2 réservations ; base supprimée après le test).
Démarrage à **09:41:27**.

```
09:41:27.957 [scheduling-1] [fixedRate] Nombre total de vehicules : 0
09:41:27.964 [scheduling-1] [fixedDelay] Nombre total de reservations : 0
09:41:57.823 [scheduling-1] [fixedRate] Nombre total de vehicules : 3
09:41:57.985 [scheduling-1] [fixedDelay] Nombre total de reservations : 2
09:42:00.102 [scheduling-1] [cron] Vehicules disponibles a la location : 2
09:42:27.780 [scheduling-1] [fixedRate] Nombre total de vehicules : 3
09:42:27.780 [scheduling-1] [initialDelay] Rapport periodique : l'application AutoLoc fonctionne
09:42:28.003 [scheduling-1] [fixedDelay] Nombre total de reservations : 2
```

### Ce qu'on a constaté

| Mode | Observation | ✅ |
|---|---|---|
| `fixedRate` | 27.7 → 57.8 → 27.7 : intervalle régulier, compté depuis le **début** → pas de décalage | ✅ |
| `fixedDelay` | 27.96 → 57.98 → 28.00 : petit décalage, car les 30 s partent de la **fin** de chaque exécution | ✅ |
| `cron` | exécution à 09:42:00 pile (seconde 0) | ✅ |
| `initialDelay` | 1ʳᵉ exécution à 09:42:27, soit **1 minute** après le démarrage | ✅ |

Les premiers comptages valent 0 car les données de test ont été insérées quelques secondes après le démarrage.
Toutes les tâches s'exécutent sur le thread `scheduling-1`.

---

## 6. Questions possibles à l'oral

**Faut-il une dépendance Maven ?**
Non, le Scheduler fait partie de Spring Core. Il suffit de `@EnableScheduling` et `@Scheduled`.

**Différence `fixedRate` / `fixedDelay` ?**
`fixedRate` compte l'intervalle depuis le **début** de l'exécution précédente ; `fixedDelay` depuis sa **fin**.
Avec une tâche de 10 s et 5 s de délai : `fixedRate` → un début toutes les 5 s (si possible), `fixedDelay` → toutes les 15 s.

**Pourquoi une méthode `@Scheduled` ne peut pas avoir de paramètres ?**
C'est Spring qui l'appelle tout seul : personne ne peut lui passer de valeurs. Et elle renvoie `void` car personne
ne récupère le résultat.

**Quand utiliser `cron` ?**
Quand l'exécution dépend du **calendrier** (tous les jours à 8 h, le lundi, le dernier jour du mois…), pas d'un simple intervalle.

**À quoi sert `?` dans un cron ?**
À dire « pas de valeur » pour le jour-du-mois ou le jour-de-semaine, quand on fixe l'autre.

**À quoi sert `zone` ?**
À fixer le fuseau horaire du cron (ex. `Africa/Tunis`) ; sinon c'est celui du serveur.
