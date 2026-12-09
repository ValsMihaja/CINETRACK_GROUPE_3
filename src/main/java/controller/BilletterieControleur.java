package controller;

import exception.PlaceIndisponibleException;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import model.Client;
import model.Reservation;
import model.Seance;
import model.Tarif;
import service.ClientService;
import service.ReservationService;
import service.SeanceService;
import service.SessionUtilisateur;
import service.TarifService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class BilletterieControleur {

    @FXML
    private Label lblMessage;

    @FXML
    private ComboBox<Seance> cbSeance;

    @FXML
    private ComboBox<Client> cbClient;

    @FXML
    private ComboBox<Tarif> cbTarif;

    @FXML
    private Label lblPlacesChoisies;

    @FXML
    private Label lblMontantTotal;

    @FXML
    private Label lblDispoSeance;

    @FXML
    private GridPane gridSieges;

    @FXML
    private TableView<Reservation> tableReservations;

    @FXML
    private TableColumn<Reservation, String> colBillet;

    @FXML
    private TableColumn<Reservation, String> colClient;

    @FXML
    private TableColumn<Reservation, String> colSeance;

    @FXML
    private TableColumn<Reservation, String> colPlaces;

    @FXML
    private TableColumn<Reservation, Integer> colNbPlaces;

    @FXML
    private TableColumn<Reservation, String> colTarif;

    @FXML
    private TableColumn<Reservation, String> colMontant;

    @FXML
    private TableColumn<Reservation, String> colStatut;

    private final SeanceService seanceService = new SeanceService();
    private final ClientService clientService = new ClientService();
    private final TarifService tarifService = new TarifService();
    private final ReservationService reservationService = new ReservationService();

    private final List<String> placesSelectionnees = new ArrayList<>();
    private List<String> placesOccupees = new ArrayList<>();

    @FXML
    public void initialize() {
        colBillet.setCellValueFactory(new PropertyValueFactory<>("numeroBillet"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomCompletClient"));
        colSeance.setCellValueFactory(new PropertyValueFactory<>("infoSeance"));
        colPlaces.setCellValueFactory(new PropertyValueFactory<>("placesChoisies"));
        colNbPlaces.setCellValueFactory(new PropertyValueFactory<>("nbPlaces"));
        colTarif.setCellValueFactory(new PropertyValueFactory<>("libelleTarif"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montantTexte"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        rafraichirDonnees();
    }

    @FXML
    private void rafraichirDonnees() {
        try {
            Seance seanceActuelle = cbSeance.getValue();
            Integer idSeanceActuelle = seanceActuelle != null ? seanceActuelle.getIdSeance() : null;

            // Ajout : n'afficher que les séances à venir dans la billetterie
            List<Seance> seances = seanceService.listerSeancesAVenir();
            cbSeance.setItems(FXCollections.observableArrayList(seances));
            if (idSeanceActuelle != null) {
                for (Seance s : seances) {
                    if (s.getIdSeance() == idSeanceActuelle) {
                        cbSeance.setValue(s);
                        break;
                    }
                }
            } else if (!seances.isEmpty()) {
                cbSeance.setValue(seances.get(0));
            }

            List<Client> clients = clientService.listerClients();
            cbClient.setItems(FXCollections.observableArrayList(clients));
            if (cbClient.getValue() == null && !clients.isEmpty()) {
                cbClient.setValue(clients.get(0));
            }

            List<Tarif> tarifs = tarifService.listerTarifsActifs();
            cbTarif.setItems(FXCollections.observableArrayList(tarifs));
            if (cbTarif.getValue() == null && !tarifs.isEmpty()) {
                cbTarif.setValue(tarifs.get(0));
            }

            tableReservations.setItems(FXCollections.observableArrayList(reservationService.listerReservations()));
            onSeanceChangee();
            lblMessage.setText("");
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onSeanceChangee() {
        placesSelectionnees.clear();
        Seance seance = cbSeance.getValue();
        if (seance == null) {
            gridSieges.getChildren().clear();
            // Ajout : message clair si aucune séance future n'est programmée
            lblDispoSeance.setText("Aucune séance à venir.");
            mettreAJourResume();
            return;
        }

        try {
            placesOccupees = reservationService.listerPlacesOccupees(seance.getIdSeance());
            lblDispoSeance.setText("Places dispo : " + seance.getPlacesDispo() + " / " + seance.getCapaciteSalle());
            dessinerPlanSalle(seance);
            mettreAJourResume();
        } catch (SQLException e) {
            afficherErreur("Erreur chargement du plan de salle : " + e.getMessage());
        }
    }

    @FXML
    private void onEffacerSelection() {
        placesSelectionnees.clear();
        Seance seance = cbSeance.getValue();
        if (seance != null) {
            dessinerPlanSalle(seance);
        }
        mettreAJourResume();
    }

    @FXML
    private void mettreAJourResume() {
        if (placesSelectionnees.isEmpty()) {
            lblPlacesChoisies.setText("Places : aucune sélectionnée");
            lblMontantTotal.setText("Montant total : 0.00 Rs");
            return;
        }

        List<String> affichees = new ArrayList<>(placesSelectionnees);
        Collections.sort(affichees);
        lblPlacesChoisies.setText("Places (" + affichees.size() + ") : " + String.join(", ", affichees));

        Tarif tarif = cbTarif.getValue();
        if (tarif != null) {
            double total = tarif.calculerMontant(affichees.size());
            lblMontantTotal.setText(String.format("Montant total : %.2f Rs", total));
        } else {
            lblMontantTotal.setText("Montant total : 0.00 Rs");
        }
    }

    @FXML
    private void onConfirmerReservation() {
        try {
            Seance seance = cbSeance.getValue();
            Client client = cbClient.getValue();
            Tarif tarif = cbTarif.getValue();

            Reservation reservation = reservationService.reserverPlaces(
                    seance,
                    client,
                    tarif,
                    SessionUtilisateur.getUtilisateurConnecte(),
                    placesSelectionnees
            );

            rafraichirDonnees();
            afficherSucces("Réservation confirmée : billet " + reservation.getNumeroBillet());

            Alert billetAlert = new Alert(Alert.AlertType.INFORMATION);
            billetAlert.setTitle("Billet généré");
            billetAlert.setHeaderText("Réservation confirmée");
            billetAlert.setContentText(reservation.genererRecapitulatifBillet());
            billetAlert.showAndWait();
        } catch (ValidationException | PlaceIndisponibleException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void onVoirBillet() {
        Reservation selection = tableReservations.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Veuillez sélectionner une réservation dans le tableau.");
            return;
        }
        Alert billetAlert = new Alert(Alert.AlertType.INFORMATION);
        billetAlert.setTitle("Récapitulatif billet");
        billetAlert.setHeaderText("Billet " + selection.getNumeroBillet());
        billetAlert.setContentText(selection.genererRecapitulatifBillet());
        billetAlert.showAndWait();
    }

    @FXML
    private void onAnnulerReservation() {
        Reservation selection = tableReservations.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Veuillez sélectionner une réservation à annuler.");
            return;
        }
        if ("ANNULEE".equalsIgnoreCase(selection.getStatut())) {
            afficherErreur("Cette réservation est déjà annulée.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Annuler le billet " + selection.getNumeroBillet() + " ?");
        confirmation.setContentText("Les places (" + selection.getPlacesChoisies() + ") seront libérées.");

        Optional<ButtonType> choix = confirmation.showAndWait();
        if (choix.isEmpty() || choix.get() != ButtonType.OK) {
            return;
        }

        try {
            reservationService.annulerReservation(
                    selection.getIdReservation(),
                    SessionUtilisateur.getUtilisateurConnecte()
            );
            rafraichirDonnees();
            afficherSucces("Réservation annulée et places libérées.");
        } catch (ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }
//pour tracer le plan de salle et gérer les clics sur les places
    private void dessinerPlanSalle(Seance seance) {
        gridSieges.getChildren().clear();
        int capacite = seance.getCapaciteSalle();
        List<String> sieges = reservationService.genererPlanSalle(capacite);
        int parRangee = capacite > 150 ? 15 : 10;

        for (int i = 0; i < sieges.size(); i++) {
            String code = sieges.get(i);
            int row = i / parRangee;
            int col = i % parRangee;

            Button btn = new Button(code);
            if (placesOccupees.contains(code)) {
                btn.getStyleClass().add("seat-taken");
                btn.setDisable(true);
            } else if (placesSelectionnees.contains(code)) {
                btn.getStyleClass().add("seat-selected");
                btn.setOnAction(e -> basculerPlace(code, btn));
            } else {
                btn.getStyleClass().add("seat-free");
                btn.setOnAction(e -> basculerPlace(code, btn));
            }
            gridSieges.add(btn, col, row);
        }
    }

    private void basculerPlace(String code, Button btn) {
        if (placesSelectionnees.contains(code)) {
            placesSelectionnees.remove(code);
            btn.getStyleClass().remove("seat-selected");
            if (!btn.getStyleClass().contains("seat-free")) {
                btn.getStyleClass().add("seat-free");
            }
        } else {
            placesSelectionnees.add(code);
            btn.getStyleClass().remove("seat-free");
            if (!btn.getStyleClass().contains("seat-selected")) {
                btn.getStyleClass().add("seat-selected");
            }
        }
        mettreAJourResume();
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
