package org.example;

import java.io.FileInputStream;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {
    private String url;
    private String user;
    private String password;
    public DatabaseConnection(String properties_file) {
        /**
         * stvara objekt za rad s bazom podataka
         * @param properties_file naziv ili putanja do .properties datoteke s podacima za spajanje na bazu
         */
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

    private Connection connect(){
        /**
         * otvara vezu s bazomi  vraća objekt Connection
         */
        try {
           return DriverManager.getConnection(this.url, this.user, this.password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


}