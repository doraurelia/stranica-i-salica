package org.example;

import org.example.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.io.FileInputStream;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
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
            String autori = rs.getString("autori");
            String zanrovi = rs.getString("zanrovi");
            return new Knjiga(k_id, naslov, kolicina, isbn, godina, jezik, autori, zanrovi);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * dohvaća zapis iz baze knjiga po zadanom ID-ju zajedno s autorima
     * @param id identifikator knjige u bazi podataka
     * @return Knjiga koja je pronađena ili null ako nema rezultata
     */
    public Knjiga getKnjiga(int id) {
        String sql = "SELECT k.knjiga_id, k.naslov, k.isbn, k.godina_izdanja, k.kolicina, " +
                "j.naziv AS jezik_naziv, " +
                "COALESCE(STRING_AGG(DISTINCT a.ime || ' ' || a.prezime, ', '), 'Nepoznat autor') AS autori, " +
                "COALESCE(STRING_AGG(DISTINCT z.naziv, ', '), '') AS zanrovi " +
                "FROM knjiga k " +
                "JOIN jezik j ON k.jezik = j.jezik_id " +
                "LEFT JOIN autor_knjige ak ON k.knjiga_id = ak.knjiga_id " +
                "LEFT JOIN autor a ON ak.autor_id = a.autor_id " +
                "LEFT JOIN zanr_knjige zk ON k.knjiga_id = zk.knjiga_id " +
                "LEFT JOIN zanr z ON zk.zanr_id = z.zanr_id " +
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
     * dohvaća listu svih knjiga iz baze zajedno s autorima i žanrovima, sortiranu po naslovu
     * @return ArrayList<Knjiga> lista dohvaćenih knjiga
     */
    public ArrayList<Knjiga> getKnjige() {
        ArrayList<Knjiga> knjige = new ArrayList<>();
        String sql = "SELECT k.knjiga_id, k.naslov, k.isbn, k.godina_izdanja, k.kolicina, " +
                "j.naziv AS jezik_naziv, " +
                "COALESCE(STRING_AGG(DISTINCT a.ime || ' ' || a.prezime, ', '), 'Nepoznat autor') AS autori, " +
                "COALESCE(STRING_AGG(DISTINCT z.naziv, ', '), '') AS zanrovi " +
                "FROM knjiga k " +
                "JOIN jezik j ON k.jezik = j.jezik_id " +
                "LEFT JOIN autor_knjige ak ON k.knjiga_id = ak.knjiga_id " +
                "LEFT JOIN autor a ON ak.autor_id = a.autor_id " +
                "LEFT JOIN zanr_knjige zk ON k.knjiga_id = zk.knjiga_id " +
                "LEFT JOIN zanr z ON zk.zanr_id = z.zanr_id " +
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

    /***
     * dohvaća listu naziva svih žanrova iz baze
     * @return ArrayList<String> lista naziva žanrova
     */
    public ArrayList<String> getNaziviZanrova() {
        ArrayList<String> zanrovi = new ArrayList<>();
        String sql = "SELECT naziv FROM zanr ORDER BY naziv ASC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                zanrovi.add(rs.getString("naziv"));
            }
        } catch (SQLException e) {
            System.err.println("Greška pri dohvatu žanrova: " + e.getMessage());
            e.printStackTrace();
        }
        return zanrovi;
    }

    /***
     * dodaje novi žanr u bazu
     * @param naziv naziv žanra koji se želi dodati
     * @throws SQLException ako dođe do greške kod unosa u bazu
     */
    public void dodajZanr(String naziv) throws SQLException {
        String sql = "INSERT INTO zanr (naziv) VALUES (?)";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, naziv);
            ps.executeUpdate();
        }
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
     * sortirane po prezimenu i imenu
     *
     * @return lista objekata {@link Clan}
     */
    public ArrayList<Clan> getClanovi() {
        ArrayList<Clan> clanovi = new ArrayList<>();
        String sql = "SELECT DISTINCT ON (c.OIB) c.OIB, c.ime, c.prezime, c.email, c.datum_uclanjenja, " +
                "ci.iskaznica_id, ci.datum_isteka, ci.bodovi_vjernosti " +
                "FROM clan c " +
                "JOIN clanska_iskaznica ci ON c.OIB = ci.clan " +
                "ORDER BY c.OIB, ci.iskaznica_id DESC";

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
        clanovi.sort(Comparator.comparing(Clan::getPrezime).thenComparing(Clan::getIme));
        return clanovi;
    }

    /**
     * Pomoćna metoda za stvaranje objekta Zaposlenik iz trenutačnog retka ResultSet-a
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
     * Dohvaća sve zaposlenike iz baze podataka sortirane po prezimenu i imenu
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

    /**
     * Pomoćna metoda za stvaranje objekta Posudba (zajedno s objektima Clan, Knjiga i Zaposlenik)
     */
    private Posudba stvoriObjektPosudba(ResultSet rs) {
        try {
            int posudbaId = rs.getInt("posudba_id");

            Clan clan = new Clan(
                    rs.getString("clan_oib"),
                    rs.getString("clan_ime"),
                    rs.getString("clan_prezime"),
                    rs.getString("email"),
                    rs.getDate("datum_uclanjenja") != null ? rs.getDate("datum_uclanjenja").toLocalDate() : null,
                    rs.getInt("iskaznica_id"),
                    rs.getDate("datum_isteka") != null ? rs.getDate("datum_isteka").toLocalDate() : null,
                    rs.getInt("bodovi_vjernosti")
            );
            Knjiga knjiga = new Knjiga(
                    rs.getInt("knjiga_id"),
                    rs.getString("naslov"),
                    rs.getInt("kolicina"),
                    rs.getString("isbn"),
                    rs.getInt("godina_izdanja"),
                    rs.getString("jezik_naziv"),
                    null
            );
            Zaposlenik zaposlenik = new Zaposlenik(
                    rs.getString("zap_oib"),
                    rs.getString("zap_ime"),
                    rs.getString("zap_prezime"),
                    rs.getString("radno_mjesto")
            );

            LocalDate datumPosudbe = rs.getDate("datum_posudbe") != null ? rs.getDate("datum_posudbe").toLocalDate() : null;
            LocalDate rokVracanja = rs.getDate("rok_vracanja") != null ? rs.getDate("rok_vracanja").toLocalDate() : null;
            boolean status = rs.getBoolean("status");

            return new Posudba(posudbaId, clan, knjiga, zaposlenik, datumPosudbe, rokVracanja, status);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Dohvaća sve aktivne posudbe iz baze podataka sortirane od najnovije
     */
    public ArrayList<Posudba> getAktivnePosudbe() {
        ArrayList<Posudba> posudbe = new ArrayList<>();
        String sql = "SELECT p.posudba_id, p.datum_posudbe, p.rok_vracanja, p.status, " +
                "c.OIB AS clan_oib, c.ime AS clan_ime, c.prezime AS clan_prezime, c.email, c.datum_uclanjenja, " +
                "ci.iskaznica_id, ci.datum_isteka, ci.bodovi_vjernosti, " +
                "k.knjiga_id, k.naslov, k.kolicina, k.isbn, k.godina_izdanja, j.naziv AS jezik_naziv, " +
                "z.oib AS zap_oib, z.ime AS zap_ime, z.prezime AS zap_prezime, z.radno_mjesto " +
                "FROM posudba p " +
                "JOIN clanska_iskaznica ci ON p.iskaznica_id = ci.iskaznica_id " +
                "JOIN clan c ON ci.clan = c.oib " +
                "JOIN knjiga k ON p.knjiga_id = k.knjiga_id " +
                "JOIN jezik j ON k.jezik = j.jezik_id " +
                "JOIN zaposlenik z ON p.zaposlenik = z.OIB " +
                "WHERE p.status = true " +
                "ORDER BY p.datum_posudbe DESC, p.posudba_id DESC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                posudbe.add(this.stvoriObjektPosudba(rs));
            }
        } catch (SQLException e) {
            System.err.println("Greška pri dohvatu aktivnih posudbi: " + e.getMessage());
            e.printStackTrace();
        }
        return posudbe;
    }

    /**
     * Sprema novu posudbu u bazu podataka na temelju objekta Posudba.
     *
     * @param posudba objekt tipa Posudba sa svim potrebnim podacima
     * @return true ako je unos uspješan, false ako je došlo do greške (npr. okidač u bazi)
     */
    public void addPosudba(Posudba posudba) throws SQLException{
        String sql = "INSERT INTO posudba (iskaznica_id, knjiga_id, zaposlenik, datum_posudbe, rok_vracanja, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, posudba.getClan().getIskaznicaId());
            ps.setInt(2, posudba.getKnjiga().getId());
            ps.setString(3, posudba.getZaposlenik().getOib());
            ps.setDate(4, java.sql.Date.valueOf(posudba.getDatumPosudbe()));
            ps.setDate(5, java.sql.Date.valueOf(posudba.getRokVracanja()));
            ps.setBoolean(6, posudba.getStatus());

            ps.executeUpdate();
        }
    }

    public boolean razduziPosudbu(Posudba posudba){
        String sql = "UPDATE posudba SET status = false WHERE posudba_id = ?";
        try(Connection conn = this.connect();
        PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, posudba.getPosudbaId());

            return ps.executeUpdate() > 0;
        } catch(SQLException e){
            System.err.println("Greška pri razduživanju knjige: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * dodaje novog člana (insert) u bazu podataka
     * @param clan instanca klase Clan koju treba dodati u bazu
     * @throws SQLException ako dođe kod greške kod pokušaja unosa
     */
    public void dodajClana(Clan clan) throws SQLException {
        String sqlClan = "INSERT INTO clan (OIB, ime, prezime, email, datum_uclanjenja) VALUES (?, ?, ?, ?, ?)";
        String sqlIskaznica = "INSERT INTO clanska_iskaznica (clan, datum_isteka, bodovi_vjernosti) VALUES (?, ?, ?)";

        Connection conn = this.connect();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement psClan = conn.prepareStatement(sqlClan)) {
                psClan.setString(1, clan.getOib());
                psClan.setString(2, clan.getIme());
                psClan.setString(3, clan.getPrezime());
                psClan.setString(4, clan.getEmail());
                psClan.setDate(5, java.sql.Date.valueOf(clan.getDatumUclanjenja()));
                psClan.executeUpdate();
            }

            try (PreparedStatement psIskaznica = conn.prepareStatement(sqlIskaznica)) {
                psIskaznica.setString(1, clan.getOib());
                psIskaznica.setDate(2, java.sql.Date.valueOf(clan.getDatumIstekaIskaznice()));
                psIskaznica.setInt(3, clan.getBodoviVjernosti());
                psIskaznica.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public boolean produljiIskaznicu(int iskaznicaId) {
        String sql = "UPDATE clanska_iskaznica SET datum_isteka = CURRENT_DATE + INTERVAL '1 year' WHERE iskaznica_id = ?";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, iskaznicaId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Greška pri produljenju iskaznice: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<String> getNaziviAutora() {
        ArrayList<String> autori = new ArrayList<>();
        String sql = "SELECT ime, prezime FROM autor ORDER BY prezime ASC, ime ASC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                autori.add(rs.getString("ime") + " " + rs.getString("prezime"));
            }
        } catch (SQLException e) {
            System.err.println("Greška pri dohvatu autora: " + e.getMessage());
            e.printStackTrace();
        }
        return autori;
    }

    public void dodajAutora(String ime, String prezime, String drzava) throws SQLException {
        String sql = "INSERT INTO autor (ime, prezime, drzava) VALUES (?, ?, ?)";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ime);
            ps.setString(2, prezime);
            ps.setString(3, drzava);
            ps.executeUpdate();
        }
    }

    /***
     * dodaje novu knjigu u bazu, zajedno sa zapisima o autorima i žanrovima
     * @param knjiga objwwekt koji predstavlja novu knjigu koju treba dodati
     * @throws SQLException ako dođe do pogreške kod unosa
     */
    public void dodajKnjigu(Knjiga knjiga) throws SQLException {
        String sqlKnjiga = "INSERT INTO knjiga (naslov, isbn, godina_izdanja, kolicina, jezik) " +
                "VALUES (?, ?, ?, ?, (SELECT jezik_id FROM jezik WHERE naziv = ?)) RETURNING knjiga_id";
        String sqlVezaAutor = "INSERT INTO autor_knjige (knjiga_id, autor_id) " +
                "VALUES (?, (SELECT autor_id FROM autor WHERE (ime || ' ' || prezime) = ? LIMIT 1))";
        String sqlVezaZanr = "INSERT INTO zanr_knjige (knjiga_id, zanr_id) " +
                "VALUES (?, (SELECT zanr_id FROM zanr WHERE naziv = ? LIMIT 1))";

        Connection conn = this.connect();
        try {
            conn.setAutoCommit(false);

            int novaKnjigaId = -1;
            try (PreparedStatement psKnjiga = conn.prepareStatement(sqlKnjiga)) {
                psKnjiga.setString(1, knjiga.getNaslov());
                psKnjiga.setString(2, knjiga.getIsbn());
                psKnjiga.setInt(3, knjiga.getGodinaIzdanja());
                psKnjiga.setInt(4, knjiga.getKolicina());
                psKnjiga.setString(5, knjiga.getJezik());

                try (ResultSet rs = psKnjiga.executeQuery()) {
                    if (rs.next()) {
                        novaKnjigaId = rs.getInt(1);
                    }
                }
            }

            if (knjiga.getAutori() != null && !knjiga.getAutori().isEmpty()) {
                String[] popisAutora = knjiga.getAutori().split(",");
                try (PreparedStatement psVezaAutor = conn.prepareStatement(sqlVezaAutor)) {
                    for (String autor : popisAutora) {
                        psVezaAutor.setInt(1, novaKnjigaId);
                        psVezaAutor.setString(2, autor.trim());
                        psVezaAutor.addBatch();
                    }
                    psVezaAutor.executeBatch();
                }
            }

            if (knjiga.getZanrovi() != null && !knjiga.getZanrovi().isEmpty()) {
                String[] popisZanrova = knjiga.getZanrovi().split(",");
                try (PreparedStatement psVezaZanr = conn.prepareStatement(sqlVezaZanr)) {
                    for (String zanr : popisZanrova) {
                        psVezaZanr.setInt(1, novaKnjigaId);
                        psVezaZanr.setString(2, zanr.trim());
                        psVezaZanr.addBatch();
                    }
                    psVezaZanr.executeBatch();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    /***
     * dohvaća nazive svih jezika iz baze
     * @return ArrayList<String> s nazivima jezika
     */
    public ArrayList<String> getNaziviJezika() {
        ArrayList<String> jezici = new ArrayList<>();
        String sql = "SELECT naziv FROM jezik ORDER BY naziv ASC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                jezici.add(rs.getString("naziv"));
            }
        } catch (SQLException e) {
            System.err.println("Greška pri dohvatu jezika: " + e.getMessage());
            e.printStackTrace();
        }
        return jezici;
    }

    private Artikl stvoriObjektArtikl(ResultSet rs) {
        try {
            int id = rs.getInt("artikl_id");
            String naziv = rs.getString("naziv");
            int kolicina = rs.getInt("kolicina_na_stanju");
            String katStr = rs.getString("kategorija");
            char kategorija = (katStr != null && !katStr.isEmpty()) ? katStr.charAt(0) : 'o';
            BigDecimal cijena = rs.getBigDecimal("cijena");
            return new Artikl(id, naziv, kolicina, kategorija, cijena);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public ArrayList<Artikl> getArtikli() {
        ArrayList<Artikl> artikli = new ArrayList<>();
        String sql = "SELECT artikl_id, naziv, kolicina_na_stanju, kategorija, cijena " +
                "FROM artikl ORDER BY kategorija ASC, naziv ASC";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                artikli.add(this.stvoriObjektArtikl(rs));
            }
        } catch (SQLException e) {
            System.err.println("Greška pri dohvatu artikala: " + e.getMessage());
            e.printStackTrace();
        }
        return artikli;
    }

    public void dodajArtikl(Artikl artikl) throws SQLException {
        String sql = "INSERT INTO artikl (naziv, kolicina_na_stanju, kategorija, cijena) VALUES (?, ?, ?, ?)";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, artikl.getNaziv());
            ps.setInt(2, artikl.getKolicinaNaStanju());
            ps.setString(3, String.valueOf(artikl.getKategorija()));
            ps.setBigDecimal(4, artikl.getCijena());
            ps.executeUpdate();
        }
    }

    public void dopuniZalihuArtikla(int artiklId, int dodatnaKolicina) throws SQLException {
        String sql = "UPDATE artikl SET kolicina_na_stanju = kolicina_na_stanju + ? WHERE artikl_id = ?";

        try (Connection conn = this.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, dodatnaKolicina);
            ps.setInt(2, artiklId);
            ps.executeUpdate();
        }
    }

    public int izvrsiNarudzbu(Narudzba narudzba) throws SQLException {
        String sqlNarudzba = "INSERT INTO narudzba (iskaznica_id, zaposlenik, vrijeme_narudzbe, iznos, popust) " +
                "VALUES (?, ?, ?, 0, 0) RETURNING narudzba_id";
        String sqlStavka = "INSERT INTO stavka_narudzbe (artikl_id, narudzba_id, kolicina) VALUES (?, ?, ?)";
        String sqlPopust = "UPDATE narudzba SET popust = ? WHERE narudzba_id = ?";

        Connection conn = this.connect();
        try {
            conn.setAutoCommit(false);

            int novaNarudzbaId = -1;
            try (PreparedStatement psNarudzba = conn.prepareStatement(sqlNarudzba)) {
                if (narudzba.getClan() != null && narudzba.getClan().getIskaznicaId() > 0) {
                    psNarudzba.setInt(1, narudzba.getClan().getIskaznicaId());
                } else {
                    psNarudzba.setNull(1, Types.INTEGER);
                }
                psNarudzba.setString(2, narudzba.getZaposlenik().getOib());
                psNarudzba.setTimestamp(3, Timestamp.valueOf(narudzba.getVrijeme()));

                try (ResultSet rs = psNarudzba.executeQuery()) {
                    if (rs.next()) {
                        novaNarudzbaId = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement psStavka = conn.prepareStatement(sqlStavka)) {
                for (StavkaNarudzbe stavka : narudzba.getStavke()) {
                    psStavka.setInt(1, stavka.getArtikl().getId());
                    psStavka.setInt(2, novaNarudzbaId);
                    psStavka.setInt(3, stavka.getKolicina());
                    psStavka.addBatch();
                }
                psStavka.executeBatch();
            }

            if (narudzba.getPopust() != null && narudzba.getPopust().compareTo(BigDecimal.ZERO) > 0) {
                try (PreparedStatement psPopust = conn.prepareStatement(sqlPopust)) {
                    psPopust.setBigDecimal(1, narudzba.getPopust());
                    psPopust.setInt(2, novaNarudzbaId);
                    psPopust.executeUpdate();
                }
            }

            conn.commit();
            narudzba.setId(novaNarudzbaId);
            return novaNarudzbaId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
}