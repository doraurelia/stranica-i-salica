package org.example;

import org.example.model.Artikl;
import org.example.model.Clan;
import org.example.model.Narudzba;
import org.example.model.StavkaNarudzbe;
import org.example.model.Zaposlenik;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Kafic extends JFrame {
    private DatabaseConnection db;

    private ArrayList<Artikl> sviArtikli;
    private ArrayList<StavkaNarudzbe> kosarica;

    private JTextField txtPretragaArtikala;
    private JComboBox<String> cmbFilterKategorija;
    private DefaultTableModel modelPonude;
    private JTable tablicaPonude;
    private JSpinner spnKolicina;

    private DefaultTableModel modelKosarice;
    private JTable tablicaKosarice;

    private JComboBox<Clan> cmbClanovi;
    private JLabel lblDostupniBodovi;
    private JCheckBox chkIskoristiBodove;
    private JLabel lblUkupno;
    private JLabel lblPopust;
    private JLabel lblZaNaplatu;

    private DefaultTableModel modelSkladista;
    private JTable tablicaSkladista;

    public Kafic(DatabaseConnection db) {
        this.db = db;
        this.sviArtikli = new ArrayList<>();
        this.kosarica = new ArrayList<>();

        setTitle("Stranica & Šalica - Ugostiteljski objekt");
        setSize(1100, 660);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(new TrakaZaposlenikaPanel(db), BorderLayout.NORTH);

        JTabbedPane tabovi = new JTabbedPane();
        tabovi.addTab("Blagajna / Nova narudžba", kreirajPanelBlagajne());
        tabovi.addTab("Ponuda i zalihe", kreirajPanelArtikala());
        add(tabovi, BorderLayout.CENTER);

        JPanel donjiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnZatvori = new JButton("Natrag na početnu");
        btnZatvori.addActionListener(e -> dispose());
        donjiPanel.add(btnZatvori);
        add(donjiPanel, BorderLayout.SOUTH);

        osvjeziSvePodatke();
    }

    private JPanel kreirajPanelBlagajne() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel lijeviPanel = new JPanel(new BorderLayout(8, 8));
        lijeviPanel.setBorder(BorderFactory.createTitledBorder("Ponuda artikala"));

        JPanel filterPanel = new JPanel(new BorderLayout(8, 0));
        txtPretragaArtikala = new JTextField();
        txtPretragaArtikala.putClientProperty("JTextField.placeholderText", "Pretraži artikl po nazivu...");
        txtPretragaArtikala.putClientProperty("JTextField.showClearButton", true);

        String[] kategorijeOpcije = {"Sve kategorije", "Kava", "Sok", "Čaj", "Hrana", "Ostalo"};
        cmbFilterKategorija = new JComboBox<>(kategorijeOpcije);

        txtPretragaArtikala.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { osvjeziTablicuPonude(); }
            @Override
            public void removeUpdate(DocumentEvent e) { osvjeziTablicuPonude(); }
            @Override
            public void changedUpdate(DocumentEvent e) { osvjeziTablicuPonude(); }
        });
        cmbFilterKategorija.addActionListener(e -> osvjeziTablicuPonude());

        filterPanel.add(txtPretragaArtikala, BorderLayout.CENTER);
        filterPanel.add(cmbFilterKategorija, BorderLayout.EAST);
        lijeviPanel.add(filterPanel, BorderLayout.NORTH);

        String[] stupciPonude = {"ID", "Naziv", "Kategorija", "Cijena (€)", "Na stanju"};
        modelPonude = new DefaultTableModel(stupciPonude, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablicaPonude = new JTable(modelPonude);
        tablicaPonude.setRowHeight(25);
        tablicaPonude.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablicaPonude.removeColumn(tablicaPonude.getColumnModel().getColumn(0));

        tablicaPonude.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    dodajUKosaricu();
                }
            }
        });
        lijeviPanel.add(new JScrollPane(tablicaPonude), BorderLayout.CENTER);

        JPanel dodajUKosaricuPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        dodajUKosaricuPanel.add(new JLabel("Količina:"));
        spnKolicina = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        JButton btnDodajUKosaricu = new JButton("Dodaj u narudžbu");
        btnDodajUKosaricu.addActionListener(e -> dodajUKosaricu());

        dodajUKosaricuPanel.add(spnKolicina);
        dodajUKosaricuPanel.add(btnDodajUKosaricu);
        lijeviPanel.add(dodajUKosaricuPanel, BorderLayout.SOUTH);

        JPanel desniPanel = new JPanel(new BorderLayout(8, 8));
        desniPanel.setBorder(BorderFactory.createTitledBorder("Trenutna narudžba i naplata"));

        JPanel clanPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        JPanel redClan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        cmbClanovi = new JComboBox<>();
        cmbClanovi.setPreferredSize(new Dimension(280, 28));
        cmbClanovi.addActionListener(e -> azurirajPrikazClanaIIznosa());
        redClan.add(new JLabel("Član:"));
        redClan.add(cmbClanovi);

        JPanel redBodovi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        lblDostupniBodovi = new JLabel("Dostupno bodova: 0 (0.00 €)");
        redBodovi.add(lblDostupniBodovi);

        chkIskoristiBodove = new JCheckBox("Iskoristi bodove vjernosti za popust");
        chkIskoristiBodove.setEnabled(false);
        chkIskoristiBodove.addActionListener(e -> azurirajIzracunNaplate());

        clanPanel.add(redClan);
        clanPanel.add(redBodovi);
        clanPanel.add(chkIskoristiBodove);
        desniPanel.add(clanPanel, BorderLayout.NORTH);

        String[] stupciKosarice = {"Artikl", "Količina", "Jed. cijena (€)", "Ukupno (€)"};
        modelKosarice = new DefaultTableModel(stupciKosarice, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablicaKosarice = new JTable(modelKosarice);
        tablicaKosarice.setRowHeight(25);
        desniPanel.add(new JScrollPane(tablicaKosarice), BorderLayout.CENTER);

        JPanel obracunIAkcijePanel = new JPanel(new BorderLayout(8, 8));

        JPanel urediKosaricuPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnUkloniStavku = new JButton("Ukloni stavku");
        JButton btnIsprazniKosaricu = new JButton("Isprazni sve");
        btnUkloniStavku.addActionListener(e -> ukloniStavkuIzKosarice());
        btnIsprazniKosaricu.addActionListener(e -> isprazniKosaricu());
        urediKosaricuPanel.add(btnUkloniStavku);
        urediKosaricuPanel.add(btnIsprazniKosaricu);
        obracunIAkcijePanel.add(urediKosaricuPanel, BorderLayout.NORTH);

        JPanel iznosiPanel = new JPanel(new GridLayout(3, 1, 2, 2));
        iznosiPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        lblUkupno = new JLabel("Ukupno: 0.00 €");
        lblPopust = new JLabel("Popust (bodovi): 0.00 €");
        lblZaNaplatu = new JLabel("ZA NAPLATU: 0.00 €");
        lblZaNaplatu.setFont(lblZaNaplatu.getFont().deriveFont(Font.BOLD, 15f));

        iznosiPanel.add(lblUkupno);
        iznosiPanel.add(lblPopust);
        iznosiPanel.add(lblZaNaplatu);
        obracunIAkcijePanel.add(iznosiPanel, BorderLayout.CENTER);

        JButton btnIzvrsiNarudzbu = new JButton("Izvrši narudžbu i izdaj račun");
        btnIzvrsiNarudzbu.setFont(btnIzvrsiNarudzbu.getFont().deriveFont(Font.BOLD, 13f));
        btnIzvrsiNarudzbu.addActionListener(e -> izvršiNarudzbuIIzdajRacun());
        obracunIAkcijePanel.add(btnIzvrsiNarudzbu, BorderLayout.SOUTH);

        desniPanel.add(obracunIAkcijePanel, BorderLayout.SOUTH);

        panel.add(lijeviPanel);
        panel.add(desniPanel);
        return panel;
    }

    private JPanel kreirajPanelArtikala() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] stupci = {"ID", "Naziv artikla", "Kategorija", "Cijena (€)", "Količina na stanju"};
        modelSkladista = new DefaultTableModel(stupci, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablicaSkladista = new JTable(modelSkladista);
        tablicaSkladista.setRowHeight(25);
        tablicaSkladista.removeColumn(tablicaSkladista.getColumnModel().getColumn(0));
        panel.add(new JScrollPane(tablicaSkladista), BorderLayout.CENTER);

        JPanel akcijePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnDopuniZalihu = new JButton("Dopuni zalihu (+)");
        JButton btnNoviArtikl = new JButton("Dodaj novi artikl");

        btnDopuniZalihu.addActionListener(e -> otvoriDijalogDopuneZalihe());
        btnNoviArtikl.addActionListener(e -> otvoriDijalogNovogArtikla());

        akcijePanel.add(btnDopuniZalihu);
        akcijePanel.add(btnNoviArtikl);
        panel.add(akcijePanel, BorderLayout.SOUTH);

        return panel;
    }

    private void osvjeziSvePodatke() {
        sviArtikli = db.getArtikli();
        osvjeziTablicuPonude();
        osvjeziTablicuSkladista();
        osvjeziComboClanova();
        azurirajIzracunNaplate();
    }

    private void osvjeziComboClanova() {
        cmbClanovi.removeAllItems();
        cmbClanovi.addItem(new Clan(-1, "Gost (bez članske iskaznice)"));
        for (Clan c : db.getClanovi()) {
            cmbClanovi.addItem(c);
        }
    }

    private void osvjeziTablicuPonude() {
        modelPonude.setRowCount(0);
        String pojam = txtPretragaArtikala.getText().trim().toLowerCase();
        String odabranaKat = (String) cmbFilterKategorija.getSelectedItem();

        for (Artikl a : sviArtikli) {
            boolean odgovaraNaziv = pojam.isEmpty() || a.getNaziv().toLowerCase().contains(pojam);
            boolean odgovaraKat = odabranaKat == null
                    || odabranaKat.equals("Sve kategorije")
                    || a.getNazivKategorije().equals(odabranaKat);

            if (odgovaraNaziv && odgovaraKat) {
                modelPonude.addRow(new Object[]{
                        a.getId(),
                        a.getNaziv(),
                        a.getNazivKategorije(),
                        a.getCijena(),
                        a.getKolicinaNaStanju() + " kom"
                });
            }
        }
    }

    private void osvjeziTablicuSkladista() {
        modelSkladista.setRowCount(0);
        for (Artikl a : sviArtikli) {
            modelSkladista.addRow(new Object[]{
                    a.getId(),
                    a.getNaziv(),
                    a.getNazivKategorije(),
                    a.getCijena(),
                    a.getKolicinaNaStanju()
            });
        }
    }

    private void dodajUKosaricu() {
        int odabraniRed = tablicaPonude.getSelectedRow();
        if (odabraniRed == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite artikl iz ponude!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int artiklId = (int) modelPonude.getValueAt(odabraniRed, 0);
        int trazenaKolicina = (int) spnKolicina.getValue();

        Artikl odabraniArtikl = null;
        for (Artikl a : sviArtikli) {
            if (a.getId() == artiklId) {
                odabraniArtikl = a;
                break;
            }
        }
        if (odabraniArtikl == null) {
            return;
        }

        int vecUKosarici = 0;
        StavkaNarudzbe postojecaStavka = null;
        for (StavkaNarudzbe s : kosarica) {
            if (s.getArtikl().getId() == artiklId) {
                vecUKosarici = s.getKolicina();
                postojecaStavka = s;
                break;
            }
        }

        if (vecUKosarici + trazenaKolicina > odabraniArtikl.getKolicinaNaStanju()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nedovoljna zaliha za artikl \"" + odabraniArtikl.getNaziv() + "\" (na stanju: " + odabraniArtikl.getKolicinaNaStanju() + ").",
                    "Upozorenje",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (postojecaStavka != null) {
            postojecaStavka.setKolicina(vecUKosarici + trazenaKolicina);
        } else {
            kosarica.add(new StavkaNarudzbe(odabraniArtikl, trazenaKolicina));
        }

        spnKolicina.setValue(1);
        osvjeziTablicuKosarice();
    }

    private void ukloniStavkuIzKosarice() {
        int odabraniRed = tablicaKosarice.getSelectedRow();
        if (odabraniRed == -1) {
            JOptionPane.showMessageDialog(this, "Odaberite stavku iz narudžbe koju želite ukloniti!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kosarica.remove(odabraniRed);
        osvjeziTablicuKosarice();
    }

    private void isprazniKosaricu() {
        kosarica.clear();
        osvjeziTablicuKosarice();
    }

    private void osvjeziTablicuKosarice() {
        modelKosarice.setRowCount(0);
        for (StavkaNarudzbe s : kosarica) {
            modelKosarice.addRow(new Object[]{
                    s.getArtikl().getNaziv(),
                    s.getKolicina(),
                    s.getArtikl().getCijena(),
                    s.getUkupnaCijena()
            });
        }
        azurirajIzracunNaplate();
    }

    private void azurirajPrikazClanaIIznosa() {
        Clan odabraniClan = (Clan) cmbClanovi.getSelectedItem();
        if (odabraniClan == null || odabraniClan.getIskaznicaId() == -1) {
            lblDostupniBodovi.setText("Dostupno bodova: 0 (0.00 €)");
            chkIskoristiBodove.setSelected(false);
            chkIskoristiBodove.setEnabled(false);
        } else {
            int bodovi = odabraniClan.getBodoviVjernosti();
            BigDecimal vrijednostBodova = BigDecimal.valueOf(bodovi)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            lblDostupniBodovi.setText("Dostupno bodova: " + bodovi + " (" + vrijednostBodova + " €)");
            chkIskoristiBodove.setEnabled(bodovi > 0);
            if (bodovi <= 0) {
                chkIskoristiBodove.setSelected(false);
            }
        }
        azurirajIzracunNaplate();
    }

    private BigDecimal izracunajUkupnoKosarice() {
        BigDecimal ukupno = BigDecimal.ZERO;
        for (StavkaNarudzbe s : kosarica) {
            ukupno = ukupno.add(s.getUkupnaCijena());
        }
        return ukupno.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal izracunajPopust() {
        Clan odabraniClan = (Clan) cmbClanovi.getSelectedItem();
        if (!chkIskoristiBodove.isSelected() || odabraniClan == null || odabraniClan.getIskaznicaId() == -1) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal ukupno = izracunajUkupnoKosarice();
        BigDecimal maxPopustOdBodova = BigDecimal.valueOf(odabraniClan.getBodoviVjernosti())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        if (maxPopustOdBodova.compareTo(ukupno) > 0) {
            return ukupno;
        }
        return maxPopustOdBodova;
    }

    private void azurirajIzracunNaplate() {
        BigDecimal ukupno = izracunajUkupnoKosarice();
        BigDecimal popust = izracunajPopust();
        BigDecimal zaNaplatu = ukupno.subtract(popust);

        lblUkupno.setText("Ukupno: " + ukupno + " €");
        lblPopust.setText("Popust (bodovi): -" + popust + " €");
        lblZaNaplatu.setText("ZA NAPLATU: " + zaNaplatu + " €");
    }

    private void izvršiNarudzbuIIzdajRacun() {
        Zaposlenik trenutniZaposlenik = AktivniZaposlenik.getTrenutniZaposlenik();
        if (trenutniZaposlenik == null) {
            JOptionPane.showMessageDialog(this, "Nije prijavljen aktivni zaposlenik u smjeni!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (kosarica.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Narudžba je prazna! Dodajte barem jedan artikl.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Clan odabraniClan = (Clan) cmbClanovi.getSelectedItem();
        Clan clanZaNarudzbu = (odabraniClan != null && odabraniClan.getIskaznicaId() > 0) ? odabraniClan : null;

        BigDecimal ukupno = izracunajUkupnoKosarice();
        BigDecimal popust = izracunajPopust();
        LocalDateTime sada = LocalDateTime.now();

        Narudzba novaNarudzba = new Narudzba(
                -1,
                clanZaNarudzbu,
                trenutniZaposlenik,
                sada,
                ukupno,
                popust,
                new ArrayList<>(kosarica)
        );

        try {
            db.izvrsiNarudzbu(novaNarudzba);
            prikaziRacunDijalog(novaNarudzba);

            kosarica.clear();
            osvjeziTablicuKosarice();
            chkIskoristiBodove.setSelected(false);
            osvjeziSvePodatke();
        } catch (SQLException ex) {
            String poruka = ex.getMessage();
            if (poruka != null && poruka.contains("ERROR:")) {
                poruka = poruka.substring(poruka.indexOf("ERROR:") + 6).trim();
                if (poruka.contains("\n")) {
                    poruka = poruka.substring(0, poruka.indexOf("\n")).trim();
                }
            }
            JOptionPane.showMessageDialog(this, poruka, "Greška pri izvršavanju narudžbe", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prikaziRacunDijalog(Narudzba narudzba) {
        JDialog dijalog = new JDialog(this, "Račun #" + narudzba.getId(), true);
        dijalog.setSize(420, 480);
        dijalog.setLocationRelativeTo(this);
        dijalog.setLayout(new BorderLayout(10, 10));
        ((JPanel) dijalog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("           STRANICA & ŠALICA            \n");
        sb.append("         Ugostiteljski objekt           \n");
        sb.append("========================================\n");
        sb.append("Račun br.:   #").append(narudzba.getId()).append("\n");
        sb.append("Datum/vrij.: ").append(narudzba.getVrijeme().format(fmt)).append("\n");
        sb.append("Blagajnik:   ").append(narudzba.getZaposlenik().getIme())
                .append(" ").append(narudzba.getZaposlenik().getPrezime()).append("\n");
        if (narudzba.getClan() != null) {
            sb.append("Član:        ").append(narudzba.getClan().getIme())
                    .append(" ").append(narudzba.getClan().getPrezime())
                    .append(" (#").append(narudzba.getClan().getIskaznicaId()).append(")\n");
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-20s %4s %12s\n", "Artikl", "Kol.", "Iznos (€)"));
        sb.append("----------------------------------------\n");

        for (StavkaNarudzbe s : narudzba.getStavke()) {
            String naziv = s.getArtikl().getNaziv();
            if (naziv.length() > 20) {
                naziv = naziv.substring(0, 17) + "...";
            }
            sb.append(String.format("%-20s %4d %12.2f\n", naziv, s.getKolicina(), s.getUkupnaCijena()));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("%-25s %12.2f €\n", "UKUPNO:", narudzba.getIznos()));
        if (narudzba.getPopust().compareTo(BigDecimal.ZERO) > 0) {
            int utroseniBodovi = narudzba.getPopust().multiply(BigDecimal.valueOf(100)).intValue();
            sb.append(String.format("%-25s -%11.2f €\n", "POPUST (" + utroseniBodovi + " bod.):", narudzba.getPopust()));
        }
        sb.append(String.format("%-25s %12.2f €\n", "ZA NAPLATU:", narudzba.getIznosZaNaplatu()));
        sb.append("========================================\n");
        sb.append("       Hvala na posjeti i čitanju!      \n");

        JTextArea txtRacun = new JTextArea(sb.toString());
        txtRacun.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtRacun.setEditable(false);
        dijalog.add(new JScrollPane(txtRacun), BorderLayout.CENTER);

        JButton btnZatvori = new JButton("Zatvori račun");
        btnZatvori.addActionListener(e -> dijalog.dispose());
        JPanel donji = new JPanel(new FlowLayout(FlowLayout.CENTER));
        donji.add(btnZatvori);
        dijalog.add(donji, BorderLayout.SOUTH);

        dijalog.setVisible(true);
    }

    private void otvoriDijalogNovogArtikla() {
        JDialog dijalog = new JDialog(this, "Dodavanje novog artikla", true);
        dijalog.setSize(390, 270);
        dijalog.setLocationRelativeTo(this);
        dijalog.setLayout(new GridLayout(5, 2, 10, 10));
        ((JPanel) dijalog.getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField txtNaziv = new JTextField();
        String[] kategorije = {"k - Kava", "s - Sok", "c - Čaj", "h - Hrana", "o - Ostalo"};
        JComboBox<String> cmbKategorija = new JComboBox<>(kategorije);
        JTextField txtCijena = new JTextField();
        JTextField txtKolicina = new JTextField("10");

        dijalog.add(new JLabel("Naziv artikla:"));
        dijalog.add(txtNaziv);
        dijalog.add(new JLabel("Kategorija:"));
        dijalog.add(cmbKategorija);
        dijalog.add(new JLabel("Cijena (€):"));
        dijalog.add(txtCijena);
        dijalog.add(new JLabel("Početna količina:"));
        dijalog.add(txtKolicina);

        JButton btnSpremi = new JButton("Spremi");
        JButton btnOdustani = new JButton("Odustani");

        btnSpremi.addActionListener(e -> {
            String naziv = txtNaziv.getText().trim();
            String cijenaStr = txtCijena.getText().trim().replace(',', '.');
            String kolicinaStr = txtKolicina.getText().trim();
            String odabranaKat = (String) cmbKategorija.getSelectedItem();

            if (naziv.isEmpty() || cijenaStr.isEmpty() || kolicinaStr.isEmpty() || odabranaKat == null) {
                JOptionPane.showMessageDialog(dijalog, "Sva polja su obavezna!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                BigDecimal cijena = new BigDecimal(cijenaStr).setScale(2, RoundingMode.HALF_UP);
                int kolicina = Integer.parseInt(kolicinaStr);
                char kategorija = odabranaKat.charAt(0);

                if (cijena.compareTo(BigDecimal.ZERO) <= 0 || kolicina < 0) {
                    JOptionPane.showMessageDialog(dijalog, "Cijena mora biti veća od 0, a količina ne smije biti negativna!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Artikl noviArtikl = new Artikl(-1, naziv, kolicina, kategorija, cijena);
                db.dodajArtikl(noviArtikl);

                JOptionPane.showMessageDialog(dijalog, "Artikl je uspješno dodan u ponudu!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                osvjeziSvePodatke();
                dijalog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dijalog, "Unesite ispravan broj za cijenu i količinu!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dijalog, "Greška pri spremanju artikla: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnOdustani.addActionListener(e -> dijalog.dispose());

        dijalog.add(btnOdustani);
        dijalog.add(btnSpremi);
        dijalog.setVisible(true);
    }

    private void otvoriDijalogDopuneZalihe() {
        int odabraniRed = tablicaSkladista.getSelectedRow();
        if (odabraniRed == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite artikl iz tablice!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int artiklId = (int) modelSkladista.getValueAt(odabraniRed, 0);
        String nazivArtikla = (String) modelSkladista.getValueAt(odabraniRed, 1);

        String unos = JOptionPane.showInputDialog(
                this,
                "Unesite dodatnu količinu za artikl \"" + nazivArtikla + "\":",
                "Dopuna zalihe",
                JOptionPane.QUESTION_MESSAGE
        );

        if (unos != null && !unos.trim().isEmpty()) {
            try {
                int dodatak = Integer.parseInt(unos.trim());
                if (dodatak <= 0) {
                    JOptionPane.showMessageDialog(this, "Količina za dopunu mora biti veća od 0!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                db.dopuniZalihuArtikla(artiklId, dodatak);
                JOptionPane.showMessageDialog(this, "Zaliha je uspješno ažurirana!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                osvjeziSvePodatke();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Molimo unesite cijeli broj!", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Greška pri ažuriranju zalihe: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}