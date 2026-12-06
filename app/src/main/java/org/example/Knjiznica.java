package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.xml.crypto.Data;
import java.awt.*;

public class Knjiznica extends JFrame{
    /**
     * kreira i inicijalizira prozor za upravljanje knjižnicom
     * @param db veza na bazu
     */
    private DatabaseConnection db;
    private JTextField txtPretraga;
    private DefaultTableModel modelKnjiga;
    private JTable tablicaKnjiga;

    public Knjiznica(DatabaseConnection db){
        this.db = db;

        setTitle("Stranica & Šalica - Knjižnica");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel gornjiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        gornjiPanel.add(new JLabel("Pretraži naslov:"));
        txtPretraga = new JTextField(25);
        JButton btnTrazi = new JButton("Traži");
        JButton btnPrikaziSve = new JButton("Prikaži sve");

        gornjiPanel.add(txtPretraga);
        gornjiPanel.add(btnTrazi);
        gornjiPanel.add(btnPrikaziSve);
        add(gornjiPanel, BorderLayout.NORTH);

        String[] stupci = {"ID", "Naslov", "ISBN", "Godina", "Dostupno (kom)", "Jezik"};
        modelKnjiga = new DefaultTableModel(stupci, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablicaKnjiga = new JTable(modelKnjiga);
        add(new JScrollPane(tablicaKnjiga), BorderLayout.CENTER);

        JPanel donjiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnDodajKnjigu = new JButton("Nova knjiga");
        JButton btnObrisiKnjigu = new JButton("Obriši odabranu");
        JButton btnZatvori = new JButton("Natrag na početnu");

        btnZatvori.addActionListener(e -> dispose());

        donjiPanel.add(btnDodajKnjigu);
        donjiPanel.add(btnObrisiKnjigu);
        donjiPanel.add(btnZatvori);
        add(donjiPanel, BorderLayout.SOUTH);
    }
}
