package org.example;

import org.example.model.Knjiga;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class Knjiznica extends JFrame{
    private DatabaseConnection db;
    private JTextField txtPretraga;
    private DefaultTableModel modelKnjiga;
    private JTable tablicaKnjiga;

    private JComboBox<String> cmbClanovi;
    private JComboBox<Knjiga> cmbDostupneKnjige;
    private JTextField txtRokPovrata;
    private DefaultTableModel modelPosudbi;
    private JTable tablicaPosudbi;

    /**
     * kreira i inicijalizira prozor za upravljanje knjižnicom
     * @param db instanca klase za rad s bazom podataka
     */
    public Knjiznica(DatabaseConnection db){
        this.db = db;

        setTitle("Stranica & Šalica - Knjižnica");
        setSize(920, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JTabbedPane tabovi = new JTabbedPane();
        tabovi.addTab("Katalog knjiga", kreirajPanelKnjiga());
        tabovi.addTab("Posudbe (Zaduži / Razduži)", kreirajPanelPosudbi());
        add(tabovi, BorderLayout.CENTER);

        JPanel donjiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnZatvori = new JButton("Natrag na početnu");
        btnZatvori.addActionListener(e -> dispose());
        donjiPanel.add(btnZatvori);
        add(donjiPanel, BorderLayout.SOUTH);
    }

    /**
     * kreira panel za pretraživanje knjiga u knjižnici
     * @return JPanel s pretragom, tablicom knjiga i gumbima za unos i brisanje
     */
    private JPanel kreirajPanelKnjiga(){

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel gornjiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtPretraga = new JTextField(25);
        txtPretraga.putClientProperty("JTextField.placeholderText", "Upiši naslov knjige za pretragu...");
        txtPretraga.putClientProperty("JTextField.showClearButton", true);

        JButton btnTrazi = new JButton("Traži");
        JButton btnPrikaziSve = new JButton("Prikaži sve");

        //Knjiga knjiga = this.db.getKnjiga(15);
        //JLabel lblKnjiga = new JLabel(knjiga.toString(), SwingConstants.CENTER);

        gornjiPanel.add(txtPretraga);
        gornjiPanel.add(btnTrazi);
        gornjiPanel.add(btnPrikaziSve);
        //gornjiPanel.add(lblKnjiga);
        panel.add(gornjiPanel, BorderLayout.NORTH);

        String[] stupci = {"ID", "Naslov", "ISBN", "Godina", "Dostupno (kom)", "Jezik"};
        modelKnjiga = new DefaultTableModel(stupci, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablicaKnjiga = new JTable(modelKnjiga);
        tablicaKnjiga.removeColumn(tablicaKnjiga.getColumnModel().getColumn(0));
        panel.add(new JScrollPane(tablicaKnjiga), BorderLayout.CENTER);

        JPanel gumbiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnDodajKnjigu = new JButton("Nova knjiga");
        JButton btnObrisiKnjigu = new JButton("Obriši odabranu");

        gumbiPanel.add(btnDodajKnjigu);
        gumbiPanel.add(btnObrisiKnjigu);
        panel.add(gumbiPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * izrađuje panel za evidenciju posudbi knjiga
     * @return JPanel s obrascem za zaduživanje knjiga
     */
    private JPanel kreirajPanelPosudbi(){
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel obrazacPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        obrazacPanel.setBorder(BorderFactory.createTitledBorder("Novo zaduživanje knjige"));

        cmbClanovi = new JComboBox<>();
        cmbClanovi.setPreferredSize(new Dimension(200, 25));

        cmbDostupneKnjige = new JComboBox<Knjiga>();
        cmbDostupneKnjige.setPreferredSize(new Dimension(240, 25));
        this.napuniComboKnjiga();

        LocalDate rokPovrata = LocalDate.now().plusWeeks(3);
        txtRokPovrata = new JTextField(rokPovrata.toString(), 8);
        txtRokPovrata.setEditable(false);

        JButton btnZaduzi = new JButton("Zaduži knjigu");

        obrazacPanel.add(cmbClanovi);
        obrazacPanel.add(cmbDostupneKnjige);
        obrazacPanel.add(txtRokPovrata);
        obrazacPanel.add(btnZaduzi);
        panel.add(obrazacPanel, BorderLayout.NORTH);

        String[] stupciPosudbi = {"Posudba ID", "Član", "Broj iskaznice", "Naslov knjige", "Datum posudbe", "Rok povrata"};
        modelPosudbi = new DefaultTableModel(stupciPosudbi, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablicaPosudbi = new JTable(modelPosudbi);
        tablicaPosudbi.removeColumn(tablicaPosudbi.getColumnModel().getColumn(0));
        panel.add(new JScrollPane(tablicaPosudbi), BorderLayout.CENTER);

        JPanel akcijePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnRazduzi = new JButton("Razduži odabranu posudbu");
        akcijePanel.add(btnRazduzi);
        panel.add(akcijePanel, BorderLayout.SOUTH);

        return panel;
    }

    private void napuniComboKnjiga() {
        cmbDostupneKnjige.removeAllItems();
        cmbDostupneKnjige.addItem(new Knjiga(-1, "Odaberite knjigu", 0, "", 0, ""));
        ArrayList<Knjiga> knjige = db.getKnjige();

        for (Knjiga k : knjige) {
            if (k.getKolicina() > 0) {
                cmbDostupneKnjige.addItem(k);
            }
        }
        cmbDostupneKnjige.addItem(null);
    }
}
