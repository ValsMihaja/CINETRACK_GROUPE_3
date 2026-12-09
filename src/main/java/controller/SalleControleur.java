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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Salle;
import service.SalleService;
import service.SessionUtilisateur;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SalleControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private TextField txtRechercheNom;

    @FXML
    private TextField txtRechercheCapaciteMin;

    @FXML
    private TextField txtRechercheEquipement;

    @FXML
    private TableView<Salle> tableSalles;

    @FXML
    private TableColumn<Salle, Integer> colId;

    @FXML
    private TableColumn<Salle, String> colNom;

    @FXML
    private TableColumn<Salle, Integer> colCapacite;

    @FXML
    private TableColumn<Salle, String> colEquipement;

    // Ajout : colonne d'affichage de l'état (Disponible / En maintenance)
    @FXML
    private TableColumn<Salle, String> colEtat;

    @FXML
    private TextField txtNom;

    @FXML
    private TextField txtCapacite;

    @FXML
    private TextField txtEquipement;

    // Ajout : liste déroulante et bouton rapide pour gérer l'état d'une salle
    @FXML
    private ComboBox<String> cbEtat;

    @FXML
    private Button btnBasculerEtat;

    @FXML
    private VBox paneFormulaire;

    @FXML
    private Button btnSupprimer;

    // Ajout : libellés d'affichage dans l'interface pour les deux états possibles
    private static final String LIBELLE_DISPONIBLE = "Disponible";
    private static final String LIBELLE_EN_MAINTENANCE = "En maintenance";

    private final SalleService salleService = new SalleService();
    private Salle salleSelectionnee;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idSalle"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCapacite.setCellValueFactory(new PropertyValueFactory<>("capacite"));
        colEquipement.setCellValueFactory(new PropertyValueFactory<>("equipement"));
        // Ajout : liaison de la colonne État et initialisation de la ComboBox
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etatTexte"));
        cbEtat.setItems(FXCollections.observableArrayList(LIBELLE_DISPONIBLE, LIBELLE_EN_MAINTENANCE));
        cbEtat.setValue(LIBELLE_DISPONIBLE);

        tableSalles.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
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
            List<Salle> salles = salleService.listerSalles();
            tableSalles.setItems(FXCollections.observableArrayList(salles));
            lblMessage.setText("");
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onRechercher() {
        try {
            Integer capaciteMin = parseIntegerOptionnel(txtRechercheCapaciteMin.getText(), "capacité minimale");
            List<Salle> resultats = salleService.rechercherSalles(
                    txtRechercheNom.getText(),
                    capaciteMin,
                    txtRechercheEquipement.getText()
            );
            tableSalles.setItems(FXCollections.observableArrayList(resultats));
            afficherSucces(resultats.size() + " salle(s) trouvée(s).");
        } catch (ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur lors de la recherche : " + e.getMessage());
        }
    }

    @FXML
    private void onReinitialiserRecherche() {
        txtRechercheNom.clear();
        txtRechercheCapaciteMin.clear();
        txtRechercheEquipement.clear();
        rafraichirTable();
    }

    @FXML
    private void onAjouter() {
        try {
            Salle nouvelleSalle = construireSalleDepuisFormulaire(0);
            salleService.ajouterSalle(nouvelleSalle, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Salle ajoutée avec succès.");
        } catch (AuthentificationException | ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        if (salleSelectionnee == null) {
            afficherErreur("Veuillez sélectionner une salle dans le tableau.");
            return;
        }
        try {
            Salle salleModifiee = construireSalleDepuisFormulaire(salleSelectionnee.getIdSalle());
            salleService.modifierSalle(salleModifiee, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Salle modifiée avec succès.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        if (salleSelectionnee == null) {
            afficherErreur("Veuillez sélectionner une salle à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer la salle \"" + salleSelectionnee.getNom() + "\" ?");
        confirmation.setContentText("Cette action supprimera aussi les séances prévues dans cette salle.");

        Optional<ButtonType> choix = confirmation.showAndWait();
        if (choix.isEmpty() || choix.get() != ButtonType.OK) {
            return;
        }

        try {
            salleService.supprimerSalle(salleSelectionnee.getIdSalle(), SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            onVider();
            afficherSucces("Salle supprimée.");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    // Ajout : bascule rapide DISPONIBLE <-> EN_MAINTENANCE sur la salle sélectionnée
    @FXML
    private void onBasculerEtat() {
        if (salleSelectionnee == null) {
            afficherErreur("Veuillez sélectionner une salle dans le tableau.");
            return;
        }
        int idSalle = salleSelectionnee.getIdSalle();
        String nomSalle = salleSelectionnee.getNom();
        String nouvelEtat = salleSelectionnee.estEnMaintenance()
                ? Salle.ETAT_DISPONIBLE
                : Salle.ETAT_EN_MAINTENANCE;
        try {
            salleService.modifierEtatSalle(idSalle, nouvelEtat, SessionUtilisateur.getUtilisateurConnecte());
            rafraichirTable();
            selectionnerSalleParId(idSalle);
            String libelle = Salle.ETAT_EN_MAINTENANCE.equals(nouvelEtat)
                    ? LIBELLE_EN_MAINTENANCE
                    : LIBELLE_DISPONIBLE;
            afficherSucces("État de la salle \"" + nomSalle + "\" modifié : " + libelle + ".");
        } catch (AuthentificationException | ValidationException | EntiteIntrouvableException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    // Ajout : resélectionne une salle après rafraîchissement pour garder le formulaire synchronisé
    private void selectionnerSalleParId(int idSalle) {
        for (Salle salle : tableSalles.getItems()) {
            if (salle.getIdSalle() == idSalle) {
                tableSalles.getSelectionModel().select(salle);
                break;
            }
        }
    }

    @FXML
    private void onVider() {
        salleSelectionnee = null;
        tableSalles.getSelectionModel().clearSelection();
        txtNom.clear();
        txtCapacite.clear();
        txtEquipement.clear();
        // Ajout : réinitialisation de l'état et du bouton de bascule
        cbEtat.setValue(LIBELLE_DISPONIBLE);
        if (btnBasculerEtat != null) {
            btnBasculerEtat.setText("Passer en maintenance");
        }
    }

    private void remplirFormulaire(Salle salle) {
        salleSelectionnee = salle;
        if (salle == null) {
            cbEtat.setValue(LIBELLE_DISPONIBLE);
            if (btnBasculerEtat != null) {
                btnBasculerEtat.setText("Passer en maintenance");
            }
            return;
        }
        txtNom.setText(salle.getNom());
        txtCapacite.setText(String.valueOf(salle.getCapacite()));
        txtEquipement.setText(salle.getEquipement() != null ? salle.getEquipement() : "");
        // Ajout : synchronisation de la ComboBox et du bouton de bascule selon l'état de la salle
        cbEtat.setValue(salle.getEtatTexte());
        if (btnBasculerEtat != null) {
            btnBasculerEtat.setText(salle.estEnMaintenance() ? "Passer en disponible" : "Passer en maintenance");
        }
    }

    private Salle construireSalleDepuisFormulaire(int idSalle) throws ValidationException {
        int capacite;
        try {
            capacite = Integer.parseInt(txtCapacite.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("La capacité doit être un nombre entier valide.");
        }
        // Ajout : prise en compte de l'état choisi dans le formulaire
        String etat = LIBELLE_EN_MAINTENANCE.equals(cbEtat.getValue())
                ? Salle.ETAT_EN_MAINTENANCE
                : Salle.ETAT_DISPONIBLE;
        return new Salle(idSalle, txtNom.getText(), capacite, txtEquipement.getText(), etat);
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
