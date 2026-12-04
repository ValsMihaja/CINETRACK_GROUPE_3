package controller;

import exception.ValidationException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import model.StatChiffreAffaires;
import model.StatFilm;
import model.StatOccupation;
import service.ExportService;
import service.StatistiqueService;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StatistiqueControleur {

    @FXML
    private DatePicker dpDebut;

    @FXML
    private DatePicker dpFin;

    @FXML
    private Label lblMessage;

    @FXML
    private Label lblKpiCa;

    @FXML
    private Label lblKpiPlaces;

    @FXML
    private Label lblKpiTaux;

    @FXML
    private TableView<StatFilm> tableStatFilms;

    @FXML
    private TableColumn<StatFilm, String> colFilmTitre;

    @FXML
    private TableColumn<StatFilm, String> colFilmGenre;

    @FXML
    private TableColumn<StatFilm, String> colFilmNote;

    @FXML
    private TableColumn<StatFilm, Integer> colFilmPlaces;

    @FXML
    private TableColumn<StatFilm, String> colFilmCa;

    @FXML
    private ComboBox<String> cbModeCa;

    @FXML
    private TableView<StatChiffreAffaires> tableCa;

    @FXML
    private TableColumn<StatChiffreAffaires, String> colCaPeriode;

    @FXML
    private TableColumn<StatChiffreAffaires, Integer> colCaResa;

    @FXML
    private TableColumn<StatChiffreAffaires, Integer> colCaPlaces;

    @FXML
    private TableColumn<StatChiffreAffaires, String> colCaMontant;

    @FXML
    private TableView<StatOccupation> tableOccupation;

    @FXML
    private TableColumn<StatOccupation, String> colOccDate;

    @FXML
    private TableColumn<StatOccupation, String> colOccHeure;

    @FXML
    private TableColumn<StatOccupation, String> colOccSalle;

    @FXML
    private TableColumn<StatOccupation, String> colOccFilm;

    @FXML
    private TableColumn<StatOccupation, Integer> colOccOccupees;

    @FXML
    private TableColumn<StatOccupation, Integer> colOccCapacite;

    @FXML
    private TableColumn<StatOccupation, String> colOccTaux;

    private final StatistiqueService statistiqueService = new StatistiqueService();
    private final ExportService exportService = new ExportService();

    private List<StatFilm> statsFilmsActuels = new ArrayList<>();
    private List<StatOccupation> occupationsActuelles = new ArrayList<>();
    private List<StatChiffreAffaires> caMensuelActuel = new ArrayList<>();

    @FXML
    public void initialize() {
        colFilmTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colFilmGenre.setCellValueFactory(new PropertyValueFactory<>("genre"));
        colFilmNote.setCellValueFactory(new PropertyValueFactory<>("noteTexte"));
        colFilmPlaces.setCellValueFactory(new PropertyValueFactory<>("placesVendues"));
        colFilmCa.setCellValueFactory(new PropertyValueFactory<>("chiffreAffairesTexte"));

        colCaPeriode.setCellValueFactory(new PropertyValueFactory<>("periode"));
        colCaResa.setCellValueFactory(new PropertyValueFactory<>("nbReservations"));
        colCaPlaces.setCellValueFactory(new PropertyValueFactory<>("placesVendues"));
        colCaMontant.setCellValueFactory(new PropertyValueFactory<>("montantTexte"));

        colOccDate.setCellValueFactory(new PropertyValueFactory<>("dateTexte"));
        colOccHeure.setCellValueFactory(new PropertyValueFactory<>("heureTexte"));
        colOccSalle.setCellValueFactory(new PropertyValueFactory<>("nomSalle"));
        colOccFilm.setCellValueFactory(new PropertyValueFactory<>("titreFilm"));
        colOccOccupees.setCellValueFactory(new PropertyValueFactory<>("placesOccupees"));
        colOccCapacite.setCellValueFactory(new PropertyValueFactory<>("capacite"));
        colOccTaux.setCellValueFactory(new PropertyValueFactory<>("tauxTexte"));

        cbModeCa.setItems(FXCollections.observableArrayList("Par jour", "Par mois"));
        cbModeCa.setValue("Par jour");
        cbModeCa.valueProperty().addListener((obs, oldVal, newVal) -> chargerTableauCa());

        rafraichirTout();
    }

    @FXML
    private void rafraichirTout() {
        chargerStatistiques();
    }

    @FXML
    private void onFiltrer() {
        chargerStatistiques();
    }

    @FXML
    private void onReinitialiserPeriode() {
        dpDebut.setValue(null);
        dpFin.setValue(null);
        chargerStatistiques();
    }

    @FXML
    private void onExporterCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exporter les statistiques en CSV");
        chooser.setInitialFileName("statistiques_cinetrack_" + LocalDate.now() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV (*.csv)", "*.csv"));

        File fichier = chooser.showSaveDialog(tableStatFilms.getScene().getWindow());
        if (fichier == null) {
            return;
        }
        try {
            exportService.exporterStatistiquesCsv(
                    fichier,
                    dpDebut.getValue(),
                    dpFin.getValue(),
                    statsFilmsActuels,
                    occupationsActuelles,
                    caMensuelActuel
            );
            afficherSucces("Export CSV enregistré : " + fichier.getName());
        } catch (IOException e) {
            afficherErreur("Erreur lors de l'export CSV : " + e.getMessage());
        }
    }

    @FXML
    private void onExporterPdf() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exporter les statistiques en PDF");
        chooser.setInitialFileName("rapport_cinetrack_" + LocalDate.now() + ".pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Document PDF (*.pdf)", "*.pdf"));

        File fichier = chooser.showSaveDialog(tableStatFilms.getScene().getWindow());
        if (fichier == null) {
            return;
        }
        try {
            double caTotal = statistiqueService.calculerChiffreAffairesTotal(statsFilmsActuels);
            int totalPlaces = statistiqueService.calculerTotalPlacesVendues(statsFilmsActuels);
            double tauxMoyen = statistiqueService.calculerTauxOccupationMoyen(occupationsActuelles);

            exportService.exporterStatistiquesPdf(
                    fichier,
                    dpDebut.getValue(),
                    dpFin.getValue(),
                    statsFilmsActuels,
                    occupationsActuelles,
                    caMensuelActuel,
                    caTotal,
                    totalPlaces,
                    tauxMoyen
            );
            afficherSucces("Export PDF enregistré : " + fichier.getName());
        } catch (IOException e) {
            afficherErreur("Erreur lors de l'export PDF : " + e.getMessage());
        }
    }

    private void chargerStatistiques() {
        try {
            LocalDate debut = dpDebut.getValue();
            LocalDate fin = dpFin.getValue();

            statsFilmsActuels = statistiqueService.listerFilmsLesPlusReserves(debut, fin);
            occupationsActuelles = statistiqueService.listerTauxOccupation(debut, fin);
            caMensuelActuel = statistiqueService.listerChiffreAffairesParMois();

            tableStatFilms.setItems(FXCollections.observableArrayList(statsFilmsActuels));
            tableOccupation.setItems(FXCollections.observableArrayList(occupationsActuelles));
            chargerTableauCa();

            double caTotal = statistiqueService.calculerChiffreAffairesTotal(statsFilmsActuels);
            int totalPlaces = statistiqueService.calculerTotalPlacesVendues(statsFilmsActuels);
            double tauxMoyen = statistiqueService.calculerTauxOccupationMoyen(occupationsActuelles);

            lblKpiCa.setText(String.format("%.2f Rs", caTotal));
            lblKpiPlaces.setText(String.valueOf(totalPlaces));
            lblKpiTaux.setText(String.format("%.1f %%", tauxMoyen));
            lblMessage.setText("");
        } catch (ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
    }

    private void chargerTableauCa() {
        try {
            List<StatChiffreAffaires> liste;
            if ("Par mois".equals(cbModeCa.getValue())) {
                liste = caMensuelActuel;
            } else {
                liste = statistiqueService.listerChiffreAffairesParJour(dpDebut.getValue(), dpFin.getValue());
            }
            tableCa.setItems(FXCollections.observableArrayList(liste));
        } catch (ValidationException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Erreur base de données : " + e.getMessage());
        }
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
