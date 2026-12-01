package controller;

import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Tarif;
import service.SessionUtilisateur;
import service.TarifService;

import java.sql.SQLException;
import java.util.List;

public class TarifControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private TableView<Tarif> tableTarifs;

    @FXML
    private TableColumn<Tarif, Integer> colId;

    @FXML
    private TableColumn<Tarif, String> colCategorie;

    @FXML
    private TableColumn<Tarif, String> colLibelle;

    @FXML
    private TableColumn<Tarif, String> colPrix;

    @FXML
    private TableColumn<Tarif, String> colStatut;

    @FXML
    private TableColumn<Tarif, String> colDescription;

    @FXML
    private TextField txtCategorie;

    @FXML
    private TextField txtLibelle;

    @FXML
    private TextField txtPrix;

    @FXML
    private TextArea txtDescription;

    @FXML
    private CheckBox chkActif;

    @FXML
    private VBox paneFormulaire;

    private final TarifService tarifService = new TarifService();
    private Tarif tarifSelectionne;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idTarif"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixTexte"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("actifTexte"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        tableTarifs.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            remplirFormulaire(newVal);
        });

        appliquerDroitsAcces();
        rafraichirTable();
    }

    private void appliquerDroitsAcces() {
        if (!SessionUtilisateur.estManagerOuPlus()) {
            paneFormulaire.setVisible(false);
            paneFormulaire.setManaged(false);
        }
    }

    @FXML
    private void rafraichirTable() {
        try {
            List<Tarif> tarifs = tarifService.listerTarifs();
            tableTarifs.setItems(FXCollections.observableArrayList(tarifs));
            lblMessage.setText("");
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        if (tarifSelectionne == null) {
            afficherErreur("Veuillez sélectionner un tarif dans le tableau.");
            return;
        }

        double prix;
        try {
            prix = Double.parseDouble(txtPrix.getText().trim().replace(",", "."));
        } catch (NullPointerException | NumberFormatException e) {
            afficherErreur("Le prix unitaire doit être un nombre valide.");
            return;
        }

        try {
            Tarif modifie = new Tarif(
                    tarifSelectionne.getIdTarif(),
                    tarifSelectionne.getCategorie(),
                    txtLibelle.getText(),
                    prix,
                    txtDescription.getText(),
                    chkActif.isSelected()
            );
            tarifService.modifierTarif(modifie, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Tarif modifié avec succès.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onVider() {
        tarifSelectionne = null;
        tableTarifs.getSelectionModel().clearSelection();
        txtCategorie.clear();
        txtLibelle.clear();
        txtPrix.clear();
        txtDescription.clear();
        chkActif.setSelected(false);
    }

    private void remplirFormulaire(Tarif tarif) {
        tarifSelectionne = tarif;
        if (tarif == null) {
            return;
        }
        txtCategorie.setText(tarif.getCategorie());
        txtLibelle.setText(tarif.getLibelle());
        txtPrix.setText(String.valueOf(tarif.getPrixUnitaire()));
        txtDescription.setText(tarif.getDescription() != null ? tarif.getDescription() : "");
        chkActif.setSelected(tarif.isActif());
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
