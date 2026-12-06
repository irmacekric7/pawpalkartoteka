package pawpal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class GlavniProzor extends JFrame {
    private final MongoServis servis;
    private final DefaultTableModel modelTabele;
    private final JTable tabela;

    private final JTextField txtIme;
    private final JTextField txtDob;
    private final JTextField txtPasmina;
    private final JComboBox<String> cmbStatus;
    private final JComboBox<String> cmbVelicina;

    private String selektovaniId = null;

    public GlavniProzor() {
        super("PawPal Kartoteka");
        this.servis = new MongoServis();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        String[] kolone = {"ID", "Ime", "Dob", "Pasmina", "Status", "Veličina"};
        modelTabele = new DefaultTableModel(kolone, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelTabele);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                popuniPoljaIzSelektovanogReda();
            }
        });

        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel panelForme = new JPanel(new GridLayout(2, 5, 8, 8));
        panelForme.setBorder(BorderFactory.createTitledBorder("Podaci o psu"));

        txtIme = new JTextField();
        txtDob = new JTextField();
        txtPasmina = new JTextField();
        cmbStatus = new JComboBox<>(new String[]{"U skloništu", "Na liječenju", "Udomljen"});
        cmbVelicina = new JComboBox<>(new String[]{"Mali", "Srednji", "Veliki"});

        panelForme.add(new JLabel("Ime:"));
        panelForme.add(new JLabel("Dob (godine):"));
        panelForme.add(new JLabel("Pasmina:"));
        panelForme.add(new JLabel("Status:"));
        panelForme.add(new JLabel("Veličina:"));

        panelForme.add(txtIme);
        panelForme.add(txtDob);
        panelForme.add(txtPasmina);
        panelForme.add(cmbStatus);
        panelForme.add(cmbVelicina);

        JPanel panelDugmad = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnUpisi = new JButton("Upiši psa");
        JButton btnAzuriraj = new JButton("Ažuriraj");
        JButton btnObrisi = new JButton("Briši");
        JButton btnUdomi = new JButton("Udomi psa");
        JButton btnExport = new JButton("Export");
        JButton btnOcisti = new JButton("Očisti polja");

        panelDugmad.add(btnUpisi);
        panelDugmad.add(btnAzuriraj);
        panelDugmad.add(btnObrisi);
        panelDugmad.add(btnUdomi);
        panelDugmad.add(btnExport);
        panelDugmad.add(btnOcisti);

        JPanel donjiPanel = new JPanel(new BorderLayout());
        donjiPanel.add(panelForme, BorderLayout.CENTER);
        donjiPanel.add(panelDugmad, BorderLayout.SOUTH);
        add(donjiPanel, BorderLayout.SOUTH);

        btnUpisi.addActionListener(e -> upisiPsaAkcija());
        btnAzuriraj.addActionListener(e -> azurirajPsaAkcija());
        btnObrisi.addActionListener(e -> obrisiPsaAkcija());
        btnUdomi.addActionListener(e -> udomiPsaAkcija());
        btnExport.addActionListener(e -> exportAkcija());
        btnOcisti.addActionListener(e -> ocistiPolja());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                servis.zatvori();
            }
        });

        osvjeziTabelu();
    }

    private void osvjeziTabelu() {
        modelTabele.setRowCount(0);
        List<Pas> psi = servis.dohvatiSvePse();
        for (Pas p : psi) {
            modelTabele.addRow(new Object[]{
                    p.getId(),
                    p.getIme(),
                    p.getDob(),
                    p.getPasmina(),
                    p.getStatus(),
                    p.getVelicina()
            });
        }
    }

    private void popuniPoljaIzSelektovanogReda() {
        int red = tabela.getSelectedRow();
        if (red == -1) {
            return;
        }
        selektovaniId = modelTabele.getValueAt(red, 0).toString();
        txtIme.setText(modelTabele.getValueAt(red, 1).toString());
        txtDob.setText(modelTabele.getValueAt(red, 2).toString());
        txtPasmina.setText(modelTabele.getValueAt(red, 3).toString());
        cmbStatus.setSelectedItem(modelTabele.getValueAt(red, 4).toString());
        cmbVelicina.setSelectedItem(modelTabele.getValueAt(red, 5).toString());
    }

    private Pas procitajIzForme(String id) {
        String ime = txtIme.getText().trim();
        String pasmina = txtPasmina.getText().trim();
        if (ime.isEmpty() || pasmina.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Unesi ime i pasminu psa.", "Greška", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int dob;
        try {
            dob = Integer.parseInt(txtDob.getText().trim());
            if (dob < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Dob mora biti pozitivan cijeli broj.", "Greška", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String status = cmbStatus.getSelectedItem().toString();
        String velicina = cmbVelicina.getSelectedItem().toString();
        return new Pas(id, ime, dob, pasmina, status, velicina);
    }

    private void upisiPsaAkcija() {
        Pas novi = procitajIzForme(null);
        if (novi == null) {
            return;
        }
        servis.upisiPsa(novi);
        osvjeziTabelu();
        ocistiPolja();
    }

    private void azurirajPsaAkcija() {
        if (selektovaniId == null) {
            JOptionPane.showMessageDialog(this, "Prvo izaberi psa iz tabele.", "Obavještenje", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Pas izmijenjen = procitajIzForme(selektovaniId);
        if (izmijenjen == null) {
            return;
        }
        servis.azurirajPsa(izmijenjen);
        osvjeziTabelu();
        ocistiPolja();
    }

    private void obrisiPsaAkcija() {
        if (selektovaniId == null) {
            JOptionPane.showMessageDialog(this, "Prvo izaberi psa iz tabele.", "Obavještenje", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int potvrda = JOptionPane.showConfirmDialog(
                this,
                "Jeste li sigurni da želite izbrisati ovaj karton?",
                "Potvrda brisanja",
                JOptionPane.YES_NO_OPTION
        );
        if (potvrda != JOptionPane.YES_OPTION) {
            return;
        }
        servis.obrisiPsa(selektovaniId);
        osvjeziTabelu();
        ocistiPolja();
    }

    private void udomiPsaAkcija() {
        if (selektovaniId == null) {
            JOptionPane.showMessageDialog(this, "Prvo izaberi psa iz tabele.", "Obavještenje", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int potvrda = JOptionPane.showConfirmDialog(
                this,
                "Jeste li sigurni da želite označiti ovog psa kao udomljenog?",
                "Potvrda udomljenja",
                JOptionPane.YES_NO_OPTION
        );
        if (potvrda != JOptionPane.YES_OPTION) {
            return;
        }
        servis.udomiPsa(selektovaniId);
        osvjeziTabelu();
    }

    private void exportAkcija() {
        List<Pas> psi = servis.dohvatiSvePse();
        int ukupno = psi.size();
        long uSklonistu = psi.stream().filter(p -> "U skloništu".equalsIgnoreCase(p.getStatus())).count();
        long udomljeni = psi.stream().filter(p -> "Udomljen".equalsIgnoreCase(p.getStatus())).count();
        long naLijecenju = psi.stream().filter(p -> "Na liječenju".equalsIgnoreCase(p.getStatus())).count();

        long mali = psi.stream().filter(p -> "Mali".equalsIgnoreCase(p.getVelicina())).count();
        long srednji = psi.stream().filter(p -> "Srednji".equalsIgnoreCase(p.getVelicina())).count();
        long veliki = psi.stream().filter(p -> "Veliki".equalsIgnoreCase(p.getVelicina())).count();

        String nazivFajla = "pawpal_izvjestaj.txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(nazivFajla))) {
            pw.println("Ukupno pasa: " + ukupno);
            pw.println("U skloništu: " + uSklonistu);
            pw.println("Udomljeni: " + udomljeni);
            pw.println("Na liječenju: " + naLijecenju);
            pw.println("Po veličini:");
            pw.println("Mali: " + mali);
            pw.println("Srednji: " + srednji);
            pw.println("Veliki: " + veliki);
            pw.println("----------------------------------------");
            for (Pas p : psi) {
                pw.println(p.getIme() + " | Dob: " + p.getDob() + " | Pasmina: " + p.getPasmina()
                        + " | Status: " + p.getStatus() + " | Veličina: " + p.getVelicina());
            }
            JOptionPane.showMessageDialog(this, "Izvještaj sačuvan u: " + nazivFajla, "Export završen", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Greška pri exportu: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ocistiPolja() {
        selektovaniId = null;
        txtIme.setText("");
        txtDob.setText("");
        txtPasmina.setText("");
        cmbStatus.setSelectedIndex(0);
        cmbVelicina.setSelectedIndex(0);
        tabela.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GlavniProzor().setVisible(true));
    }
}