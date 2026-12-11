package org.example;

import org.example.model.Knjiga;
import org.example.model.Clan;
import org.example.model.Zaposlenik;

import java.time.LocalDate;
import java.io.FileInputStream;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.Properties;

public class DatabaseConnection {
    private String url;
    private String user;
    private String password;

    /**
     * stvara objekt za rad s bazom podataka
     * @param properties_file naziv ili putanja do .properties datoteke s podacima za spajanje na bazu
     */
    public DatabaseConnection(String properties_file) {
        Properties props = new Properties();
        File file = new File(properties_file);
        if (!file.exists()) {
            file = new File("../" + properties_file);
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
        } catch (Exception e) {
            System.err.println("Greška pri učitavanju properties za spajanje na bazu: " + e.getMessage());
            return;
        }

        url = props.getProperty("db.url");
        user = props.getProperty("db.user");
        password = props.getProperty("db.password");
    }

    /**
     * otvara vezu s bazom podataka
     * @return Connection za spajanje na bazu
     */
    private Connection connect(){
        try {
           return DriverManager.getConnection(this.url, this.user, this.password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * pomoćna metoda za stvaranje instanci klase Knjiga
     * @param rs dohvaćeni podaci iz baze
     * @return Knjiga stvorena prema podacima iz baze
     */
    private Knjiga stvoriObjektKnjiga(ResultSet rs) {
        try {
            int k_id = rs.getInt("knjiga_id");
            String naslov = rs.getString("naslov");
            String isbn = rs.getString("isbn");
            int godina = rs.getInt("godina_izdanja");
            int kolicina = rs.getInt("kolicina");
            String jezik = rs.getString("jezik_naziv");
            String autori = rs.getString("autori"); // NOVO: dohvaća spojene autore
            return new Knjiga(k_id, naslov, kolicina, isbn, godina, jezik, autori);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * dohvaća zapis iz baze knjiga po zadanom ID-ju
     * @param id identifikator knjige u bazi podataka
     * @return Knjiga koja je pronađena il null ako nema rezultata
     */
    /**
     * dohvaća zapis iz baze knjiga po zadanom ID-ju zajedno s autorima
     * @param id identifikator knjige u bazi podataka
     * @return Knjiga koja je pronađena ili null ako nema rezultata
     */
    public Knjiga getKnjiga(int id) {
        String sql = "SELECT k.knjiga_id, k.naslov, k.isbn, k.godina_izdanja, k.kolicina, " +
                "j.naziv AS jezik_naziv, " +
                "COALESCE(STRING_AGG(a.ime || ' ' || a.prezime, ', '), 'Nepoznat autor') AS autori " +
                "FROM knjiga k " +
                "JOIN jezik j ON k.jezik = j.jezik_id " +
                "LEFT JOIN autor_knjige ak ON k.knjiga_id = ak.knjiga_id " +
                "LEFT JOIN autor a ON ak.autor_id = a.autor_id " +
                "WHERE k.knjiga_id = ? " +
                "GROUP BY k.knjiga_id, k.naslov, k.isbn, k.godina_izdanja, k.kolicina, j.naziv";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return this.stvoriObjektKnjiga(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Greška: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * dohvaća listu svih knjiga iz baze zajedno s autorima, sortiranu po naslovu
     * @return ArrayList<Knjiga> lista dohvaćenih knjiga
     */
    public ArrayList<Knjiga> getKnjige() {
        ArrayList<Knjiga> knjige = new ArrayList<>();
        String sql = "SELECT k.knjiga_id, k.naslov, k.isbn, k.godina_izdanja, k.kolicina, " +
                "j.naziv AS jezik_naziv, " +
                "COALESCE(STRING_AGG(a.ime || ' ' || a.prezime, ', '), 'Nepoznat autor') AS autori " +
                "FROM knjiga k " +
                "JOIN jezik j ON k.jezik = j.jezik_id " +
                "LEFT JOIN autor_knjige ak ON k.knjiga_id = ak.knjiga_id " +
                "LEFT JOIN autor a ON ak.autor_id = a.autor_id " +
                "GROUP BY k.knjiga_id, k.naslov, k.isbn, k.godina_izdanja, k.kolicina, j.naziv " +
                "ORDER BY k.naslov ASC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Knjiga knjiga = this.stvoriObjektKnjiga(rs);
                knjige.add(knjiga);
            }
        } catch (Exception e) {
            System.err.println("Greška: " + e.getMessage());
            e.printStackTrace();
        }
        return knjige;
    }

    /**
     * Pomoćna metoda za stvaranje objekta Clan iz trenutačnog retka ResultSet-a.
     *
     * @param rs dohvaćeni podaci iz baze
     * @return objekt {@link Clan} s podacima o članskoj iskaznici
     */
    private Clan stvoriObjektClan(ResultSet rs) {
        try {
            String oib = rs.getString("oib");
            String ime = rs.getString("ime");
            String prezime = rs.getString("prezime");
            String email = rs.getString("email");
            Date sqlDatumUclanjenja = rs.getDate("datum_uclanjenja");
            LocalDate datumUclanjenja = (sqlDatumUclanjenja != null) ? sqlDatumUclanjenja.toLocalDate() : null;

            int iskaznicaId = rs.getInt("iskaznica_id");
            Date sqlDatumIsteka = rs.getDate("datum_isteka");
            LocalDate datumIsteka = (sqlDatumIsteka != null) ? sqlDatumIsteka.toLocalDate() : null;
            int bodovi = rs.getInt("bodovi_vjernosti");

            return new Clan(oib, ime, prezime, email, datumUclanjenja, iskaznicaId, datumIsteka, bodovi);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Dohvaća sve članove i njihove članske iskaznice iz baze podataka,
     * sortirane po prezimenu i imenu.
     *
     * @return lista objekata {@link Clan}
     */
    public ArrayList<Clan> getClanovi() {
        ArrayList<Clan> clanovi = new ArrayList<>();
        String sql = "SELECT c.oib, c.ime, c.prezime, c.email, c.datum_uclanjenja, " +
                "ci.iskaznica_id, ci.datum_isteka, ci.bodovi_vjernosti " +
                "FROM clan c " +
                "JOIN clanska_iskaznica ci ON c.oib = ci.clan " +
                "ORDER BY c.prezime ASC, c.ime ASC, ci.iskaznica_id DESC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clanovi.add(this.stvoriObjektClan(rs));
            }
        } catch (SQLException e) {
            System.err.println("Greška pri dohvatu članova: " + e.getMessage());
            e.printStackTrace();
        }
        return clanovi;
    }

    /**
     * Pomoćna metoda za stvaranje objekta Zaposlenik iz trenutačnog retka ResultSet-a.
     */
    private Zaposlenik stvoriObjektZaposlenik(ResultSet rs) {
        try {
            String oib = rs.getString("oib");
            String ime = rs.getString("ime");
            String prezime = rs.getString("prezime");
            String radnoMjesto = rs.getString("radno_mjesto");
            return new Zaposlenik(oib, ime, prezime, radnoMjesto);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Dohvaća sve zaposlenike iz baze podataka sortirane po prezimenu i imenu.
     */
    public ArrayList<Zaposlenik> getZaposlenici() {
        ArrayList<Zaposlenik> zaposlenici = new ArrayList<>();
        String sql = "SELECT OIB, ime, prezime, radno_mjesto FROM zaposlenik ORDER BY prezime ASC, ime ASC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                zaposlenici.add(this.stvoriObjektZaposlenik(rs));
            }
        } catch (SQLException e) {
            System.err.println("Greška pri dohvatu zaposlenika: " + e.getMessage());
            e.printStackTrace();
        }
        return zaposlenici;
    }
}