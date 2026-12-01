package controller;

import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Client;
import service.ClientService;
import service.SessionUtilisateur;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClientControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private TextField txtRecherche;

    @FXML
    private TableView<Client> tableClients;

    @FXML
    private TableColumn<Client, Integer> colId;

    @FXML
    private TableColumn<Client, String> colNom;

    @FXML
    private TableColumn<Client, String> colPrenom;

    @FXML
    private TableColumn<Client, String> colEmail;

    @FXML
    private TableColumn<Client, String> colTelephone;

    @FXML
    private TextField txtNom;

    @FXML
    private TextField txtPrenom;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtTelephone;

    @FXML
    private Button btnSupprimer;

    private final ClientService clientService = new ClientService();
    private Client clientSelectionne;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idClient"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        tableClients.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            remplirFormulaire(newVal);
        });

        appliquerDroitsAcces();
        rafraichirTable();
    }

    private void appliquerDroitsAcces() {
        if (!SessionUtilisateur.estAdmin()) {
            btnSupprimer.setVisible(false);
            btnSupprimer.setManaged(false);
        }
    }

    @FXML
    private void rafraichirTable() {
        try {
            List<Client> clients = clientService.listerClients();
            tableClients.setItems(FXCollections.observableArrayList(clients));
            lblMessage.setText("");
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onRechercher() {
        try {
            List<Client> resultats = clientService.rechercherClients(txtRecherche.getText());
            tableClients.setItems(FXCollections.observableArrayList(resultats));
            afficherSucces(resultats.size() + " client(s) trouvé(s).");
        } catch (SQLException e) {
            afficherErreur("Erreur lors de la recherche : " + e.getMessage());
        }
    }

    @FXML
    private void onReinitialiserRecherche() {
        txtRecherche.clear();
        rafraichirTable();
    }

    @FXML
    private void onAjouter() {
        try {
            Client nouveau = construireClientDepuisFormulaire(0);
            clientService.ajouterClient(nouveau, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Client ajouté avec succès.");
        } catch (AuthentificationException | ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        if (clientSelectionne == null) {
            afficherErreur("Veuillez sélectionner un client dans le tableau.");
            return;
        }
        try {
            Client modifie = construireClientDepuisFormulaire(clientSelectionne.getIdClient());
            clientService.modifierClient(modifie, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Client modifié avec succès.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        if (clientSelectionne == null) {
            afficherErreur("Veuillez sélectionner un client à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le client \"" + clientSelectionne.getNomComplet() + "\" ?");
        confirmation.setContentText("Cette suppression est définitive.");

        Optional<ButtonType> choix = confirmation.showAndWait();
        if (choix.isEmpty() || choix.get() != ButtonType.OK) {
            return;
        }

        try {
            clientService.supprimerClient(clientSelectionne.getIdClient(), SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Client supprimé.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onVider() {
        clientSelectionne = null;
        tableClients.getSelectionModel().clearSelection();
        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        txtTelephone.clear();
    }

    private void remplirFormulaire(Client client) {
        clientSelectionne = client;
        if (client == null) {
            return;
        }
        txtNom.setText(client.getNom());
        txtPrenom.setText(client.getPrenom());
        txtEmail.setText(client.getEmail() != null ? client.getEmail() : "");
        txtTelephone.setText(client.getTelephone() != null ? client.getTelephone() : "");
    }

    private Client construireClientDepuisFormulaire(int idClient) {
        return new Client(
                idClient,
                txtNom.getText(),
                txtPrenom.getText(),
                txtEmail.getText(),
                txtTelephone.getText(),
                null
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
