package controller;

import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Film;
import model.Salle;
import model.Seance;
import service.FilmService;
import service.SalleService;
import service.SeanceService;
import service.SessionUtilisateur;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class SeanceControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private DatePicker dpRechercheDate;

    @FXML
    private ComboBox<Salle> cbRechercheSalle;

    @FXML
    private ComboBox<Film> cbRechercheFilm;

    @FXML
    private TableView<Seance> tableSeances;

    @FXML
    private TableColumn<Seance, Integer> colId;

    @FXML
    private TableColumn<Seance, String> colDate;

    @FXML
    private TableColumn<Seance, String> colHeure;

    @FXML
    private TableColumn<Seance, String> colFilm;

    @FXML
    private TableColumn<Seance, String> colSalle;

    @FXML
    private TableColumn<Seance, Integer> colPlaces;

    @FXML
    private ComboBox<Film> cbFilm;

    @FXML
    private ComboBox<Salle> cbSalle;

    @FXML
    private DatePicker dpDate;

    @FXML
    private TextField txtHeure;

    @FXML
    private TextField txtPlacesDispo;

    @FXML
    private VBox paneFormulaire;

    @FXML
    private Button btnSupprimer;

    private final SeanceService seanceService = new SeanceService();
    private final FilmService filmService = new FilmService();
    private final SalleService salleService = new SalleService();
    private Seance seanceSelectionnee;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idSeance"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateTexte"));
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heureTexte"));
        colFilm.setCellValueFactory(new PropertyValueFactory<>("titreFilm"));
        colSalle.setCellValueFactory(new PropertyValueFactory<>("nomSalle"));
        colPlaces.setCellValueFactory(new PropertyValueFactory<>("placesDispo"));

        tableSeances.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            remplirFormulaire(newVal);
        });

        cbSalle.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && seanceSelectionnee == null) {
                txtPlacesDispo.setText(String.valueOf(newVal.getCapacite()));
            }
        });

        dpDate.setValue(LocalDate.now());
        txtHeure.setText("18:00");

        appliquerDroitsAcces();
        rafraichirTable();
    }

    private void appliquerDroitsAcces() {
        if (!SessionUtilisateur.estManagerOuPlus()) {
            paneFormulaire.setVisible(false);
            paneFormulaire.setManaged(false);
        } else if (!SessionUtilisateur.estAdmin()) {
            btnSupprimer.setVisible(false);
            btnSupprimer.setManaged(false);
        }
    }

    @FXML
    private void rafraichirTable() {
        try {
            List<Seance> seances = seanceService.listerSeances();
            tableSeances.setItems(FXCollections.observableArrayList(seances));
            chargerListesFilmsEtSalles();
            lblMessage.setText("");
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onRechercher() {
        try {
            LocalDate date = dpRechercheDate.getValue();
            Salle salle = cbRechercheSalle.getValue();
            Film film = cbRechercheFilm.getValue();

            Integer idSalle = salle != null ? salle.getIdSalle() : null;
            Integer idFilm = film != null ? film.getIdFilm() : null;

            List<Seance> resultats = seanceService.rechercherSeances(date, idSalle, idFilm);
            tableSeances.setItems(FXCollections.observableArrayList(resultats));
            afficherSucces(resultats.size() + " séance(s) trouvée(s).");
        } catch (SQLException e) {
            afficherErreur("Erreur lors de la recherche : " + e.getMessage());
        }
    }

    @FXML
    private void onReinitialiserRecherche() {
        dpRechercheDate.setValue(null);
        cbRechercheSalle.setValue(null);
        cbRechercheFilm.setValue(null);
        rafraichirTable();
    }

    @FXML
    private void onAjouter() {
        try {
            Seance nouvelle = construireSeanceDepuisFormulaire(0);
            seanceService.ajouterSeance(nouvelle, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Séance ajoutée avec succès.");
        } catch (AuthentificationException | ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        if (seanceSelectionnee == null) {
            afficherErreur("Veuillez sélectionner une séance dans le tableau.");
            return;
        }
        try {
            Seance modifiee = construireSeanceDepuisFormulaire(seanceSelectionnee.getIdSeance());
            seanceService.modifierSeance(modifiee, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Séance modifiée avec succès.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        if (seanceSelectionnee == null) {
            afficherErreur("Veuillez sélectionner une séance à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer la séance #" + seanceSelectionnee.getIdSeance() + " ?");
        confirmation.setContentText(seanceSelectionnee.getTitreFilm() + " — " + seanceSelectionnee.getDateTexte());

        Optional<ButtonType> choix = confirmation.showAndWait();
        if (choix.isEmpty() || choix.get() != ButtonType.OK) {
            return;
        }

        try {
            seanceService.supprimerSeance(seanceSelectionnee.getIdSeance(), SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Séance supprimée.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onVider() {
        seanceSelectionnee = null;
        tableSeances.getSelectionModel().clearSelection();
        cbFilm.setValue(null);
        cbSalle.setValue(null);
        dpDate.setValue(LocalDate.now());
        txtHeure.setText("18:00");
        txtPlacesDispo.clear();
    }

    private void chargerListesFilmsEtSalles() throws SQLException {
        List<Film> films = filmService.listerFilms();
        List<Salle> salles = salleService.listerSalles();

        cbFilm.setItems(FXCollections.observableArrayList(films));
        cbSalle.setItems(FXCollections.observableArrayList(salles));
        cbRechercheFilm.setItems(FXCollections.observableArrayList(films));
        cbRechercheSalle.setItems(FXCollections.observableArrayList(salles));
    }

    private void remplirFormulaire(Seance seance) {
        seanceSelectionnee = seance;
        if (seance == null) {
            return;
        }

        for (Film f : cbFilm.getItems()) {
            if (f.getIdFilm() == seance.getIdFilm()) {
                cbFilm.setValue(f);
                break;
            }
        }
        for (Salle s : cbSalle.getItems()) {
            if (s.getIdSalle() == seance.getIdSalle()) {
                cbSalle.setValue(s);
                break;
            }
        }
        dpDate.setValue(seance.getDateSeance());
        txtHeure.setText(seance.getHeure() != null ? seance.getHeure().toString() : "");
        txtPlacesDispo.setText(String.valueOf(seance.getPlacesDispo()));
    }

    private Seance construireSeanceDepuisFormulaire(int idSeance) throws ValidationException {
        Film film = cbFilm.getValue();
        Salle salle = cbSalle.getValue();
        LocalDate date = dpDate.getValue();

        if (film == null) {
            throw new ValidationException("Veuillez choisir un film.");
        }
        if (salle == null) {
            throw new ValidationException("Veuillez choisir une salle.");
        }
        if (date == null) {
            throw new ValidationException("La date de la séance est obligatoire.");
        }

        LocalTime heure;
        try {
            heure = LocalTime.parse(txtHeure.getText().trim());
        } catch (NullPointerException | DateTimeParseException e) {
            throw new ValidationException("Format d'heure invalide. Utilisez HH:mm (ex : 14:30).");
        }

        int placesDispo = salle.getCapacite();
        if (txtPlacesDispo.getText() != null && !txtPlacesDispo.getText().trim().isEmpty()) {
            try {
                placesDispo = Integer.parseInt(txtPlacesDispo.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidationException("Le nombre de places doit être un entier.");
            }
        }

        return new Seance(
                idSeance,
                film.getIdFilm(),
                film.getTitre(),
                film.getDuree(),
                salle.getIdSalle(),
                salle.getNom(),
                salle.getCapacite(),
                date,
                heure,
                placesDispo
        );
    }

    private void afficherErreur(String message) {
        lblMessage.getStyleClass().remove("msg-success");
        if (!lblMessage.getStyleClass().contains("msg-error")) {
            lblMessage.getStyleClass().add("msg-error");
        }
        lblMessage.setText(message);
    }

    private void afficherSucces(String message) {
        lblMessage.getStyleClass().remove("msg-error");
        if (!lblMessage.getStyleClass().contains("msg-success")) {
            lblMessage.getStyleClass().add("msg-success");
        }
        lblMessage.setText(message);
    }
}
