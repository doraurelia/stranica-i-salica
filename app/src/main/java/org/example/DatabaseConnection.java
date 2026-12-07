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


}