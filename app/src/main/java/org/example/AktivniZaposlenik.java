package org.example;

import org.example.model.Zaposlenik;

/**
 * Čuva podatak o zaposleniku koji trenutačno radi s aplikacijom
 */
public class AktivniZaposlenik {
    private static Zaposlenik trenutniZaposlenik;

    public static Zaposlenik getTrenutniZaposlenik() {
        return trenutniZaposlenik;
    }

    public static void setTrenutniZaposlenik(Zaposlenik zaposlenik) {
        trenutniZaposlenik = zaposlenik;
    }
}