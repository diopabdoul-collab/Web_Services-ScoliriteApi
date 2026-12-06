# ScolariteApi — Gestion de la Scolarité (EPT)

API REST développée avec **Spring Boot** permettant la gestion des étudiants et l'initialisation automatique d'un jeu de données réaliste au démarrage selon le profil actif (`dev` ou `test`).

## Technologies utilisées

- **Java 25**
- **Spring Boot 4.2** (Web MVC, Spring Data JPA / Hibernate, Actuator)
- **MySQL** (base principale) & **H2** (base en mémoire pour les tests)
- **Lombok**
- **SpringDoc OpenAPI / Swagger UI**
- **Maven** (`./mvnw`)

## Fonctionnalités principales

- **API CRUD Étudiants** (`/etudiants`) : consultation de la liste, recherche par identifiant, ajout et modification.
- **Initialisation ordonnée au démarrage** (`CommandLineRunner` + `@Order` + `@Profile`) :
  1. Départements (`@Order(1)`)
  2. Filières (`@Order(2)`)
  3. Classes (`@Order(3)`)
  4. Étudiants (`@Order(4)`)
- **Génération aléatoire paramétrable d'étudiants** :
  - Répartition paramétrable par **variables d'environnement** (`NB_ETUDIANTS`, `TAUX_HOMME`, `TAUX_SENEGALAIS`).
  - Génération automatique du nom, prénom, genre, nationalité, adresse, téléphone.
  - Date de naissance générée pour un âge compris entre **22 et 35 ans**.
  - Adresse **email** académique normalisée et unique (`prenom.nom@ept.edu.sn`).
  - **Mot de passe** initial aléatoire de **5 caractères**.

## Configuration (Variables d'environnement)

Aucun mot de passe n'est stocké dans le code source. Avant de lancer l'application avec MySQL, définissez vos variables d'environnement (dans IntelliJ IDEA ou dans votre terminal) :

| Variable | Description | Valeur par défaut |
| :--- | :--- | :--- |
| `DB_NAME` | Nom de la base de données MySQL | `milia_scolarite` |
| `DB_USER` | Utilisateur MySQL | `root` |
| `DB_PASSWORD` (ou `DB_PWD`) | Mot de passe MySQL | *(vide)* |
| `SCOLARITE_RUN_ENV` | Profil d'exécution Spring (`dev`, `test`, `prod`) | `dev` |
| `SCOLARITE_DB_ENV` | Profil de base de données | `mysql` |
| `NB_ETUDIANTS` | Nombre d'étudiants à générer si la table est vide | `100` |
| `TAUX_HOMME` | Proportion d'hommes générés (entre `0.0` et `1.0`) | `0.45` |
| `TAUX_SENEGALAIS` | Proportion d'étudiants sénégalais (entre `0.0` et `1.0`) | `0.97` |

## Lancer le projet

### 1. Exécuter les tests automatisés (H2 en mémoire)
```powershell
.\mvnw.cmd test
```

### 2. Démarrer le serveur Spring Boot
Assurez-vous que la base MySQL `milia_scolarite` existe localement, puis lancez :
```powershell
.\mvnw.cmd spring-boot:run
```

## Endpoints principaux

Une fois l'application démarrée sur le port `8090` :

- **GET** `http://localhost:8090/etudiants` — Liste tous les étudiants
- **GET** `http://localhost:8090/etudiants/{id}` — Récupère un étudiant par son ID
- **POST** `http://localhost:8090/etudiants` — Ajoute un étudiant
- **PUT** `http://localhost:8090/etudiants/{id}` — Met à jour un étudiant
- **Swagger UI** : `http://localhost:8090/swagger-ui/index.html`

## Documentation détaillée

Pour une explication complète de l'architecture, de chaque dossier et de chaque fichier du projet, consultez :
- [docs/EXPLICATION_PROJET.md](docs/EXPLICATION_PROJET.md)
