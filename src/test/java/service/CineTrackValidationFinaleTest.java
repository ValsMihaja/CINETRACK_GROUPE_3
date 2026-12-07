package service;

import database.DatabaseConnection;
import exception.AuthentificationException;
import exception.PlaceIndisponibleException;
import exception.ValidationException;
import model.Avis;
import model.Client;
import model.Film;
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Suite de validation générale CineTrack V2 couvrant tous les critères de recette :
 * 1. Films & Salles (CRUD, recherche, saisies invalides)
 * 2. Séances (conflits horaires dans la même salle vs salles différentes)
 * 3. Billetterie & Tarifs (calcul prix, disponibilité places, billets uniques, annulation)
 * 4. Authentification (identifiants, droits d'accès, blocage réel après 3 échecs)
 * 5. Statistiques (cohérence exacte CA & taux d'occupation avec la base réelle)
 * 6. Scénario complet bout-en-bout reliant tous les modules ensemble
 */
public class CineTrackValidationFinaleTest {

    private final AuthentificationService authService = new AuthentificationService();
    private final AdministrationService adminService = new AdministrationService();
    private final FilmService filmService = new FilmService();
    private final SalleService salleService = new SalleService();
    private final SeanceService seanceService = new SeanceService();
    private final ClientService clientService = new ClientService();
    private final TarifService tarifService = new TarifService();
    private final ReservationService reservationService = new ReservationService();
    private final AvisService avisService = new AvisService();
    private final StatistiqueService statistiqueService = new StatistiqueService();
    private final ExportService exportService = new ExportService();

    @Test
    void test01_ConflitsSeancesMemeSalleEtSallesDifferentes() throws Exception {
        Utilisateur manager = authService.connecter("manager1", "manager123");
        Utilisateur admin = new Utilisateur(1, "admin", "hash", "Admin", "Sys", "ADMIN", 0, true, null);

        List<Salle> salles = salleService.listerSalles();
        List<Film> films = filmService.listerFilms();
        assertTrue(salles.size() >= 2);
        assertFalse(films.isEmpty());

        Salle salle1 = salles.get(0);
        Salle salle2 = salles.get(1);
        Film film = films.get(0);
        LocalDate dateTest = LocalDate.of(2027, 2, 15);

        Seance seance1 = seanceService.ajouterSeance(
                new Seance(film.getIdFilm(), salle1.getIdSalle(), dateTest, LocalTime.of(14, 0), salle1.getCapacite()),
                manager);
        Seance seanceAutreSalle = null;
        try {
            // Chevauchement dans la MÊME salle -> doit être refusé
            assertThrows(ValidationException.class, () -> seanceService.ajouterSeance(
                    new Seance(film.getIdFilm(), salle1.getIdSalle(), dateTest, LocalTime.of(14, 30), salle1.getCapacite()),
                    manager));

            // Même horaire dans une AUTRE salle -> doit être autorisé
            seanceAutreSalle = seanceService.ajouterSeance(
                    new Seance(film.getIdFilm(), salle2.getIdSalle(), dateTest, LocalTime.of(14, 30), salle2.getCapacite()),
                    manager);
            assertTrue(seanceAutreSalle.getIdSeance() > 0);
        } finally {
            if (seanceAutreSalle != null && seanceAutreSalle.getIdSeance() > 0) {
                seanceService.supprimerSeance(seanceAutreSalle.getIdSeance(), admin);
            }
            seanceService.supprimerSeance(seance1.getIdSeance(), admin);
            authService.deconnecter();
        }
    }

    @Test
    void test02_BlocageReelApresTroisTentativesEchouees() throws Exception {
        Utilisateur admin = authService.connecter("admin", "admin123");
        Utilisateur compteTest = adminService.creerUtilisateur(
                "junit_lock3", "bonMotDePasse", "Lock", "Test", "CAISSIER", admin);

        try {
            // 3 tentatives avec un mauvais mot de passe
            assertThrows(AuthentificationException.class, () -> authService.connecter("junit_lock3", "faux1"));
            assertThrows(AuthentificationException.class, () -> authService.connecter("junit_lock3", "faux2"));
            AuthentificationException ex3 = assertThrows(AuthentificationException.class,
                    () -> authService.connecter("junit_lock3", "faux3"));
            assertTrue(ex3.getMessage().toLowerCase().contains("bloqué"));

            // Même avec le BON mot de passe, le compte reste bloqué
            assertThrows(AuthentificationException.class,
                    () -> authService.connecter("junit_lock3", "bonMotDePasse"));

            // L'administrateur débloque le compte -> connexion de nouveau possible
            adminService.debloquerCompte(compteTest.getIdUtilisateur(), admin);
            Utilisateur connecte = authService.connecter("junit_lock3", "bonMotDePasse");
            assertEquals("CAISSIER", connecte.getRole());
        } finally {
            adminService.supprimerUtilisateur(compteTest.getIdUtilisateur(), admin);
            authService.deconnecter();
        }
    }

    @Test
    void test03_CoherenceStatistiquesAvecBaseReelle() throws Exception {
        // 1. Calcul direct depuis PostgreSQL (données réelles)
        double caReelBdd = 0.0;
        int placesReellesBdd = 0;
        String sqlReel = "SELECT COALESCE(SUM(montant_total), 0), COALESCE(SUM(nb_places), 0) "
                + "FROM reservations WHERE statut = 'CONFIRMEE'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlReel);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                caReelBdd = rs.getDouble(1);
                placesReellesBdd = rs.getInt(2);
            }
        }

        // 2. Comparaison avec StatistiqueService
        List<StatFilm> statsFilms = statistiqueService.listerFilmsLesPlusReserves(null, null);
        double caService = statistiqueService.calculerChiffreAffairesTotal(statsFilms);
        int placesService = statistiqueService.calculerTotalPlacesVendues(statsFilms);

        assertEquals(caReelBdd, caService, 0.01, "Le CA par film doit correspondre exactement au CA réel en base.");
        assertEquals(placesReellesBdd, placesService, "Le total des places vendues doit correspondre à la base.");

        // 3. Vérification de la cohérence du CA mensuel avec le CA réel
        List<StatChiffreAffaires> caMois = statistiqueService.listerChiffreAffairesParMois();
        double sommeCaMois = 0.0;
        for (StatChiffreAffaires item : caMois) {
            sommeCaMois += item.getMontantTotal();
        }
        assertEquals(caReelBdd, Math.round(sommeCaMois * 100.0) / 100.0, 0.01,
                "La somme du CA mensuel doit correspondre exactement au CA réel en base.");

        // 4. Vérification du taux d'occupation réel pour chaque séance
        List<StatOccupation> occupations = statistiqueService.listerTauxOccupation(null, null);
        assertFalse(occupations.isEmpty());
        for (StatOccupation occ : occupations) {
            assertEquals(occ.getCapacite() - occ.getPlacesDispo(), occ.getPlacesOccupees());
            double tauxAttendu = Math.round(((occ.getPlacesOccupees() * 100.0) / occ.getCapacite()) * 100.0) / 100.0;
            assertEquals(tauxAttendu, occ.getTauxOccupation(), 0.05);
        }
    }

    @Test
    void test04_ScenarioCompletTousModulesEnsemble() throws Exception {
        Utilisateur admin = authService.connecter("admin", "admin123");
        Utilisateur caissier = new Utilisateur(3, "caissier1", "hash", "Caissier", "Un", "CAISSIER", 0, true, null);

        Film film = null;
        Salle salle = null;
        Seance seance = null;
        Client client = null;
        Reservation res1 = null;
        Reservation res2 = null;
        Avis avis = null;

        try {
            // 1. Création d'un film, d'une salle (capacité 20) et d'une séance
            film = filmService.ajouterFilm(
                    new Film("Film Recette Finale", "Sci-Fi", 100, 0.0, "Scénario complet bout-en-bout"), admin);
            salle = salleService.ajouterSalle(new Salle("Salle Recette 20", 20, "4K Dolby"), admin);
            seance = seanceService.ajouterSeance(
                    new Seance(film.getIdFilm(), salle.getIdSalle(), LocalDate.of(2027, 3, 10), LocalTime.of(19, 0), 20),
                    admin);
            client = clientService.ajouterClient(
                    new Client("Recette", "Claire", "claire.recette@cinetrack.mu", "59112233"), caissier);

            // 2. Réservation de 2 places (A1, A2) puis 1 place (A3) -> billets uniques, prix calculé, places décrémentées
            Tarif tarif = tarifService.listerTarifsActifs().get(0);
            res1 = reservationService.reserverPlaces(seance, client, tarif, caissier, List.of("A1", "A2"));
            assertNotNull(res1.getNumeroBillet());
            assertEquals(tarif.calculerMontant(2), res1.getMontantTotal(), 0.01);

            // Impossible de réserver une place déjà prise (A1)
            Seance seanceRef = seance;
            Client clientRef = client;
            assertThrows(PlaceIndisponibleException.class,
                    () -> reservationService.reserverPlaces(seanceRef, clientRef, tarif, caissier, List.of("A1")));

            res2 = reservationService.reserverPlaces(seance, client, tarif, caissier, List.of("A3"));
            assertNotEquals(res1.getNumeroBillet(), res2.getNumeroBillet(), "Chaque billet doit avoir un numéro unique.");

            // Vérification des places restantes en base : 20 - 3 = 17, taux d'occupation = 3/20 = 15.0%
            List<StatOccupation> occList = statistiqueService.listerTauxOccupation(
                    LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10));
            StatOccupation occSeance = occList.stream()
                    .filter(o -> o.getIdSeance() == seanceRef.getIdSeance())
                    .findFirst()
                    .orElseThrow();
            assertEquals(17, occSeance.getPlacesDispo());
            assertEquals(3, occSeance.getPlacesOccupees());
            assertEquals(15.0, occSeance.getTauxOccupation(), 0.01);

            // 3. Ajout d'un avis (note 9.0) -> le trigger met à jour la note du film
            avis = avisService.ajouterAvis(new Avis(film.getIdFilm(), client.getIdClient(), 9.0, "Excellent film !"));
            List<StatFilm> statsPeriode = statistiqueService.listerFilmsLesPlusReserves(
                    LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10));
            Film filmRef = film;
            StatFilm statFilm = statsPeriode.stream()
                    .filter(sf -> sf.getIdFilm() == filmRef.getIdFilm())
                    .findFirst()
                    .orElseThrow();
            assertEquals(3, statFilm.getPlacesVendues());
            assertEquals(tarif.calculerMontant(3), statFilm.getChiffreAffaires(), 0.01);
            assertEquals(9.0, statFilm.getNoteMoyenne(), 0.1);

            // 4. Exports CSV et PDF sur cette période
            File csv = Files.createTempFile("recette_finale_", ".csv").toFile();
            File pdf = Files.createTempFile("recette_finale_", ".pdf").toFile();
            try {
                List<StatChiffreAffaires> caMois = statistiqueService.listerChiffreAffairesParMois();
                exportService.exporterStatistiquesCsv(csv, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10),
                        statsPeriode, occList, caMois);
                assertTrue(Files.readString(csv.toPath(), StandardCharsets.UTF_8).contains("Film Recette Finale"));

                exportService.exporterStatistiquesPdf(pdf, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10),
                        statsPeriode, occList, caMois, statFilm.getChiffreAffaires(), 3, 15.0);
                String pdfTxt = Files.readString(pdf.toPath(), StandardCharsets.ISO_8859_1);
                assertTrue(pdfTxt.startsWith("%PDF-1.4") && pdfTxt.contains("Film Recette Finale"));
            } finally {
                csv.delete();
                pdf.delete();
            }

            // 5. Annulation de res1 (2 places) -> places dispo passe de 17 à 19 et A1 redevient libre
            reservationService.annulerReservation(res1.getIdReservation(), caissier);
            assertFalse(reservationService.listerPlacesOccupees(seance.getIdSeance()).contains("A1"));
            List<StatOccupation> occApres = statistiqueService.listerTauxOccupation(
                    LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10));
            StatOccupation occApresSeance = occApres.stream()
                    .filter(o -> o.getIdSeance() == seanceRef.getIdSeance())
                    .findFirst()
                    .orElseThrow();
            assertEquals(19, occApresSeance.getPlacesDispo());
            assertEquals(5.0, occApresSeance.getTauxOccupation(), 0.01);
        } finally {
            if (res1 != null) {
                reservationService.supprimerReservationTest(res1.getIdReservation());
            }
            if (res2 != null) {
                reservationService.supprimerReservationTest(res2.getIdReservation());
            }
            if (avis != null) {
                avisService.supprimerAvis(avis.getIdAvis(), admin);
            }
            if (seance != null) {
                seanceService.supprimerSeance(seance.getIdSeance(), admin);
            }
            if (client != null) {
                clientService.supprimerClient(client.getIdClient(), admin);
            }
            if (salle != null) {
                salleService.supprimerSalle(salle.getIdSalle(), admin);
            }
            if (film != null) {
                filmService.supprimerFilm(film.getIdFilm(), admin);
            }
            authService.deconnecter();
        }
    }
}
