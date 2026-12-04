package service;

import model.StatChiffreAffaires;
import model.StatFilm;
import model.StatOccupation;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Service d'export des statistiques au format CSV (Excel) et PDF 1.4 natif.
 */
public class ExportService {

    private static final Charset WIN_ANSI = Charset.forName("windows-1252");

    public void exporterStatistiquesCsv(File fichier, LocalDate debut, LocalDate fin,
                                        List<StatFilm> statsFilms,
                                        List<StatOccupation> occupations,
                                        List<StatChiffreAffaires> caMensuel) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            // BOM UTF-8 pour ouverture directe dans Excel
            writer.write('\uFEFF');

            writer.write("CineTrack V2 - Rapport Statistiques (Cinéma Le Lumière)");
            writer.newLine();
            writer.write("Période;" + formaterPeriode(debut, fin));
            writer.newLine();
            writer.newLine();

            writer.write("=== FILMS LES PLUS RÉSERVÉS ===");
            writer.newLine();
            writer.write("Titre;Genre;Note (/10);Réservations;Places vendues;Chiffre d'affaires (Rs)");
            writer.newLine();
            for (StatFilm sf : statsFilms) {
                writer.write(echapperCsv(sf.getTitre()) + ";"
                        + echapperCsv(sf.getGenre()) + ";"
                        + String.format("%.1f", sf.getNoteMoyenne()) + ";"
                        + sf.getNbReservations() + ";"
                        + sf.getPlacesVendues() + ";"
                        + String.format("%.2f", sf.getChiffreAffaires()));
                writer.newLine();
            }

            writer.newLine();
            writer.write("=== TAUX D'OCCUPATION DES SALLES ===");
            writer.newLine();
            writer.write("Date;Heure;Salle;Film;Capacité;Places occupées;Places dispo;Taux (%)");
            writer.newLine();
            for (StatOccupation occ : occupations) {
                writer.write(occ.getDateTexte() + ";"
                        + occ.getHeureTexte() + ";"
                        + echapperCsv(occ.getNomSalle()) + ";"
                        + echapperCsv(occ.getTitreFilm()) + ";"
                        + occ.getCapacite() + ";"
                        + occ.getPlacesOccupees() + ";"
                        + occ.getPlacesDispo() + ";"
                        + String.format("%.1f", occ.getTauxOccupation()));
                writer.newLine();
            }

            writer.newLine();
            writer.write("=== CHIFFRE D'AFFAIRES MENSUEL ===");
            writer.newLine();
            writer.write("Mois;Réservations;Places vendues;Chiffre d'affaires (Rs)");
            writer.newLine();
            for (StatChiffreAffaires ca : caMensuel) {
                writer.write(ca.getPeriode() + ";"
                        + ca.getNbReservations() + ";"
                        + ca.getPlacesVendues() + ";"
                        + String.format("%.2f", ca.getMontantTotal()));
                writer.newLine();
            }
        }
    }

    public void exporterStatistiquesPdf(File fichier, LocalDate debut, LocalDate fin,
                                        List<StatFilm> statsFilms,
                                        List<StatOccupation> occupations,
                                        List<StatChiffreAffaires> caMensuel,
                                        double caTotal, int totalPlaces, double tauxMoyen) throws IOException {
        List<String> lignes = new ArrayList<>();
        lignes.add("CINETRACK V2 - RAPPORT STATISTIQUES (CINEMA LE LUMIERE)");
        lignes.add("Généré le : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        lignes.add("Période : " + formaterPeriode(debut, fin));
        lignes.add("---------------------------------------------------------------------------");
        lignes.add(String.format("SYNTHÈSE : CA = %.2f Rs | Places vendues = %d | Taux moyen = %.1f %%",
                caTotal, totalPlaces, tauxMoyen));
        lignes.add("---------------------------------------------------------------------------");
        lignes.add("");

        lignes.add("1. FILMS LES PLUS RÉSERVÉS");
        lignes.add(String.format("%-26s %-14s %6s %8s %14s", "Titre", "Genre", "Note", "Places", "CA (Rs)"));
        for (StatFilm sf : statsFilms) {
            lignes.add(String.format("%-26s %-14s %6.1f %8d %14.2f",
                    tronquer(sf.getTitre(), 26),
                    tronquer(sf.getGenre(), 14),
                    sf.getNoteMoyenne(),
                    sf.getPlacesVendues(),
                    sf.getChiffreAffaires()));
        }

        lignes.add("");
        lignes.add("2. TAUX D'OCCUPATION PAR SÉANCE");
        lignes.add(String.format("%-11s %-6s %-14s %-22s %9s %8s", "Date", "Heure", "Salle", "Film", "Occup.", "Taux"));
        for (StatOccupation occ : occupations) {
            lignes.add(String.format("%-11s %-6s %-14s %-22s %4d/%-4d %6.1f%%",
                    occ.getDateTexte(),
                    tronquer(occ.getHeureTexte(), 5),
                    tronquer(occ.getNomSalle(), 14),
                    tronquer(occ.getTitreFilm(), 22),
                    occ.getPlacesOccupees(),
                    occ.getCapacite(),
                    occ.getTauxOccupation()));
        }

        lignes.add("");
        lignes.add("3. CHIFFRE D'AFFAIRES MENSUEL");
        lignes.add(String.format("%-12s %14s %15s %18s", "Mois", "Réservations", "Places vendues", "CA (Rs)"));
        for (StatChiffreAffaires ca : caMensuel) {
            lignes.add(String.format("%-12s %14d %15d %18.2f",
                    ca.getPeriode(),
                    ca.getNbReservations(),
                    ca.getPlacesVendues(),
                    ca.getMontantTotal()));
        }

        ecrireDocumentPdf(fichier, lignes);
    }

    /**
     * Génère un document PDF 1.4 valide (police monospace Courier + WinAnsiEncoding).
     */
    private void ecrireDocumentPdf(File fichier, List<String> toutesLignes) throws IOException {
        int lignesParPage = 48;
        List<List<String>> pages = new ArrayList<>();
        for (int i = 0; i < toutesLignes.size(); i += lignesParPage) {
            pages.add(toutesLignes.subList(i, Math.min(i + lignesParPage, toutesLignes.size())));
        }
        if (pages.isEmpty()) {
            pages.add(List.of("Rapport vide"));
        }

        List<byte[]> objets = new ArrayList<>();
        // Objet 1 : Catalog
        objets.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(WIN_ANSI));

        // Objet 2 : Pages (références vers les pages)
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pages.size(); i++) {
            int pageObjId = 4 + (i * 2);
            kids.append(pageObjId).append(" 0 R ");
        }
        objets.add(("<< /Type /Pages /Kids [ " + kids + "] /Count " + pages.size() + " >>").getBytes(WIN_ANSI));

        // Objet 3 : Police Courier avec encodage français WinAnsiEncoding
        objets.add("<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>".getBytes(WIN_ANSI));

        // Pour chaque page : objet Page + objet Content Stream
        for (int p = 0; p < pages.size(); p++) {
            int contentObjId = 5 + (p * 2);
            String pageDict = "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R >> >> /Contents " + contentObjId + " 0 R >>";
            objets.add(pageDict.getBytes(WIN_ANSI));

            StringBuilder stream = new StringBuilder();
            stream.append("BT\n/F1 9 Tf\n36 800 Td\n14 TL\n");
            for (String ligne : pages.get(p)) {
                stream.append("(").append(echapperPdf(ligne)).append(") Tj T*\n");
            }
            stream.append("ET\n");
            byte[] streamBytes = stream.toString().getBytes(WIN_ANSI);

            ByteArrayOutputStream objStream = new ByteArrayOutputStream();
            objStream.write(("<< /Length " + streamBytes.length + " >>\nstream\n").getBytes(WIN_ANSI));
            objStream.write(streamBytes);
            objStream.write("endstream".getBytes(WIN_ANSI));
            objets.add(objStream.toByteArray());
        }

        try (FileOutputStream fos = new FileOutputStream(fichier)) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            buffer.write("%PDF-1.4\n".getBytes(WIN_ANSI));

            List<Integer> offsets = new ArrayList<>();
            for (int i = 0; i < objets.size(); i++) {
                offsets.add(buffer.size());
                buffer.write(((i + 1) + " 0 obj\n").getBytes(WIN_ANSI));
                buffer.write(objets.get(i));
                buffer.write("\nendobj\n".getBytes(WIN_ANSI));
            }

            int xrefOffset = buffer.size();
            buffer.write(("xref\n0 " + (objets.size() + 1) + "\n").getBytes(WIN_ANSI));
            buffer.write("0000000000 65535 f \n".getBytes(WIN_ANSI));
            for (int offset : offsets) {
                buffer.write(String.format("%010d 00000 n \n", offset).getBytes(WIN_ANSI));
            }

            buffer.write(("trailer\n<< /Size " + (objets.size() + 1) + " /Root 1 0 R >>\n").getBytes(WIN_ANSI));
            buffer.write(("startxref\n" + xrefOffset + "\n%%EOF\n").getBytes(WIN_ANSI));
            fos.write(buffer.toByteArray());
        }
    }

    private String formaterPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null && fin == null) {
            return "Toutes les dates";
        }
        String d = debut != null ? debut.toString() : "...";
        String f = fin != null ? fin.toString() : "...";
        return d + " au " + f;
    }

    private String echapperCsv(String valeur) {
        if (valeur == null) {
            return "";
        }
        return valeur.replace(";", ",").replace("\n", " ").replace("\r", " ").trim();
    }

    private String echapperPdf(String texte) {
        if (texte == null) {
            return "";
        }
        return texte.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private String tronquer(String texte, int max) {
        if (texte == null) {
            return "";
        }
        return texte.length() <= max ? texte : texte.substring(0, max - 2) + "..";
    }
}
