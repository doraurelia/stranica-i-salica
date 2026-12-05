package org.example;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;
import org.example.DatabaseConnection;

public class Main {
    public static void main(String[] args) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            props.load(fis);
        } catch (Exception e) {
            System.err.println("Greška pri učitavanju db.properties: " + e.getMessage());
            return;
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT knjiga_id, naslov, kolicina FROM knjiga LIMIT 5")) {

            System.out.println("Uspješno spajanje na bazu stranica_salica!");
            while (rs.next()) {
                System.out.println(rs.getInt("knjiga_id") + " | " +
                        rs.getString("naslov") + " | kom: " +
                        rs.getInt("kolicina"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}