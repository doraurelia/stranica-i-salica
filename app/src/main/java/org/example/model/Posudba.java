package org.example.model;

import java.time.LocalDate;

public class Posudba {
    private int posudbaId;
    private Clan clan;
    private Knjiga knjiga;
    private Zaposlenik zaposlenik;
    private LocalDate datumPosudbe;
    private LocalDate rokVracanja;
    private boolean status;

    /**
     * kreira objekt tipa Posudba
     * @param posudbaId id posudbe iz baze
     * @param clan objekt tipa Clan koji predstavlja člana
     * @param knjiga objekt tipa Knjiga koji predstavlja posuđenu knjigu
     * @param zaposlenik id zaposlenika koji je zadužio knjigu
     * @param datumPosudbe datum posuđivanja knjige
     * @param rokVracanja rok do kojeg treba vratiti posuđeno
     * @param status je li posudba aktivna ili nije
     */
    public Posudba(int posudbaId, Clan clan, Knjiga knjiga, Zaposlenik zaposlenik,
                   LocalDate datumPosudbe, LocalDate rokVracanja, boolean status) {
        this.posudbaId = posudbaId;
        this.clan = clan;
        this.knjiga = knjiga;
        this.zaposlenik = zaposlenik;
        this.datumPosudbe = datumPosudbe;
        this.rokVracanja = rokVracanja;
        this.status = status;
    }

    public int getPosudbaId() {
        return posudbaId;
    }

    public Clan getClan() {
        return clan;
    }

    public Knjiga getKnjiga() {
        return knjiga;
    }

    public Zaposlenik getZaposlenik() {
        return zaposlenik;
    }

    public LocalDate getDatumPosudbe() {
        return datumPosudbe;
    }

    public LocalDate getRokVracanja() {
        return rokVracanja;
    }

    public boolean getStatus() {
        return status;
    }
}