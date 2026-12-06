package org.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        DatabaseConnection db = new DatabaseConnection("db.properties");

        SwingUtilities.invokeLater(() -> {
            PocetnaForma pocetna = new PocetnaForma(db);
            pocetna.setVisible(true);
        });
    }
}