package controller;

import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.LogSecurite;
import model.Utilisateur;
import service.AdministrationService;
import service.SessionUtilisateur;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdministrationControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private TableView<Utilisateur> tableUtilisateurs;

    @FXML
    private TableColumn<Utilisateur, Integer> colUserId;

    @FXML
    private TableColumn<Utilisateur, String> colUserLogin;

    @FXML
    private TableColumn<Utilisateur, String> colUserNom;

    @FXML
    private TableColumn<Utilisateur, String> colUserRole;

    @FXML
    private TableColumn<Utilisateur, String> colUserStatut;

    @FXML
    private TextField txtLogin;

    @FXML
    private ComboBox<String> cbRole;

    @FXML
    private TextField txtNom;

    @FXML
    private TextField txtPrenom;

    @FXML
    private PasswordField txtMotDePasse;

    @FXML
    private ComboBox<String> cbActionLog;

    @FXML
    private TextField txtRechercheLog;

    @FXML
    private TableView<LogSecurite> tableLogs;

    @FXML
    private TableColumn<LogSecurite, String> colLogDate;

    @FXML
    private TableColumn<LogSecurite, String> colLogLogin;

    @FXML
    private TableColumn<LogSecurite, String> colLogAction;

    @FXML
    private TableColumn<LogSecurite, String> colLogTable;

    @FXML
    private TableColumn<LogSecurite, String> colLogDetails;

    private final AdministrationService adminService = new AdministrationService();

    @FXML
    public void initialize() {
        colUserId.setCellValueFactory(new PropertyValueFactory<>("idUtilisateur"));
        colUserLogin.setCellValueFactory(new PropertyValueFactory<>("login"));
        colUserNom.setCellValueFactory(new PropertyValueFactory<>("nomComplet"));
        colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colUserStatut.setCellValueFactory(new PropertyValueFactory<>("statutTexte"));

        colLogDate.setCellValueFactory(new PropertyValueFactory<>("dateTexte"));
        colLogLogin.setCellValueFactory(new PropertyValueFactory<>("utilisateurLogin"));
        colLogAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        colLogTable.setCellValueFactory(new PropertyValueFactory<>("tableConcernee"));
        colLogDetails.setCellValueFactory(new PropertyValueFactory<>("donneesConcernees"));

        cbRole.setItems(FXCollections.observableArrayList("CAISSIER", "MANAGER", "ADMIN"));
        cbRole.setValue("CAISSIER");

        rafraichirTout();
    }

    @FXML
    private void rafraichirTout() {
        try {
            Utilisateur admin = SessionUtilisateur.getUtilisateurConnecte();
            List<Utilisateur> utilisateurs = adminService.listerUtilisateurs(admin);
            tableUtilisateurs.setItems(FXCollections.observableArrayList(utilisateurs));

            chargerActionsLogs(admin);
            List<LogSecurite> logs = adminService.listerLogs(admin);
            tableLogs.setItems(FXCollections.observableArrayList(logs));
            lblMessage.setText("");
        } catch (AuthentificationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onCreerUtilisateur() {
        try {
            Utilisateur admin = SessionUtilisateur.getUtilisateurConnecte();
            Utilisateur cree = adminService.creerUtilisateur(
                    txtLogin.getText(),
                    txtMotDePasse.getText(),
                    txtNom.getText(),
                    txtPrenom.getText(),
                    cbRole.getValue(),
                    admin
            );
            onViderFormulaire();
            rafraichirTout();
            afficherSucces("Compte créé : " + cree.getLogin() + " (" + cree.getRole() + ").");
        } catch (AuthentificationException | ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onDebloquer() {
        Utilisateur selection = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Veuillez sélectionner un compte dans le tableau.");
            return;
        }
        try {
            adminService.debloquerCompte(selection.getIdUtilisateur(), SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTout();
            afficherSucces("Compte débloqué : " + selection.getLogin() + ".");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onBloquer() {
        Utilisateur selection = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Veuillez sélectionner un compte dans le tableau.");
            return;
        }
        try {
            adminService.bloquerCompte(selection.getIdUtilisateur(), SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTout();
            afficherSucces("Compte bloqué : " + selection.getLogin() + ".");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onViderFormulaire() {
        txtLogin.clear();
        txtNom.clear();
        txtPrenom.clear();
        txtMotDePasse.clear();
        cbRole.setValue("CAISSIER");
    }

    @FXML
    private void onFiltrerLogs() {
        try {
            Utilisateur admin = SessionUtilisateur.getUtilisateurConnecte();
            List<LogSecurite> logs = adminService.rechercherLogs(
                    cbActionLog.getValue(),
                    txtRechercheLog.getText(),
                    admin
            );
            tableLogs.setItems(FXCollections.observableArrayList(logs));
            afficherSucces(logs.size() + " entrée(s) de journal affichée(s).");
        } catch (AuthentificationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onReinitialiserLogs() {
        cbActionLog.setValue("Toutes");
        txtRechercheLog.clear();
        rafraichirTout();
    }

    private void chargerActionsLogs(Utilisateur admin) throws AuthentificationException, SQLException {
        String selection = cbActionLog.getValue();
        List<String> actions = new ArrayList<>();
        actions.add("Toutes");
        actions.addAll(adminService.listerActionsLogs(admin));
        cbActionLog.setItems(FXCollections.observableArrayList(actions));
        cbActionLog.setValue(selection != null && actions.contains(selection) ? selection : "Toutes");
    }

    private void afficherErreur(String message) {
        lblMessage.getStyleClass().removeAll("msg-success", "msg-error");
        lblMessage.getStyleClass().add("msg-error");
        lblMessage.setText(message);
    }

    private void afficherSucces(String message) {
        lblMessage.getStyleClass().removeAll("msg-success", "msg-error");
        lblMessage.getStyleClass().add("msg-success");
        lblMessage.setText(message);
    }
}
