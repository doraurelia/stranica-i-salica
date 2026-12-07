package org.example;

import org.example.model.Knjiga;

import java.io.FileInputStream;
import java.io.File;
import java.sql.*;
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
     * dohvaća zapis iz baze knjiga po zadanom ID-ju
     * @param id identifikator knjige u bazi podataka
     * @return Knjiga koja je pronađena il null ako nema rezultata
     */
    public Knjiga getKnjiga(int id){
        try (Connection conn = this.connect()){
            PreparedStatement ps = conn.prepareStatement("SELECT k.naslov, k.isbn, k.godina_izdanja, k.kolicina, j.naziv AS jezik_naziv FROM knjiga k JOIN jezik j ON k.jezik = j.jezik_id WHERE k.knjiga_id = ?");
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    String naslov = rs.getString("naslov");
                    String isbn = rs.getString("isbn");
                    int godina = rs.getInt("godina_izdanja");
                    int kolicina = rs.getInt("kolicina");
                    String jezik = rs.getString("jezik_naziv");
                    return new Knjiga(id, naslov, kolicina, isbn, godina, jezik);
                }
                return null;
            }
        } catch (SQLException e){
            System.err.println("Greška: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}