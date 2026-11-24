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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Film;
import service.FilmService;
import service.SessionUtilisateur;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FilmControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private TextField txtRechercheMotCle;

    @FXML
    private ComboBox<String> cbRechercheGenre;

    @FXML
    private TextField txtRechercheDureeMax;

    @FXML
    private TextField txtRechercheNoteMin;

    @FXML
    private TableView<Film> tableFilms;

    @FXML
    private TableColumn<Film, Integer> colId;

    @FXML
    private TableColumn<Film, String> colTitre;

    @FXML
    private TableColumn<Film, String> colGenre;

    @FXML
    private TableColumn<Film, Integer> colDuree;

    @FXML
    private TableColumn<Film, Double> colNote;

    @FXML
    private TextField txtTitre;

    @FXML
    private TextField txtGenre;

    @FXML
    private TextField txtDuree;

    @FXML
    private TextField txtNote;

    @FXML
    private TextArea txtSynopsis;

    @FXML
    private VBox paneFormulaire;

    @FXML
    private Button btnSupprimer;

    private final FilmService filmService = new FilmService();
    private Film filmSelectionne;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idFilm"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genre"));
        colDuree.setCellValueFactory(new PropertyValueFactory<>("duree"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));

        tableFilms.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            remplirFormulaire(newVal);
        });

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
            List<Film> films = filmService.listerFilms();
            tableFilms.setItems(FXCollections.observableArrayList(films));
            chargerGenres();
            lblMessage.setText("");
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onRechercher() {
        try {
            String motCle = txtRechercheMotCle.getText();
            String genre = cbRechercheGenre.getValue();
            Integer dureeMax = parseIntegerOptionnel(txtRechercheDureeMax.getText(), "durée maximale");
            Double noteMin = parseDoubleOptionnel(txtRechercheNoteMin.getText(), "note minimale");

            List<Film> resultats = filmService.rechercherFilms(motCle, genre, dureeMax, noteMin);
            tableFilms.setItems(FXCollections.observableArrayList(resultats));
            afficherSucces(resultats.size() + " film(s) trouvé(s).");
        } catch (ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur lors de la recherche : " + e.getMessage());
        }
    }

    @FXML
    private void onReinitialiserRecherche() {
        txtRechercheMotCle.clear();
        cbRechercheGenre.setValue("Tous");
        txtRechercheDureeMax.clear();
        txtRechercheNoteMin.clear();
        rafraichirTable();
    }

    @FXML
    private void onAjouter() {
        try {
            Film nouveauFilm = construireFilmDepuisFormulaire(0);
            filmService.ajouterFilm(nouveauFilm, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Film ajouté avec succès.");
        } catch (AuthentificationException | ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        if (filmSelectionne == null) {
            afficherErreur("Veuillez sélectionner un film dans le tableau.");
            return;
        }
        try {
            Film filmModifie = construireFilmDepuisFormulaire(filmSelectionne.getIdFilm());
            filmService.modifierFilm(filmModifie, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Film modifié avec succès.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        if (filmSelectionne == null) {
            afficherErreur("Veuillez sélectionner un film à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le film \"" + filmSelectionne.getTitre() + "\" ?");
        confirmation.setContentText("Cette action supprimera aussi les séances associées.");

        Optional<ButtonType> choix = confirmation.showAndWait();
        if (choix.isEmpty() || choix.get() != ButtonType.OK) {
            return;
        }

        try {
            filmService.supprimerFilm(filmSelectionne.getIdFilm(), SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Film supprimé.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onVider() {
        filmSelectionne = null;
        tableFilms.getSelectionModel().clearSelection();
        txtTitre.clear();
        txtGenre.clear();
        txtDuree.clear();
        txtNote.clear();
        txtSynopsis.clear();
    }

    private void chargerGenres() throws SQLException {
        String selectionActuelle = cbRechercheGenre.getValue();
        List<String> genres = new ArrayList<>();
        genres.add("Tous");
        genres.addAll(filmService.listerGenres());
        cbRechercheGenre.setItems(FXCollections.observableArrayList(genres));
        if (selectionActuelle != null && genres.contains(selectionActuelle)) {
            cbRechercheGenre.setValue(selectionActuelle);
        } else {
            cbRechercheGenre.setValue("Tous");
        }
    }

    private void remplirFormulaire(Film film) {
        filmSelectionne = film;
        if (film == null) {
            return;
        }
        txtTitre.setText(film.getTitre());
        txtGenre.setText(film.getGenre());
        txtDuree.setText(String.valueOf(film.getDuree()));
        txtNote.setText(String.valueOf(film.getNote()));
        txtSynopsis.setText(film.getSynopsis() != null ? film.getSynopsis() : "");
    }

    private Film construireFilmDepuisFormulaire(int idFilm) throws ValidationException {
        int duree;
        try {
            duree = Integer.parseInt(txtDuree.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("La durée doit être un nombre entier valide (en minutes).");
        }

        double note = 0.0;
        if (txtNote.getText() != null && !txtNote.getText().trim().isEmpty()) {
            try {
                note = Double.parseDouble(txtNote.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new ValidationException("La note doit être un nombre valide entre 0 et 10.");
            }
        }

        return new Film(
                idFilm,
                txtTitre.getText(),
                txtGenre.getText(),
                duree,
                note,
                txtSynopsis.getText()
        );
    }

    private Integer parseIntegerOptionnel(String texte, String nomChamp) throws ValidationException {
        if (texte == null || texte.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Le champ " + nomChamp + " doit être un entier.");
        }
    }

    private Double parseDoubleOptionnel(String texte, String nomChamp) throws ValidationException {
        if (texte == null || texte.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(texte.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidationException("Le champ " + nomChamp + " doit être un nombre.");
        }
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
