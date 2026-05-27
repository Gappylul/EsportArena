package com.esportarena.util;

import com.esportarena.model.Csapat;
import com.esportarena.model.Meccs;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Segédosztály az adatfájlok beolvasásához.
 * Kezeli a csapatok.txt és meccsek.txt fájlokat.
 */
public class AdatBetolto {

    /**
     * Beolvassa a csapatokat a megadott fájlból.
     * Formátum: CsapatID;CsapatNév;Ország
     *
     * @param fajlUtvonal A csapatok.txt elérési útja
     * @return A beolvasott csapatok listája
     */
    public static List<Csapat> csapatokBeolvasasa(String fajlUtvonal) {
        List<Csapat> csapatok = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fajlUtvonal), StandardCharsets.UTF_8))) {
            String sor;
            while ((sor = br.readLine()) != null) {
                sor = sor.trim();
                if (sor.isEmpty()) continue;
                String[] reszek = sor.split(";");
                if (reszek.length == 3) {
                    int id = Integer.parseInt(reszek[0].trim());
                    String nev = reszek[1].trim();
                    String orszag = reszek[2].trim();
                    csapatok.add(new Csapat(id, nev, orszag));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Hiba a csapatok beolvasásakor: " + e.getMessage());
        }
        return csapatok;
    }

    /**
     * Beolvassa a meccseket a megadott fájlból és hozzárendeli a csapatokhoz.
     * Formátum: MeccsID;CsapatID;EllenfelNeve;Lőtt_Pont;Kapott_Pont
     * Megvalósítja az 1:N kapcsolatot: minden meccs a megfelelő csapathoz kerül.
     *
     * @param fajlUtvonal A meccsek.txt elérési útja
     * @param csapatok    A már beolvasott csapatok listája
     * @return Az összes beolvasott meccs listája
     */
    public static List<Meccs> meccsekBeolvasasa(String fajlUtvonal, List<Csapat> csapatok) {
        List<Meccs> meccsek = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fajlUtvonal), StandardCharsets.UTF_8))) {
            String sor;
            while ((sor = br.readLine()) != null) {
                sor = sor.trim();
                if (sor.isEmpty()) continue;
                String[] reszek = sor.split(";");
                if (reszek.length == 5) {
                    int meccsId = Integer.parseInt(reszek[0].trim());
                    int csapatId = Integer.parseInt(reszek[1].trim());
                    String ellenfél = reszek[2].trim();
                    int lottPont = Integer.parseInt(reszek[3].trim());
                    int kapottPont = Integer.parseInt(reszek[4].trim());

                    Meccs meccs = new Meccs(meccsId, csapatId, ellenfél, lottPont, kapottPont);
                    meccsek.add(meccs);

                    for (Csapat cs : csapatok) {
                        if (cs.getCsapatId() == csapatId) {
                            cs.addMeccs(meccs);
                            break;
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Hiba a meccsek beolvasásakor: " + e.getMessage());
        }
        return meccsek;
    }
}
