package org.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLightLaf;


public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);

       /* try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}*/

        DatabaseConnection db = new DatabaseConnection("db.properties");

        SwingUtilities.invokeLater(() -> {
            PocetnaForma pocetna = new PocetnaForma(db);
            pocetna.setVisible(true);
        });
    }
}