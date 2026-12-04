package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Utilisateur;
import service.AuthentificationService;
import service.SessionUtilisateur;

import java.io.IOException;
import java.net.URL;

public class MainControleur {

    @FXML
    private Button btnFilms;

    @FXML
    private Button btnSalles;

    @FXML
    private Button btnSeances;

    @FXML
    private Button btnBilletterie;

    @FXML
    private Button btnAvis;

    @FXML
    private Button btnClients;

    @FXML
    private Button btnTarifs;

    @FXML
    private Button btnStatistiques;

    @FXML
    private Button btnAdministration;

    @FXML
    private Label lblUtilisateur;

    @FXML
    private StackPane contentPane;

    private final AuthentificationService authentificationService = new AuthentificationService();

    @FXML
    public void initialize() {
        Utilisateur utilisateur = SessionUtilisateur.getUtilisateurConnecte();
        if (utilisateur != null) {
            lblUtilisateur.setText(utilisateur.getNomComplet() + "\n(" + utilisateur.getRole() + ")");
        } else {
            lblUtilisateur.setText("Non connecté");
        }
        if (!SessionUtilisateur.estAdmin()) {
            btnAdministration.setVisible(false);
            btnAdministration.setManaged(false);
        }
        onAfficherFilms();
    }

    @FXML
    private void onAfficherFilms() {
        chargerVue("/view/films-view.fxml", btnFilms);
    }

    @FXML
    private void onAfficherSalles() {
        chargerVue("/view/salles-view.fxml", btnSalles);
    }

    @FXML
    private void onAfficherSeances() {
        chargerVue("/view/seances-view.fxml", btnSeances);
    }

    @FXML
    private void onAfficherBilletterie() {
        chargerVue("/view/billetterie-view.fxml", btnBilletterie);
    }

    @FXML
    private void onAfficherAvis() {
        chargerVue("/view/avis-view.fxml", btnAvis);
    }

    @FXML
    private void onAfficherClients() {
        chargerVue("/view/clients-view.fxml", btnClients);
    }

    @FXML
    private void onAfficherTarifs() {
        chargerVue("/view/tarifs-view.fxml", btnTarifs);
    }

    @FXML
    private void onAfficherStatistiques() {
        chargerVue("/view/statistiques-view.fxml", btnStatistiques);
    }

    @FXML
    private void onAfficherAdministration() {
        chargerVue("/view/administration-view.fxml", btnAdministration);
    }

    @FXML
    private void onDeconnecter() {
        authentificationService.deconnecter();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/login-view.fxml"));
            Scene scene = new Scene(root, 460, 400);

            URL cssUrl = getClass().getResource("/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.setTitle("CineTrack - Connexion");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void chargerVue(String fxmlPath, Button boutonActif) {
        try {
            Parent vue = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentPane.getChildren().setAll(vue);

            Button[] boutons = {
                    btnFilms, btnSalles, btnSeances, btnBilletterie,
                    btnAvis, btnClients, btnTarifs, btnStatistiques, btnAdministration
            };
            for (Button btn : boutons) {
                btn.getStyleClass().remove("nav-btn-active");
            }
            if (boutonActif != null) {
                boutonActif.getStyleClass().add("nav-btn-active");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
