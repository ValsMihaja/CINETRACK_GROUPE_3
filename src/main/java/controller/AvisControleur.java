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
import model.Avis;
import model.Client;
import model.Film;
import service.AvisService;
import service.ClientService;
import service.FilmService;
import service.SessionUtilisateur;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AvisControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private ComboBox<Film> cbFiltreFilm;

    @FXML
    private TableView<Avis> tableAvis;

    @FXML
    private TableColumn<Avis, Integer> colId;

    @FXML
    private TableColumn<Avis, String> colFilm;

    @FXML
    private TableColumn<Avis, String> colClient;

    @FXML
    private TableColumn<Avis, Double> colNote;

    @FXML
    private TableColumn<Avis, String> colCommentaire;

    @FXML
    private TableColumn<Avis, String> colDate;

    @FXML
    private ComboBox<Film> cbFilm;

    @FXML
    private ComboBox<Client> cbClient;

    @FXML
    private TextField txtNote;

    @FXML
    private TextArea txtCommentaire;

    @FXML
    private Button btnSupprimer;

    private final AvisService avisService = new AvisService();
    private final FilmService filmService = new FilmService();
    private final ClientService clientService = new ClientService();

    private final Film optionTousFilms = new Film() {
        @Override
        public String toString() {
            return "Tous les films";
        }
    };

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idAvis"));
        colFilm.setCellValueFactory(new PropertyValueFactory<>("titreFilm"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomCompletClient"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));
        colCommentaire.setCellValueFactory(new PropertyValueFactory<>("commentaire"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateTexte"));

        if (!SessionUtilisateur.estAdmin()) {
            btnSupprimer.setVisible(false);
            btnSupprimer.setManaged(false);
        }

        rafraichirTable();
    }

    @FXML
    private void rafraichirTable() {
        try {
            List<Film> films = filmService.listerFilms();
            cbFilm.setItems(FXCollections.observableArrayList(films));
            if (cbFilm.getValue() == null && !films.isEmpty()) {
                cbFilm.setValue(films.get(0));
            }

            List<Film> filtres = new ArrayList<>();
            filtres.add(optionTousFilms);
            filtres.addAll(films);
            Film filtreActuel = cbFiltreFilm.getValue();
            cbFiltreFilm.setItems(FXCollections.observableArrayList(filtres));
            if (filtreActuel == null) {
                cbFiltreFilm.setValue(optionTousFilms);
            }

            List<Client> clients = clientService.listerClients();
            cbClient.setItems(FXCollections.observableArrayList(clients));
            if (cbClient.getValue() == null && !clients.isEmpty()) {
                cbClient.setValue(clients.get(0));
            }

            onFiltrerParFilm();
            lblMessage.setText("");
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onFiltrerParFilm() {
        try {
            Film filtre = cbFiltreFilm.getValue();
            int idFilm = filtre != null ? filtre.getIdFilm() : 0;
            List<Avis> avis = avisService.listerAvisParFilm(idFilm);
            tableAvis.setItems(FXCollections.observableArrayList(avis));
        } catch (SQLException e) {
            afficherErreur("Erreur chargement des avis : " + e.getMessage());
        }
    }

    @FXML
    private void onPublierAvis() {
        try {
            Film film = cbFilm.getValue();
            Client client = cbClient.getValue();
            if (film == null || client == null) {
                throw new ValidationException("Veuillez sélectionner un film et un client.");
            }

            double note;
            try {
                note = Double.parseDouble(txtNote.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new ValidationException("La note doit être un nombre entre 0 et 10.");
            }

            Avis avis = new Avis(film.getIdFilm(), client.getIdClient(), note, txtCommentaire.getText());
            avisService.ajouterAvis(avis);

            txtNote.clear();
            txtCommentaire.clear();
            onFiltrerParFilm();
            afficherSucces("Avis publié. La note moyenne du film a été recalculée.");
        } catch (ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onSupprimerAvis() {
        Avis selection = tableAvis.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Veuillez sélectionner un avis à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer cet avis sur \"" + selection.getTitreFilm() + "\" ?");

        Optional<ButtonType> choix = confirmation.showAndWait();
        if (choix.isEmpty() || choix.get() != ButtonType.OK) {
            return;
        }

        try {
            avisService.supprimerAvis(selection.getIdAvis(), SessionUtilisateur.getUtilisateurConnecte());
            onFiltrerParFilm();
            afficherSucces("Avis supprimé.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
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
