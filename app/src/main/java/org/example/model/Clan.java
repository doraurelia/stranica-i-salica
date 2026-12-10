package org.example.model;

import java.time.LocalDate;

public class Clan {
    private String oib;
    private String ime;
    private String prezime;
    private String email;
    private LocalDate datumUclanjenja;
    private int iskaznicaId;
    private LocalDate datumIstekaIskaznice;
    private int bodoviVjernosti;

    /**
     * Stvara objekt člana s pripadajućom članskom iskaznicom.
     *
     * @param oib                 OIB člana (primarni ključ iz tablice član)
     * @param ime                 ime člana
     * @param prezime             prezime člana
     * @param email               e-mail adresa člana
     * @param datumUclanjenja     datum učlanjenja
     * @param iskaznicaId         ID članske iskaznice (potreban za evidenciju posudbi)
     * @param datumIstekaIskaznice datum do kojeg vrijedi iskaznica
     * @param bodoviVjernosti     trenutačni broj bodova vjernosti
     */
    public Clan(String oib, String ime, String prezime, String email, LocalDate datumUclanjenja,
                int iskaznicaId, LocalDate datumIstekaIskaznice, int bodoviVjernosti) {
        this.oib = oib;
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
        this.datumUclanjenja = datumUclanjenja;
        this.iskaznicaId = iskaznicaId;
        this.datumIstekaIskaznice = datumIstekaIskaznice;
        this.bodoviVjernosti = bodoviVjernosti;
    }

    /**
     * Pomoćni konstruktor za placeholder stavku u JComboBox-u (npr. iskaznicaId = -1).
     */
    public Clan(int iskaznicaId, String tekstPlaceholder) {
        this.iskaznicaId = iskaznicaId;
        this.ime = tekstPlaceholder;
    }

    public String getOib() {
        return this.oib;
    }

    public String getIme() {
        return this.ime;
    }

    public String getPrezime() {
        return this.prezime;
    }

    public String getEmail() {
        return this.email;
    }

    public LocalDate getDatumUclanjenja() {
        return this.datumUclanjenja;
    }

    public int getIskaznicaId() {
        return this.iskaznicaId;
    }

    public LocalDate getDatumIstekaIskaznice() {
        return this.datumIstekaIskaznice;
    }

    public int getBodoviVjernosti() {
        return this.bodoviVjernosti;
    }

    @Override
    public String toString() {
        if (this.iskaznicaId == -1) {
            return this.ime;
        }
        return this.ime + " " + this.prezime + " (Iskaznica #" + this.iskaznicaId + ")";
    }
}