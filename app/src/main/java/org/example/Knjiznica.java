package org.example;

import org.example.model.Knjiga;
import org.example.model.Clan;
import org.example.model.Posudba;
import org.example.model.Zaposlenik;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class Knjiznica extends JFrame{
    private DatabaseConnection db;
    private JTextField txtPretraga;
    private DefaultTableModel modelKnjiga;
    private JTable tablicaKnjiga;

    private JComboBox<Clan> cmbClanovi;
    private JTextField txtOdabranaKnjiga;
    private Knjiga odabranaKnjiga;
    private JTextField txtRokPovrata;
    private DefaultTableModel modelPosudbi;
    private JTable tablicaPosudbi;
    private ArrayList<Posudba> aktivnePosudbe;

    /**
     * kreira i inicijalizira prozor za upravljanje knjižnicom
     * @param db instanca klase za rad s bazom podataka
     */
    public Knjiznica(DatabaseConnection db){
        this.db = db;

        setTitle("Stranica & Šalica - Knjižnica");
        setSize(1000, 600);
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

        add(new TrakaZaposlenikaPanel(db), BorderLayout.NORTH);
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

        gornjiPanel.add(txtPretraga);
        gornjiPanel.add(btnTrazi);
        gornjiPanel.add(btnPrikaziSve);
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

        cmbClanovi = new JComboBox<>();
        cmbClanovi.setPreferredSize(new Dimension(240, 28));
        this.napuniComboClanova();

        txtOdabranaKnjiga = new JTextField(24);
        txtOdabranaKnjiga.setEditable(false);
        txtOdabranaKnjiga.putClientProperty("JTextField.placeholderText", "Nije odabrana knjiga...");

        JButton btnOdaberiKnjigu = new JButton("Odaberi knjigu...");
        btnOdaberiKnjigu.addActionListener(e -> otvoriDijalogOdabiraKnjige());

        JLabel lblRokPovrata = new JLabel("Rok povrata:");
        LocalDate rokPovrata = LocalDate.now().plusWeeks(3);
        txtRokPovrata = new JTextField(rokPovrata.toString(), 8);
        txtRokPovrata.setEditable(false);

        JButton btnZaduzi = new JButton("Zaduži knjigu");
        btnZaduzi.addActionListener(e -> zaduziKnjigu());

        obrazacPanel.add(cmbClanovi);
        obrazacPanel.add(txtOdabranaKnjiga);
        obrazacPanel.add(btnOdaberiKnjigu);
        obrazacPanel.add(lblRokPovrata);
        obrazacPanel.add(txtRokPovrata);
        obrazacPanel.add(btnZaduzi);
        panel.add(obrazacPanel, BorderLayout.NORTH);

        String[] stupciPosudbi = {"Posudba ID", "Član", "Broj iskaznice", "Naslov knjige", "Datum posudbe", "Rok povrata", "Zaposlenik"};
        modelPosudbi = new DefaultTableModel(stupciPosudbi, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablicaPosudbi = new JTable(modelPosudbi);
        tablicaPosudbi.removeColumn(tablicaPosudbi.getColumnModel().getColumn(0));
        this.osvjeziTablicuPosudbi();
        panel.add(new JScrollPane(tablicaPosudbi), BorderLayout.CENTER);

        JPanel akcijePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnRazduzi = new JButton("Razduži odabranu posudbu");
        btnRazduzi.addActionListener(e -> this.razduziKnjigu());
        akcijePanel.add(btnRazduzi);
        panel.add(akcijePanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Otvara skočni prozor s brzom tražilicom i tablicom dostupnih knjiga.
     */
    private void otvoriDijalogOdabiraKnjige() {
        JDialog dijalog = new JDialog(this, "Odabir dostupne knjige", true);
        dijalog.setSize(680, 420);
        dijalog.setLocationRelativeTo(this);
        dijalog.setLayout(new BorderLayout(10, 10));
        ((JPanel) dijalog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTextField txtFilter = new JTextField();
        txtFilter.putClientProperty("JTextField.placeholderText", "Pretraži po naslovu, autoru ili ISBN-u...");
        txtFilter.putClientProperty("JTextField.showClearButton", true);
        dijalog.add(txtFilter, BorderLayout.NORTH);

        String[] stupci = {"ID", "Naslov", "Autor", "Godina", "Dostupno"};
        DefaultTableModel model = new DefaultTableModel(stupci, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablica = new JTable(model);
        tablica.setRowHeight(26);
        tablica.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablica.removeColumn(tablica.getColumnModel().getColumn(0));

        ArrayList<Knjiga> dostupneKnjige = new ArrayList<>();
        for (Knjiga k : db.getKnjige()) {
            if (k.getKolicina() > 0) {
                dostupneKnjige.add(k);
            }
        }

        Runnable osvjeziTablicu = () -> {
            model.setRowCount(0);
            String pojam = txtFilter.getText().trim().toLowerCase();
            for (Knjiga k : dostupneKnjige) {
                boolean odgovara = pojam.isEmpty()
                        || k.getNaslov().toLowerCase().contains(pojam)
                        || (k.getAutori() != null && k.getAutori().toLowerCase().contains(pojam))
                        || (k.getIsbn() != null && k.getIsbn().toLowerCase().contains(pojam));

                if (odgovara) {
                    model.addRow(new Object[]{
                            k.getId(),
                            k.getNaslov(),
                            k.getAutori(),
                            k.getGodinaIzdanja(),
                            k.getKolicina() + " kom"
                    });
                }
            }
        };
        osvjeziTablicu.run();

        txtFilter.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { osvjeziTablicu.run(); }
            @Override
            public void removeUpdate(DocumentEvent e) { osvjeziTablicu.run(); }
            @Override
            public void changedUpdate(DocumentEvent e) { osvjeziTablicu.run(); }
        });

        dijalog.add(new JScrollPane(tablica), BorderLayout.CENTER);
        Runnable potvrdiOdabir = () -> {
            int odabraniRed = tablica.getSelectedRow();
            if (odabraniRed == -1) {
                JOptionPane.showMessageDialog(dijalog, "Molimo odaberite knjigu iz tablice!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int knjigaId = (int) model.getValueAt(odabraniRed, 0);
            for (Knjiga k : dostupneKnjige) {
                if (k.getId() == knjigaId) {
                    this.odabranaKnjiga = k;
                    this.txtOdabranaKnjiga.setText(k.toString());
                    break;
                }
            }
            dijalog.dispose();
        };

        tablica.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    potvrdiOdabir.run();
                }
            }
        });

        JPanel donjiGumbi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnPotvrdi = new JButton("Odaberi");
        JButton btnOdustani = new JButton("Odustani");

        btnPotvrdi.addActionListener(e -> potvrdiOdabir.run());
        btnOdustani.addActionListener(e -> dijalog.dispose());

        donjiGumbi.add(btnPotvrdi);
        donjiGumbi.add(btnOdustani);
        dijalog.add(donjiGumbi, BorderLayout.SOUTH);

        dijalog.setVisible(true);
    }

    /**
     * Puni padajući izbornik članovima i njihovim članskim iskaznicama iz baze podataka.
     */
    private void napuniComboClanova() {
        cmbClanovi.removeAllItems();
        cmbClanovi.addItem(new Clan(-1, "Odaberi člana..."));

        ArrayList<Clan> clanovi = db.getClanovi();
        for (Clan c : clanovi) {
            cmbClanovi.addItem(c);
        }
    }

    /**
     * Dohvaća aktivne posudbe iz baze podataka i puni tablicu na panelu posudbi.
     */
    private void osvjeziTablicuPosudbi() {
        modelPosudbi.setRowCount(0);
        aktivnePosudbe = db.getAktivnePosudbe();

        for (Posudba p : aktivnePosudbe) {
            modelPosudbi.addRow(new Object[]{
                    p.getPosudbaId(),
                    p.getClan().getIme() + " " + p.getClan().getPrezime(),
                    p.getClan().getIskaznicaId(),
                    p.getKnjiga().getNaslov(),
                    p.getDatumPosudbe(),
                    p.getRokVracanja(),
                    p.getZaposlenik().toString()
            });
        }
    }

    /**
     * Provjerava odabrane podatke, stvara objekt Posudba, sprema ga u bazu
     * i prikazuje poruku triggera u slučaju greške.
     */
    private void zaduziKnjigu() {
        Clan odabraniClan = (Clan) cmbClanovi.getSelectedItem();
        Zaposlenik trenutniZaposlenik = AktivniZaposlenik.getTrenutniZaposlenik();

        if (odabraniClan == null || odabraniClan.getIskaznicaId() == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite člana iz izbornika!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (this.odabranaKnjiga == null) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite knjigu!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (trenutniZaposlenik == null) {
            JOptionPane.showMessageDialog(this, "Nije odabran zaposlenik!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate danas = LocalDate.now();
        LocalDate rokPovrata = LocalDate.parse(txtRokPovrata.getText());
        Posudba novaPosudba = new Posudba(-1, odabraniClan, this.odabranaKnjiga, trenutniZaposlenik, danas, rokPovrata, true);

        try {
            db.addPosudba(novaPosudba);
            JOptionPane.showMessageDialog(this, "Knjiga je uspješno zadužena!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);

            cmbClanovi.setSelectedIndex(0);
            this.odabranaKnjiga = null;
            txtOdabranaKnjiga.setText("");
            this.osvjeziTablicuPosudbi();

        } catch (SQLException ex) {
            String poruka = ex.getMessage();
            if (poruka != null && poruka.contains("ERROR:")) {
                poruka = poruka.substring(poruka.indexOf("ERROR:") + 6).trim();
                if (poruka.contains("\n")) {
                    poruka = poruka.substring(0, poruka.indexOf("\n")).trim();
                }
            }
            JOptionPane.showMessageDialog(this, poruka, "Ovakvu posudbu nije moguće evidentirati", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void razduziKnjigu(){
        int odabraniRed = tablicaPosudbi.getSelectedRow();
        if(odabraniRed == -1){
            JOptionPane.showMessageDialog(this, "Molimo odabrati posudbu koju želite razdužiti!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Posudba odabranaPosudba = this.aktivnePosudbe.get(odabraniRed);
        LocalDate danas = LocalDate.now();
        LocalDate rok = odabranaPosudba.getRokVracanja();

        if (rok != null && rok.isBefore(danas)) {
            long danaKasnjenja = java.time.temporal.ChronoUnit.DAYS.between(rok, danas);
            JOptionPane.showMessageDialog(
                    this,
                    "Upozorenje: član " + odabranaPosudba.getClan().toString() +
                            " kasni s vraćanjem knjige \"" + odabranaPosudba.getKnjiga().toString() + "\" " +
                            danaKasnjenja + " dana (rok povrata bio je " + rok + ")!",
                    "Kašnjenje s povratom",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        int potvrda = JOptionPane.showConfirmDialog(
                this,
                "Jeste li sigurni da želite razdužiti knjigu \"" + odabranaPosudba.getKnjiga().getNaslov() + "\"?",
                "Potvrda razduživanja",
                JOptionPane.YES_NO_OPTION
        );

        if (potvrda == JOptionPane.YES_OPTION) {
            if (db.razduziPosudbu(odabranaPosudba)) {
                JOptionPane.showMessageDialog(this, "Knjiga je uspješno razdužena!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                this.osvjeziTablicuPosudbi();
            } else {
                JOptionPane.showMessageDialog(this, "Došlo je do greške pri razduživanju knjige.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
