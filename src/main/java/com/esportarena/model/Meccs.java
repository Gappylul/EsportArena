package com.esportarena.model;

/**
 * Meccs adatmodellje - az 1:N kapcsolat "N" oldala
 * Minden meccs egy csapathoz tartozik
 */
public class Meccs {
    private int meccsId;
    private int csapatId;
    private String ellenfelNeve;
    private int lottPont;
    private int kapottPont;

    public Meccs(int meccsId, int csapatId, String ellenfelNeve, int lottPont, int kapottPont) {
        this.meccsId = meccsId;
        this.csapatId = csapatId;
        this.ellenfelNeve = ellenfelNeve;
        this.lottPont = lottPont;
        this.kapottPont = kapottPont;
    }

    public int getMeccsId() { return meccsId; }
    public void setMeccsId(int meccsId) { this.meccsId = meccsId; }

    public int getCsapatId() { return csapatId; }
    public void setCsapatId(int csapatId) { this.csapatId = csapatId; }

    public String getEllenfelNeve() { return ellenfelNeve; }
    public void setEllenfelNeve(String ellenfelNeve) { this.ellenfelNeve = ellenfelNeve; }

    public int getLottPont() { return lottPont; }
    public void setLottPont(int lottPont) { this.lottPont = lottPont; }

    public int getKapottPont() { return kapottPont; }
    public void setKapottPont(int kapottPont) { this.kapottPont = kapottPont; }

    public String getEredmeny() {
        return lottPont + " - " + kapottPont;
    }

    public String getStatusz() {
        if (lottPont > kapottPont) return "Győzelem";
        else if (lottPont < kapottPont) return "Vereség";
        else return "Döntetlen";
    }

    public int getPontkülonbseg() {
        return lottPont - kapottPont;
    }

    @Override
    public String toString() {
        return String.format("Meccs #%d | %s | %s | %s", meccsId, ellenfelNeve, getEredmeny(), getStatusz());
    }
}
