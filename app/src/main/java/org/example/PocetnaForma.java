package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class PocetnaForma extends JFrame{
    private DatabaseConnection db;

    /**
     * iscrtava početni zaslon aplikacije
     * @param db instanca klase za rad s bazom podataka
     */
    public PocetnaForma(DatabaseConnection db){
        this.db = db;

        if (AktivniZaposlenik.getTrenutniZaposlenik() == null) {
            new OdabirZaposlenikaDialog(this, db, true).setVisible(true);
        }

        setTitle("Stranica i šalica - Početna");
        setSize(650, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        JPanel gornjiPanel = new JPanel(new GridLayout(1, 1, 5, 5));
        gornjiPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 10, 20));

        JLabel lblNaslov = new JLabel("Stranica & šalica", SwingConstants.CENTER);
        lblNaslov.setFont(new Font("SansSerif", Font.BOLD, 26));

        gornjiPanel.add(lblNaslov);
        add(gornjiPanel, BorderLayout.NORTH);

        JPanel srednjiPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        srednjiPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JButton btnKafic = new JButton("Ugostiteljski objekt");
        btnKafic.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnKafic.setFocusPainted(false);


        JButton btnKnjiznica = new JButton("Knjižnica");
        btnKnjiznica.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnKnjiznica.setFocusPainted(false);

        btnKnjiznica.addActionListener(e -> {
                    Knjiznica knjiznicaForma = new Knjiznica(this.db);
                    knjiznicaForma.setVisible(true);
                }
        );

        btnKafic.addActionListener(e -> {
                    Kafic kafic = new Kafic(db);
                    kafic.setVisible(true);
                }
        );

        srednjiPanel.add(btnKnjiznica);
        srednjiPanel.add(btnKafic);
        add(srednjiPanel, BorderLayout.CENTER);

        JPanel donjiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        donjiPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));
        JLabel lblStatus = new JLabel("Baza podataka spremna");
        lblStatus.setForeground(new Color(0, 128, 0));
        donjiPanel.add(lblStatus);
        add(donjiPanel, BorderLayout.SOUTH);

        TrakaZaposlenikaPanel trakaZaposlenika = new TrakaZaposlenikaPanel(db);
        add(trakaZaposlenika, BorderLayout.NORTH);
        this.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                trakaZaposlenika.osvjeziPrikaz();
            }
        });
    }
}
