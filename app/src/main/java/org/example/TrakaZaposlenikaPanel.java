package org.example;

import org.example.model.Zaposlenik;

import javax.swing.*;
import java.awt.*;

/**
 * Panel za gornji desni kut prozora koji prikazuje trenutačnog zaposlenika i omogućuje brzu promjenu profila
 */
public class TrakaZaposlenikaPanel extends JPanel {
    private JLabel lblZaposlenik;
    private DatabaseConnection db;

    public TrakaZaposlenikaPanel(DatabaseConnection db) {
        this.db = db;
        setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        lblZaposlenik = new JLabel();
        lblZaposlenik.setFont(new Font("SansSerif", Font.PLAIN, 13));
        osvjeziPrikaz();

        JButton btnPromijeni = new JButton("Promijeni");
        btnPromijeni.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPromijeni.addActionListener(e -> {
            Frame roditelj = (Frame) SwingUtilities.getWindowAncestor(this);
            OdabirZaposlenikaDialog dijalog = new OdabirZaposlenikaDialog(roditelj, this.db, false);
            dijalog.setVisible(true);
            osvjeziPrikaz();
        });

        add(lblZaposlenik);
        add(btnPromijeni);
    }

    /**
     * Osvježava tekst s imenom trenutačnog zaposlenika
     */
    public void osvjeziPrikaz() {
        Zaposlenik z = AktivniZaposlenik.getTrenutniZaposlenik();
        if (z != null) {
            lblZaposlenik.setText("Aktivni: " + z.getIme() + " " + z.getPrezime());
        } else {
            lblZaposlenik.setText("Aktivni: Nije odabrano");
        }
    }
}