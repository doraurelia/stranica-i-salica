package org.example.model;

public class Knjiga {
    private int id;
    private String naslov;
    private int kolicina;
    private String isbn;
    private int godina_izdanja;
    private String jezik;
    private String autori;
    private String zanrovi;

    public Knjiga(int id, String naslov, int kolicina, String isbn, int godina_izdanja, String jezik, String autori) {
        this(id, naslov, kolicina, isbn, godina_izdanja, jezik, autori, "");
    }

    public Knjiga(int id, String naslov, int kolicina, String isbn, int godina_izdanja, String jezik, String autori, String zanrovi) {
        this.id = id;
        this.isbn = isbn;
        this.naslov = naslov;
        this.kolicina = kolicina;
        this.godina_izdanja = godina_izdanja;
        this.jezik = jezik;
        this.autori = autori;
        this.zanrovi = zanrovi;
    }

    public int getId() {
        return this.id;
    }

    public String getNaslov() {
        return this.naslov;
    }

    public int getKolicina() {
        return this.kolicina;
    }

    public String getIsbn() {
        return this.isbn;
    }

    public int getGodinaIzdanja() {
        return this.godina_izdanja;
    }

    public String getJezik() {
        return this.jezik;
    }

    public String getAutori() {
        return this.autori;
    }

    public String getZanrovi() {
        return this.zanrovi;
    }

    @Override
    public String toString() {
        if (this.autori != null && !this.autori.isEmpty()) {
            return this.naslov + " — " + this.autori;
        }
        return this.naslov;
    }
}
