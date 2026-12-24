package org.example;

import org.example.model.Zaposlenik;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class OdabirZaposlenikaDialog extends JDialog {

    /**
     * Otvara modalni prozor za odabir zaposlenika u smjeni.
     *
     * @param roditelj       roditeljski prozor (može biti null pri samom pokretanju aplikacije)
     * @param db             instanca veze s bazom podataka
     * @param obavezanOdabir true ako korisnik mora odabrati profil (npr. pri pokretanju),
     *                       false ako može odustati (npr. kod naknadne promjene profila)
     */
    public OdabirZaposlenikaDialog(Frame roditelj, DatabaseConnection db, boolean obavezanOdabir) {
        super(roditelj, "Stranica & Šalica — Odabir zaposlenika", true);
        setSize(460, 380);
        setLocationRelativeTo(roditelj);
        setLayout(new BorderLayout(10, 15));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        if (obavezanOdabir) {
            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        } else {
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        }

        JLabel lblNaslov = new JLabel("Tko radi?", SwingConstants.CENTER);
        lblNaslov.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(lblNaslov, BorderLayout.NORTH);

        JPanel listaPanela = new JPanel(new GridLayout(0, 1, 10, 10));
        ArrayList<Zaposlenik> zaposlenici = db.getZaposlenici();

        if (zaposlenici.isEmpty()) {
            listaPanela.add(new JLabel("Nema unesenih zaposlenika u bazi!", SwingConstants.CENTER));
        } else {
            for (Zaposlenik z : zaposlenici) {
                JButton btnProfil = new JButton(
                        "<html><center><b>" + z.getIme() + " " + z.getPrezime() + "</b><br>" +
                                "<span style='color:gray; font-size:11px;'>" + z.getRadnoMjesto() + "</span></center></html>"
                );
                btnProfil.setPreferredSize(new Dimension(360, 56));
                btnProfil.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnProfil.putClientProperty("JButton.buttonType", "roundRect");

                btnProfil.addActionListener(e -> {
                    AktivniZaposlenik.setTrenutniZaposlenik(z);
                    dispose();
                });

                listaPanela.add(btnProfil);
            }
        }

        JScrollPane scrollPane = new JScrollPane(listaPanela);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        JPanel donjiPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        if (obavezanOdabir) {
            JButton btnIzlaz = new JButton("Zatvori aplikaciju");
            btnIzlaz.addActionListener(e -> System.exit(0));
            donjiPanel.add(btnIzlaz);
        } else {
            JButton btnOdustani = new JButton("Odustani");
            btnOdustani.addActionListener(e -> dispose());
            donjiPanel.add(btnOdustani);
        }
        add(donjiPanel, BorderLayout.SOUTH);
    }
}
