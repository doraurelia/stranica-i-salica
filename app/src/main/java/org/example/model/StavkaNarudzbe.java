package org.example.model;

import java.math.BigDecimal;

public class StavkaNarudzbe {
    private Artikl artikl;
    private int kolicina;

    public StavkaNarudzbe(Artikl artikl, int kolicina) {
        this.artikl = artikl;
        this.kolicina = kolicina;
    }

    public Artikl getArtikl() {
        return artikl;
    }

    public int getKolicina() {
        return kolicina;
    }

    public void setKolicina(int kolicina) {
        this.kolicina = kolicina;
    }

    public BigDecimal getUkupnaCijena() {
        return artikl.getCijena().multiply(BigDecimal.valueOf(kolicina));
    }
}