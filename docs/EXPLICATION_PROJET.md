# Documentation Complète du Projet `ScolariteApi`

Ce document explique en détail l'ensemble du projet **ScolariteApi** (API REST Spring Boot de gestion de la scolarité à l'EPT), son architecture, le rôle de **chaque dossier** et de **chaque fichier/programme**, ainsi que la mise en œuvre des travaux dirigés du professeur (synchronisation avec son dépôt GitHub et réalisation des consignes du tableau).

---

## Table des matières

1. [Présentation générale et technologies](#1-présentation-générale-et-technologies)
2. [Architecture logicielle du projet](#2-architecture-logicielle-du-projet)
3. [Arborescence complète des dossiers et fichiers](#3-arborescence-complète-des-dossiers-et-fichiers)
4. [Explication détaillée de chaque dossier et fichier](#4-explication-détaillée-de-chaque-dossier-et-fichier)
   - [4.1 Fichiers à la racine du projet](#41-fichiers-à-la-racine-du-projet)
   - [4.2 Point d'entrée Spring Boot (`ScolariteApiApplication.java`)](#42-point-dentrée-spring-boot-scolariteapiapplicationjava)
   - [4.3 Dossier `entities/` (Modèle de données JPA)](#43-dossier-entities-modèle-de-données-jpa)
   - [4.4 Dossier `repositories/` (Accès à la base de données)](#44-dossier-repositories-accès-à-la-base-de-données)
   - [4.5 Dossier `services/` (Logique métier)](#45-dossier-services-logique-métier)
   - [4.6 Dossier `controller/` (API REST & Swagger)](#46-dossier-controller-api-rest--swagger)
   - [4.7 Dossier `init/` (Initialisation et génération automatique au démarrage)](#47-dossier-init-initialisation-et-génération-automatique-au-démarrage)
   - [4.8 Dossier `src/main/resources/` (Fichiers de configuration et profils)](#48-dossier-srcmainresources-fichiers-de-configuration-et-profils)
   - [4.9 Dossier `src/test/` (Tests automatisés)](#49-dossier-srctest-tests-automatisés)
5. [Détail des consignes du tableau et de leur implémentation](#5-détail-des-consignes-du-tableau-et-de-leur-implémentation)
6. [Comment configurer et lancer le projet](#6-comment-configurer-et-lancer-le-projet)

---

## 1. Présentation générale et technologies

**ScolariteApi** est une application backend **RESTful** développée avec **Spring Boot** permettant de gérer les étudiants d'un établissement d'enseignement supérieur (École Polytechnique de Thiès - EPT).

### Technologies principales utilisées
| Technologie | Version / Module | Rôle dans le projet |
| :--- | :--- | :--- |
| **Java** | JDK 25 | Langage de programmation principal |
| **Spring Boot** | `4.2.0` | Framework applicatif (configuration automatique, serveur Tomcat intégré) |
| **Spring Web MVC** | `spring-boot-starter-webmvc` | Création des contrôleurs REST (`@RestController`, `@GetMapping`, etc.) |
| **Spring Data JPA / Hibernate** | `spring-boot-starter-data-jpa` | Mapping Objet-Relationnel (ORM) entre les classes Java (`@Entity`) et les tables SQL |
| **MySQL Connector/J** | `mysql-connector-j` | Pilote JDBC pour se connecter à la base MySQL `milia_scolarite` |
| **H2 Database** | `com.h2database:h2` (scope `test`) | Base de données relationnelle en mémoire utilisée pendant les tests JUnit |
| **Lombok** | `org.projectlombok:lombok` | Génération automatique à la compilation des getters, setters, constructeurs et loggers (`@Getter`, `@Setter`, `@RequiredArgsConstructor`, `@Slf4j`) |
| **SpringDoc OpenAPI (Swagger)** | `3.2.0` | Génération automatique de la documentation interactive de l'API REST |
| **Spring Boot Actuator** | `spring-boot-starter-actuator` | Supervision de l'état de santé (`/actuator/health`) et métriques de l'application |
| **Maven** | Wrapper `./mvnw` | Gestionnaire de dépendances, compilation et exécution des tests |

---

## 2. Architecture logicielle du projet

L'application respecte l'**architecture classique en couches (Layered Architecture)** de Spring Boot :

```text
   Client HTTP (Navigateur / Postman / Swagger UI)
                        │
                        ▼  Requêtes HTTP (JSON) sur /etudiants
        ┌───────────────────────────────┐
        │   Controller (Couche Web)     │  EtudiantController.java
        └───────────────┬───────────────┘
                        │  Appels Java
                        ▼
        ┌───────────────────────────────┐
        │   Service (Couche Métier)     │  EtudiantService.java
        └───────────────┬───────────────┘
                        │  Opérations CRUD
                        ▼
        ┌───────────────────────────────┐
        │ Repository (Accès aux données)│  EtudiantRepository.java
        └───────────────┬───────────────┘
                        │  Requêtes SQL générées par Hibernate
                        ▼
        ┌───────────────────────────────┐
        │ Base de données (MySQL / H2)  │  Table `etudiant` (Entité Etudiant.java)
        └───────────────────────────────┘
```

En parallèle, au **démarrage du serveur**, Spring exécute automatiquement les classes implémentant l'interface `CommandLineRunner` situées dans le package `init/` selon un ordre précis défini par `@Order(...)` :

1. `Demarrage` (`@Order(Integer.MIN_VALUE)`) -> Toujours exécuté en tout premier.
2. `InitDepartement` (`@Order(1)`, profils `dev` et `test`) -> Initialise les départements.
3. `InitFiliere` (`@Order(2)`, profils `dev` et `test`) -> Initialise les filières.
4. `InitClasse` (`@Order(3)`, profils `dev` et `test`) -> Initialise les classes.
5. `InitEtudiant` (`@Order(4)`, profils `dev` et `test`) -> Génère automatiquement les étudiants si la table est vide.

---

## 3. Arborescence complète des dossiers et fichiers

```text
ScolariteApi/
├── .mvn/wrapper/                        # Configuration interne du Maven Wrapper
├── docs/                                # Documentation détaillée du projet
│   └── EXPLICATION_PROJET.md            # Ce guide explicatif complet
├── mvnw / mvnw.cmd                      # Scripts de lancement Maven (Linux/macOS et Windows)
├── pom.xml                              # Configuration Maven (dépendances, version Java, plugins)
└── src/
    ├── main/
    │   ├── java/sn/edu/ept/milia/ScolariteApi/
    │   │   ├── ScolariteApiApplication.java       # Classe principale (main) qui lance Spring Boot
    │   │   ├── controller/
    │   │   │   └── EtudiantController.java        # Points d'entrée REST (/etudiants)
    │   │   ├── entities/
    │   │   │   ├── Etudiant.java                  # Entité JPA représentant la table `etudiant`
    │   │   │   └── Genre.java                     # Énumération MASCULIN / FEMININ
    │   │   ├── init/
    │   │   │   ├── DataGenUtils.java              # Banques de noms, prénoms, villes, téléphones, alphabet MDP
    │   │   │   ├── Demarrage.java                 # Runner exécuté en tout premier au lancement
    │   │   │   ├── InitDepartement.java           # Runner d'initialisation des départements (@Order 1)
    │   │   │   ├── InitFiliere.java               # Runner d'initialisation des filières (@Order 2)
    │   │   │   ├── InitClasse.java                # Runner d'initialisation des classes (@Order 3)
    │   │   │   └── InitEtudiant.java              # Runner de génération aléatoire des étudiants (@Order 4)
    │   │   ├── repositories/
    │   │   │   └── EtudiantRepository.java        # Interface Spring Data JPA (requêtes SQL automatiques)
    │   │   └── services/
    │   │       └── EtudiantService.java           # Logique métier de lecture, création et mise à jour
    │   └── resources/
    │       ├── application.yaml                   # Configuration principale (MySQL, port 8090, profils, logs)
    │       ├── application-dev.yaml               # Configuration spécifique au profil `dev`
    │       ├── application-test.yaml              # Configuration spécifique au profil `test`
    │       ├── application-prod.yaml              # Configuration spécifique au profil `prod` (production)
    │       └── application.properties             # Fichier secondaire laissé vide (remplacé par YAML)
    └── test/
        ├── java/sn/edu/ept/milia/ScolariteApi/
        │   └── ScolariteApiApplicationTests.java  # Tests d'intégration JUnit 5 vérifiant l'API et les données
        └── resources/
            └── application-test.yaml              # Configuration H2 en mémoire pour l'exécution des tests
```

---

## 4. Explication détaillée de chaque dossier et fichier

### 4.1 Fichiers à la racine du projet

- **`pom.xml`** (*Project Object Model*) :
  Cœur de la configuration **Maven**. Il déclare :
  - Le parent `spring-boot-starter-parent` (`4.2.0`), qui gère les versions compatibles des bibliothèques.
  - Les coordonnées du projet : `groupId = sn.edu.ept.milia`, `artifactId = ScolariteApi`.
  - La version de Java (`<java.version>25</java.version>`).
  - Toutes les dépendances (`data-jpa`, `webmvc`, `actuator`, `springdoc-openapi`, `lombok`, `mysql-connector-j`, `h2` et les starters de test).
  - Le plugin de compilation configuré avec `annotationProcessorPaths` pour que **Lombok** génère le code avant la compilation.
- **`mvnw` et `mvnw.cmd`** :
  Permettent d'exécuter Maven (`.\mvnw.cmd test`, `.\mvnw.cmd spring-boot:run`) même si Maven n'est pas installé globalement sur l'ordinateur : ils téléchargent automatiquement la bonne version définie dans `.mvn/wrapper/maven-wrapper.properties`.

---

### 4.2 Point d'entrée Spring Boot (`ScolariteApiApplication.java`)

- **Chemin** : `src/main/java/sn/edu/ept/milia/ScolariteApi/ScolariteApiApplication.java`
- **Rôle** : Contient la méthode `public static void main(String[] args)`.
- **Annotation `@SpringBootApplication`** : Regroupe trois annotations essentielles :
  1. `@Configuration` : Permet de déclarer des beans de configuration.
  2. `@EnableAutoConfiguration` : Configure automatiquement JPA, Hibernate, Tomcat, DataSource selon les dépendances présentes dans `pom.xml`.
  3. `@ComponentScan` : Scanne tous les sous-packages (`controller`, `services`, `repositories`, `entities`, `init`) pour détecter et instancier automatiquement les composants Spring (`@Component`, `@Service`, `@RestController`, `@Repository`).

---

### 4.3 Dossier `entities/` (Modèle de données JPA)

Ce dossier contient les classes qui modélisent les tables de la base de données relationnelle.

#### 1. `Genre.java`
- **Rôle** : Une énumération Java (`enum`) définissant les valeurs autorisées pour le genre d'un étudiant : `MASCULIN` et `FEMININ`.

#### 2. `Etudiant.java`
- **Rôle** : Entité persistante mappée sur la table SQL `etudiant` par Hibernate.
- **Annotations clés** :
  - `@Entity` : Indique à JPA que cette classe correspond à une table en base de données.
  - `@Getter` / `@Setter` (Lombok) : Génère automatiquement tous les `getXxx()` et `setXxx()`.
  - `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` : Clé primaire auto-incrémentée (`AUTO_INCREMENT` sous MySQL).
  - `@Enumerated(EnumType.STRING)` sur `genre` : Stocke la chaîne `"MASCULIN"` ou `"FEMININ"` dans la colonne SQL (beaucoup plus lisible et sûr que `0` ou `1`).
  - `@Schema(...)` (Swagger/OpenAPI) : Documente chaque champ avec une description et un exemple dans l'interface Swagger UI.
- **Attributs de l'étudiant** :
  - `id` (`Integer`) : Identifiant unique.
  - `nom` (`String`), `prenom` (`String`) : Identité de l'étudiant.
  - `adresse` (`String`), `telephone` (`String`) : Coordonnées.
  - `genre` (`Genre`) : `MASCULIN` ou `FEMININ`.
  - `dateNaissance` (`LocalDate`) : Date de naissance (générée pour un âge entre 22 et 35 ans).
  - `dateModification` (`LocalDateTime`) : Horodatage de création ou de dernière modification.
  - `isSenegalais` (`Boolean`) : `true` si l'étudiant est sénégalais, `false` s'il est étranger.
  - `email` (`String`) : Adresse email académique générée (ex. `mamadou.diop@ept.edu.sn`).
  - `motDePasse` (`String`) : Mot de passe initial généré de **5 caractères**.
  - `toString()` : Redéfinition utilisée pour afficher proprement les informations d'un étudiant dans les journaux (`log.info(...)`).

---

### 4.4 Dossier `repositories/` (Accès à la base de données)

#### `EtudiantRepository.java`
- **Rôle** : Interface héritant de `JpaRepository<Etudiant, Integer>` (`Etudiant` = type de l'entité, `Integer` = type de la clé primaire `id`).
- **Fonctionnement magique de Spring Data JPA** : Aucune implémentation SQL n'est nécessaire ! Au démarrage, Spring génère dynamiquement une classe concrète fournissant directement :
  - `findAll()` -> `SELECT * FROM etudiant`
  - `findById(id)` -> `SELECT * FROM etudiant WHERE id = ?`
  - `save(etudiant)` -> `INSERT INTO etudiant ...` ou `UPDATE etudiant ...`
  - `count()` -> `SELECT COUNT(*) FROM etudiant`
  - `deleteById(id)` -> `DELETE FROM etudiant WHERE id = ?`

---

### 4.5 Dossier `services/` (Logique métier)

#### `EtudiantService.java`
- **Rôle** : Contient les règles métier intermédiaires entre le contrôleur HTTP et la base de données.
- **Annotations** :
  - `@Service` : Déclare un composant métier géré par le conteneur Spring.
  - `@RequiredArgsConstructor` (Lombok) : Génère un constructeur injectant automatiquement `private final EtudiantRepository etudiantRepository;` (injection par constructeur recommandée par Spring).
- **Méthodes** :
  - `getAllEtudiants()` : Récupère la liste complète des étudiants.
  - `findById(Integer id)` : Recherche un étudiant et renvoie un `Optional<Etudiant>` pour éviter les `NullPointerException`.
  - `ajouterEtudiant(Etudiant etudiant)` : Enregistre un nouvel étudiant en base.
  - `updateEtudiant(Integer id, Etudiant etudiant)` : Vérifie d'abord si l'étudiant existe en base, met à jour ses champs (`nom`, `prenom`, `adresse`, `telephone`, `genre`, `dateNaissance`, `isSenegalais`, `email`, `motDePasse`), actualise automatiquement `dateModification` à `LocalDateTime.now()`, puis sauvegarde. *(Les méthodes `create` et `update` plus simples du professeur sont également conservées en commentaire pour référence.)*

---

### 4.6 Dossier `controller/` (API REST & Swagger)

#### `EtudiantController.java`
- **Rôle** : Expose les fonctionnalités de `EtudiantService` sous forme d'endpoints HTTP JSON accessibles sur le chemin de base `/etudiants`.
- **Annotations** :
  - `@RestController` : Combine `@Controller` et `@ResponseBody` (toutes les valeurs retournées sont automatiquement sérialisées en JSON par Jackson).
  - `@RequestMapping("/etudiants")` : Préfixe commun à toutes les routes de cette classe.
  - `@Operation(...)` : Enrichit la documentation Swagger UI de chaque endpoint.
- **Routes exposées** :
  | Méthode HTTP | URL | Méthode Java | Description |
  | :--- | :--- | :--- | :--- |
  | `GET` | `/etudiants` | `getAll()` | Retourne la liste JSON de tous les étudiants |
  | `GET` | `/etudiants/{id}` | `getById(id)` | Retourne l'étudiant correspondant à `{id}` (ou vide/`null` s'il n'existe pas) |
  | `POST` | `/etudiants` | `ajouter(etudiant)` | Crée un nouvel étudiant à partir du corps JSON (`@RequestBody`) |
  | `PUT` | `/etudiants/{id}` | `update(id, etudiant)` | Modifie l'étudiant `{id}` avec les nouvelles données JSON |

---

### 4.7 Dossier `init/` (Initialisation et génération automatique au démarrage)

Ce package regroupe les classes utilitaires et les beans `CommandLineRunner` exécutés automatiquement par Spring Boot dès que le contexte applicatif est prêt.

#### 1. `Demarrage.java`
- Annoté `@Order(Integer.MIN_VALUE)` (soit `-2147483648`, la plus petite valeur entière possible en Java).
- Sans annotation `@Profile`, il s'exécute **dans tous les environnements** (`dev`, `test`, `prod`) et **avant tous les autres runners**, affichant le message de démarrage du serveur.

#### 2. `InitDepartement.java` (`@Order(1)`), `InitFiliere.java` (`@Order(2)`), `InitClasse.java` (`@Order(3)`)
- Annotés `@Profile({"dev", "test"})` : Ils ne s'exécutent **que** lorsque le profil `dev` ou `test` est actif (jamais en production `prod` pour ne pas polluer les vraies données).
- L'ordre logique respecte les dépendances métier d'une école :
  1. **Département** (`@Order(1)`)
  2. **Filière** (`@Order(2)`)
  3. **Classe** (`@Order(3)`)
  4. **Étudiant** (`@Order(4)`)

#### 3. `DataGenUtils.java`
- Classe utilitaire contenant des constantes (`public static final String[]`) servant de banque de données réalistes pour la génération aléatoire :
  - **Données Sénégalaises** : `PRENOMS_FEMININS` (`PRENOMS_F_SN`), `PRENOMS_MASCULINS` (`PRENOMS_H_SN`), `NOMS_FAMILLE` (`NOMS_SN`), `VILLES_SN`, `PREFIXES_TEL_SN`.
  - **Données Africaines (hors Sénégal)** : `NOMS_AFR`, `PRENOMS_F_AFR`, `PRENOMS_H_AFR` (couvrant l'Afrique de l'Ouest, Centrale, de l'Est, Australe et du Nord), `VILLES_AFR`, `INDICATIFS_AFR`.
  - **Sécurité** : `CARACTERES_MDP` (lettres majuscules, minuscules et chiffres pour composer les mots de passe aléatoires).

#### 4. `InitEtudiant.java`
- Annoté `@Slf4j` (journalisation), `@Order(4)`, `@Profile({"dev", "test"})`, `@RequiredArgsConstructor`, `@Component`.
- **Fonctionnement au démarrage (`run`)** :
  1. Compte le nombre d'étudiants déjà présents en base (`etudiantRepository.count()`).
  2. Si la table est vide (`nbEtudiants == 0`), boucle `nbEtudiantsToCreate` fois pour générer et sauvegarder des étudiants aléatoires réalistes.
  3. Si des étudiants existent déjà, n'écrase rien et affiche un avertissement (`log.warn`).

---

### 4.8 Dossier `src/main/resources/` (Fichiers de configuration et profils)

- **`application.yaml`** : Configuration globale chargée par défaut :
  - Connexion MySQL paramétrée par variables d'environnement avec valeurs par défaut sécurisées (`DB_NAME`, `DB_USER`, `DB_PASSWORD` / `DB_PWD`).
  - `ddl-auto: create` : Hibernate recrée les tables au lancement selon la structure de `Etudiant.java`.
  - Activation dynamique des profils via `${SCOLARITE_RUN_ENV:dev}` et `${SCOLARITE_DB_ENV:mysql}`.
  - Port HTTP du serveur fixé à `8090`.
  - Paramètres `tests.nbEtudiants`, `tests.tauxHomme` et `tests.tauxSenegalais` branchés sur les variables d'environnement.
  - Niveau de log `trace` sur le package `sn.edu.ept` afin de voir tous les messages `log.debug`, `log.info` et `log.warn`.
- **`application-dev.yaml`** : Surcharge les propriétés lorsque le profil `dev` est actif (paramètres de génération et informations du responsable de scolarité).
- **`application-test.yaml`** : Paramètres spécifiques au profil `test`.
- **`application-prod.yaml`** : Réservé à la future configuration de production (où `InitEtudiant` ne s'exécutera pas).

---

### 4.9 Dossier `src/test/` (Tests automatisés)

- **`src/test/resources/application-test.yaml`** :
  Remplace MySQL par une base **H2 en mémoire** (`jdbc:h2:mem:scolarite`) pendant l'exécution de `mvnw test`. Ainsi, les tests sont rapides, autonomes et ne modifient jamais votre base MySQL locale.
- **`ScolariteApiApplicationTests.java`** :
  Classe de test d'intégration (`@SpringBootTest`, `@ActiveProfiles("test")`) qui vérifie :
  1. Le bon démarrage du contexte Spring (`contextLoads`).
  2. La génération automatique de l'`id` lors d'une sauvegarde JPA (`generatesAnIdWhenAnEtudiantIsSaved`).
  3. La recherche par identifiant dans `EtudiantService` (`findsAnEtudiantById`).
  4. La conformité complète des étudiants générés par `InitEtudiant` (`initializesStudentsFromDataGenUtils`) : effectif attendu, présence de tous les champs, cohérence prénom/genre, âge compris entre **22 et 35 ans**, validité de l'**email** `@ept.edu.sn`, et longueur exacte de **5 caractères** du **mot de passe**.
  5. Le bon fonctionnement de `EtudiantController` (`controllerReturnsInitializedEtudiants`, `controllerReturnsNullWhenEtudiantDoesNotExist`).

---

## 5. Détail des consignes du tableau et de leur implémentation

Voici comment chaque consigne écrite au tableau par le professeur a été implémentée :

### A. Variables d'environnement (`nbEtudiants`, `tauxHomme`, `tauxSenegalais`)
Dans `application.yaml` et `application-dev.yaml`, chaque valeur lit désormais une variable d'environnement système (tout en acceptant l'écriture en `MAJUSCULES` ou en `camelCase` et en fournissant une valeur par défaut si aucune variable n'est définie) :

```yaml
tests:
  nbEtudiants: ${NB_ETUDIANTS:${nbEtudiants:100}}
  tauxHomme: ${TAUX_HOMME:${tauxHomme:0.45}}
  tauxSenegalais: ${TAUX_SENEGALAIS:${tauxSenegalais:0.97}}
```

Puis dans `InitEtudiant.java`, ces trois paramètres sont injectés par Spring via `@Value` :
```java
@Value("${tests.nbEtudiants}")
private Integer nbEtudiantsToCreate;

@Value("${tests.tauxHomme}")
private Double tauxHomme;

@Value("${tests.tauxSenegalais}")
private Double tauxSenegalais;
```

### B. Générer la date de naissance entre 22 et 35 ans
La méthode `generateDateNaissance(22, 35)` dans `InitEtudiant.java` calcule :
- `dateMin = LocalDate.now().minusYears(35)` (date de naissance la plus ancienne -> 35 ans)
- `dateMax = LocalDate.now().minusYears(22)` (date de naissance la plus récente -> 22 ans)
Puis tire au sort un jour exact (`toEpochDay()`) entre `dateMin` et `dateMax` inclus avec `ThreadLocalRandom`. Tout étudiant généré a ainsi un âge garanti entre **22 et 35 ans**.

### C. Générer l'adresse email
La méthode `generateEmail(prenom, nom)` :
1. Supprime tous les accents (`Normalizer.Form.NFD` : `é -> e`, `ï -> i`, `â -> a`, etc.).
2. Convertit en minuscules et remplace les espaces ou apostrophes par des points (ex. `"Ndèye Fatou"` + `"Cissé"` -> `ndeye.fatou.cisse@ept.edu.sn`).
3. Vérifie l'unicité grâce à un `Set<String> emailsGeneres` : si deux étudiants portent exactement le même prénom et nom, le second reçoit automatiquement `prenom.nom2@ept.edu.sn`, `prenom.nom3@ept.edu.sn`, etc.

### D. Générer un mot de passe de 5 caractères
La méthode `generateMotDePasse(5)` tire aléatoirement **5 caractères** dans `DataGenUtils.CARACTERES_MDP` (`A-Z`, `a-z`, `0-9`) et affecte le résultat au champ `motDePasse` de l'entité `Etudiant`.

---

## 6. Comment configurer et lancer le projet

### Option 1 : Depuis IntelliJ IDEA
Dans **Run > Edit Configurations... > ScolariteApiApplication > Environment variables**, vous pouvez définir vos variables d'environnement (séparées par `;`) :

```text
DB_USER=root;DB_PASSWORD=votre_mot_de_passe;NB_ETUDIANTS=150;TAUX_HOMME=0.55;TAUX_SENEGALAIS=0.90;SCOLARITE_RUN_ENV=dev;SCOLARITE_DB_ENV=mysql
```
*(Si vous ne renseignez que `DB_USER` et `DB_PASSWORD`, le projet démarrera quand même sans erreur avec les valeurs par défaut : `100` étudiants, `0.45` d'hommes et `0.97` de Sénégalais).*

### Option 2 : En ligne de commande PowerShell
```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "votre_mot_de_passe"
$env:NB_ETUDIANTS = "120"
$env:TAUX_HOMME = "0.50"
$env:TAUX_SENEGALAIS = "0.95"
.\mvnw.cmd spring-boot:run
```

### Option 3 : Exécuter les tests automatisés (sans MySQL requis)
```powershell
.\mvnw.cmd test
```

### Consulter l'API et Swagger UI une fois le serveur démarré
- **Liste JSON des étudiants** : `http://localhost:8090/etudiants`
- **Interface interactive Swagger UI** : `http://localhost:8090/swagger-ui/index.html`
- **État de santé Actuator** : `http://localhost:8090/actuator/health`
