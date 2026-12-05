package org.example.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;


public class Artikl {
    private final int id;
    private String naziv;
    private int kolicina;
    private BigDecimal cijena;
    private String kategorija;
    private static final Map<String, String> KATEGORIJE = new HashMap<>();

    static {
        KATEGORIJE.put("k", "kava");
        KATEGORIJE.put("c", "čaj");
        KATEGORIJE.put("s", "sok");
        KATEGORIJE.put("h", "hrana");
        KATEGORIJE.put("o", "ostalo");
    }

    public Artikl(int id, String naziv, int kolicina, BigDecimal cijena, String kategorija){
        this.id = id;
        this.naziv = naziv;
        this.kolicina = kolicina;
        this.cijena = cijena;
        this.kategorija = KATEGORIJE.getOrDefault(kategorija, null);
    }

    @Override
    public String toString() {
        return this.naziv + " (" + this.cijena + "€), " + this.kolicina + " kom.";
    }
}
