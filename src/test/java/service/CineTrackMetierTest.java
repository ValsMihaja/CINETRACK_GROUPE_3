package service;

import exception.AuthentificationException;
import exception.PlaceIndisponibleException;
import exception.ValidationException;
import impl.SalleDaoImpl;
import model.Avis;
import model.Client;
import model.Film;
import model.LogSecurite;
import model.Reservation;
import model.Salle;
import model.Seance;
import model.StatChiffreAffaires;
import model.StatFilm;
import model.StatOccupation;
import model.Tarif;
import model.Utilisateur;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CineTrackMetierTest {

    private final AuthentificationService authService = new AuthentificationService();
    private final FilmService filmService = new FilmService();
    private final SalleService salleService = new SalleService();
    private final SeanceService seanceService = new SeanceService();
    private final ClientService clientService = new ClientService();
    private final TarifService tarifService = new TarifService();
    private final ReservationService reservationService = new ReservationService();
    private final AvisService avisService = new AvisService();
    private final AdministrationService adminService = new AdministrationService();
    private final StatistiqueService statistiqueService = new StatistiqueService();
    private final ExportService exportService = new ExportService();

    @Test
    void testAuthentificationBCryptEtBlocage() throws Exception {
        assertThrows(ValidationException.class, () -> authService.connecter("", "admin123"));

        assertThrows(AuthentificationException.class, () -> authService.connecter("caissier3", "caissier123"));
        assertThrows(AuthentificationException.class, () -> authService.connecter("caissier2", "mauvais_mdp"));

        Utilisateur caissier = authService.connecter("caissier2", "caissier123");
        assertEquals("CAISSIER", caissier.getRole());

        Utilisateur admin = authService.connecter("admin", "admin123");
        assertTrue(admin.estAdmin());
        assertTrue(SessionUtilisateur.estConnecte());

        authService.deconnecter();
        assertFalse(SessionUtilisateur.estConnecte());
    }

    @Test
    void testFilmValidationRechercheCrudEtDroits() throws Exception {
        Utilisateur caissier = new Utilisateur("caissier_test", "hash", "Test", "User", "CAISSIER");
        Utilisateur manager = new Utilisateur("manager_test", "hash", "Test", "Manager", "MANAGER");
        Utilisateur admin = new Utilisateur("admin_test", "hash", "Test", "Admin", "ADMIN");

        assertThrows(ValidationException.class,
                () -> filmService.ajouterFilm(new Film("", "Action", 100, 7.0, ""), admin));
        assertThrows(ValidationException.class,
                () -> filmService.ajouterFilm(new Film("Film Valide", "Action", -10, 7.0, ""), admin));
        assertThrows(ValidationException.class,
                () -> filmService.ajouterFilm(new Film("Film Valide", "Action", 100, 12.0, ""), admin));

        assertThrows(AuthentificationException.class,
                () -> filmService.ajouterFilm(new Film("Test Caissier", "Action", 100, 7.0, ""), caissier));

        Film cree = filmService.ajouterFilm(new Film("Test JUnit Horizon", "Action", 115, 8.0, "Synopsis test"), manager);
        assertTrue(cree.getIdFilm() > 0);
        try {
            List<Film> trouves = filmService.rechercherFilms("JUnit Horizon", "Action", 120, 7.5);
            assertEquals(1, trouves.size());

            cree.setDuree(125);
            assertThrows(AuthentificationException.class,
                    () -> filmService.modifierFilm(cree, caissier));

            filmService.modifierFilm(cree, manager);

            assertThrows(AuthentificationException.class,
                    () -> filmService.supprimerFilm(cree.getIdFilm(), caissier));
            assertThrows(AuthentificationException.class,
                    () -> filmService.supprimerFilm(cree.getIdFilm(), manager));
        } finally {
            filmService.supprimerFilm(cree.getIdFilm(), admin);
        }
    }

    @Test
    void testSalleValidationRechercheCrudEtDroits() throws Exception {
        Utilisateur caissier = new Utilisateur("caissier_test", "hash", "Test", "User", "CAISSIER");
        Utilisateur manager = new Utilisateur("manager_test", "hash", "Test", "Manager", "MANAGER");
        Utilisateur admin = new Utilisateur("admin_test", "hash", "Test", "Admin", "ADMIN");

        assertThrows(ValidationException.class,
                () -> salleService.ajouterSalle(new Salle("", 80, "4K"), admin));
        assertThrows(ValidationException.class,
                () -> salleService.ajouterSalle(new Salle("Salle Test", 0, "4K"), admin));
        assertThrows(ValidationException.class,
                () -> salleService.ajouterSalle(new Salle("Salle Apollo", 100, "4K"), admin));

        assertThrows(AuthentificationException.class,
                () -> salleService.ajouterSalle(new Salle("Salle Caissier", 80, "4K"), caissier));

        Salle creee = salleService.ajouterSalle(new Salle("Salle Test JUnit", 65, "Laser Test"), manager);
        assertTrue(creee.getIdSalle() > 0);
        try {
            List<Salle> trouvees = salleService.rechercherSalles("Test JUnit", 50, "Laser");
            assertEquals(1, trouvees.size());

            creee.setCapacite(70);
            assertThrows(AuthentificationException.class,
                    () -> salleService.modifierSalle(creee, caissier));

            salleService.modifierSalle(creee, manager);

            assertThrows(AuthentificationException.class,
                    () -> salleService.supprimerSalle(creee.getIdSalle(), caissier));
            assertThrows(AuthentificationException.class,
                    () -> salleService.supprimerSalle(creee.getIdSalle(), manager));
        } finally {
            salleService.supprimerSalle(creee.getIdSalle(), admin);
        }
    }

    @Test
    void testChoixPlacesReservationEtAnnulation() throws Exception {
        List<String> plan = reservationService.genererPlanSalle(25);
        assertEquals(25, plan.size());
        assertEquals("A1", plan.get(0));
        assertEquals("A10", plan.get(9));
        assertEquals("B1", plan.get(10));
        assertEquals("C5", plan.get(24));

        Client client = clientService.listerClients().get(0);
        Tarif tarif = tarifService.listerTarifs().get(0);
        Utilisateur admin = authService.connecter("admin", "admin123");

        assertEquals(tarif.getPrixUnitaire() * 2, reservationService.calculerMontantTotal(tarif, 2));

        // Ajout : vérifier le refus de réservation sur une séance passée
        Seance seancePassee = seanceService.listerSeances().get(0);
        assertThrows(ValidationException.class,
                () -> reservationService.reserverPlaces(seancePassee, client, tarif, admin, List.of("D10")));
        assertFalse(seanceService.listerSeancesAVenir().isEmpty());

        Seance seance = seanceService.ajouterSeance(
                new Seance(1, 1, LocalDate.now().plusDays(25), LocalTime.of(19, 0), 120), admin);
        Reservation res = null;
        try {
            String placeTest = "D10";
            assertFalse(reservationService.listerReservations().isEmpty());
            assertFalse(reservationService.listerPlacesOccupees(seance.getIdSeance()).contains(placeTest));

            res = reservationService.reserverPlaces(seance, client, tarif, admin, List.of(placeTest));
            assertNotNull(res);
            assertEquals(placeTest, res.getPlacesChoisies());

            assertTrue(reservationService.listerPlacesOccupees(seance.getIdSeance()).contains(placeTest));

            assertThrows(PlaceIndisponibleException.class,
                    () -> reservationService.reserverPlaces(seance, client, tarif, admin, List.of(placeTest)));

            reservationService.annulerReservation(res.getIdReservation(), admin);
            assertFalse(reservationService.listerPlacesOccupees(seance.getIdSeance()).contains(placeTest));
        } finally {
            if (res != null) {
                reservationService.supprimerReservationTest(res.getIdReservation());
            }
            seanceService.supprimerSeance(seance.getIdSeance(), admin);
            authService.deconnecter();
        }
    }

    @Test
    void testAvisValidationEtTriggerNote() throws Exception {
        assertFalse(avisService.listerAvis().isEmpty());
        assertThrows(ValidationException.class,
                () -> avisService.ajouterAvis(new Avis(1, 1, 11.0, "Trop élevé")));
        assertThrows(ValidationException.class,
                () -> avisService.ajouterAvis(new Avis(1, 1, 8.0, "   ")));

        Utilisateur admin = authService.connecter("admin", "admin123");
        Avis avis = avisService.ajouterAvis(new Avis(2, 1, 9.5, "Avis test JUnit"));
        assertTrue(avis.getIdAvis() > 0);
        try {
            assertFalse(avisService.listerAvisParFilm(2).isEmpty());
        } finally {
            avisService.supprimerAvis(avis.getIdAvis(), admin);
            authService.deconnecter();
        }
    }

    @Test
    void testSeanceValidationRechercheCrudConflitsEtDroits() throws Exception {
        Utilisateur caissier = new Utilisateur("caissier_test", "hash", "Test", "User", "CAISSIER");
        Utilisateur manager = new Utilisateur("manager_test", "hash", "Test", "Manager", "MANAGER");
        Utilisateur admin = new Utilisateur("admin_test", "hash", "Test", "Admin", "ADMIN");

        LocalDate dateTest = LocalDate.now().plusDays(20);
        assertThrows(ValidationException.class,
                () -> seanceService.ajouterSeance(new Seance(1, 1, null, LocalTime.of(14, 0), 100), admin));
        // Ajout : vérifier qu'une séance dans le passé est refusée
        ValidationException exPassee = assertThrows(ValidationException.class,
                () -> seanceService.ajouterSeance(new Seance(1, 1, LocalDate.now().minusDays(1), LocalTime.of(14, 0), 120), admin));
        assertTrue(exPassee.getMessage().toLowerCase().contains("passée"));
        assertThrows(ValidationException.class,
                () -> seanceService.ajouterSeance(new Seance(1, 1, LocalDate.of(2026, 11, 6), LocalTime.of(10, 30), 120), admin));
        assertThrows(AuthentificationException.class,
                () -> seanceService.ajouterSeance(new Seance(1, 1, dateTest, LocalTime.of(14, 0), 120), caissier));

        Seance creee = seanceService.ajouterSeance(new Seance(1, 1, dateTest, LocalTime.of(14, 0), 120), manager);
        assertTrue(creee.getIdSeance() > 0);
        try {
            assertThrows(ValidationException.class,
                    () -> seanceService.ajouterSeance(new Seance(2, 1, dateTest, LocalTime.of(15, 0), 120), manager));

            List<Seance> trouvees = seanceService.rechercherSeances(dateTest, 1, 1);
            assertEquals(1, trouvees.size());

            creee.setHeure(LocalTime.of(16, 30));
            assertThrows(AuthentificationException.class,
                    () -> seanceService.modifierSeance(creee, caissier));
            seanceService.modifierSeance(creee, manager);

            assertThrows(AuthentificationException.class,
                    () -> seanceService.supprimerSeance(creee.getIdSeance(), caissier));
            assertThrows(AuthentificationException.class,
                    () -> seanceService.supprimerSeance(creee.getIdSeance(), manager));
        } finally {
            seanceService.supprimerSeance(creee.getIdSeance(), admin);
        }
    }

    @Test
    void testClientCrudRechercheEtDroits() throws Exception {
        Utilisateur caissier = new Utilisateur("caissier_test", "hash", "Test", "User", "CAISSIER");
        Utilisateur manager = new Utilisateur("manager_test", "hash", "Test", "Manager", "MANAGER");
        Utilisateur admin = new Utilisateur("admin_test", "hash", "Test", "Admin", "ADMIN");

        assertThrows(ValidationException.class,
                () -> clientService.ajouterClient(new Client("", "Paul", "paul@test.mu", "55551234"), caissier));
        assertThrows(ValidationException.class,
                () -> clientService.ajouterClient(new Client("Dupont", "Paul", "email_invalide", "55551234"), caissier));

        Client cree = clientService.ajouterClient(
                new Client("TestClient", "Lina", "lina.junit@cinetrack.mu", "59001234"), caissier);
        assertTrue(cree.getIdClient() > 0);
        try {
            assertThrows(ValidationException.class,
                    () -> clientService.ajouterClient(
                            new Client("Autre", "Nom", "lina.junit@cinetrack.mu", "59009999"), caissier));

            List<Client> trouves = clientService.rechercherClients("lina.junit");
            assertEquals(1, trouves.size());

            cree.setTelephone("59005678");
            clientService.modifierClient(cree, caissier);

            assertThrows(AuthentificationException.class,
                    () -> clientService.supprimerClient(cree.getIdClient(), caissier));
            assertThrows(AuthentificationException.class,
                    () -> clientService.supprimerClient(cree.getIdClient(), manager));
        } finally {
            clientService.supprimerClient(cree.getIdClient(), admin);
        }
    }

    @Test
    void testTarifModificationCalculEtDroits() throws Exception {
        Utilisateur caissier = new Utilisateur("caissier_test", "hash", "Test", "User", "CAISSIER");
        Utilisateur manager = new Utilisateur("manager_test", "hash", "Test", "Manager", "MANAGER");

        Tarif original = tarifService.listerTarifs().get(0);
        double ancienPrix = original.getPrixUnitaire();
        String ancienLibelle = original.getLibelle();
        String ancienneDesc = original.getDescription();
        boolean ancienActif = original.isActif();

        assertThrows(AuthentificationException.class,
                () -> tarifService.modifierTarif(original, caissier));

        Tarif invalide = new Tarif(original.getIdTarif(), original.getCategorie(), original.getLibelle(), -10.0, "", true);
        assertThrows(ValidationException.class,
                () -> tarifService.modifierTarif(invalide, manager));

        try {
            Tarif modifie = new Tarif(original.getIdTarif(), original.getCategorie(), ancienLibelle, ancienPrix + 25.0, ancienneDesc, ancienActif);
            tarifService.modifierTarif(modifie, manager);
            assertEquals((ancienPrix + 25.0) * 3, reservationService.calculerMontantTotal(modifie, 3), 0.001);
        } finally {
            tarifService.modifierTarif(
                    new Tarif(original.getIdTarif(), original.getCategorie(), ancienLibelle, ancienPrix, ancienneDesc, ancienActif),
                    manager
            );
        }
    }

    @Test
    void testAdministrationUtilisateursEtLogsSecurite() throws Exception {
        Utilisateur caissier = new Utilisateur("caissier_test", "hash", "Test", "User", "CAISSIER");
        Utilisateur manager = new Utilisateur("manager_test", "hash", "Test", "Manager", "MANAGER");
        Utilisateur admin = authService.connecter("admin", "admin123");

        assertThrows(AuthentificationException.class, () -> adminService.listerUtilisateurs(caissier));
        assertThrows(AuthentificationException.class, () -> adminService.listerLogs(manager));
        assertThrows(ValidationException.class,
                () -> adminService.creerUtilisateur("ab", "secret123", "Nom", "Prenom", "CAISSIER", admin));
        assertThrows(ValidationException.class,
                () -> adminService.creerUtilisateur("junit_user", "123", "Nom", "Prenom", "CAISSIER", admin));

        Utilisateur cree = adminService.creerUtilisateur(
                "junit_secu", "motdepasse123", "Secu", "Test", "CAISSIER", admin);
        assertTrue(cree.getIdUtilisateur() > 0);
        try {
            Utilisateur connecte = authService.connecter("junit_secu", "motdepasse123");
            assertEquals("junit_secu", connecte.getLogin());

            adminService.bloquerCompte(cree.getIdUtilisateur(), admin);
            assertThrows(AuthentificationException.class,
                    () -> authService.connecter("junit_secu", "motdepasse123"));

            adminService.debloquerCompte(cree.getIdUtilisateur(), admin);
            Utilisateur reconnecte = authService.connecter("junit_secu", "motdepasse123");
            assertEquals("CAISSIER", reconnecte.getRole());

            List<LogSecurite> logs = adminService.rechercherLogs("CREATION_UTILISATEUR", "junit_secu", admin);
            assertFalse(logs.isEmpty());
        } finally {
            adminService.supprimerUtilisateur(cree.getIdUtilisateur(), admin);
            authService.deconnecter();
        }
    }

    @Test
    void testStatistiquesEtExportsCsvPdf() throws Exception {
        assertThrows(ValidationException.class, () -> statistiqueService.listerFilmsLesPlusReserves(
                LocalDate.of(2026, 12, 31), LocalDate.of(2026, 1, 1)));

        List<StatFilm> statsFilms = statistiqueService.listerFilmsLesPlusReserves(null, null);
        List<StatOccupation> occupations = statistiqueService.listerTauxOccupation(null, null);
        List<StatChiffreAffaires> caJour = statistiqueService.listerChiffreAffairesParJour(null, null);
        List<StatChiffreAffaires> caMois = statistiqueService.listerChiffreAffairesParMois();

        assertFalse(statsFilms.isEmpty());
        assertFalse(occupations.isEmpty());
        assertNotNull(caJour);
        assertNotNull(caMois);

        double caTotal = statistiqueService.calculerChiffreAffairesTotal(statsFilms);
        int totalPlaces = statistiqueService.calculerTotalPlacesVendues(statsFilms);
        double tauxMoyen = statistiqueService.calculerTauxOccupationMoyen(occupations);
        assertTrue(caTotal >= 0);
        assertTrue(totalPlaces >= 0);
        assertTrue(tauxMoyen >= 0 && tauxMoyen <= 100);

        File csvFile = Files.createTempFile("cinetrack_test_", ".csv").toFile();
        File pdfFile = Files.createTempFile("cinetrack_test_", ".pdf").toFile();
        try {
            exportService.exporterStatistiquesCsv(csvFile, null, null, statsFilms, occupations, caMois);
            String csvContenu = Files.readString(csvFile.toPath(), StandardCharsets.UTF_8);
            assertTrue(csvContenu.contains("FILMS LES PLUS RÉSERVÉS"));
            assertTrue(csvContenu.contains("TAUX D'OCCUPATION DES SALLES"));

            exportService.exporterStatistiquesPdf(pdfFile, null, null, statsFilms, occupations, caMois,
                    caTotal, totalPlaces, tauxMoyen);
            String pdfContenu = Files.readString(pdfFile.toPath(), StandardCharsets.ISO_8859_1);
            assertTrue(pdfContenu.startsWith("%PDF-1.4"));
            assertTrue(pdfContenu.contains("%%EOF"));
            assertTrue(pdfFile.length() > 300);
        } finally {
            csvFile.delete();
            pdfFile.delete();
        }
    }

    // Ajout : vérifie la modification d'état d'une salle et l'interdiction de programmer une séance en maintenance
    @Test
    void testEtatSalleMaintenanceEtBlocageSeance() throws Exception {
        Utilisateur caissier = new Utilisateur("caissier_test", "hash", "Test", "User", "CAISSIER");
        Utilisateur manager = new Utilisateur("manager_test", "hash", "Test", "Manager", "MANAGER");
        Utilisateur admin = new Utilisateur("admin_test", "hash", "Test", "Admin", "ADMIN");

        Film film = filmService.listerFilms().get(0);
        Salle salle = salleService.ajouterSalle(
                new Salle("Salle JUnit Maintenance", 60, "Laser Test"), manager);
        SalleDaoImpl salleDao = new SalleDaoImpl();
        Seance seanceCreee = null;

        try {
            assertTrue(salle.estDisponible());
            assertEquals(Salle.ETAT_DISPONIBLE, salle.getEtat());

            assertThrows(AuthentificationException.class,
                    () -> salleService.modifierEtatSalle(salle.getIdSalle(), Salle.ETAT_EN_MAINTENANCE, caissier));
            assertThrows(ValidationException.class,
                    () -> salleService.modifierEtatSalle(salle.getIdSalle(), "FERMEE", manager));

            salleService.modifierEtatSalle(salle.getIdSalle(), Salle.ETAT_EN_MAINTENANCE, manager);
            Salle salleEnMaintenance = salleDao.findById(salle.getIdSalle());
            assertNotNull(salleEnMaintenance);
            assertTrue(salleEnMaintenance.estEnMaintenance());
            assertEquals("En maintenance", salleEnMaintenance.getEtatTexte());

            Seance seanceBloquee = new Seance(
                    film.getIdFilm(),
                    salle.getIdSalle(),
                    LocalDate.now().plusDays(30),
                    LocalTime.of(15, 0),
                    salle.getCapacite()
            );
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> seanceService.ajouterSeance(seanceBloquee, manager));
            assertTrue(ex.getMessage().toLowerCase().contains("maintenance"));

            salleService.modifierEtatSalle(salle.getIdSalle(), Salle.ETAT_DISPONIBLE, manager);
            Salle salleDisponible = salleDao.findById(salle.getIdSalle());
            assertNotNull(salleDisponible);
            assertTrue(salleDisponible.estDisponible());

            seanceCreee = seanceService.ajouterSeance(seanceBloquee, manager);
            assertTrue(seanceCreee.getIdSeance() > 0);
        } finally {
            if (seanceCreee != null) {
                seanceService.supprimerSeance(seanceCreee.getIdSeance(), admin);
            }
            salleService.supprimerSalle(salle.getIdSalle(), admin);
        }
    }
}
