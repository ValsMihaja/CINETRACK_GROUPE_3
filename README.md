# CineTrack V2 — Cinéma Le Lumière (BTS SIO SLAM)

Application desktop JavaFX développée selon l'architecture MVC avec injection de dépendances par constructeur, exceptions métier, authentification BCrypt et connexion PostgreSQL (`cinetrack_groupe3`, 10 tables).

## 1. Architecture MVC

```
View (src/main/resources/view/*.fxml + style.css)
   ↓
Controller (controller.*Controleur)
   ↓
Service (service.*Service — validation, règles métier, injection DAO)
   ↓
DAO Interface (dao.*Dao)
   ↓
DAO Impl JDBC (impl.*DaoImpl — requêtes préparées & procédures stockées)
   ↓
DatabaseConnection -> PostgreSQL (cinetrack_groupe3)
```

## 2. Structure du projet

- `src/main/java/main/Main.java` : point d'entrée JavaFX (ouvre `login-view.fxml`)
- `src/main/java/database/DatabaseConnection.java` : connexion PostgreSQL (`cinetrack_groupe3`)
- `src/main/java/exception/` : `CineTrackException`, `ValidationException`, `EntiteIntrouvableException`, `AuthentificationException`, `PlaceIndisponibleException`
- `src/main/java/model/` : entités POJO (`Film`, `Salle`, `Seance`, `Client`, `Tarif`, `Reservation`, `PlaceReservee`, `Avis`, `Utilisateur`, `LogSecurite`, `StatFilm`, `StatOccupation`, `StatChiffreAffaires`)
- `src/main/java/dao/` : interfaces `FilmDao`, `SalleDao`, `SeanceDao`, `ClientDao`, `TarifDao`, `ReservationDao`, `AvisDao`, `UtilisateurDao`, `LogSecuriteDao`, `StatistiqueDao`
- `src/main/java/impl/` : implémentations JDBC PostgreSQL (`*DaoImpl`)
- `src/main/java/service/` : `AuthentificationService`, `SessionUtilisateur`, `AdministrationService`, `FilmService`, `SalleService`, `SeanceService`, `ClientService`, `TarifService`, `ReservationService`, `AvisService`, `StatistiqueService`, `ExportService`
- `src/main/java/controller/` : `LoginControleur`, `MainControleur`, `FilmControleur`, `SalleControleur`, `SeanceControleur`, `BilletterieControleur`, `AvisControleur`, `ClientControleur`, `TarifControleur`, `StatistiqueControleur`, `AdministrationControleur`
- `src/main/resources/view/` : `login-view.fxml`, `main-view.fxml`, `films-view.fxml`, `salles-view.fxml`, `seances-view.fxml`, `billetterie-view.fxml`, `avis-view.fxml`, `clients-view.fxml`, `tarifs-view.fxml`, `statistiques-view.fxml`, `administration-view.fxml`
- `src/main/resources/css/style.css` : feuille de style CSS minimaliste
- `sql/` : scripts DDL/triggers/procédures/données (`10` tables : `utilisateurs`, `salles`, `films`, `seances`, `clients`, `tarifs`, `reservations`, `logs_securite`, `avis`, `places_reservees`)
- `docs/` : `Conception_Etape1_CineTrackV2.md`, `Cahier_Recette_et_Livraison_CineTrackV2.md`
- `src/test/java/service/` : `CineTrackArchitectureTest`, `CineTrackMetierTest`, `CineTrackValidationFinaleTest`

## 3. Comptes de test (connexion)

| Login | Mot de passe | Rôle | État |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ADMIN` | Actif (peut supprimer films, salles, avis) |
| `manager1` | `manager123` | `MANAGER` | Actif |
| `caissier1` | `caissier123` | `CAISSIER` | Actif |
| `caissier3` | `caissier123` | `CAISSIER` | Bloqué (test verrouillage 3 échecs) |

## 4. Lancement & Tests

```bash
mvn javafx:run
```

Tests JUnit 5 :

```bash
mvn test
```
