# Chapitre 14 — Comment ouvrir et utiliser chaque outil qualité

Ce document explique, pas à pas, comment lancer chaque programme utilisé dans le chapitre « Mesure de qualité » sur le projet AutoLoc. Les captures de chaque étape se trouvent dans `captures/qualite/` et dans le PDF « Qualité AutoLoc – étapes avec captures ».

| Outil | Sert à mesurer | Où il se trouve |
|---|---|---|
| XAMPP (MySQL) | – (base de données nécessaire à l'application) | `C:\xampp\xampp-control.exe` |
| IntelliJ IDEA | – (ouvrir et lancer le projet) | Menu Démarrer → IntelliJ IDEA |
| JaCoCo (Maven) | Couverture des tests | Plugin dans `pom.xml`, lancé par `mvn clean test` |
| Apache JMeter 5.6.3 | Performance (temps de réponse sous charge) | `C:\Users\sadekk\Documents\apache-jmeter-5.6.3\bin\jmeter.bat` |
| Swagger (springdoc) | Documentation de l'API | Navigateur, application démarrée |
| SonarQube for IDE | Bugs, code smells, complexité, duplication | Plugin dans IntelliJ (onglet du bas) |

---

## 1. Démarrer MySQL avec XAMPP

1. Ouvrir **XAMPP Control Panel** (`C:\xampp\xampp-control.exe`).
2. Cliquer sur **Start** sur la ligne **MySQL**. Le module devient vert et le port **3306** s'affiche.
3. Inutile de créer la base : `createDatabaseIfNotExist=true` dans `application.properties` crée `autoloc_db` au premier démarrage.

## 2. Ouvrir le projet dans IntelliJ IDEA

1. Ouvrir **IntelliJ IDEA** → **File → Open** → choisir le dossier `Chapitre 2\Autoloc`.
2. Attendre la fin de l'indexation et du téléchargement Maven (barre de progression en bas à droite).
3. Lancer l'application : en haut à droite, choisir **AutolocApplication**, puis cliquer sur ▶ (Run).
4. Le démarrage est terminé quand la console affiche `Tomcat started on port 8080 (http) with context path '/api'`.

## 3. JaCoCo — couverture des tests

**Étape 1 — plugin (déjà fait) :** `jacoco-maven-plugin` 0.8.13 est déclaré dans `pom.xml`, section `<plugins>`, avec les goals `prepare-agent` et `report`.

**Étape 2 — lancer les tests**, au choix :
- dans un terminal (PowerShell ou cmd) ouvert dans le dossier du projet :
  ```
  mvn clean test
  ```
  (ou `.\mvnw.cmd clean test` si Maven n'est pas installé) ;
- ou dans IntelliJ : panneau **Maven** (à droite) → **Lifecycle** → double-clic sur `clean`, puis sur `test`.

Résultat attendu : `Tests run: 81, Failures: 0, Errors: 0`, puis `BUILD SUCCESS`.

**Étape 3 — ouvrir le rapport :** `target/site/jacoco/index.html`. Dans IntelliJ : clic droit sur le fichier → **Open In → Browser**. Ou double-clic sur le fichier dans l'Explorateur Windows.

**Lecture du rapport :**
- La colonne **Cov.** donne le pourcentage de couverture.
- En cliquant sur un package puis sur une classe, on voit le code en couleur :
  - **vert** : ligne exécutée par les tests ;
  - **rouge** : ligne jamais exécutée ;
  - **jaune** : condition dont une seule branche est testée.

> L'application n'a pas besoin d'être démarrée pour les tests : les repositories sont simulés avec Mockito.

## 4. Apache JMeter — test de performance

**Avant le test :** démarrer MySQL (§1) et l'application AutoLoc (§2, port 8080).

1. Ouvrir JMeter : double-clic sur `C:\Users\sadekk\Documents\apache-jmeter-5.6.3\bin\jmeter.bat`. Une fenêtre console s'ouvre d'abord, puis la fenêtre « Apache JMeter (5.6.3) ». Il ne faut pas fermer la console.
2. **Option A, ouvrir le plan prêt :** **File → Open** → `Autoloc\jmeter\autoloc-cours.jmx`. Il est configuré avec 10 utilisateurs, une montée de 1 s, GET `http://localhost:8080/api/vehicules`, un Summary Report et un View Results Tree.
3. **Option B, le construire comme dans le cours :**
   1. Clic droit sur **Test Plan → Add → Threads (Users) → Thread Group**.
   2. Number of Threads = **10**, Ramp-up period = **1**, Loop Count = **1**.
   3. Clic droit sur **Thread Group → Add → Sampler → HTTP Request**.
   4. Protocol `http`, Server `localhost`, Port `8080`, méthode `GET`, Path `/api/vehicules`.
   5. Clic droit sur **Thread Group → Add → Listener → Summary Report** (et **View Results Tree**).
4. Cliquer sur ▶ (**Start**, bouton vert). JMeter demande d'enregistrer le plan : répondre **Yes** et choisir un nom `.jmx`.
5. Cliquer sur **Summary Report**. La colonne **Average** donne le temps moyen de réponse en ms, et **Error %** le taux d'erreur.
6. Avant un nouveau test : bouton **Clear All** (balai avec engrenage) pour vider les résultats, puis passer **Number of Threads** à **10000**.

> JMeter affiche lui-même dans sa console : « Don't use GUI mode for load testing ». Pour une vraie charge, il faut le lancer en ligne de commande :
> ```
> C:\Users\sadekk\Documents\apache-jmeter-5.6.3\bin\jmeter.bat -n -t jmeter\autoloc-charge.jmx -Jutilisateurs=1000 -Jmontee=10 -Jboucles=5 -l resultats.jtl -e -o rapport
> ```
> puis ouvrir `rapport\index.html`.

## 5. Swagger — documentation de l'API

1. Démarrer l'application (§2).
2. Ouvrir dans le navigateur : **http://localhost:8080/api/swagger-ui/index.html**
   (le cours écrit `http://localhost:9090/swagger-ui/index.html`, mais AutoLoc utilise le port 8080 et le context-path `/api`).
3. Chaque groupe (Agences, Véhicules, …) correspond à un `@Tag`, et chaque ligne à un `@Operation`. Le bouton **Try it out** permet d'appeler la route.

## 6. SonarQube for IDE — analyse de la qualité du code

1. Dans IntelliJ, cliquer sur l'onglet **SonarQube for IDE** en bas, ou sur son icône dans la barre de gauche.
2. Pour analyser tout le projet : cliquer sur l'icône **Analyze All Project Files** (dossier) dans la barre verticale du panneau, puis confirmer.
3. Le résultat s'ouvre dans un onglet **Report – date**. Cliquer sur un problème affiche la règle et l'explication à droite.
4. Pour agrandir le panneau : menu **⋮ → Resize → Maximize Tool Window** (et **Restore Tool Window Size** pour revenir).

---

## Résultats obtenus (11/12/2026)

| Outil | Résultat |
|---|---|
| JaCoCo | 81 tests, 0 échec. Services : 100 % des instructions et 91 % des branches. Total du projet : 43 % |
| JMeter, 10 utilisateurs (GUI) | Average **97 ms**, 0 % d'erreurs |
| JMeter, 10 000 utilisateurs (GUI) | Average **4 061 ms**, **74,66 %** d'erreurs (connexions refusées : Tomcat saturé) |
| JMeter, 1 000 utilisateurs (ligne de commande) | Average 1 386 ms, 2,58 % d'erreurs |
| SonarQube for IDE | 1 problème trouvé (règle S5778 dans un test), corrigé → **0 issue** |
| Swagger | Toutes les routes sont documentées (`@Tag`, `@Operation`, `@ApiResponse`) ; aucune route modifiée dans ce chapitre |
