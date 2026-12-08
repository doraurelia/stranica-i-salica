package org.example.model;

public class Knjiga {
    private int id;
    private String naslov;
    private int kolicina;
    private String isbn;
    private int godina_izdanja;
    private String jezik;

    public Knjiga (int id, String naslov, int kolicina, String isbn, int godina_izdanja, String jezik){
        /**
         * stvara objekt koji predstavlja jedan redak iz tablice knjiga
         */
        this.id = id;
        this.isbn = isbn;
        this.naslov = naslov;
        this.kolicina = kolicina;
        this.godina_izdanja = godina_izdanja;
        this.jezik = jezik;
    }

    public int getKolicina(){
        return this.kolicina;
    }

    @Override
    public String toString() {
        return this.naslov;
    }
}
