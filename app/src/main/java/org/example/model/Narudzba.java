package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Narudzba {
    private int id;
    private Clan clan;
    private Zaposlenik zaposlenik;
    private LocalDateTime vrijeme;
    private BigDecimal iznos;
    private BigDecimal popust;
    private ArrayList<StavkaNarudzbe> stavke;

    public Narudzba(int id, Clan clan, Zaposlenik zaposlenik, LocalDateTime vrijeme,
                    BigDecimal iznos, BigDecimal popust, ArrayList<StavkaNarudzbe> stavke) {
        this.id = id;
        this.clan = clan;
        this.zaposlenik = zaposlenik;
        this.vrijeme = vrijeme;
        this.iznos = iznos;
        this.popust = popust;
        this.stavke = stavke;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Clan getClan() {
        return clan;
    }

    public Zaposlenik getZaposlenik() {
        return zaposlenik;
    }

    public LocalDateTime getVrijeme() {
        return vrijeme;
    }

    public BigDecimal getIznos() {
        return iznos;
    }

    public BigDecimal getPopust() {
        return popust;
    }

    public ArrayList<StavkaNarudzbe> getStavke() {
        return stavke;
    }

    public BigDecimal getIznosZaNaplatu() {
        return iznos.subtract(popust);
    }
}