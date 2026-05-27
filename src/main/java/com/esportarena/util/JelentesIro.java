package com.esportarena.util;

import com.esportarena.model.Csapat;
import com.esportarena.model.Meccs;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Segédosztály a napi jelentés fájlba írásához.
 * Kutatási feladat részeként dátumkezelést is tartalmaz (LocalDateTime).
 */
public class JelentesIro {

    /**
     * Napi összesítő jelentés generálása az összes csapatról.
     *
     * @param csapatok  A csapatok listája
     * @param fajlNev   A kimeneti fájl neve
     */
    public static void nApiJelentesIras(List<Csapat> csapatok, String fajlNev) {
        LocalDateTime most = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String idopont = most.format(formatter);

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fajlNev), StandardCharsets.UTF_8))) {

            bw.write("╔══════════════════════════════════════════════════════════╗");
            bw.newLine();
            bw.write("║          ESPORT-ARENA BAJNOKSÁG - NAPI JELENTÉS          ║");
            bw.newLine();
            bw.write("╚══════════════════════════════════════════════════════════╝");
            bw.newLine();
            bw.write("Generálva: " + idopont);
            bw.newLine();
            bw.write("──────────────────────────────────────────────────────────");
            bw.newLine();
            bw.newLine();

            int osszesCsapat = csapatok.size();
            int osszesNyertMeccs = 0;
            int osszesVeszitettMeccs = 0;

            for (Csapat cs : csapatok) {
                bw.write("-> CSAPAT: " + cs.getCsapatNev() + " | " + cs.getOrszag());
                bw.newLine();
                bw.write("  Lejátszott meccsek száma : " + cs.getMeccsek().size());
                bw.newLine();
                bw.write("  Nyert meccsek (Megszámlálás) : " + cs.getNyertMeccsek());
                bw.newLine();
                bw.write("  Veszített meccsek : " + cs.getVeszitettMeccsek());
                bw.newLine();
                bw.write(String.format("  Átlagos pontszerzés (Átlag) : %.2f pont/meccs", cs.getAtlagosPontszerzes()));
                bw.newLine();
                bw.write("  Összes lőtt pont (Összegzés) : " + cs.getOsszesLottPont() + " pont");
                bw.newLine();

                Meccs gyozelem = cs.getLegnagyobbGyozelem();
                if (gyozelem != null) {
                    bw.write("  Legnagyobb győzelem (Maximum): vs " + gyozelem.getEllenfelNeve()
                            + " | " + gyozelem.getEredmeny()
                            + " (+" + gyozelem.getPontkülonbseg() + ")");
                } else {
                    bw.write("  Legnagyobb győzelem (Maximum): Nincs győzelem");
                }
                bw.newLine();

                Meccs vereseg = cs.getLegnagyobbVereseg();
                if (vereseg != null) {
                    bw.write("  Legnagyobb vereség (Minimum): vs " + vereseg.getEllenfelNeve()
                            + " | " + vereseg.getEredmeny()
                            + " (" + vereseg.getPontkülonbseg() + ")");
                } else {
                    bw.write("  Legnagyobb vereség (Minimum): Nincs vereség");
                }
                bw.newLine();
                bw.newLine();

                osszesNyertMeccs += cs.getNyertMeccsek();
                osszesVeszitettMeccs += cs.getVeszitettMeccsek();
            }

            bw.write("══════════════════════════════════════════════════════════");
            bw.newLine();
            bw.write("ÖSSZESÍTETT STATISZTIKÁK");
            bw.newLine();
            bw.write("──────────────────────────────────────────────────────────");
            bw.newLine();
            bw.write("Csapatok száma: " + osszesCsapat);
            bw.newLine();
            bw.write("Összes nyert meccs: " + osszesNyertMeccs);
            bw.newLine();
            bw.write("Összes elveszített meccs: " + osszesVeszitettMeccs);
            bw.newLine();
            bw.write("══════════════════════════════════════════════════════════");
            bw.newLine();
            bw.write("-- Esport-Arena Bajnokság Eredménykövető --");
            bw.newLine();

        } catch (IOException e) {
            System.err.println("Hiba a jelentés írása közben: " + e.getMessage());
        }
    }

    /**
     * Egy adott csapat részletes meccsadatainak exportálása.
     *
     * @param csapat   A kiválasztott csapat
     * @param fajlNev  A kimeneti fájl neve
     */
    public static void csapatExportIras(Csapat csapat, String fajlNev) {
        LocalDateTime most = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String idopont = most.format(formatter);

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fajlNev), StandardCharsets.UTF_8))) {

            bw.write("╔══════════════════════════════════════════════════════════╗");
            bw.newLine();
            bw.write("║            CSAPAT EXPORT - ESPORT-ARENA                  ║");
            bw.newLine();
            bw.write("╚══════════════════════════════════════════════════════════╝");
            bw.newLine();
            bw.write("Generálva: " + idopont);
            bw.newLine();
            bw.write("──────────────────────────────────────────────────────────");
            bw.newLine();
            bw.write("Csapat neve  : " + csapat.getCsapatNev());
            bw.newLine();
            bw.write("Ország       : " + csapat.getOrszag());
            bw.newLine();
            bw.write("Csapat ID    : " + csapat.getCsapatId());
            bw.newLine();
            bw.newLine();

            bw.write("MECCS LISTA:");
            bw.newLine();
            bw.write(String.format("%-10s %-20s %-12s %-12s", "MeccsID", "Ellenfél", "Eredmény", "Státusz"));
            bw.newLine();
            bw.write("──────────────────────────────────────────────────────────");
            bw.newLine();

            for (Meccs m : csapat.getMeccsek()) {
                bw.write(String.format("%-10d %-20s %-12s %-12s",
                        m.getMeccsId(),
                        m.getEllenfelNeve(),
                        m.getEredmeny(),
                        m.getStatusz()));
                bw.newLine();
            }

            bw.newLine();
            bw.write("STATISZTIKÁK:");
            bw.newLine();
            bw.write("──────────────────────────────────────────────────────────");
            bw.newLine();
            bw.write("Lejátszott meccsek: " + csapat.getMeccsek().size());
            bw.newLine();
            bw.write("Nyert meccsek     : " + csapat.getNyertMeccsek());
            bw.newLine();
            bw.write("Elveszített meccsek: " + csapat.getVeszitettMeccsek());
            bw.newLine();
            bw.write(String.format("Átlagos pontszerzés: %.2f pont/meccs", csapat.getAtlagosPontszerzes()));
            bw.newLine();
            bw.write("Összes lőtt pont  : " + csapat.getOsszesLottPont());
            bw.newLine();

            Meccs gyozelem = csapat.getLegnagyobbGyozelem();
            if (gyozelem != null) {
                bw.write("Legnagyobb győzelem: vs " + gyozelem.getEllenfelNeve()
                        + " | " + gyozelem.getEredmeny());
            }
            bw.newLine();

            Meccs vereseg = csapat.getLegnagyobbVereseg();
            if (vereseg != null) {
                bw.write("Legnagyobb vereség : vs " + vereseg.getEllenfelNeve()
                        + " | " + vereseg.getEredmeny());
            }
            bw.newLine();

        } catch (IOException e) {
            System.err.println("Hiba az export írása közben: " + e.getMessage());
        }
    }
}
