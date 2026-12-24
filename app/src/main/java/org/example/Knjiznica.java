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
    private DefaultTableModel modelClanova;
    private JTable tablicaClanova;
    private JTextField txtPretragaClanova;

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
        tabovi.addTab("Posudbe (Zaduži / Razduži)", kreirajPanelPosudbi());
        tabovi.addTab("Članovi", kreirajPanelClanova());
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
    private JPanel kreirajPanelClanova() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel gornjiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtPretragaClanova = new JTextField(25);
        txtPretragaClanova.putClientProperty("JTextField.placeholderText", "Upiši ime, prezime ili OIB člana...");
        JButton btnTrazi = new JButton("Traži");
        JButton btnPrikaziSve = new JButton("Prikaži sve");

        txtPretragaClanova.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                osvjeziTablicuClanova(txtPretragaClanova.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                osvjeziTablicuClanova(txtPretragaClanova.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                osvjeziTablicuClanova(txtPretragaClanova.getText());
            }
        });
        btnTrazi.addActionListener(e -> osvjeziTablicuClanova(txtPretragaClanova.getText()));
        btnPrikaziSve.addActionListener(e -> {
            txtPretragaClanova.setText("");
            osvjeziTablicuClanova("");
        });

        gornjiPanel.add(txtPretragaClanova);
        gornjiPanel.add(btnTrazi);
        gornjiPanel.add(btnPrikaziSve);
        panel.add(gornjiPanel, BorderLayout.NORTH);

        String[] stupciClanova = {"OIB", "Ime i prezime", "Email", "Br. iskaznice", "Datum isteka", "Bodovi vjernosti"};
        modelClanova = new DefaultTableModel(stupciClanova, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablicaClanova = new JTable(modelClanova);
        tablicaClanova.removeColumn(tablicaClanova.getColumnModel().getColumn(0));
        this.osvjeziTablicuClanova("");
        panel.add(new JScrollPane(tablicaClanova), BorderLayout.CENTER);

        JPanel donjiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnNoviClan = new JButton("Novi član");
        JButton btnProdulji = new JButton("Produlji iskaznicu (+1 god.)");

        btnNoviClan.addActionListener(e -> otvoriDijalogNovogClana());
        btnProdulji.addActionListener(e -> produljiOdabranuIskaznicu());

        donjiPanel.add(btnNoviClan);
        donjiPanel.add(btnProdulji);
        panel.add(donjiPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void osvjeziTablicuClanova(String filter) {
        modelClanova.setRowCount(0);
        ArrayList<Clan> sviClanovi = db.getClanovi();
        String pojam = filter == null ? "" : filter.trim().toLowerCase();

        for (Clan c : sviClanovi) {
            String punoIme = (c.getIme() + " " + c.getPrezime()).toLowerCase();
            if (pojam.isEmpty() || punoIme.contains(pojam) || c.getOib().contains(pojam)) {
                modelClanova.addRow(new Object[]{
                        c.getOib(),
                        c.getIme() + " " + c.getPrezime(),
                        c.getEmail(),
                        c.getIskaznicaId(),
                        c.getDatumIstekaIskaznice(),
                        c.getBodoviVjernosti()
                });
            }
        }
    }

    private void otvoriDijalogNovogClana() {
        JDialog dijalog = new JDialog(this, "Upis novog člana", true);
        dijalog.setSize(380, 260);
        dijalog.setLocationRelativeTo(this);
        dijalog.setLayout(new GridLayout(5, 2, 10, 10));
        ((JPanel) dijalog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField txtOib = new JTextField();
        JTextField txtIme = new JTextField();
        JTextField txtPrezime = new JTextField();
        JTextField txtEmail = new JTextField();

        dijalog.add(new JLabel("OIB (11 znamenaka):"));
        dijalog.add(txtOib);
        dijalog.add(new JLabel("Ime:"));
        dijalog.add(txtIme);
        dijalog.add(new JLabel("Prezime:"));
        dijalog.add(txtPrezime);
        dijalog.add(new JLabel("Email:"));
        dijalog.add(txtEmail);

        JButton btnSpremi = new JButton("Spremi");
        JButton btnOdustani = new JButton("Odustani");

        btnSpremi.addActionListener(e -> {
            String oib = txtOib.getText().trim();
            String ime = txtIme.getText().trim();
            String prezime = txtPrezime.getText().trim();
            String email = txtEmail.getText().trim();

            if (oib.length() != 11 || ime.isEmpty() || prezime.isEmpty()) {
                JOptionPane.showMessageDialog(dijalog, "OIB mora imati 11 znamenaka, a ime i prezime su obvezni!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                LocalDate danas = LocalDate.now();
                Clan noviClan = new Clan(oib, ime, prezime, email, danas, -1, danas.plusYears(1), 0);
                db.dodajClana(noviClan);
                JOptionPane.showMessageDialog(dijalog, "Član je uspješno upisan i izdana mu je iskaznica!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                this.osvjeziTablicuClanova("");
                this.osvjeziComboBoxClanova();
                dijalog.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dijalog, "Greška pri upisu člana: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnOdustani.addActionListener(e -> dijalog.dispose());

        dijalog.add(btnOdustani);
        dijalog.add(btnSpremi);
        dijalog.setVisible(true);
    }

    private void produljiOdabranuIskaznicu() {
        int odabraniRed = tablicaClanova.getSelectedRow();
        if (odabraniRed == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite člana iz tablice!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String imePrezime = (String) modelClanova.getValueAt(odabraniRed, 1);
        int iskaznicaId = (int) modelClanova.getValueAt(odabraniRed, 3);

        int potvrda = JOptionPane.showConfirmDialog(
                this,
                "Produljiti člansku iskaznicu #" + iskaznicaId + " za člana " + imePrezime + " za 1 godinu?",
                "Potvrda produljenja",
                JOptionPane.YES_NO_OPTION
        );

        if (potvrda == JOptionPane.YES_OPTION) {
            if (db.produljiIskaznicu(iskaznicaId)) {
                JOptionPane.showMessageDialog(this, "Članska iskaznica je uspješno produljena!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                this.osvjeziTablicuClanova(txtPretragaClanova.getText());
            } else {
                JOptionPane.showMessageDialog(this, "Došlo je do greške pri produljenju iskaznice.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void osvjeziComboBoxClanova() {
        cmbClanovi.removeAllItems();
        cmbClanovi.addItem(new Clan(-1, "Odaberite člana..."));
        for (Clan c : db.getClanovi()) {
            cmbClanovi.addItem(c);
        }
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
        dijalog.setSize(760, 440);
        dijalog.setLocationRelativeTo(this);
        dijalog.setLayout(new BorderLayout(10, 10));
        ((JPanel) dijalog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTextField txtFilter = new JTextField();
        txtFilter.putClientProperty("JTextField.placeholderText", "Pretraži po naslovu, autoru, žanru ili ISBN-u...");
        txtFilter.putClientProperty("JTextField.showClearButton", true);
        dijalog.add(txtFilter, BorderLayout.NORTH);

        String[] stupci = {"ID", "Naslov", "Autor", "Žanr", "Godina", "Dostupno"};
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

        Runnable osvjeziTablicu = () -> {
            dostupneKnjige.clear();
            for (Knjiga k : db.getKnjige()) {
                if (k.getKolicina() > 0) {
                    dostupneKnjige.add(k);
                }
            }
            model.setRowCount(0);
            String pojam = txtFilter.getText().trim().toLowerCase();
            for (Knjiga k : dostupneKnjige) {
                boolean odgovara = pojam.isEmpty()
                        || k.getNaslov().toLowerCase().contains(pojam)
                        || (k.getAutori() != null && k.getAutori().toLowerCase().contains(pojam))
                        || (k.getZanrovi() != null && k.getZanrovi().toLowerCase().contains(pojam))
                        || (k.getIsbn() != null && k.getIsbn().toLowerCase().contains(pojam));

                if (odgovara) {
                    model.addRow(new Object[]{
                            k.getId(),
                            k.getNaslov(),
                            k.getAutori(),
                            k.getZanrovi(),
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
        JButton btnNovaKnjiga = new JButton("Nova knjiga");

        btnNovaKnjiga.addActionListener(e -> {
            otvoriDijalogNoveKnjige();
            osvjeziTablicu.run();
        });
        btnPotvrdi.addActionListener(e -> potvrdiOdabir.run());
        btnOdustani.addActionListener(e -> dijalog.dispose());

        donjiGumbi.add(btnNovaKnjiga);
        donjiGumbi.add(btnPotvrdi);
        donjiGumbi.add(btnOdustani);
        dijalog.add(donjiGumbi, BorderLayout.SOUTH);

        dijalog.setVisible(true);
    }

    private void otvoriDijalogNoveKnjige() {
        JDialog dijalog = new JDialog(this, "Unos nove knjige", true);
        dijalog.setSize(460, 560);
        dijalog.setLocationRelativeTo(this);
        dijalog.setLayout(new BorderLayout(10, 10));
        ((JPanel) dijalog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formaPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNaslov = new JTextField(20);
        JTextField txtIsbn = new JTextField(20);
        JTextField txtGodina = new JTextField(20);
        JTextField txtKolicina = new JTextField("1", 20);
        JComboBox<String> cmbJezik = new JComboBox<>(db.getNaziviJezika().toArray(new String[0]));

        DefaultListModel<String> modelAutora = new DefaultListModel<>();
        for (String imeAutora : db.getNaziviAutora()) {
            modelAutora.addElement(imeAutora);
        }

        JList<String> listaAutora = new JList<>(modelAutora);
        listaAutora.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollAutori = new JScrollPane(listaAutora);
        scrollAutori.setPreferredSize(new Dimension(200, 90));

        JButton btnNoviAutor = new JButton("+ Novi autor");
        btnNoviAutor.addActionListener(e -> {
            JTextField txtImeAutora = new JTextField();
            JTextField txtPrezimeAutora = new JTextField();
            JTextField txtDrzavaAutora = new JTextField();
            Object[] polja = {
                    "Ime autora:", txtImeAutora,
                    "Prezime autora:", txtPrezimeAutora,
                    "Država:", txtDrzavaAutora
            };

            int opcija = JOptionPane.showConfirmDialog(dijalog, polja, "Dodaj novog autora", JOptionPane.OK_CANCEL_OPTION);
            if (opcija == JOptionPane.OK_OPTION) {
                String ime = txtImeAutora.getText().trim();
                String prezime = txtPrezimeAutora.getText().trim();
                String drzava = txtDrzavaAutora.getText().trim();
                if (ime.isEmpty() || prezime.isEmpty() || drzava.isEmpty()) {
                    JOptionPane.showMessageDialog(dijalog, "Ime, prezime i država autora su obavezni!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    db.dodajAutora(ime, prezime, drzava);
                    String punoIme = ime + " " + prezime;
                    modelAutora.addElement(punoIme);
                    listaAutora.setSelectedValue(punoIme, true);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dijalog, "Greška pri dodavanju autora: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        DefaultListModel<String> modelZanrova = new DefaultListModel<>();
        for (String nazivZanra : db.getNaziviZanrova()) {
            modelZanrova.addElement(nazivZanra);
        }

        JList<String> listaZanrova = new JList<>(modelZanrova);
        listaZanrova.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollZanrovi = new JScrollPane(listaZanrova);
        scrollZanrovi.setPreferredSize(new Dimension(200, 80));

        JButton btnNoviZanr = new JButton("+ Novi žanr");
        btnNoviZanr.addActionListener(e -> {
            String naziv = JOptionPane.showInputDialog(dijalog, "Naziv novog žanra:", "Dodaj novi žanr", JOptionPane.QUESTION_MESSAGE);
            if (naziv != null) {
                naziv = naziv.trim();
                if (naziv.isEmpty()) {
                    JOptionPane.showMessageDialog(dijalog, "Naziv žanra ne može biti prazan!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    db.dodajZanr(naziv);
                    modelZanrova.addElement(naziv);
                    listaZanrova.setSelectedValue(naziv, true);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dijalog, "Greška pri dodavanju žanra: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formaPanel.add(new JLabel("Naslov:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formaPanel.add(txtNaslov, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formaPanel.add(new JLabel("ISBN:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formaPanel.add(txtIsbn, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        formaPanel.add(new JLabel("Godina izdanja:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formaPanel.add(txtGodina, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        formaPanel.add(new JLabel("Količina (kom):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formaPanel.add(txtKolicina, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        formaPanel.add(new JLabel("Jezik:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formaPanel.add(cmbJezik, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.3; gbc.anchor = GridBagConstraints.NORTHWEST;
        formaPanel.add(new JLabel("Autor(i) (Ctrl za više):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formaPanel.add(scrollAutori, gbc);

        gbc.gridx = 1; gbc.gridy = 6; gbc.anchor = GridBagConstraints.EAST; gbc.fill = GridBagConstraints.NONE;
        formaPanel.add(btnNoviAutor, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.3; gbc.anchor = GridBagConstraints.NORTHWEST; gbc.fill = GridBagConstraints.HORIZONTAL;
        formaPanel.add(new JLabel("Žanr(ovi) (Ctrl za više):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formaPanel.add(scrollZanrovi, gbc);

        gbc.gridx = 1; gbc.gridy = 8; gbc.anchor = GridBagConstraints.EAST; gbc.fill = GridBagConstraints.NONE;
        formaPanel.add(btnNoviZanr, gbc);

        dijalog.add(formaPanel, BorderLayout.CENTER);

        JPanel donjiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnSpremi = new JButton("Spremi");
        JButton btnOdustani = new JButton("Odustani");

        btnSpremi.addActionListener(e -> {
            String naslov = txtNaslov.getText().trim();
            String isbn = txtIsbn.getText().trim();
            String godinaTekst = txtGodina.getText().trim();
            String kolicinaTekst = txtKolicina.getText().trim();
            String odabraniJezik = (String) cmbJezik.getSelectedItem();
            java.util.List<String> odabraniAutori = listaAutora.getSelectedValuesList();
            java.util.List<String> odabraniZanrovi = listaZanrova.getSelectedValuesList();

            if (naslov.isEmpty() || isbn.isEmpty() || godinaTekst.isEmpty() || kolicinaTekst.isEmpty() || odabraniJezik == null) {
                JOptionPane.showMessageDialog(dijalog, "Sva polja su obavezna!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (odabraniAutori.isEmpty()) {
                JOptionPane.showMessageDialog(dijalog, "Molimo odaberite barem jednog autora!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int godina = Integer.parseInt(godinaTekst);
                int kolicina = Integer.parseInt(kolicinaTekst);

                if (kolicina < 0) {
                    JOptionPane.showMessageDialog(dijalog, "Količina ne može biti negativna!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String autoriTekst = String.join(", ", odabraniAutori);
                String zanroviTekst = String.join(", ", odabraniZanrovi);
                Knjiga novaKnjiga = new Knjiga(-1, naslov, kolicina, isbn, godina, odabraniJezik, autoriTekst, zanroviTekst);
                db.dodajKnjigu(novaKnjiga);

                JOptionPane.showMessageDialog(dijalog, "Knjiga je uspješno dodana u fond!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                dijalog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dijalog, "Godina izdanja i količina moraju biti cijeli brojevi!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dijalog, "Greška pri upisu knjige: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnOdustani.addActionListener(e -> dijalog.dispose());

        donjiPanel.add(btnOdustani);
        donjiPanel.add(btnSpremi);
        dijalog.add(donjiPanel, BorderLayout.SOUTH);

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
