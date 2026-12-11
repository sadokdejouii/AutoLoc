# Chapitre 12 — Spring AOP (Programmation Orientée Aspect)

**Projet :** AutoLoc
**Module :** Architecture des Systèmes d'Information
**Sources :** `Séance 13 - Spring AOP.pdf` (cours + Travaux Pratiques, slides 28 à 31) et `AOP.pdf` (exemples appliqués à AutoLoc)

**Bilan :** 1 fichier modifié · 3 aspects créés (TP01 journalisation, TP02 performance, TP03 exceptions) · testés au lancement · SonarQube : 0 problème

---

## 1. Où est le travail demandé ?

Il n'y a pas de fichier « atelier » séparé : le travail se trouve **à la fin du cours** (slides 28 à 31, « Travaux Pratiques : implémenter 3 aspects »).
`AOP.pdf` en donne deux exemples déjà adaptés à AutoLoc (`@After` sur `VehiculeServiceImpl`, `@Around` sur `afficherVehicules`).

| Étape | Demande du cours |
|---|---|
| 1) Configuration | Ajouter `@EnableAspectJAutoProxy` sur la classe principale |
| 2) TP01 Journalisation | Classe `LoggingAspect` dans le package `config` : un `@Before` (nom de la méthode + valeurs des paramètres) et un `@After` (nom de la méthode terminée), sur toute la couche service |
| 3) TP02 Performance | Classe `PerformanceAspect` dans `config` : un `@Around` qui mesure le temps de chaque méthode du package service, le journalise, signale les méthodes > 1000 ms et renvoie le résultat |
| 4) TP03 Exceptions | Classe `ExceptionHandlingAspect` dans `config` : un `@AfterThrowing` qui récupère la méthode et l'exception levée et les journalise |

---

## 2. Rappel du cours

**Problème sans AOP :**
- *Tangling* : le code technique (logs, chrono, sécurité) est mélangé au code métier.
- *Scattering* : ce même code technique est copié dans des dizaines de méthodes.

**Solution :** on écrit le code technique **une seule fois** dans un aspect (principes SoC et DRY).

| Concept | Rôle | Dans AutoLoc |
|---|---|---|
| **Aspect** | Classe qui regroupe le « où » et le « quoi » | `@Aspect @Component` dans `config` |
| **JoinPoint** | Point où l'aspect s'insère (en Spring AOP : toujours une **exécution de méthode**) | l'appel à `findById`, `findAll`… |
| **Pointcut** | Expression qui choisit les JoinPoints : le « où » | `execution(* tn.esprit.autoloc.Services.*.*(..))` |
| **Advice** | Code exécuté : le « quoi » et le « quand » | `@Before`, `@After`, `@Around`, `@AfterThrowing` |
| **Weaving** | Liaison aspect ↔ objet ; en Spring : **à l'exécution, par Proxy** | Spring injecte un proxy à la place de `VehiculeServiceImpl` |

### Les 5 types d'advice

| Annotation | Quand |
|---|---|
| `@Before` | avant la méthode |
| `@AfterReturning` | après un retour normal (accès à la valeur de retour) |
| `@AfterThrowing` | après une exception (accès à l'exception) |
| `@After` | après la méthode **dans tous les cas** (comme `finally`) |
| `@Around` | enveloppe la méthode ; c'est lui qui appelle `proceed()` |

### Lire le pointcut utilisé

```
execution(  *          tn.esprit.autoloc.Services.*  .*       (..)  )
          retour       package.classe (toutes)      méthode   paramètres
          quelconque                                (toutes)  (quelconques)
```

→ toute méthode de toute classe du package `Services`.

---

## 3. Fichiers modifiés et créés

### 3.1 `AutolocApplication.java` (modifié)

```java
@EnableScheduling
@EnableAspectJAutoProxy   // active Spring AOP (demande du cours)
@SpringBootApplication
public class AutolocApplication { ... }
```

Aucune dépendance ajoutée dans le `pom.xml` : comme le dit le cours, `aspectjweaver` arrive déjà avec `spring-boot-starter-data-jpa`.

### 3.2 `config/LoggingAspect.java` (créé) — TP01

```java
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    // @Before : avant chaque methode du package Services -> nom de la methode + valeurs des parametres
    @Before("execution(* tn.esprit.autoloc.Services.*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String name = joinPoint.getSignature().getName();
        log.info("In method : {} | parametres : {}", name, Arrays.toString(joinPoint.getArgs()));
    }

    // @After : apres chaque methode du package Services (succes ou exception, comme un finally)
    @After("execution(* tn.esprit.autoloc.Services.*.*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        String name = joinPoint.getSignature().getName();
        log.info("Out of method : {}", name);
    }
}
```

### 3.3 `config/PerformanceAspect.java` (créé) — TP02

```java
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private static final long SEUIL_LENT_MS = 1000;

    // @Around : enveloppe la methode -> chrono avant, proceed(), chrono apres
    @Around("execution(* tn.esprit.autoloc.Services.*.*(..))")
    public Object profile(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object obj = pjp.proceed();   // execute la vraie methode
        long elapsedTime = System.currentTimeMillis() - start;

        String name = pjp.getSignature().getName();
        if (elapsedTime > SEUIL_LENT_MS) {
            log.warn("Methode LENTE : {} a pris {} milliseconds (seuil {} ms)", name, elapsedTime, SEUIL_LENT_MS);
        } else {
            log.info("Method execution time : {} -> {} milliseconds.", name, elapsedTime);
        }
        return obj;   // on renvoie le resultat de la methode interceptee
    }
}
```

### 3.4 `config/ExceptionHandlingAspect.java` (créé) — TP03

```java
@Slf4j
@Aspect
@Component
public class ExceptionHandlingAspect {

    // @AfterThrowing : seulement si la methode leve une exception ; throwing = "ex" donne acces a l'exception
    @AfterThrowing(pointcut = "execution(* tn.esprit.autoloc.Services.*.*(..))", throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        String name = joinPoint.getSignature().getName();
        log.error("Exception dans la methode {} : {} - {}", name, ex.getClass().getSimpleName(), ex.getMessage());
    }
}
```

### Choix de conception

- **Pointcut sur tout le package `Services`** (demande du TP), et pas seulement sur `VehiculeServiceImpl` comme dans `AOP.pdf`.
- **`{}` de SLF4J** au lieu de la concaténation `"..." + name` : plus propre et recommandé par SonarQube.
- **`@AfterThrowing` ne remplace pas `GlobalExceptionHandler`** : l'aspect journalise, puis l'exception continue jusqu'au handler qui renvoie la réponse HTTP (ex. 404). Les deux sont complémentaires.
- **`@Around` renvoie `obj`** : sans ce `return`, le contrôleur recevrait `null`.
- **Aucune ligne du code métier n'a été modifiée** : c'est le but de l'AOP.

---

## 4. Test

Application lancée sur une base de test (1 agence, 3 véhicules ; base supprimée après le test), puis 3 appels API :

| Appel | Résultat HTTP |
|---|---|
| `GET /api/vehicules` | 200 |
| `GET /api/vehicules/recherche/marque?marque=Peugeot` | 200 |
| `GET /api/vehicules/99` | 404 « Vehicule introuvable avec l'identifiant 99 » |

Logs produits par les aspects :

```
09:47:56.608 INFO  In method : findAll | parametres : []
09:47:56.702 INFO  Method execution time : findAll -> 93 milliseconds.
09:47:56.702 INFO  Out of method : findAll
09:47:56.918 INFO  In method : findByMarque | parametres : [Peugeot]
09:47:56.970 INFO  Method execution time : findByMarque -> 51 milliseconds.
09:47:56.971 INFO  Out of method : findByMarque
09:47:57.049 INFO  In method : findById | parametres : [99]
09:47:57.061 INFO  Out of method : findById
09:47:57.062 ERROR Exception dans la methode findById : ResourceNotFoundException - Vehicule introuvable avec l'identifiant 99
```

### Ce qu'on a constaté

| Aspect | Observation | ✅ |
|---|---|---|
| `@Before` | nom + valeurs des paramètres (`[Peugeot]`, `[99]`) | ✅ |
| `@Around` | temps mesuré (93 ms, 51 ms), aucune méthode > 1000 ms ; le résultat arrive bien au client (200) | ✅ |
| `@After` | « Out of method » affiché **même quand `findById` échoue** (comportement `finally`) | ✅ |
| `@AfterThrowing` | méthode + type + message de l'exception ; le client reçoit toujours le 404 du `GlobalExceptionHandler` | ✅ |

**Remarques :**
- Pour `findById(99)`, il n'y a pas de ligne « Method execution time » : l'exception sort de `proceed()` avant le `log`. C'est normal avec le code du cours (on pourrait utiliser un `try/finally` pour la mesurer quand même).
- Les tâches du Scheduler appellent aussi les services : leurs appels apparaissent dans les logs avec le thread `[scheduling-1]`. Cela prouve que l'aspect s'applique à **tout** appel d'un bean service, pas seulement aux requêtes HTTP.

---

## 5. SonarQube

Analyse « Analyze All Project Files » (SonarQube for IDE, IntelliJ) sur tout le projet après l'ajout des aspects :

![SonarQube AOP](../captures/aop-sonar.jpg)

**Résultat : 0 issue, 0 Security Hotspot, 0 Taint Vulnerability.**

---

## 6. Questions possibles à l'oral

**Pourquoi l'AOP ?**
Pour sortir le code technique (logs, performance, exceptions) du code métier : on évite le *tangling* et le *scattering*, et ce code est écrit une seule fois.

**Comment Spring AOP fonctionne techniquement ?**
Par le design pattern **Proxy** : Spring injecte un objet proxy qui exécute l'advice puis appelle la vraie méthode. Le bytecode des classes n'est jamais modifié (weaving à l'exécution).

**Différence `@After` / `@AfterReturning` / `@AfterThrowing` ?**
`@After` s'exécute toujours (comme `finally`), `@AfterReturning` seulement en cas de succès, `@AfterThrowing` seulement en cas d'exception.

**Pourquoi `@Around` utilise `ProceedingJoinPoint` et non `JoinPoint` ?**
Parce qu'il doit appeler lui-même la méthode avec `proceed()`. Si on oublie `proceed()`, la méthode ne s'exécute pas ; si on oublie le `return`, le résultat est perdu.

**Pourquoi `throws Throwable` ?**
`proceed()` peut relancer n'importe quelle exception de la méthode interceptée ; l'aspect doit la laisser passer.

**Limite des appels internes ?**
Si une méthode d'un service appelle une autre méthode du **même** service (`this.methode()`), l'appel ne passe pas par le proxy : l'aspect n'est pas déclenché.

**Spring AOP ou AspectJ ?**
Spring AOP : beans Spring uniquement, méthodes uniquement, simple (90 % des cas). AspectJ : tout code Java, champs et constructeurs, mais tissage à la compilation ou au chargement, plus complexe.
