# Cahier de Recette, Validation Générale & Livraison Finale — CineTrack V2

**Client :** Cinéma Le Lumière  
**Prestataire :** DevCore (BTS SIO SLAM — Groupe 3)  
**Stack :** Java 21, JavaFX 21.0.2, Maven, PostgreSQL (`cinetrack_groupe3`, 10 tables), jBCrypt, JUnit 5  

---

## 1. Synthèse de la Recette Automatisée (`mvn clean test`)

Exécution validée : **16/16 tests JUnit 5 passés** (`0` échec, `0` erreur) répartis sur 3 classes :
- `service.CineTrackArchitectureTest` (`2/2`)
- `service.CineTrackMetierTest` (`10/10`)
- `service.CineTrackValidationFinaleTest` (`4/4`)

| Échéance | Fonctionnalité | Tests effectués & vérifiés | Classe / Méthode JUnit 5 | Statut |
| :--- | :--- | :--- | :--- | :---: |
| **24/11/2026** | **Gestion des films et salles** | Ajout, modification, suppression (`ADMIN`), recherche multicritère, saisies invalides (titre vide, durée `<= 0`, note hors `[0..10]`, capacité `<= 0`, nom de salle dupliqué) et droits `CAISSIER` / `MANAGER` / `ADMIN`. | `CineTrackMetierTest.testFilmValidationRechercheCrudEtDroits`<br>`CineTrackMetierTest.testSalleValidationRechercheCrudEtDroits` | **VALIDÉ** |
| **01/12/2026** | **Programmation des séances** | Blocage du chevauchement de deux séances dans la **même salle** (service + trigger `trg_verif_conflit_seance`), autorisation au même horaire dans une **autre salle**, recherche date/salle/film, CRUD et rôles. | `CineTrackMetierTest.testSeanceValidationRechercheCrudConflitsEtDroits`<br>`CineTrackValidationFinaleTest.test01_ConflitsSeancesMemeSalleEtSallesDifferentes` | **VALIDÉ** |
| **08/12/2026** | **Billetterie et tarifs** | Calcul automatique du prix (`tarif × nb_places`), plan de salle interactif, refus d'une place déjà occupée, billets uniques (`sp_creer_reservation`), décrémentation/restauration des places (`trg_maj_places_reservation`), annulation (`sp_annuler_reservation`), modification tarifaire et droits. | `CineTrackMetierTest.testChoixPlacesReservationEtAnnulation`<br>`CineTrackMetierTest.testTarifModificationCalculEtDroits`<br>`CineTrackValidationFinaleTest.test04_ScenarioCompletTousModulesEnsemble` | **VALIDÉ** |
| **11/12/2026** | **Authentification & Cybersécurité** | Connexion BCrypt, contrôle strict des rôles (`ADMIN`, `MANAGER`, `CAISSIER`), **blocage réel après 3 tentatives échouées** (`sp_enregistrer_tentative_connexion`), refus de connexion tant que bloqué, déblocage par `ADMIN`, création de compte BCrypt et consultation/filtrage de `logs_securite`. | `CineTrackMetierTest.testAuthentificationBCryptEtBlocage`<br>`CineTrackMetierTest.testAdministrationUtilisateursEtLogsSecurite`<br>`CineTrackValidationFinaleTest.test02_BlocageReelApresTroisTentativesEchouees` | **VALIDÉ** |
| **12/01/2027** | **Statistiques & Avis clients** | Vérification de la **correspondance exacte** entre le chiffre d'affaires / places vendues / taux d'occupation affichés et les données réelles de PostgreSQL, recalcul automatique de la note d'un film (`trg_maj_note_film`), génération réelle des exports **CSV** (UTF-8 Excel) et **PDF 1.4**. | `CineTrackMetierTest.testAvisValidationEtTriggerNote`<br>`CineTrackMetierTest.testStatistiquesEtExportsCsvPdf`<br>`CineTrackValidationFinaleTest.test03_CoherenceStatistiquesAvecBaseReelle` | **VALIDÉ** |
| **14/01/2027** | **Validation générale** | Scénario complet reliant tous les modules ensemble (Film → Salle → Séance → Client → Billetterie → Avis/Trigger note → Statistiques → Exports CSV/PDF → Annulation → Nettoyage). | `CineTrackValidationFinaleTest.test04_ScenarioCompletTousModulesEnsemble` | **VALIDÉ** |
| **15/01/2027** | **Livraison finale** | Démonstration complète de l'application JavaFX et remise de l'ensemble des livrables ci-dessous. | Scénario de démonstration §2 & checklist §3 | **PRÊT** |

---

## 2. Scénario de Démonstration (Soutenance 15/01/2027)

### Pré-requis avant lancement
1. Démarrer PostgreSQL (`localhost:5432`, base `cinetrack_groupe3` initialisée avec `sql/v2_script_complet_pgadmin.sql`).
2. Lancer les tests automatisés devant le jury (optionnel, ~15 s) :
   ```bash
   mvn test
   ```
3. Lancer l'application desktop JavaFX :
   ```bash
   mvn javafx:run
   ```

### Parcours de démonstration recommandé (8–10 min)
1. **Authentification & Blocage (`login-view.fxml`) :**
   - Tenter la connexion avec `caissier3` / `caissier123` → compte déjà bloqué après 3 échecs.
   - Se connecter avec `caissier1` / `caissier123` (`CAISSIER`).
2. **Droits restreints Caissier & Billetterie :**
   - Montrer que dans **Films**, **Salles**, **Séances** et **Tarifs**, le caissier est en consultation/recherche uniquement, et que l'onglet **Administration** est masqué.
   - Aller dans **Clients** : créer ou rechercher un client.
   - Aller dans **Billetterie** : choisir une séance, cliquer sur des sièges libres dans le plan de salle, choisir un tarif, vérifier le calcul automatique du prix, confirmer la réservation (numéro de billet unique + diminution des places dispo), puis tester une annulation (sièges immédiatement libérés).
   - Aller dans **Avis** : ajouter une note et un commentaire sur un film → la note moyenne du film se met à jour automatiquement.
3. **Gestion & Programmation (`manager1` / `manager123`) :**
   - Se déconnecter puis se connecter en `MANAGER`.
   - Dans **Films** et **Salles** : ajouter/modifier un film (montrer que le bouton **Supprimer** reste masqué pour le manager).
   - Dans **Séances** : tenter de programmer deux séances qui se chevauchent dans la même salle → erreur de conflit d'horaire affichée. Programmer sur un créneau libre → succès.
   - Dans **Tarifs** : modifier un tarif → journalisé automatiquement par trigger SQL dans `logs_securite`.
4. **Statistiques, Exports & Administration (`admin` / `admin123`) :**
   - Se déconnecter puis se connecter en `ADMIN`.
   - Dans **Statistiques** : afficher les KPIs (CA, places vendues, taux d'occupation moyen), basculer le CA **Par jour / Par mois**, puis cliquer sur **Exporter CSV** et **Exporter PDF** et ouvrir les fichiers générés.
   - Dans **Administration** : débloquer le compte `caissier3`, créer un compte test (mot de passe haché en BCrypt) et filtrer le **Journal de sécurité** (`logs_securite`) montrant les tentatives de connexion, modifications tarifaires et actions d'administration.

---

## 3. Checklist des Livrables Finaux

- [x] **Code source Java 21 / JavaFX MVC Maven** (`pom.xml`, `src/main/java/`, `src/main/resources/`).
- [x] **Base de données PostgreSQL (10 tables)** :
  - `sql/v2_create_tables.sql` (DDL + contraintes + index)
  - `sql/v2_triggers_procedures.sql` (6 triggers + 3 procédures stockées)
  - `sql/v2_insert_data.sql` (jeu de données initial avec hash BCrypt)
  - `sql/v2_requetes_statistiques.sql` (requêtes d'exploitation)
  - `sql/v2_script_complet_pgadmin.sql` (script consolidé prêt à exécuter dans pgAdmin 4)
- [x] **Tests automatisés JUnit 5** (`16/16` passés : `CineTrackArchitectureTest`, `CineTrackMetierTest`, `CineTrackValidationFinaleTest`).
- [x] **Documentation & Conception** :
  - `README.md` (architecture, comptes, lancement)
  - `docs/Conception_Etape1_CineTrackV2.md` (UML, MLD, SQL)
  - `docs/Cahier_Recette_et_Livraison_CineTrackV2.md` (recette, démonstration, livrables)
  - `GEMINI.md` (mémoire partagée et journal de l'équipe)
