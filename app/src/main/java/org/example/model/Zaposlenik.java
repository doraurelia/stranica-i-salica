package org.example.model;

public class Zaposlenik {
    private String oib;
    private String ime;
    private String prezime;
    private String radnoMjesto;

    public Zaposlenik(String oib, String ime, String prezime, String radnoMjesto) {
        this.oib = oib;
        this.ime = ime;
        this.prezime = prezime;
        this.radnoMjesto = radnoMjesto;
    }

    /**
     * Pomoćni konstruktor za placeholder u JComboBox-u (npr. oib = null).
     */
    public Zaposlenik(String tekstPlaceholder) {
        this.ime = tekstPlaceholder;
    }

    public String getOib() {
        return oib;
    }

    public String getIme() {
        return ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public String getRadnoMjesto() {
        return radnoMjesto;
    }

    @Override
    public String toString() {
        if (this.oib == null) {
            return this.ime;
        }
        return this.ime + " " + this.prezime + " (" + this.radnoMjesto + ")";
    }
}