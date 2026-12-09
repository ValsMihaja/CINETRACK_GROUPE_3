# GEMINI.md — Règles et Mémoire Partagée du Projet CineTrack V2

> **Contexte :** Application Backoffice Desktop **CineTrack V2** pour le **Cinéma Le Lumière** (prestataire **DevCore**, BTS SIO SLAM — Groupe 3).  
> **Stack technique :** Java 21, JavaFX 21.0.2 (FXML + CSS), Maven (`mvn javafx:run` / `mvn test`), JDBC PostgreSQL (`42.7.3`), jBCrypt (`0.4`), JUnit 5 (`5.10.2`).  
> **Base de données cible :** PostgreSQL `jdbc:postgresql://localhost:5432/cinetrack_groupe3` (10 tables métier, triggers et procédures stockées).

---

## 1. RÈGLES STRICTES POUR L'IA (OBLIGATOIRE)

- **Protection du code existant :** Ne **jamais** réécrire, supprimer ou refactoriser les fichiers et contrôleurs existants listés dans la section **« 3. CODE VERROUILLÉ (DÉJÀ IMPLÉMENTÉ) »**, sauf si l'utilisateur te donne une autorisation explicite sur un fichier précis.
- **Architecture MVC stricte :** Respecter impérativement l'architecture en couches du projet (JavaFX, Maven, PostgreSQL) et la séparation des packages :
  - `controller` : uniquement la logique UI JavaFX (`@FXML`), récupération/affichage des données ;
  - `service` : couche métier recevant l'interface DAO par injection de dépendances dans le constructeur ;
  - `dao` / `impl` : interfaces `*Dao` dans `dao/` et implémentations JDBC PostgreSQL `*DaoImpl` dans le package externe `impl/` par requêtes préparées (`PreparedStatement`) ;
  - `model` : entités métier POJO alignées sur les 8 tables PostgreSQL ;
  - `database` : gestionnaire de connexion JDBC centralisé (`DatabaseConnection`).
- **Base de données & Identifiants protégés :** Ne **jamais** modifier les identifiants de connexion dans `DatabaseConnection.java` ni les scripts SQL déjà validés (`sql/*.sql`) sans demande explicite de l'utilisateur.
- **Lancement & Tests :** Utiliser `mvn javafx:run` (ou `mvn clean javafx:run`) pour exécuter l'application JavaFX et `mvn test` pour exécuter les tests unitaires JUnit 5 (ne pas lancer `main.Main` directement sans `--module-path`).

---

## 2. AUTOMATISATION DE LA MÉMOIRE D'ÉQUIPE (À EXÉCUTER SANS DEMANDER)

- **Mise à jour systématique :** À chaque fois que tu termines d'implémenter une fonctionnalité, de créer un fichier ou de corriger un bug, tu **DOIS** automatiquement ajouter une ligne datée dans la section **« 4. JOURNAL DES MODIFICATIONS DE L'ÉQUIPE »** de ce fichier `GEMINI.md` en précisant :
  1. les fichiers créés ou modifiés ;
  2. ce qui a été fait ;
  3. les éventuels points d'attention pour les autres développeurs.
- **Rappel GitHub en fin de réponse :** Rappelle brièvement à l'utilisateur à la fin de ta réponse que le fichier `GEMINI.md` a été mis à jour et qu'il doit le **commit/push** avec son code.

---

## 3. CODE VERROUILLÉ (DÉJÀ IMPLÉMENTÉ)

### 3.1 Configuration, Documentation & Point d'entrée (`racine`, `main/`, `database/`)
| Élément | Rôle actuel |
| :--- | :--- |
| `pom.xml` | Configuration Maven Java 21 : dépendances `javafx-controls` et `javafx-fxml` (`21.0.2`), driver `postgresql` (`42.7.3`), `jbcrypt` (`0.4`), `junit-jupiter` (`5.10.2`), plugins `maven-compiler-plugin` (`3.13.0`) et `javafx-maven-plugin` (`0.0.8`, `mainClass=main.Main`). |
| `README.md` | Documentation d'architecture MVC, comptes de test BCrypt, schéma 10 tables et commandes (`mvn javafx:run`, `mvn test`). |
| `docs/Conception_Etape1_CineTrackV2.md` | Dossier de conception Étape 1 (récapitulatif des diagrammes UML, MLD initial, scripts SQL et jeu de données). |
| `docs/Cahier_Recette_et_Livraison_CineTrackV2.md` | Cahier de recette final (16/16 tests JUnit 5), scénario de démonstration soutenance et checklist des livrables. |
| `src/main/java/main/Main.java` | Point d'entrée JavaFX (`Application`) : ouvre `login-view.fxml` et applique `/css/style.css`. |
| `src/main/java/database/DatabaseConnection.java` | Gestionnaire centralisé JDBC PostgreSQL (`jdbc:postgresql://localhost:5432/cinetrack_groupe3`) avec `getConnection()` et `testConnection()`. |

### 3.2 Couche Controller (`src/main/java/controller/`) & Exceptions (`src/main/java/exception/`)
| Contrôleur | Vue associée & Rôle actuel |
| :--- | :--- |
| `LoginControleur.java` | Contrôle `login-view.fxml` : authentification BCrypt et ouverture de `main-view.fxml`. |
| `MainControleur.java` | Contrôle `main-view.fxml` : navigation (`films`, `salles`, `seances`, `billetterie`, `avis`, `clients`, `tarifs`, `statistiques`, `administration` réservée `ADMIN`), affichage session et déconnexion. |
| `FilmControleur.java` | Contrôle `films-view.fxml` : CRUD films, recherche multicritère, validation et gestion des exceptions. |
| `SalleControleur.java` | Contrôle `salles-view.fxml` : CRUD salles, recherche multicritère, validation et gestion des exceptions. |
| `SeanceControleur.java` | Contrôle `seances-view.fxml` : planning des séances, recherche par date/salle/film, CRUD avec contrôle des rôles et affichage des conflits horaires. |
| `BilletterieControleur.java` | Contrôle `billetterie-view.fxml` : réservation avec plan de salle interactif (choix des sièges), calcul tarifaire, billet et annulation. |
| `AvisControleur.java` | Contrôle `avis-view.fxml` : consultation filtrée par film, ajout d'avis/note et suppression ADMIN. |
| `ClientControleur.java` | Contrôle `clients-view.fxml` : CRUD clients, recherche par nom/prénom/email/téléphone, validation et suppression ADMIN. |
| `TarifControleur.java` | Contrôle `tarifs-view.fxml` : consultation et modification des tarifs (`MANAGER`/`ADMIN`) avec statut actif/inactif. |
| `StatistiqueControleur.java` | Contrôle `statistiques-view.fxml` : KPIs, films les plus réservés, taux d'occupation, CA jour/mois et exports CSV/PDF. |
| `AdministrationControleur.java` | Contrôle `administration-view.fxml` (`ADMIN`) : gestion des comptes utilisateurs (création BCrypt, blocage/déblocage) et consultation filtrée des logs de sécurité. |
| `exception/*.java` | Hiérarchie d'exceptions métier : `CineTrackException`, `ValidationException`, `EntiteIntrouvableException`, `AuthentificationException`, `PlaceIndisponibleException`. |

### 3.3 Couche Service (`src/main/java/service/`)
| Service | Rôle actuel |
| :--- | :--- |
| `SessionUtilisateur.java` | Gère l'utilisateur connecté en session et le rôle courant (`estAdmin()`, `estManagerOuPlus()`, `deconnecter()`). |
| `AuthentificationService.java` | Reçoit `UtilisateurDao` par constructeur : connexion BCrypt, blocage après 3 échecs et journalisation. |
| `FilmService.java` | Reçoit `FilmDao` par constructeur : lecture, recherche multicritère, CRUD avec validation, contrôle `MANAGER`/`ADMIN` (ajout/modif) et `ADMIN` (suppression). |
| `SalleService.java` | Reçoit `SalleDao` par constructeur : lecture, recherche multicritère, CRUD avec validation/unicité, contrôle `MANAGER`/`ADMIN` (ajout/modif) et `ADMIN` (suppression). |
| `SeanceService.java` | Reçoit `SeanceDao`, `FilmDao`, `SalleDao` par constructeur : lecture, recherche par date/salle/film, CRUD avec validation, détection des conflits horaires et contrôle `MANAGER`/`ADMIN` (ajout/modif) et `ADMIN` (suppression). |
| `ReservationService.java` | Reçoit `ReservationDao` par constructeur : plan de salle, vérification des sièges libres, calcul tarifaire, réservation et annulation. |
| `AvisService.java` | Reçoit `AvisDao` par constructeur : lecture par film, ajout avec validation note `[0..10]` et suppression ADMIN. |
| `ClientService.java` | Reçoit `ClientDao` par constructeur : lecture, recherche, CRUD avec validation/unicité email et suppression ADMIN. |
| `TarifService.java` | Reçoit `TarifDao` par constructeur : lecture, liste des tarifs actifs (`listerTarifsActifs`) et modification réservée `MANAGER`/`ADMIN`. |
| `AdministrationService.java` | Reçoit `UtilisateurDao` et `LogSecuriteDao` par constructeur : gestion des comptes (BCrypt, blocage/déblocage) et consultation des logs réservée `ADMIN`. |
| `StatistiqueService.java` | Reçoit `StatistiqueDao` par constructeur : films les plus réservés, taux d'occupation, CA jour/mois et calculs KPIs. |
| `ExportService.java` | Génère les rapports statistiques en CSV (UTF-8 Excel) et PDF 1.4 natif. |

### 3.4 Couche Modèle (`src/main/java/model/`)
| Modèle | Table PostgreSQL & Rôle actuel |
| :--- | :--- |
| `Utilisateur.java` | Entité POJO table `utilisateurs`. |
| `Film.java` | Entité POJO table `films`. |
| `Salle.java` | Entité POJO table `salles`. |
| `Seance.java` | Entité POJO table `seances`. |
| `Client.java` | Entité POJO table `clients`. |
| `Tarif.java` | Entité POJO table `tarifs` (avec `getPrixTexte()`, `getActifTexte()` et `calculerMontant()`). |
| `Reservation.java` | Entité POJO table `reservations` (incluant `placesChoisies` et récapitulatif billet). |
| `PlaceReservee.java` | Entité POJO table `places_reservees` (sièges réservés par séance). |
| `Avis.java` | Entité POJO table `avis` (notes et commentaires clients sur les films). |
| `LogSecurite.java` | Entité POJO table `logs_securite`. |
| `StatFilm.java` | Modèle statistique des films les plus réservés (places vendues, CA, note). |
| `StatOccupation.java` | Modèle statistique du taux d'occupation par salle et par séance. |
| `StatChiffreAffaires.java` | Modèle statistique du chiffre d'affaires par jour ou par mois. |

### 3.5 Couche DAO (`src/main/java/dao/` & `src/main/java/impl/`)
| Interface DAO (`dao/`) | Implémentation JDBC (`impl/`) | Rôle actuel |
| :--- | :--- | :--- |
| `UtilisateurDao` | `UtilisateurDaoImpl` | Lecture, création, blocage/déblocage, suppression et appel `sp_enregistrer_tentative_connexion`. |
| `FilmDao` | `FilmDaoImpl` | Lecture, recherche multicritère, genres distincts et CRUD JDBC sur `films`. |
| `SalleDao` | `SalleDaoImpl` | Lecture, recherche multicritère, unicité nom et CRUD JDBC sur `salles`. |
| `SeanceDao` | `SeanceDaoImpl` | Lecture, recherche par date/salle/film, détection des conflits horaires (`existeConflit`) et CRUD JDBC sur `seances` avec jointures `films` et `salles`. |
| `ReservationDao` | `ReservationDaoImpl` | Lecture réservations, places occupées (`places_reservees`), création (`sp_creer_reservation`) et annulation (`sp_annuler_reservation`). |
| `AvisDao` | `AvisDaoImpl` | Lecture globale / par film, insertion et suppression sur `avis`. |
| `ClientDao` | `ClientDaoImpl` | Lecture, recherche, unicité email (`findByEmail`) et CRUD JDBC sur `clients`. |
| `TarifDao` | `TarifDaoImpl` | Lecture globale / actifs (`findActifs`), recherche par ID et mise à jour JDBC sur `tarifs`. |
| `LogSecuriteDao` | `LogSecuriteDaoImpl` | Lecture, filtrage par action/mot-clé et insertion JDBC dans `logs_securite`. |
| `StatistiqueDao` | `StatistiqueDaoImpl` | Requêtes JDBC statistiques : films les plus réservés, taux d'occupation, CA par jour et par mois. |

### 3.6 Ressources Vues FXML & CSS (`src/main/resources/`)
| Fichier | Rôle actuel |
| :--- | :--- |
| `view/login-view.fxml` | Écran minimaliste de connexion. |
| `view/main-view.fxml` | Fenêtre principale avec menu latéral, session utilisateur et conteneur central. |
| `view/films-view.fxml` | Vue CRUD + recherche multicritère des films. |
| `view/salles-view.fxml` | Vue CRUD + recherche multicritère des salles. |
| `view/seances-view.fxml` | Vue planning des séances : recherche (date, salle, film) et formulaire CRUD. |
| `view/billetterie-view.fxml` | Vue de billetterie avec plan de salle interactif pour le choix des places. |
| `view/avis-view.fxml` | Vue de consultation et saisie des avis clients. |
| `view/clients-view.fxml` | Vue CRUD + recherche des clients. |
| `view/tarifs-view.fxml` | Vue consultation et modification des tarifs. |
| `view/statistiques-view.fxml` | Vue tableau de bord statistiques, filtres période et exports CSV/PDF. |
| `view/administration-view.fxml` | Vue `ADMIN` de gestion des comptes utilisateurs et consultation du journal de sécurité. |
| `css/style.css` | Feuille de style sobre et minimaliste (cartes, formulaires, boutons, sièges). |

### 3.7 Base de Données SQL (`sql/`) & Tests (`src/test/`)
| Fichier | Rôle actuel |
| :--- | :--- |
| `sql/v2_create_tables.sql` | Script DDL PostgreSQL créant les 10 tables métier (`utilisateurs`, `salles`, `films`, `seances`, `clients`, `tarifs`, `reservations`, `logs_securite`, `avis`, `places_reservees`) et leurs index. |
| `sql/v2_triggers_procedures.sql` | Déclencheurs (`trg_verif_conflit_seance`, `trg_maj_places_reservation`, `trg_historique_tarifs`, `trg_log_suppression_film`, `trg_log_suppression_salle`, `trg_maj_note_film`) et procédures stockées (`sp_creer_reservation`, `sp_annuler_reservation`, `sp_enregistrer_tentative_connexion`). |
| `sql/v2_insert_data.sql` | Jeu de données de test initial (vrais hash BCrypt, réservations avec sièges, avis clients). |
| `sql/v2_requetes_statistiques.sql` | Requêtes SQL d'exploitation et de statistiques. |
| `sql/v2_script_complet_pgadmin.sql` | Script tout-en-un consolidé pour exécution directe dans pgAdmin 4. |
| `src/test/java/service/CineTrackArchitectureTest.java` | Tests JUnit 5 validant la connexion PostgreSQL (`cinetrack_groupe3`), l'injection de dépendances par constructeur et la lecture MVC via les 5 services. |
| `src/test/java/service/CineTrackMetierTest.java` | Tests JUnit 5 validant l'authentification BCrypt, le CRUD + recherche + exceptions Films/Salles/Séances/Clients, la gestion des Tarifs, le choix des places / annulation, la validation des avis, l'administration/logs et les statistiques/exports. |
| `src/test/java/service/CineTrackValidationFinaleTest.java` | Suite de recette finale JUnit 5 (conflits séances même salle/autre salle, blocage réel 3 échecs + déblocage, cohérence exacte CA/taux d'occupation avec PostgreSQL, scénario complet bout-en-bout). |

---

## 4. JOURNAL DES MODIFICATIONS DE L'ÉQUIPE

- **2026-12-09 — Gestion de l'état des salles (`DISPONIBLE` / `EN_MAINTENANCE`) et interdiction de programmer une séance en salle en maintenance :**
  - **Fichiers créés / modifiés :**
    - `sql/v2_migration_etat_salle.sql` *(créé et exécuté sur `cinetrack_groupe3`)* : ajout de la colonne `salles.etat` (`VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE' CHECK (etat IN ('DISPONIBLE', 'EN_MAINTENANCE'))`) et mise à jour de `fn_verifier_conflit_seance()` pour rejeter `INSERT` ou modification d'horaire/salle sur une salle `EN_MAINTENANCE` tout en autorisant les mises à jour de `places_dispo` (réservations/annulations).
    - `src/main/java/model/Salle.java` : constantes `ETAT_DISPONIBLE` / `ETAT_EN_MAINTENANCE`, attribut `etat` (par défaut `DISPONIBLE`), constructeurs rétrocompatibles + surcharges 4/5 paramètres, `estEnMaintenance()`, `estDisponible()`, `getEtatTexte()` et mention `" - En maintenance"` dans `toString()`.
    - `src/main/java/dao/SalleDao.java` et `src/main/java/impl/SalleDaoImpl.java` : lecture/persistance de `etat` dans tous les `SELECT`/`INSERT`/`UPDATE` + méthode `updateEtat(int idSalle, String etat)`.
    - `src/main/java/service/SalleService.java` : validation/normalisation de `etat` + méthode `modifierEtatSalle(int idSalle, String nouvelEtat, Utilisateur utilisateur)` réservée à `MANAGER`/`ADMIN` (`AuthentificationException` pour `CAISSIER`).
    - `src/main/java/service/SeanceService.java` : rejet dans `validerEtPreparerSeance()` (`ValidationException`) et traduction défensive du message trigger PostgreSQL `"Salle en maintenance"` lors de l'ajout/modification d'une séance.
    - `src/main/resources/view/salles-view.fxml` et `src/main/java/controller/SalleControleur.java` : ajout de la colonne `État`, de la liste déroulante `cbEtat` (`Disponible` / `En maintenance`) et du bouton rapide `onBasculerEtat` (`Passer en maintenance` / `Passer en disponible`).
    - `src/test/java/service/CineTrackMetierTest.java` : ajout du test `testEtatSalleMaintenanceEtBlocageSeance()` (droits RBAC, validation état, bascule en maintenance, rejet création de séance puis autorisation après retour à `DISPONIBLE`).
  - **Vérification :** migration SQL appliquée sur `cinetrack_groupe3` (`4` salles existantes à `DISPONIBLE`, `18` séances inchangées) ; `mvn test` passé avec succès (**17/17 tests passés** : `2/2` dans `CineTrackArchitectureTest`, `11/11` dans `CineTrackMetierTest` et `4/4` dans `CineTrackValidationFinaleTest`, 0 échec, 0 erreur).
  - **Points d'attention :** tous les blocs ajoutés sont repérés par un commentaire `// Ajout : ...` (ou `<!-- Ajout : ... -->` / `-- Ajout : ...`) pour faciliter la relecture à l'oral ; le script `sql/v2_migration_etat_salle.sql` est isolé des scripts initiaux afin de respecter la règle sur `sql/*.sql`.

- **2026-12-09 — Correction des 3 diagrammes de séquence dans `diagramme vpp/CineTrackV2_Code_Actuel.vpp` :**
  - **Fichier corrigé :** `diagramme vpp/CineTrackV2_Code_Actuel.vpp` (anciens `.vpp` intacts).
  - **Ce qui a été corrigé :** passage des barres `Activation` en coordonnées absolues (`act_x = tll_x + 91`, `act_y >= 120`, `PARENT_ID = NULL`, sans `_parent`), ajout de `toActivationDataId` sur les messages d'appel, correction des extrémités `_points` distinctes et positionnement vertical (`y >= 30`), ajout des propriétés `InteractionDiagram` (`autoExtendActivations=F`, `showMessagesOperationSignature=T`, `showStereotypes=T`, `shapePresentationOption=0`, `initializeDiagramForCreate=T`, `displayLifeLinesAsRobustnessAnalysisIcon=0`), suppression du cache `vpdiagramshapes`/`diagramPreviewData` pour forcer le recalcul, et mise à jour des libellés (`[estPassee]` / `[estPassee + conflits]`).
  - **Vérification :** `PRAGMA integrity_check = ok`, `PRAGMA foreign_key_check` vide, `0` définition déséquilibrée, `0` ID invalide (`!= 16` car.), `0` référence cassée, `0` forme invalide sur les 3 diagrammes de séquence (`5_Sequence`: `11` activations / `14` messages ; `6_Sequence`: `8` activations / `11` messages ; `7_Sequence`: `9` activations / `12` messages).
  - **Points d'attention :** fermer Visual Paradigm **sans enregistrer** l'ancienne version ouverte en mémoire, puis rouvrir `diagramme vpp/CineTrackV2_Code_Actuel.vpp`.

- **2026-12-09 — Contrôle des séances passées (programmation, réservation et filtrage billetterie) :**
  - **Fichiers modifiés :**
    - `src/main/java/model/Seance.java` : ajout de la méthode `estPassee()` vérifiant `LocalDateTime.of(dateSeance, heure).isBefore(LocalDateTime.now())`.
    - `src/main/java/service/SeanceService.java` : blocage de la création/modification d'une séance à une date ou heure passée dans `validerEtPreparerSeance()` (`ValidationException`) et ajout de `listerSeancesAVenir()`.
    - `src/main/java/service/ReservationService.java` : blocage de la réservation sur une séance déjà passée dans `reserverPlaces()`.
    - `src/main/java/controller/BilletterieControleur.java` : utilisation de `listerSeancesAVenir()` dans `cbSeance` et affichage de `"Aucune séance à venir."` si la liste est vide (l'onglet `Séances` conserve tout l'historique).
    - `src/test/java/service/CineTrackMetierTest.java` : ajout des assertions de rejet sur séance passée (programmation et réservation) et utilisation de dates futures dynamiques dans les tests.
  - **Base PostgreSQL (`cinetrack_groupe3`) :** insertion de 4 séances futures de démonstration (`2026-12-15`, `2026-12-18`, `2027-01-15`) sans modifier les scripts `sql/*.sql` ni `DatabaseConnection.java`.
  - **Vérification :** `mvn test` exécuté avec succès (**16/16 tests passés** : `2/2` dans `CineTrackArchitectureTest`, `10/10` dans `CineTrackMetierTest` et `4/4` dans `CineTrackValidationFinaleTest`, 0 échec, 0 erreur) et 18 séances propres en base.
  - **Points d'attention :** tous les blocs ajoutés sont repérés par un commentaire `// Ajout : ...` (ou `// Vérifie si ...` dans `Seance.java`).

- **2026-12-09 — Correction du rendu Visual Paradigm de `diagramme vpp/CineTrackV2_Code_Actuel.vpp` :**
  - **Fichier corrigé :** `diagramme vpp/CineTrackV2_Code_Actuel.vpp` (anciens `.vpp` intacts).
  - **Ce qui a été corrigé :** fermeture correcte des blocs internes (`ModelView`, `Attribute`, `Operation`, `Activation`), remplacement de `Child` par `ContainedDiagramElements` sur le cadre `System` dans `1_UseCase_CineTrackV2` (pour afficher les 24 cas d'utilisation au-dessus du système avec leurs libellés), ajout du stéréotype natif `UseCase`, et normalisation à 16 caractères des `MessageEnd` + liaison `messageEnds` dans les diagrammes de séquence.
  - **Vérification :** `0` définition déséquilibrée (`Unbalanced braces/parens: 0`), `0` ID invalide (`!= 16` car.), `0` référence cassée, `24` cas d'utilisation dans `System.ContainedDiagramElements`, `0` chevauchement, `0` traversée de boîte, `PRAGMA integrity_check = ok`, `PRAGMA foreign_key_check` vide.
  - **Points d'attention :** fermer Visual Paradigm **sans enregistrer** l'ancienne version ouverte en mémoire, puis rouvrir `diagramme vpp/CineTrackV2_Code_Actuel.vpp`.

- **2026-12-08 — Création d'un nouveau fichier Visual Paradigm fidèle au code réel (`diagramme vpp/CineTrackV2_Code_Actuel.vpp`) :**
  - **Fichier créé :**
    - `diagramme vpp/CineTrackV2_Code_Actuel.vpp` (sans modifier ni supprimer les anciens `.vpp` existants) contenant **7 diagrammes UML** fidèles au code actuel :
      1. `1_UseCase_CineTrackV2` (`Caissier`, `Manager`, `Administrateur`, 24 cas d'utilisation incluant choix des sièges, avis, statistiques/exports CSV & PDF, gestion comptes BCrypt et logs de sécurité) ;
      2. `2_Classes_Entites_BDD` (les **10 entités POJO** correspondant aux 10 tables PostgreSQL, dont `Avis` et `PlaceReservee`, et les 11 associations) ;
      3. `3_Architecture_MVC_Couches` (`MainControleur`, `SessionUtilisateur`, les 10 modules complets `*Controleur -> *Service -> *Dao <<Interface>> <- *DaoImpl -> DatabaseConnection` et `ExportService`) ;
      4. `4_Exceptions_et_Modeles_Stats` (`CineTrackException` et ses 4 sous-classes + `StatFilm`, `StatOccupation`, `StatChiffreAffaires`) ;
      5. `5_Sequence_ReserverPlaces_Billet`, `6_Sequence_GererSeances_Conflits`, `7_Sequence_SAuthentifier_Securite` (avec les noms réels de vues FXML, contrôleurs, services, DAO et procédures stockées PostgreSQL).
  - **Vérification :** intégrité SQLite (`PRAGMA integrity_check = ok`, `PRAGMA foreign_key_check` vide, `0` référence cassée, `0` chevauchement de formes et `0` traversée de boîte sur l'ensemble des 7 diagrammes).
  - **Points d'attention :** ouvrir `diagramme vpp/CineTrackV2_Code_Actuel.vpp` dans Visual Paradigm pour présenter ou exporter les diagrammes mis à jour lors de la soutenance, et penser à fermer Visual Paradigm avant de commit/push.

- **2026-12-08 — Recette complète (6 axes du planning) & Livrables de livraison finale :**
  - **Fichiers créés / modifiés :**
    - `src/test/java/service/CineTrackValidationFinaleTest.java` : ajout de 4 tests de validation générale couvrant les chevauchements de séances (même salle bloquée vs salle différente autorisée), le blocage réel après 3 tentatives échouées + déblocage ADMIN, la vérification exacte de la cohérence du chiffre d'affaires et du taux d'occupation avec les données réelles PostgreSQL, et un scénario complet bout-en-bout reliant tous les modules (Film → Salle → Séance → Client → Billetterie → Avis/Trigger → Stats → Exports CSV/PDF → Annulation).
    - `docs/Cahier_Recette_et_Livraison_CineTrackV2.md` : cahier de recette complet aligné sur les 7 jalons, scénario de démonstration prêt pour la soutenance et checklist des livrables.
    - `README.md` : mise à jour de l'arborescence finale du projet (modules Administration, Statistiques/Exports, documentation et tests).
  - **Vérification :** `mvn clean test` exécuté avec succès (**16/16 tests passés** : `2/2` dans `CineTrackArchitectureTest`, `10/10` dans `CineTrackMetierTest` et `4/4` dans `CineTrackValidationFinaleTest`, 0 échec, 0 erreur).
  - **Points d'attention :** tous les tests nettoient automatiquement leurs données dans un bloc `finally` afin de laisser la base `cinetrack_groupe3` intacte pour la démonstration.

- **2026-12-04 — Finalisation du projet (Étapes 6, 7 et 8 : Administration/Logs, Statistiques/Exports CSV & PDF et Validation générale) :**
  - **Fichiers créés / modifiés :**
    - **Étape 6 (Cybersécurité & Administration) :** création de `dao/LogSecuriteDao.java`, `impl/LogSecuriteDaoImpl.java`, `service/AdministrationService.java`, `controller/AdministrationControleur.java`, `view/administration-view.fxml` ; enrichissement de `dao/UtilisateurDao.java` et `impl/UtilisateurDaoImpl.java` (`findAll`, `findById`, `insert`, `debloquer`, `bloquer`, `delete`). Gestion des comptes (création avec hachage BCrypt, blocage/déblocage) et consultation filtrée de `logs_securite` réservées à `ADMIN`.
    - **Étape 7 (Statistiques & Exports) :** création de `model/StatFilm.java`, `model/StatOccupation.java`, `model/StatChiffreAffaires.java`, `dao/StatistiqueDao.java`, `impl/StatistiqueDaoImpl.java`, `service/StatistiqueService.java`, `service/ExportService.java`, `controller/StatistiqueControleur.java`, `view/statistiques-view.fxml`. Affichage des KPIs, films les plus réservés & notes, taux d'occupation par séance, CA par jour/mois et exports CSV (UTF-8 Excel) et PDF 1.4 natif (sans dépendance Maven supplémentaire).
    - **Navigation & Style :** mise à jour de `view/main-view.fxml`, `controller/MainControleur.java` (menu `Statistiques` et menu `Administration` masqué si non `ADMIN`) et `css/style.css` (`.kpi-value`).
    - **Étape 8 (Validation générale & Tests) :** mise à jour de `src/test/java/service/CineTrackArchitectureTest.java` et ajout de `testAdministrationUtilisateursEtLogsSecurite()` et `testStatistiquesEtExportsCsvPdf()` dans `src/test/java/service/CineTrackMetierTest.java`.
  - **Vérification :** `mvn clean test` exécuté avec succès (**12/12 tests passés** : `2/2` dans `CineTrackArchitectureTest` et `10/10` dans `CineTrackMetierTest`, 0 échec, 0 erreur).
  - **Points d'attention :** l'onglet `Administration` n'est affiché et autorisé que pour le rôle `ADMIN` ; l'export PDF utilise du PDF 1.4 natif avec police Courier `WinAnsiEncoding` (zéro dépendance supplémentaire dans `pom.xml`).

- **2026-12-01 — Étape 5 : Gestion des clients (CRUD + recherche) et des tarifs (modification + actif/inactif) :**
  - **Fichiers modifiés :**
    - `src/main/java/dao/ClientDao.java`, `src/main/java/impl/ClientDaoImpl.java`, `src/main/java/service/ClientService.java` : ajout de `findById`, `findByEmail`, `rechercher`, `insert` (`RETURNING id_client`), `update` et `delete` en `PreparedStatement`, validations (nom, prénom, format/unicité email, blocage suppression si réservations existantes `SQLState 23503`), ajout/modification pour tout utilisateur connecté et suppression réservée à `ADMIN`.
    - `src/main/resources/view/clients-view.fxml` et `src/main/java/controller/ClientControleur.java` : ajout de la barre de recherche et du formulaire CRUD client (bouton `Supprimer` masqué si non `ADMIN`).
    - `src/main/java/model/Tarif.java`, `src/main/java/dao/TarifDao.java`, `src/main/java/impl/TarifDaoImpl.java`, `src/main/java/service/TarifService.java` : ajout de `findActifs`, `findById`, `update` (déclenchant le trigger SQL `trg_historique_tarifs` dans `logs_securite`) et contrôle `MANAGER`/`ADMIN` dans `modifierTarif`.
    - `src/main/resources/view/tarifs-view.fxml` et `src/main/java/controller/TarifControleur.java` : ajout de la colonne `Statut` et du formulaire de modification (masqué pour `CAISSIER`).
    - `src/main/java/service/ReservationService.java` et `src/main/java/controller/BilletterieControleur.java` : filtrage des tarifs actifs dans `cbTarif` et refus de réservation sur tarif inactif (complétant les fonctionnalités billetterie déjà en place : places, billets uniques, calcul tarifaire, `sp_creer_reservation`, `sp_annuler_reservation`, trigger `trg_maj_places_reservation`).
    - `src/test/java/service/CineTrackMetierTest.java` : ajout de `testClientCrudRechercheEtDroits()` et `testTarifModificationCalculEtDroits()`.
  - **Vérification :** `mvn clean test` exécuté après les modifications (`10/10` tests passés : `2/2` dans `CineTrackArchitectureTest` et `8/8` dans `CineTrackMetierTest`, 0 échec, 0 erreur).
  - **Points d'attention :** un `CAISSIER` peut créer/modifier/rechercher des clients mais seul `ADMIN` peut en supprimer ; la modification des tarifs est réservée à `MANAGER`/`ADMIN` et journalisée automatiquement dans `logs_securite` par `trg_historique_tarifs`.

- **2026-12-01 — Étape 4 : Gestion et programmation des séances (CRUD, planning, recherche et détection des conflits) :**
  - **Fichiers modifiés :**
    - `src/main/java/dao/SeanceDao.java` et `src/main/java/impl/SeanceDaoImpl.java` : ajout de `findById`, `rechercher(date, idSalle, idFilm)`, `existeConflit(idSalle, dateSeance, heureDebut, dureeMinutes, idSeanceExclue)`, `insert` (`RETURNING id_seance`), `update` et `delete` en `PreparedStatement`.
    - `src/main/java/service/SeanceService.java` : ajout de `rechercherSeances`, `ajouterSeance`, `modifierSeance` et `supprimerSeance` avec validation des données, initialisation automatique des places selon la capacité de la salle, détection des conflits d'horaires (applicative + interception du trigger `trg_verif_conflit_seance`) et contrôle des droits (`MANAGER`/`ADMIN` pour ajout/modification, `ADMIN` seul pour suppression).
    - `src/main/resources/view/seances-view.fxml` et `src/main/java/controller/SeanceControleur.java` : ajout du planning chronologique, des filtres de recherche (date, salle, film) et de la fiche séance CRUD (masquée pour `CAISSIER`, bouton `Supprimer` masqué pour `MANAGER`), sur le même modèle simple que `Films` et `Salles`.
    - `src/test/java/service/CineTrackMetierTest.java` : ajout de `testSeanceValidationRechercheCrudConflitsEtDroits()`.
  - **Vérification :** `mvn clean test` exécuté après les modifications (`8/8` tests passés : `2/2` dans `CineTrackArchitectureTest` et `6/6` dans `CineTrackMetierTest`, 0 échec, 0 erreur).
  - **Points d'attention :** un `CAISSIER` consulte et filtre le planning des séances sans accéder aux boutons d'édition ; un `MANAGER` peut ajouter/modifier une séance mais seul `ADMIN` peut la supprimer ; les chevauchements d'horaires dans une même salle sont bloqués à la fois dans `SeanceService` et par le trigger PostgreSQL `trg_verif_conflit_seance`.

- **2026-11-24 — Contrôle strict des droits par rôle (`CAISSIER` / `MANAGER` / `ADMIN`) sur Films, Salles et Avis :**
  - **Fichiers modifiés :**
    - `src/main/java/service/SessionUtilisateur.java`, `FilmService.java`, `SalleService.java` : ajout de `estManagerOuPlus()`, contrôle `MANAGER`/`ADMIN` sur `ajouterFilm`, `modifierFilm`, `ajouterSalle`, `modifierSalle` (et maintien de `ADMIN` seul sur suppression).
    - `src/main/resources/view/films-view.fxml`, `salles-view.fxml`, `avis-view.fxml` et `src/main/java/controller/FilmControleur.java`, `SalleControleur.java`, `AvisControleur.java` : masquage du formulaire CRUD complet pour `CAISSIER` sur Films/Salles (consultation + recherche uniquement) et masquage du bouton `Supprimer` pour `MANAGER` et `CAISSIER` sur Films, Salles et Avis.
    - `src/test/java/service/CineTrackMetierTest.java` et `GEMINI.md` : tests des droits `CAISSIER`, `MANAGER`, `ADMIN` mis à jour.
  - **Vérification :** `mvn test-compile test` (`7/7` tests JUnit 5 passés, 0 échec, 0 erreur).
  - **Points d'attention :** un `CAISSIER` ne voit plus les boutons d'édition Films/Salles ; un `MANAGER` peut ajouter/modifier mais pas supprimer ; seul `ADMIN` dispose de tous les droits (y compris suppression).

- **2026-11-24 — Étape 3 (CRUD Films & Salles, Recherche multicritère, Exceptions) + Table `avis` + Page Login + Choix des places (10 tables max) :**
  - **Fichiers créés / modifiés :**
    - `pom.xml` : ajout de `org.mindrot:jbcrypt:0.4`.
    - `sql/v2_create_tables.sql`, `sql/v2_triggers_procedures.sql`, `sql/v2_insert_data.sql`, `sql/v2_script_complet_pgadmin.sql` : passage à **10 tables** exactement (`avis` et `places_reservees` ajoutées, colonne `places_choisies` sur `reservations`, trigger `trg_maj_note_film`, libération des places dans `trg_maj_places_reservation`, paramètre `p_places` dans `sp_creer_reservation`, vrais hash BCrypt pour `admin`/`manager1`/`caissier1`..`caissier3`, avis de démonstration). Base `cinetrack_groupe3` réinitialisée avec succès.
    - `src/main/java/exception/*.java` : `CineTrackException`, `ValidationException`, `EntiteIntrouvableException`, `AuthentificationException`, `PlaceIndisponibleException`.
    - `src/main/java/model/` : création de `Avis.java` et `PlaceReservee.java`, ajout de `placesChoisies` dans `Reservation.java`.
    - `src/main/java/dao/` & `impl/` : ajout de `UtilisateurDao`/`UtilisateurDaoImpl`, `ReservationDao`/`ReservationDaoImpl`, `AvisDao`/`AvisDaoImpl`, et enrichissement de `FilmDao`/`FilmDaoImpl` et `SalleDao`/`SalleDaoImpl` (CRUD + recherche multicritère en `PreparedStatement`).
    - `src/main/java/service/` : ajout de `SessionUtilisateur`, `AuthentificationService`, `ReservationService`, `AvisService`, et enrichissement de `FilmService` et `SalleService` (validations, contrôle rôle `ADMIN` sur suppression).
    - `src/main/java/controller/` & `src/main/resources/view/` + `css/style.css` + `main/Main.java` : ajout de la page de connexion (`login-view.fxml` / `LoginControleur`), mise à jour de `MainControleur` (`Déconnexion`, menus `Billetterie` et `Avis`), formulaires CRUD + recherche multicritère dans `films-view.fxml`/`FilmControleur` et `salles-view.fxml`/`SalleControleur`, plan de salle interactif pour choisir les places dans `billetterie-view.fxml`/`BilletterieControleur`, et gestion des avis dans `avis-view.fxml`/`AvisControleur`.
    - `src/test/java/service/CineTrackMetierTest.java`, `README.md` et `GEMINI.md` : tests unitaires et documentation mis à jour.
  - **Vérification :** `mvn test` exécuté après les dernières modifications (`7/7` tests passés : `CineTrackArchitectureTest` + `CineTrackMetierTest`, 0 échec, 0 erreur) et base `cinetrack_groupe3` vérifiée à 10 tables.
  - **Points d'attention :** identifiants de test : `admin` / `admin123`, `manager1` / `manager123`, `caissier1` / `caissier123` (`caissier3` est volontairement bloqué) ; penser à exécuter `sql/v2_script_complet_pgadmin.sql` sur tout autre poste pour avoir les 10 tables (`avis` + `places_reservees`) et les vrais hash BCrypt.

- **2026-11-17 — Recentrage strict sur l'Étape 2 uniquement (Interface JavaFX + Architecture MVC + Injection + PostgreSQL) :**
  - **Fichiers créés / modifiés / supprimés :**
    - Suppression des fonctionnalités des étapes ultérieures (CRUDs Étapes 3-5, Authentification/Cybersécurité Étape 6, Statistiques/Exports Étape 7, `exceptions/`, `TestArchitectureMVC.java`) pour ne garder que le périmètre de l'Étape 2.
    - Mise en place d'une base MVC simple et lisible : `main-view.fxml` (`MainControleur`) + 5 vues de consultation (`films-view.fxml`, `salles-view.fxml`, `seances-view.fxml`, `clients-view.fxml`, `tarifs-view.fxml`) avec leurs contrôleurs dédiés (`*Controleur`), services avec injection de dépendance par constructeur (`*Service(XxxDao)`), interfaces `dao/*Dao.java` et implémentations JDBC `impl/*DaoImpl.java` (`findAll()`) connectées à `cinetrack_groupe3`.
    - Mise à jour de `CineTrackArchitectureTest.java`, `README.md` et `style.css`.
  - **Vérification :** `mvn clean test` (tests Étape 2 exécutés sur `cinetrack_groupe3`).
  - **Points d'attention :** les CRUDs, validations/exceptions, billetterie, authentification et statistiques seront ajoutés progressivement lors des Étapes 3 à 7.

- **2026-11-17 — Découpage clair 1 contrôleur / 1 vue par écran & suppression du badge BDD sur le login :**
  - **Fichiers créés / modifiés :**
    - Suppression de `lblEtatBdd` (« Base PostgreSQL connectée ») dans `view/login-view.fxml` et `AuthentificationControleur.java`, ainsi que de l'affichage console de connexion BDD au démarrage dans `Main.java`.
    - Découpage en contrôleurs et vues simples et séparés (sans `TabPane` ni `Map<String, Object>` ni lambdas dans les tableaux) : `BilletterieControleur` (`billetterie-view.fxml`), `ClientControleur` (`clients-view.fxml`), `SeanceControleur` (`seances-view.fxml`), `FilmControleur` (`films-view.fxml`), `SalleControleur` (`salles-view.fxml`), `TarifControleur` (`tarifs-view.fxml`), `StatistiqueControleur` (`statistiques-view.fxml`) et `AdministrationControleur` (`administration-view.fxml`). Suppression de `ProgrammationControleur.java` et `programmation-view.fxml`.
    - Séparation de `StatistiqueDao` / `StatistiqueDaoImpl` (avec modèles `StatFilm` et `StatOccupation`) et de `LogSecuriteDao` / `LogSecuriteDaoImpl`, et utilisation de `PropertyValueFactory` dans tous les tableaux.
  - **Vérification :** `mvn clean test` (4/4 tests JUnit 5 passés, 0 échec) et `main.TestArchitectureMVC` exécuté avec succès sur `cinetrack_groupe3`.
  - **Points d'attention :** chaque écran possède désormais son propre fichier `.fxml` dans `src/main/resources/view/` et son propre contrôleur dans `src/main/java/controller/`.

- **2026-11-17 — Simplification niveau L2 BTS SIO, package `impl/` externe, vues minimalistes & BDD `cinetrack_groupe3` :**
  - **Fichiers créés / modifiés :**
    - Suppression de `IDAO.java`, `I*DAO.java`, `dao/impl/*`, `IExportService.java` et `main/AppContext.java`.
    - Création des 8 interfaces DAO sans préfixe `I` ni `extends IDAO<T>` dans `src/main/java/dao/` (`ClientDao.java`, `FilmDao.java`, `SalleDao.java`, `SeanceDao.java`, `TarifDao.java`, `ReservationDao.java`, `UtilisateurDao.java`, `LogSecuriteDao.java`) et déplacement des 8 implémentations JDBC dans le package externe `src/main/java/impl/` (`*DaoImpl.java`).
    - Simplification de `DatabaseConnection.java` vers `jdbc:postgresql://localhost:5432/cinetrack_groupe3`, et création + initialisation de la base PostgreSQL `cinetrack_groupe3` avec `sql/v2_script_complet_pgadmin.sql` (8 tables, triggers, 3 procédures stockées, données de test).
    - Simplification de `ExportService.java`, `AuthentificationService.java`, `BilletterieService.java`, `ProgrammationService.java`, `StatistiqueEtSauvegardeService.java`, des 5 contrôleurs (`controller/*.java`), de `Main.java`, `TestArchitectureMVC.java`, `CineTrackArchitectureTest.java` et `README.md` (instanciation directe des services/DAO sans `AppContext` ni `var`).
    - Refonte minimaliste de `src/main/resources/css/style.css` et des 5 vues FXML (`src/main/resources/view/*.fxml`) ; suppression des boutons de remplissage démo et des identifiants sur `login-view.fxml`.
  - **Vérification :** `mvn clean test` (4/4 tests JUnit 5 passés, 0 échec) et `main.TestArchitectureMVC` exécuté avec succès sur `cinetrack_groupe3` ; diagrammes `.vpp` non modifiés.
  - **Points d'attention :** lancer l'application avec `mvn javafx:run` ; les vues FXML se trouvent dans `src/main/resources/view/` et la base cible est désormais `cinetrack_groupe3` sur `localhost:5432`.

- **2026-11-16 — Initialisation du projet & de `GEMINI.md` :** État initial complet de CineTrack V2 consolidé et vérifié : architecture MVC Java 21 / JavaFX 21.0.2 / Maven / PostgreSQL implémentée (`5` contrôleurs, `5` fichiers service, `9` interfaces DAO, `8` implémentations JDBC, `8` modèles, `5` exceptions métier, `AppContext`, `Main`, `TestArchitectureMVC`, `5` vues FXML + `style.css`, `5` scripts SQL, tests JUnit 5 `CineTrackArchitectureTest`), diagrammes UML Visual Paradigm (`diagramme vpp/CineTrackV2_Complet.vpp` et `diagrammes/CineTrackV2_Complet.vpp`) réparés (boîtes englobantes, points acteurs et centrage des libellés sur 98 connecteurs), et création de `GEMINI.md` comme mémoire partagée d'équipe. **Points d'attention :** lancer l'application avec `mvn javafx:run` (et non `Run` direct sur `Main.java` sans `--module-path`) ; s'assurer que PostgreSQL tourne sur `localhost:5432` avec la base `projetcinetrackv2` initialisée ; vérifier le chemin `pg_dump.exe` (`PostgreSQL\18`) dans `StatistiqueEtSauvegardeService` selon le poste de développement.
- **2026-11-17 — Correction de la nouvelle version des diagrammes `.vpp` (108 connecteurs) :** Suite au remplacement de `diagramme vpp/CineTrackV2_Complet.vpp` et `diagrammes/CineTrackV2_Complet.vpp` par la version `958 Ko` (avec `S'authentifier` unifié et 14 associations acteurs), correction de `Caissier` (`x=50`), recalcul des points d'ancrage sur les bords des formes dans `1_UseCase_CineTrackV2`, et recalcul des boîtes englobantes (`x`, `y`, `width`, `height`) + centrage `_captionUIModel` sur l'ensemble des **108 connecteurs** des 6 diagrammes (`box_err=0`, `bound_err=0`, SHA-256 `d95ffca14d5c5736`) ; nettoyage des verrous/autosaves Visual Paradigm (`vsparadigme/tmp`, `.autoSaveProjectInfo`). **Points d'attention :** toujours ouvrir directement `diagramme vpp/CineTrackV2_Complet.vpp` dans Visual Paradigm (et non `.systemproject` / l'autosave) et fermer Visual Paradigm avant de commit/push le `.vpp`.
- **2026-11-17 — Simplification UML & réorganisation propre de `1_UseCase_CineTrackV2` (`95` connecteurs) :** Passage à la version UML allégée dans `diagramme vpp/CineTrackV2_Complet.vpp` et `diagrammes/CineTrackV2_Complet.vpp` : suppression des 14 liens `<<Include>>` redondants vers `S'authentifier` et ajout de l'association directe `Caissier -> S'authentifier` (héritée par `Manager` et `Administrateur`), validation de l'orientation Visual Paradigm des 2 généralisations acteurs (`from=Caissier -> to=Manager`, `from=Manager -> to=Administrateur` afin que les triangles `△` pointent vers le haut sur les acteurs parents), et réorganisation en 3 bandes / 3 colonnes propres avec `0` chevauchement et `0` traversée de bulle (`total_conns=95`, `box_err=0`, `bound_err=0`, `overlaps=0`, `crossings=0`). **Points d'attention :** dans Visual Paradigm, le diagramme `1_UseCase_CineTrackV2` reflète désormais l'accès à `S'authentifier` par héritage depuis `Caissier` plutôt que par 14 `<<Include>>` ; penser à fermer Visual Paradigm avant tout `git commit/push`.
- **2026-11-17 — Validation Étape 1 (Base PostgreSQL `projetcinetrackv2`, 8 tables) & Tests JUnit 5 :** Création de la base PostgreSQL `projetcinetrackv2` sur `localhost:5432` (`E:\postgres\bin\psql.exe`) et exécution complète de `sql/v2_script_complet_pgadmin.sql` (8 tables métier respectant la contrainte 5–10 tables : `utilisateurs`, `salles`, `films`, `seances`, `clients`, `tarifs`, `reservations`, `logs_securite`, triggers, 3 procédures stockées et jeu de données de test), en conservant intact le `1_UseCase_CineTrackV2` modifié manuellement dans `diagramme vpp/CineTrackV2_Complet.vpp` ainsi que les 5 autres diagrammes UML (`box_err=0` sur `2_Classes_Entites_BDD`, `3_Classes_Architecture_MVC_Services` et les 3 diagrammes de séquence). Exécution de `mvn test` (`CineTrackArchitectureTest`) : **4/4 tests passés** (`Failures: 0, Errors: 0`). **Points d'attention :** sur ce poste PostgreSQL 18 est installé dans `E:\postgres\bin\` (et non `C:\Program Files\PostgreSQL\18\bin\`) ; `diagramme vpp/CineTrackV2_Complet.vpp` contient les dernières modifs manuelles du Use Case (pensez à copier vers `diagrammes/CineTrackV2_Complet.vpp` après fermeture de Visual Paradigm si besoin de synchronisation).
