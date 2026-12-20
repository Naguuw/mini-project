package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import perpustakaan.dao.KoleksiDao;
import perpustakaan.model.koleksi.Buku;
import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.koleksi.Skripsi;
import perpustakaan.model.pengguna.Petugas;

public class FormKoleksi extends JFrame {
    private JTextField txtCari;
    private JButton btnCari;
    private JButton btnTampilSemua;
    private JTable tblKoleksi;
    private DefaultTableModel modelTabel;

    private JComboBox<String> cmbJenis;
    private JTextField txtKode;
    private JTextField txtNama;
    private JTextField txtStok;
    private JPanel panelKartu;
    private CardLayout kartuJenis;
    private JTextField txtIsbn;
    private JTextField txtPengarang;
    private JTextField txtPenerbit;
    private JTextField txtTahunTerbit;
    private JTextField txtEdisi;
    private JTextField txtPenulis;
    private JTextField txtTahun;
    private JTextField txtBidangIlmu;
    private JTextField txtPembimbing;

    private JButton btnTambah;
    private JButton btnSimpan;
    private JButton btnHapus;
    private JButton btnBersihkan;
    private JLabel lblPesan;

    private final Petugas petugas;
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final List<Koleksi> daftarKoleksi = new ArrayList<>();
    private int idTerpilih = 0;

    public FormKoleksi(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Data Koleksi - Perpustakaan Prodi");
        setSize(1180, 800);
        setMinimumSize(new Dimension(1060, 720));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        muatData("");
        siapkanDataBaru();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0xF4F6F8));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(0x1F3A5F));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JLabel lblJudul = new JLabel("Data Koleksi");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblPetugas = new JLabel("Petugas: " + petugas.getNama());
        lblPetugas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPetugas.setForeground(new Color(0xD6DCE4));

        panelHeader.add(lblJudul, BorderLayout.WEST);
        panelHeader.add(lblPetugas, BorderLayout.EAST);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelIsi = new JPanel(new BorderLayout(0, 12));
        panelIsi.setBackground(new Color(0xF4F6F8));
        panelIsi.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        panelIsi.add(buatPanelCari(), BorderLayout.NORTH);
        panelIsi.add(buatPanelTabel(), BorderLayout.CENTER);
        panelIsi.add(buatPanelForm(), BorderLayout.SOUTH);
        add(panelIsi, BorderLayout.CENTER);

        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        txtCari.addActionListener(e -> muatData(txtCari.getText()));
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            muatData("");
        });
        cmbJenis.addActionListener(e -> tampilkanJenis());
        btnTambah.addActionListener(e -> {
            siapkanDataBaru();
            aturPesan("Isi data koleksi baru, lalu klik Simpan.", false);
        });
        btnSimpan.addActionListener(e -> simpanKoleksi());
        btnHapus.addActionListener(e -> hapusKoleksi());
        btnBersihkan.addActionListener(e -> {
            siapkanDataBaru();
            aturPesan("Form dikosongkan.", false);
        });
        tblKoleksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        getRootPane().setDefaultButton(btnSimpan);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JPanel buatPanelCari() {
        JPanel panelCari = new JPanel(new BorderLayout(8, 0));
        panelCari.setBackground(Color.WHITE);
        panelCari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JPanel panelKataKunci = new JPanel(new BorderLayout(0, 4));
        panelKataKunci.setOpaque(false);

        JLabel lblCari = new JLabel("Cari kode atau nama koleksi");
        lblCari.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCari.setForeground(new Color(0x4B5563));

        txtCari = buatField();
        panelKataKunci.add(lblCari, BorderLayout.NORTH);
        panelKataKunci.add(txtCari, BorderLayout.CENTER);

        JPanel panelTombolCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombolCari.setOpaque(false);
        panelTombolCari.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        btnCari = buatTombol("Cari", new Color(0x1F3A5F));
        btnTampilSemua = buatTombol("Tampilkan Semua", new Color(0x4B5563));
        panelTombolCari.add(btnCari);
        panelTombolCari.add(btnTampilSemua);

        panelCari.add(panelKataKunci, BorderLayout.CENTER);
        panelCari.add(panelTombolCari, BorderLayout.EAST);
        return panelCari;
    }

    private JScrollPane buatPanelTabel() {
        modelTabel = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Jenis", "Nama", "Stok", "Pengarang / Penulis",
                        "Penerbit / Bidang Ilmu", "Tahun", "Denda / Hari", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKoleksi = new JTable(modelTabel);
        tblKoleksi.setRowHeight(28);
        tblKoleksi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tblKoleksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKoleksi.setGridColor(new Color(0xD6DCE4));
        tblKoleksi.setShowGrid(true);
        tblKoleksi.setFillsViewportHeight(true);
        tblKoleksi.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblKoleksi.getTableHeader().setReorderingAllowed(false);
        tblKoleksi.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tblKoleksi.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblKoleksi.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component komponen = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                komponen.setBackground(new Color(0x1F3A5F));
                komponen.setForeground(Color.WHITE);
                komponen.setFont(new Font("SansSerif", Font.BOLD, 12));
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return komponen;
            }
        });
        tblKoleksi.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component komponen = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    komponen.setBackground(new Color(0xD8E2EE));
                    komponen.setForeground(new Color(0x1B2430));
                } else {
                    komponen.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF4F6F8));
                    komponen.setForeground(new Color(0x1B2430));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return komponen;
            }
        });

        tblKoleksi.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblKoleksi.getColumnModel().getColumn(1).setPreferredWidth(80);
        tblKoleksi.getColumnModel().getColumn(2).setPreferredWidth(75);
        tblKoleksi.getColumnModel().getColumn(3).setPreferredWidth(190);
        tblKoleksi.getColumnModel().getColumn(4).setPreferredWidth(50);
        tblKoleksi.getColumnModel().getColumn(5).setPreferredWidth(140);
        tblKoleksi.getColumnModel().getColumn(6).setPreferredWidth(150);
        tblKoleksi.getColumnModel().getColumn(7).setPreferredWidth(60);
        tblKoleksi.getColumnModel().getColumn(8).setPreferredWidth(90);
        tblKoleksi.getColumnModel().getColumn(9).setPreferredWidth(190);

        JScrollPane scrollPane = new JScrollPane(tblKoleksi);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xD6DCE4)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    private JPanel buatPanelForm() {
        JPanel panelForm = new JPanel(new BorderLayout(0, 10));
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel lblForm = new JLabel("Form Koleksi");
        lblForm.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblForm.setForeground(new Color(0x1F3A5F));
        panelForm.add(lblForm, BorderLayout.NORTH);

        JPanel panelIsian = new JPanel(new GridBagLayout());
        panelIsian.setOpaque(false);

        cmbJenis = new JComboBox<>(new String[]{"Buku", "Skripsi"});
        cmbJenis.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbJenis.setBackground(Color.WHITE);
        txtKode = buatField();
        txtNama = buatField();
        txtStok = buatField();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 6, 8, 6);

        gbc.gridx = 0;
        gbc.weightx = 0.16;
        panelIsian.add(buatGrup("Jenis Koleksi", cmbJenis), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.22;
        panelIsian.add(buatGrup("Kode", txtKode), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.50;
        panelIsian.add(buatGrup("Nama", txtNama), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.12;
        panelIsian.add(buatGrup("Stok", txtStok), gbc);

        kartuJenis = new CardLayout();
        panelKartu = new JPanel(kartuJenis);
        panelKartu.setOpaque(false);

        JPanel panelBuku = new JPanel(new GridBagLayout());
        panelBuku.setOpaque(false);
        txtIsbn = buatField();
        txtPengarang = buatField();
        txtPenerbit = buatField();
        txtTahunTerbit = buatField();
        txtEdisi = buatField();
        tambahField(panelBuku, "ISBN", txtIsbn, 0, 0.25);
        tambahField(panelBuku, "Pengarang", txtPengarang, 1, 0.22);
        tambahField(panelBuku, "Penerbit", txtPenerbit, 2, 0.22);
        tambahField(panelBuku, "Tahun Terbit", txtTahunTerbit, 3, 0.15);
        tambahField(panelBuku, "Edisi", txtEdisi, 4, 0.16);

        JPanel panelSkripsi = new JPanel(new GridBagLayout());
        panelSkripsi.setOpaque(false);
        txtPenulis = buatField();
        txtTahun = buatField();
        txtBidangIlmu = buatField();
        txtPembimbing = buatField();
        tambahField(panelSkripsi, "Penulis", txtPenulis, 0, 0.28);
        tambahField(panelSkripsi, "Tahun", txtTahun, 1, 0.14);
        tambahField(panelSkripsi, "Bidang Ilmu", txtBidangIlmu, 2, 0.28);
        tambahField(panelSkripsi, "Pembimbing", txtPembimbing, 3, 0.30);

        panelKartu.add(panelBuku, "Buku");
        panelKartu.add(panelSkripsi, "Skripsi");

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 6, 0, 6);
        panelIsian.add(panelKartu, gbc);

        panelForm.add(panelIsian, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(10, 0));
        panelBawah.setOpaque(false);

        lblPesan = new JLabel(" ");
        lblPesan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPesan.setForeground(new Color(0x1F3A5F));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setOpaque(false);
        btnBersihkan = buatTombol("Bersihkan", new Color(0x4B5563));
        btnHapus = buatTombol("Hapus", new Color(0xB91C1C));
        btnTambah = buatTombol("Tambah", new Color(0x1F3A5F));
        btnSimpan = buatTombol("Simpan", new Color(0xB45309));
        panelTombol.add(btnBersihkan);
        panelTombol.add(btnHapus);
        panelTombol.add(btnTambah);
        panelTombol.add(btnSimpan);

        panelBawah.add(lblPesan, BorderLayout.CENTER);
        panelBawah.add(panelTombol, BorderLayout.EAST);
        panelForm.add(panelBawah, BorderLayout.SOUTH);
        return panelForm;
    }

    private void tambahField(JPanel panel, String label, JTextField field, int kolom, double bobot) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = kolom;
        gbc.gridy = 0;
        gbc.weightx = bobot;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 6, 0, 6);
        panel.add(buatGrup(label, field), gbc);
    }

    private JPanel buatGrup(String label, JComponent komponen) {
        JPanel grup = new JPanel(new BorderLayout(0, 4));
        grup.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(new Color(0x4B5563));

        grup.add(lbl, BorderLayout.NORTH);
        grup.add(komponen, BorderLayout.CENTER);
        return grup;
    }

    private JTextField buatField() {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return field;
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton tombol = new JButton(teks);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 12));
        tombol.setBackground(warna);
        tombol.setForeground(Color.WHITE);
        tombol.setFocusPainted(false);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return tombol;
    }

    private void muatData(String kataKunci) {
        try {
            daftarKoleksi.clear();
            if (kataKunci == null || kataKunci.trim().isEmpty()) {
                daftarKoleksi.addAll(koleksiDao.cariSemua());
            } else {
                daftarKoleksi.addAll(koleksiDao.cari(kataKunci.trim()));
            }

            modelTabel.setRowCount(0);
            for (Koleksi koleksi : daftarKoleksi) {
                String pengarangAtauPenulis = "";
                String penerbitAtauBidang = "";
                String tahun = "";
                String keterangan = "";

                if (koleksi instanceof Buku) {
                    Buku buku = (Buku) koleksi;
                    pengarangAtauPenulis = buku.getPengarang();
                    penerbitAtauBidang = buku.getPenerbit();
                    tahun = String.valueOf(buku.getTahunTerbit());
                    keterangan = "Edisi " + buku.getEdisi() + " | ISBN " + buku.getIsbn();
                } else if (koleksi instanceof Skripsi) {
                    Skripsi skripsi = (Skripsi) koleksi;
                    pengarangAtauPenulis = skripsi.getPenulis();
                    penerbitAtauBidang = skripsi.getBidangIlmu();
                    tahun = String.valueOf(skripsi.getTahun());
                    keterangan = "Pembimbing: " + skripsi.getPembimbing();
                }

                modelTabel.addRow(new Object[]{
                        koleksi.getId(),
                        koleksi.getKode(),
                        koleksi.getJenis(),
                        koleksi.getNama(),
                        koleksi.getStok(),
                        pengarangAtauPenulis,
                        penerbitAtauBidang,
                        tahun,
                        rupiah(koleksi.hitungDenda(1, 1)) + "/hari",
                        keterangan
                });
            }

            if (kataKunci != null && !kataKunci.trim().isEmpty() && daftarKoleksi.isEmpty()) {
                aturPesan("Data koleksi dengan kata kunci tersebut tidak ditemukan.", false);
            } else if (daftarKoleksi.isEmpty()) {
                aturPesan("Belum ada data koleksi.", false);
            } else {
                aturPesan(daftarKoleksi.size() + " data koleksi ditampilkan.", false);
            }
        } catch (SQLException e) {
            daftarKoleksi.clear();
            modelTabel.setRowCount(0);
            aturPesan("Gagal memuat data: " + e.getMessage(), true);
        }
    }

    private void isiFormDariTabel() {
        int baris = tblKoleksi.getSelectedRow();
        if (baris < 0 || baris >= daftarKoleksi.size()) {
            return;
        }

        Koleksi koleksi = daftarKoleksi.get(baris);
        idTerpilih = koleksi.getId();
        txtKode.setText(koleksi.getKode());
        txtNama.setText(koleksi.getNama());
        txtStok.setText(String.valueOf(koleksi.getStok()));

        if (koleksi instanceof Buku) {
            Buku buku = (Buku) koleksi;
            cmbJenis.setSelectedItem("Buku");
            txtIsbn.setText(buku.getIsbn());
            txtPengarang.setText(buku.getPengarang());
            txtPenerbit.setText(buku.getPenerbit());
            txtTahunTerbit.setText(String.valueOf(buku.getTahunTerbit()));
            txtEdisi.setText(String.valueOf(buku.getEdisi()));
            txtPenulis.setText("");
            txtTahun.setText("");
            txtBidangIlmu.setText("");
            txtPembimbing.setText("");
        } else if (koleksi instanceof Skripsi) {
            Skripsi skripsi = (Skripsi) koleksi;
            cmbJenis.setSelectedItem("Skripsi");
            txtPenulis.setText(skripsi.getPenulis());
            txtTahun.setText(String.valueOf(skripsi.getTahun()));
            txtBidangIlmu.setText(skripsi.getBidangIlmu());
            txtPembimbing.setText(skripsi.getPembimbing());
            txtIsbn.setText("");
            txtPengarang.setText("");
            txtPenerbit.setText("");
            txtTahunTerbit.setText("");
            txtEdisi.setText("");
        }

        tampilkanJenis();
        aturPesan("Data koleksi dipilih untuk diubah atau dihapus.", false);
    }

    private void siapkanDataBaru() {
        idTerpilih = 0;
        tblKoleksi.clearSelection();
        cmbJenis.setSelectedIndex(0);
        txtKode.setText("");
        txtNama.setText("");
        txtStok.setText("");
        txtIsbn.setText("");
        txtPengarang.setText("");
        txtPenerbit.setText("");
        txtTahunTerbit.setText("");
        txtEdisi.setText("");
        txtPenulis.setText("");
        txtTahun.setText("");
        txtBidangIlmu.setText("");
        txtPembimbing.setText("");
        tampilkanJenis();
    }

    private void tampilkanJenis() {
        if ("Skripsi".equals(cmbJenis.getSelectedItem())) {
            kartuJenis.show(panelKartu, "Skripsi");
        } else {
            kartuJenis.show(panelKartu, "Buku");
        }
    }

    private void simpanKoleksi() {
        try {
            int stok = parseAngka(txtStok.getText(), "Stok");
            Koleksi koleksi;

            if ("Skripsi".equals(cmbJenis.getSelectedItem())) {
                int tahun = parseAngka(txtTahun.getText(), "Tahun");
                koleksi = new Skripsi(idTerpilih, txtKode.getText(), txtNama.getText(), stok,
                        txtPenulis.getText(), tahun, txtBidangIlmu.getText(), txtPembimbing.getText());
            } else {
                int tahunTerbit = parseAngka(txtTahunTerbit.getText(), "Tahun terbit");
                int edisi = parseAngka(txtEdisi.getText(), "Edisi");
                koleksi = new Buku(idTerpilih, txtKode.getText(), txtNama.getText(), stok,
                        txtIsbn.getText(), txtPengarang.getText(), txtPenerbit.getText(),
                        tahunTerbit, edisi);
            }

            if (koleksiDao.kodeSudahDipakai(koleksi.getKode(), idTerpilih)) {
                throw new IllegalArgumentException("Kode koleksi sudah dipakai.");
            }

            if (idTerpilih == 0) {
                koleksiDao.simpan(koleksi);
                muatData(txtCari.getText());
                siapkanDataBaru();
                aturPesan("Data koleksi berhasil ditambahkan.", false);
            } else {
                koleksiDao.ubah(koleksi);
                muatData(txtCari.getText());
                siapkanDataBaru();
                aturPesan("Data koleksi berhasil diperbarui.", false);
            }
        } catch (IllegalArgumentException e) {
            aturPesan(e.getMessage(), true);
        } catch (SQLException e) {
            aturPesan("Gagal menyimpan koleksi: " + e.getMessage(), true);
        }
    }

    private void hapusKoleksi() {
        if (idTerpilih == 0) {
            aturPesan("Pilih data koleksi yang akan dihapus.", true);
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus koleksi " + txtKode.getText().trim() + " - " + txtNama.getText().trim() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            koleksiDao.hapus(idTerpilih);
            muatData(txtCari.getText());
            siapkanDataBaru();
            aturPesan("Data koleksi berhasil dihapus.", false);
        } catch (SQLException e) {
            aturPesan("Gagal menghapus koleksi: " + e.getMessage(), true);
        }
    }

    private int parseAngka(String teks, String label) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka.");
        }
    }

    private String rupiah(int nominal) {
        return "Rp" + String.format("%,d", nominal).replace(',', '.');
    }

    private void aturPesan(String pesan, boolean error) {
        lblPesan.setText(pesan);
        lblPesan.setForeground(error ? new Color(0xB91C1C) : new Color(0x1F3A5F));
        lblPesan.setToolTipText(pesan);
    }
}
