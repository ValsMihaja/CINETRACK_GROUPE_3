package controller;

import exception.AuthentificationException;
import exception.ValidationException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.AuthentificationService;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;

public class LoginControleur {

    @FXML
    private TextField txtLogin;

    @FXML
    private PasswordField txtMotDePasse;

    @FXML
    private Label lblMessage;

    private final AuthentificationService authentificationService = new AuthentificationService();

    @FXML
    private void onSeConnecter() {
        try {
            authentificationService.connecter(txtLogin.getText(), txtMotDePasse.getText());
            ouvrirFenetrePrincipale();
        } catch (ValidationException | AuthentificationException e) {
            lblMessage.setText(e.getMessage());
            txtMotDePasse.clear();
        } catch (SQLException e) {
            lblMessage.setText("Erreur base de données : " + e.getMessage());
        } catch (IOException e) {
            lblMessage.setText("Impossible d'ouvrir l'écran principal : " + e.getMessage());
        }
    }

    private void ouvrirFenetrePrincipale() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/view/main-view.fxml"));
        Scene scene = new Scene(root, 1200, 720);

        URL cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage stage = (Stage) txtLogin.getScene().getWindow();
        stage.setTitle("CineTrack - Cinéma Le Lumière");
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
