package com.esportarena.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Csapat adatmodellje - az 1:N kapcsolat "1" oldala
 * Egy csapathoz több meccs tartozhat
 */
public class Csapat {
    private int csapatId;
    private String csapatNev;
    private String orszag;
    private List<Meccs> meccsek;

    public Csapat(int csapatId, String csapatNev, String orszag) {
        this.csapatId = csapatId;
        this.csapatNev = csapatNev;
        this.orszag = orszag;
        this.meccsek = new ArrayList<>();
    }

    public int getCsapatId() { return csapatId; }
    public void setCsapatId(int csapatId) { this.csapatId = csapatId; }

    public String getCsapatNev() { return csapatNev; }
    public void setCsapatNev(String csapatNev) { this.csapatNev = csapatNev; }

    public String getOrszag() { return orszag; }
    public void setOrszag(String orszag) { this.orszag = orszag; }

    public List<Meccs> getMeccsek() { return meccsek; }

    public void addMeccs(Meccs meccs) {
        this.meccsek.add(meccs);
    }

    // --- Statisztikai metódusok ---

    /**
     * Megszámlálás: Hány meccset nyert a csapat?
     */
    public int getNyertMeccsek() {
        int db = 0;
        for (Meccs m : meccsek) {
            if (m.getLottPont() > m.getKapottPont()) {
                db++;
            }
        }
        return db;
    }

    public int getVeszitettMeccsek() {
        int db = 0;
        for (Meccs m : meccsek) {
            if (m.getLottPont() < m.getKapottPont()) {
                db++;
            }
        }
        return db;
    }

    public int getOsszesLottPont() {
        int osszeg = 0;
        for (Meccs m : meccsek) {
            osszeg += m.getLottPont();
        }
        return osszeg;
    }

    public double getAtlagosPontszerzes() {
        if (meccsek.isEmpty()) return 0.0;
        return (double) getOsszesLottPont() / meccsek.size();
    }

    public Meccs getLegnagyobbGyozelem() {
        Meccs legjobb = null;
        int maxKulonbseg = Integer.MIN_VALUE;
        for (Meccs m : meccsek) {
            int kulonbseg = m.getLottPont() - m.getKapottPont();
            if (kulonbseg > 0 && kulonbseg > maxKulonbseg) {
                maxKulonbseg = kulonbseg;
                legjobb = m;
            }
        }
        return legjobb;
    }

    public Meccs getLegnagyobbVereseg() {
        Meccs legrosszabb = null;
        int maxKulonbseg = Integer.MIN_VALUE;
        for (Meccs m : meccsek) {
            int kulonbseg = m.getKapottPont() - m.getLottPont();
            if (kulonbseg > 0 && kulonbseg > maxKulonbseg) {
                maxKulonbseg = kulonbseg;
                legrosszabb = m;
            }
        }
        return legrosszabb;
    }

    @Override
    public String toString() {
        return csapatNev + " (" + orszag + ")";
    }
}
