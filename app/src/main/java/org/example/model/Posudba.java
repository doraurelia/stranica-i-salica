package org.example.model;

import java.time.LocalDate;

public class Posudba {
    private int posudbaId;
    private int iskaznicaId;
    private String clanImePrezime;
    private int knjigaId;
    private String naslovKnjige;
    private String zaposlenikId;
    private LocalDate datumPosudbe;
    private LocalDate rokVracanja;
    private String status;

    public Posudba(int posudbaId, int iskaznicaId, String clanImePrezime, int knjigaId,
                   String naslovKnjige, String zaposlenikId, LocalDate datumPosudbe,
                   LocalDate rokVracanja, String status) {
        this.posudbaId = posudbaId;
        this.iskaznicaId = iskaznicaId;
        this.clanImePrezime = clanImePrezime;
        this.knjigaId = knjigaId;
        this.naslovKnjige = naslovKnjige;
        this.zaposlenikId = zaposlenikId;
        this.datumPosudbe = datumPosudbe;
        this.rokVracanja = rokVracanja;
        this.status = status;
    }

    public int getPosudbaId() {
        return posudbaId;
    }

    public int getIskaznicaId() {
        return iskaznicaId;
    }

    public String getClanImePrezime() {
        return clanImePrezime;
    }

    public int getKnjigaId() {
        return knjigaId;
    }

    public String getNaslovKnjige() {
        return naslovKnjige;
    }

    public String getZaposlenikId() {
        return zaposlenikId;
    }

    public LocalDate getDatumPosudbe() {
        return datumPosudbe;
    }

    public LocalDate getRokVracanja() {
        return rokVracanja;
    }

    public String getStatus() {
        return status;
    }
}