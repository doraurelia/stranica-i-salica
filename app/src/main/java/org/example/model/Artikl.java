package org.example.model;

import java.math.BigDecimal;

public class Artikl {
    private int id;
    private String naziv;
    private int kolicinaNaStanju;
    private char kategorija;
    private BigDecimal cijena;

    public Artikl(int id, String naziv, int kolicinaNaStanju, char kategorija, BigDecimal cijena) {
        this.id = id;
        this.naziv = naziv;
        this.kolicinaNaStanju = kolicinaNaStanju;
        this.kategorija = Character.toLowerCase(kategorija);
        this.cijena = cijena;
    }

    public int getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public int getKolicinaNaStanju() {
        return kolicinaNaStanju;
    }

    public char getKategorija() {
        return kategorija;
    }

    public String getNazivKategorije() {
        switch (kategorija) {
            case 'k':
                return "Kava";
            case 's':
                return "Sok";
            case 'c':
                return "Čaj";
            case 'h':
                return "Hrana";
            default:
                return "Ostalo";
        }
    }

    public BigDecimal getCijena() {
        return cijena;
    }

    @Override
    public String toString() {
        return naziv + " (" + cijena + " €)";
    }
}