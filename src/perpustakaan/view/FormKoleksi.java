package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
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
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import perpustakaan.dao.KoleksiDao;
import perpustakaan.model.koleksi.Buku;
import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.koleksi.Skripsi;
import perpustakaan.model.pengguna.Petugas;
import perpustakaan.util.FormatData;
import perpustakaan.util.KesalahanIsian;
import perpustakaan.util.ValidasiKoleksi;

public class FormKoleksi extends JFrame {
    private JTextField txtCari;
    private JButton btnCari;
    private JButton btnTampilSemua;
    private JTable tblKoleksi;
    private DefaultTableModel modelTabel;
    private CardLayout kartuTabel;
    private JPanel panelTabelIsi;
    private JLabel lblTabelKosong;

    private JLabel lblMode;
    private JLabel lblStatus;
    private JLabel lblKunci;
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
    private JLabel lblPesan;

    private final Petugas petugas;
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final List<Koleksi> daftarKoleksi = new ArrayList<>();
    private int idTerpilih = 0;
    private String snapshotAwal = "";
    private int barisTerpilih = -1;
    private boolean mengabaikanSeleksi = false;
    private boolean memuatTabel = false;
    private boolean mengisiForm = false;
    private boolean sudahMencobaSimpan = false;

    public FormKoleksi(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Data Koleksi - Perpustakaan Prodi");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        Tema.aturUkuranFrame(this, 1240, 800, 1020, 660);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                kembaliKeMenu();
            }
        });
        initComponents();
        muatData("");
        siapkanDataBaru();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.ABU_LATAR);
        add(buatHeaderAtas(), BorderLayout.NORTH);

        JPanel konten = new JPanel(new BorderLayout(0, 14));
        konten.setBackground(Tema.ABU_LATAR);
        konten.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel panelJudul = new JPanel();
        panelJudul.setOpaque(false);
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel("Data Koleksi");
        lblJudul.setFont(Tema.FONT_JUDUL_BESAR);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSubJudul = new JLabel("Kelola buku dan skripsi perpustakaan prodi.");
        lblSubJudul.setFont(Tema.FONT_ISIAN);
        lblSubJudul.setForeground(Tema.TEKS_SEKUNDER);
        lblSubJudul.setAlignmentX(LEFT_ALIGNMENT);

        panelJudul.add(lblJudul);
        panelJudul.add(Box.createVerticalStrut(4));
        panelJudul.add(lblSubJudul);
        konten.add(panelJudul, BorderLayout.NORTH);

        JPanel panelUtama = new JPanel(new BorderLayout(0, 14));
        panelUtama.setOpaque(false);
        panelUtama.add(buatPanelTabel(), BorderLayout.CENTER);
        panelUtama.add(buatPanelForm(), BorderLayout.SOUTH);
        konten.add(panelUtama, BorderLayout.CENTER);
        add(konten, BorderLayout.CENTER);

        pasangListenerIsian();
        btnCari.addActionListener(e -> cariData());
        txtCari.addActionListener(e -> cariData());
        btnTampilSemua.addActionListener(e -> tampilkanSemua());
        cmbJenis.addActionListener(e -> {
            tampilkanJenis();
            perubahanIsian();
        });
        btnTambah.addActionListener(e -> {
            boolean modeUbah = idTerpilih != 0;
            String pesan = modeUbah
                    ? "Ada perubahan data yang belum disimpan. Batalkan perubahan dan kembali ke mode tambah?"
                    : "Ada isian yang belum disimpan. Kosongkan form?";
            String judul = modeUbah ? "Konfirmasi Batal Ubah" : "Konfirmasi Kosongkan Form";
            if (!konfirmasiBuangJikaPerlu(pesan, judul)) {
                return;
            }
            siapkanDataBaru();
            aturPesan("Isi data koleksi baru, lalu klik Simpan.", false);
            txtKode.requestFocusInWindow();
        });
        btnSimpan.addActionListener(e -> simpanKoleksi());
        btnHapus.addActionListener(e -> hapusKoleksi());
        tblKoleksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !mengabaikanSeleksi && !memuatTabel) {
                tanganiPilihBaris();
            }
        });

        getRootPane().setDefaultButton(btnSimpan);
        getRootPane().registerKeyboardAction(e -> kembaliKeMenu(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JPanel buatHeaderAtas() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Tema.PUTIH);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS_LEMBUT),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)));

        JPanel panelKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        panelKiri.setOpaque(false);

        JButton btnKembali = Tema.tombolSekunder("Kembali ke Menu");
        btnKembali.addActionListener(e -> kembaliKeMenu());

        JLabel lblMerek = new JLabel("Perpustakaan Prodi");
        lblMerek.setFont(Tema.FONT_TOMBOL_KECIL);
        lblMerek.setForeground(Tema.BIRU_TUA);

        panelKiri.add(btnKembali);
        panelKiri.add(lblMerek);

        JLabel lblPetugas = new JLabel("Petugas: " + petugas.getNama());
        lblPetugas.setFont(Tema.FONT_LABEL);
        lblPetugas.setForeground(Tema.TEKS_SEKUNDER);

        header.add(panelKiri, BorderLayout.WEST);
        header.add(lblPetugas, BorderLayout.EAST);
        return header;
    }

    private JPanel buatPanelTabel() {
        JPanel panelTabel = Tema.kartuPutih(16);
        panelTabel.setLayout(new BorderLayout(0, 10));

        JPanel panelCari = new JPanel(new BorderLayout(12, 0));
        panelCari.setOpaque(false);

        JPanel panelKataKunci = new JPanel(new BorderLayout(0, 4));
        panelKataKunci.setOpaque(false);

        JLabel lblCari = new JLabel("Cari kode atau nama koleksi");
        lblCari.setFont(Tema.FONT_LABEL);
        lblCari.setForeground(Tema.TEKS_SEKUNDER);

        txtCari = Tema.buatField();
        lblCari.setLabelFor(txtCari);
        panelKataKunci.add(lblCari, BorderLayout.NORTH);
        panelKataKunci.add(txtCari, BorderLayout.CENTER);

        JPanel panelTombolCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombolCari.setOpaque(false);
        panelTombolCari.setBorder(BorderFactory.createEmptyBorder(19, 0, 0, 0));

        btnCari = Tema.tombolNavy("Cari");
        btnTampilSemua = Tema.tombolSekunder("Tampilkan Semua");
        panelTombolCari.add(btnCari);
        panelTombolCari.add(btnTampilSemua);

        panelCari.add(panelKataKunci, BorderLayout.CENTER);
        panelCari.add(panelTombolCari, BorderLayout.EAST);
        panelTabel.add(panelCari, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new Object[]{"Kode", "Jenis", "Nama", "Stok", "Pengarang / Penulis",
                        "Penerbit / Bidang Ilmu", "Tahun", "Denda / Hari", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKoleksi = new JTable(modelTabel);
        Tema.gayaTabel(tblKoleksi);
        tblKoleksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKoleksi.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblKoleksi.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblKoleksi.getColumnModel().getColumn(1).setPreferredWidth(75);
        tblKoleksi.getColumnModel().getColumn(2).setPreferredWidth(180);
        tblKoleksi.getColumnModel().getColumn(3).setPreferredWidth(55);
        tblKoleksi.getColumnModel().getColumn(4).setPreferredWidth(140);
        tblKoleksi.getColumnModel().getColumn(5).setPreferredWidth(150);
        tblKoleksi.getColumnModel().getColumn(6).setPreferredWidth(60);
        tblKoleksi.getColumnModel().getColumn(7).setPreferredWidth(95);
        tblKoleksi.getColumnModel().getColumn(8).setPreferredWidth(190);

        JScrollPane scrollPane = new JScrollPane(tblKoleksi);
        Tema.gayaScrollPane(scrollPane);

        kartuTabel = new CardLayout();
        panelTabelIsi = new JPanel(kartuTabel);
        panelTabelIsi.setOpaque(false);
        panelTabelIsi.add(scrollPane, "tabel");

        lblTabelKosong = new JLabel("", SwingConstants.CENTER);
        lblTabelKosong.setFont(Tema.FONT_ISIAN);
        lblTabelKosong.setForeground(Tema.TEKS_SEKUNDER);
        lblTabelKosong.setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel panelKosong = new JPanel(new BorderLayout());
        panelKosong.setBackground(Tema.PUTIH);
        panelKosong.setBorder(BorderFactory.createLineBorder(Tema.GARIS_LEMBUT));
        panelKosong.add(lblTabelKosong, BorderLayout.CENTER);
        panelTabelIsi.add(panelKosong, "kosong");

        panelTabel.add(panelTabelIsi, BorderLayout.CENTER);
        return panelTabel;
    }

    private JPanel buatPanelForm() {
        JPanel panelForm = Tema.kartuPutih(16);
        panelForm.setLayout(new BorderLayout(0, 12));

        JPanel panelJudulForm = new JPanel(new BorderLayout(12, 0));
        panelJudulForm.setOpaque(false);

        JLabel lblForm = new JLabel("Form Koleksi");
        lblForm.setFont(Tema.FONT_SEKSI);
        lblForm.setForeground(Tema.BIRU_TUA);

        lblMode = new JLabel("Mode: Tambah Koleksi");
        lblMode.setFont(Tema.FONT_TOMBOL_KECIL);
        lblMode.setForeground(Tema.JINGGA);
        lblMode.setBorder(new EmptyBorder(0, 8, 0, 0));

        lblStatus = new JLabel("Status: Tersimpan");
        lblStatus.setFont(Tema.FONT_TOMBOL_KECIL);
        lblStatus.setForeground(Tema.TEKS_SEKUNDER);

        JPanel panelMode = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelMode.setOpaque(false);
        panelMode.add(lblMode);
        panelMode.add(lblStatus);

        panelJudulForm.add(lblForm, BorderLayout.WEST);
        panelJudulForm.add(panelMode, BorderLayout.CENTER);
        panelJudulForm.add(Tema.buatPanelBantuan(
                "Pilih baris tabel untuk mengubah data atau isi untuk menambah koleksi baru."), BorderLayout.EAST);

        lblKunci = new JLabel("");
        lblKunci.setFont(Tema.FONT_LABEL);
        lblKunci.setForeground(Tema.JINGGA);
        lblKunci.setBorder(new EmptyBorder(4, 0, 0, 0));
        lblKunci.setVisible(false);

        JPanel panelKepalaForm = new JPanel(new BorderLayout(0, 0));
        panelKepalaForm.setOpaque(false);
        panelKepalaForm.add(panelJudulForm, BorderLayout.NORTH);
        panelKepalaForm.add(lblKunci, BorderLayout.SOUTH);
        panelForm.add(panelKepalaForm, BorderLayout.NORTH);

        JPanel panelIsian = new JPanel(new GridBagLayout());
        panelIsian.setOpaque(false);

        cmbJenis = Tema.buatComboBox("Buku", "Skripsi");
        txtKode = Tema.buatField();
        txtNama = Tema.buatField();
        txtStok = Tema.buatField();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 0.16;
        gbc.insets = new Insets(0, 0, 10, 16);
        panelIsian.add(buatGrup("Jenis Koleksi", cmbJenis), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.22;
        panelIsian.add(buatGrup("Kode", txtKode), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.50;
        panelIsian.add(buatGrup("Nama", txtNama), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.12;
        gbc.insets = new Insets(0, 0, 10, 0);
        panelIsian.add(buatGrup("Stok", txtStok), gbc);

        kartuJenis = new CardLayout();
        panelKartu = new JPanel(kartuJenis);
        panelKartu.setOpaque(false);

        JPanel panelBuku = new JPanel(new GridBagLayout());
        panelBuku.setOpaque(false);
        txtIsbn = Tema.buatField();
        txtPengarang = Tema.buatField();
        txtPenerbit = Tema.buatField();
        txtTahunTerbit = Tema.buatField();
        txtEdisi = Tema.buatField();
        tambahField(panelBuku, "ISBN", txtIsbn, 0, 0.25, false);
        tambahField(panelBuku, "Pengarang", txtPengarang, 1, 0.22, false);
        tambahField(panelBuku, "Penerbit", txtPenerbit, 2, 0.22, false);
        tambahField(panelBuku, "Tahun Terbit", txtTahunTerbit, 3, 0.15, false);
        tambahField(panelBuku, "Edisi", txtEdisi, 4, 0.16, true);

        JPanel panelSkripsi = new JPanel(new GridBagLayout());
        panelSkripsi.setOpaque(false);
        txtPenulis = Tema.buatField();
        txtTahun = Tema.buatField();
        txtBidangIlmu = Tema.buatField();
        txtPembimbing = Tema.buatField();
        tambahField(panelSkripsi, "Penulis", txtPenulis, 0, 0.28, false);
        tambahField(panelSkripsi, "Tahun", txtTahun, 1, 0.14, false);
        tambahField(panelSkripsi, "Bidang Ilmu", txtBidangIlmu, 2, 0.28, false);
        tambahField(panelSkripsi, "Pembimbing", txtPembimbing, 3, 0.30, true);

        panelKartu.add(panelBuku, "Buku");
        panelKartu.add(panelSkripsi, "Skripsi");

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelIsian.add(panelKartu, gbc);
        panelForm.add(panelIsian, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(12, 0));
        panelBawah.setOpaque(false);

        lblPesan = new JLabel(" ");
        lblPesan.setFont(Tema.FONT_LABEL);
        lblPesan.setForeground(Tema.BIRU_TUA);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setOpaque(false);
        btnHapus = Tema.tombolBahaya("Hapus");
        btnHapus.setEnabled(false);
        btnTambah = Tema.tombolSekunder("Kosongkan Form");
        btnSimpan = Tema.tombolUtama("Simpan");
        panelTombol.add(btnHapus);
        panelTombol.add(btnTambah);
        panelTombol.add(btnSimpan);

        panelBawah.add(lblPesan, BorderLayout.CENTER);
        panelBawah.add(panelTombol, BorderLayout.EAST);
        panelForm.add(panelBawah, BorderLayout.SOUTH);
        return panelForm;
    }

    private void tambahField(JPanel panel, String label, JTextField field, int kolom, double bobot, boolean terakhir) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = kolom;
        gbc.gridy = 0;
        gbc.weightx = bobot;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, terakhir ? 0 : 16);
        panel.add(buatGrup(label, field), gbc);
    }

    private JPanel buatGrup(String label, JComponent komponen) {
        return Tema.buatGrup(label, komponen, true);
    }

    private void pasangListenerIsian() {
        JTextField[] fields = {txtKode, txtNama, txtStok, txtIsbn, txtPengarang, txtPenerbit,
                txtTahunTerbit, txtEdisi, txtPenulis, txtTahun, txtBidangIlmu, txtPembimbing};
        for (JTextField field : fields) {
            field.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    perubahanIsian();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    perubahanIsian();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    perubahanIsian();
                }
            });
        }
    }

    private void perubahanIsian() {
        if (mengisiForm) {
            return;
        }
        perbaruiStatusDirty();
        if (sudahMencobaSimpan) {
            perbaruiTandaError();
        }
    }

    private void perbaruiStatusDirty() {
        if (lblStatus == null) {
            return;
        }
        if (adaPerubahan()) {
            lblStatus.setText("Status: Belum disimpan");
            lblStatus.setForeground(Tema.JINGGA);
        } else {
            lblStatus.setText("Status: Tersimpan");
            lblStatus.setForeground(Tema.TEKS_SEKUNDER);
        }
    }

    private boolean konfirmasiBuangJikaPerlu(String pesan, String judul) {
        if (!adaPerubahan()) {
            return true;
        }
        return Tema.konfirmasiBuang(this, pesan, judul);
    }

    private void cariData() {
        if (!konfirmasiBuangJikaPerlu("Ada perubahan data yang belum disimpan. Buang perubahan dan cari data?",
                "Konfirmasi Pencarian")) {
            return;
        }
        muatData(txtCari.getText());
    }

    private void tampilkanSemua() {
        if (!konfirmasiBuangJikaPerlu(
                "Ada perubahan data yang belum disimpan. Buang perubahan dan tampilkan semua data?",
                "Konfirmasi Tampilkan Semua")) {
            return;
        }
        txtCari.setText("");
        muatData("");
    }

    private void kembaliKeMenu() {
        if (!konfirmasiBuangJikaPerlu(
                "Ada perubahan data yang belum disimpan. Buang perubahan dan kembali ke menu?",
                "Konfirmasi Keluar")) {
            return;
        }
        dispose();
        new FormMenu(petugas).setVisible(true);
    }

    private boolean adaPerubahan() {
        return !snapshotForm().equals(snapshotAwal);
    }

    private String snapshotForm() {
        return String.valueOf(cmbJenis.getSelectedItem()) + "|"
                + txtKode.getText() + "|" + txtNama.getText() + "|" + txtStok.getText() + "|"
                + txtIsbn.getText() + "|" + txtPengarang.getText() + "|" + txtPenerbit.getText() + "|"
                + txtTahunTerbit.getText() + "|" + txtEdisi.getText() + "|"
                + txtPenulis.getText() + "|" + txtTahun.getText() + "|"
                + txtBidangIlmu.getText() + "|" + txtPembimbing.getText();
    }

    private void muatData(String kataKunci) {
        try {
            daftarKoleksi.clear();
            if (kataKunci == null || kataKunci.trim().isEmpty()) {
                daftarKoleksi.addAll(koleksiDao.cariSemua());
            } else {
                daftarKoleksi.addAll(koleksiDao.cari(kataKunci.trim()));
            }

            memuatTabel = true;
            try {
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
                        koleksi.getKode(),
                        koleksi.getJenis(),
                        koleksi.getNama(),
                        koleksi.getStok(),
                        pengarangAtauPenulis,
                        penerbitAtauBidang,
                        tahun,
                        FormatData.rupiah(koleksi.hitungDenda(1, 1)) + "/hari",
                        keterangan
                });
            }
            } finally {
                memuatTabel = false;
            }

            boolean adaKataKunci = kataKunci != null && !kataKunci.trim().isEmpty();
            if (daftarKoleksi.isEmpty()) {
                if (adaKataKunci) {
                    lblTabelKosong.setText("<html><center><b>Tidak ada hasil</b><br>"
                            + "Coba kata kunci lain atau klik Tampilkan Semua.</center></html>");
                    aturPesan("Data koleksi dengan kata kunci tersebut tidak ditemukan.", false);
                } else {
                    lblTabelKosong.setText("<html><center><b>Belum ada data koleksi</b><br>"
                            + "Isi form di bawah untuk menambah koleksi baru.</center></html>");
                    aturPesan("Belum ada data koleksi.", false);
                }
                kartuTabel.show(panelTabelIsi, "kosong");
            } else {
                kartuTabel.show(panelTabelIsi, "tabel");
                aturPesan(daftarKoleksi.size() + " data koleksi ditampilkan.", false);
            }
            siapkanDataBaru();
        } catch (SQLException e) {
            memuatTabel = true;
            try {
                daftarKoleksi.clear();
                modelTabel.setRowCount(0);
            } finally {
                memuatTabel = false;
            }
            kartuTabel.show(panelTabelIsi, "kosong");
            lblTabelKosong.setText("<html><center><b>Gagal memuat data</b><br>"
                    + "Periksa koneksi database lalu muat ulang.</center></html>");
            aturPesan("Gagal memuat data: " + e.getMessage(), true);
        }
    }

    private void tanganiPilihBaris() {
        int barisBaru = tblKoleksi.getSelectedRow();
        if (barisBaru < 0 || barisBaru >= daftarKoleksi.size()) {
            return;
        }
        if (barisBaru == barisTerpilih) {
            return;
        }
        if (adaPerubahan() && !Tema.konfirmasiBuang(this,
                "Ada perubahan data yang belum disimpan. Buang perubahan dan pilih data lain?",
                "Konfirmasi Pilih Data")) {
            pulihkanPilihanTabel();
            return;
        }
        isiFormDariTabel();
    }

    private void pulihkanPilihanTabel() {
        mengabaikanSeleksi = true;
        try {
            if (barisTerpilih >= 0 && barisTerpilih < tblKoleksi.getRowCount()) {
                tblKoleksi.setRowSelectionInterval(barisTerpilih, barisTerpilih);
            } else {
                tblKoleksi.clearSelection();
            }
        } finally {
            mengabaikanSeleksi = false;
        }
    }

    private void isiFormDariTabel() {
        int baris = tblKoleksi.getSelectedRow();
        if (baris < 0 || baris >= daftarKoleksi.size()) {
            return;
        }

        Koleksi koleksi = daftarKoleksi.get(baris);
        mengisiForm = true;
        try {
            idTerpilih = koleksi.getId();
            barisTerpilih = baris;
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
            snapshotAwal = snapshotForm();
            lblMode.setText("Mode: Ubah Data");
            lblMode.setForeground(Tema.BIRU_TUA);
            btnHapus.setEnabled(true);
            btnSimpan.setText("Simpan Perubahan");
            perbaruiLabelTombolTambah();
            bersihkanTandaError();
            sudahMencobaSimpan = false;
            aturPesan("Data koleksi dipilih untuk diubah atau dihapus.", false);
        } finally {
            mengisiForm = false;
        }
        aturKunciKoleksi(koleksi);
        perbaruiStatusDirty();
    }

    private void siapkanDataBaru() {
        mengisiForm = true;
        mengabaikanSeleksi = true;
        try {
            idTerpilih = 0;
            barisTerpilih = -1;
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
            snapshotAwal = snapshotForm();
            lblMode.setText("Mode: Tambah Koleksi");
            lblMode.setForeground(Tema.JINGGA);
            btnHapus.setEnabled(false);
            btnSimpan.setText("Simpan");
            perbaruiLabelTombolTambah();
            bersihkanTandaError();
            sudahMencobaSimpan = false;
            aturKunciKoleksi(null);
        } finally {
            mengabaikanSeleksi = false;
            mengisiForm = false;
        }
        perbaruiStatusDirty();
    }

    private void perbaruiLabelTombolTambah() {
        if (idTerpilih != 0) {
            btnTambah.setText("Batal Ubah");
            btnTambah.setToolTipText("Batalkan perubahan lalu kembali ke mode tambah koleksi.");
        } else {
            btnTambah.setText("Kosongkan Form");
            btnTambah.setToolTipText("Kosongkan isian form koleksi.");
        }
    }

    private Koleksi koleksiAsliTerpilih() {
        for (Koleksi koleksi : daftarKoleksi) {
            if (koleksi.getId() == idTerpilih) {
                return koleksi;
            }
        }
        return null;
    }

    private void aturKunciKoleksi(Koleksi koleksi) {
        boolean kunci = false;
        if (koleksi != null) {
            try {
                kunci = koleksiDao.punyaPinjamanAktif(koleksi.getId());
            } catch (SQLException e) {
                kunci = false;
            }
        }
        cmbJenis.setEnabled(!kunci);
        txtStok.setEnabled(!kunci);
        if (kunci) {
            lblKunci.setText("Jenis dan stok dikunci karena koleksi masih dipinjam.");
            lblKunci.setVisible(true);
        } else {
            lblKunci.setText("");
            lblKunci.setVisible(false);
        }
    }

    private Map<String, JTextField> petaFieldKoleksi() {
        Map<String, JTextField> peta = new LinkedHashMap<>();
        peta.put("kode", txtKode);
        peta.put("nama", txtNama);
        peta.put("stok", txtStok);
        peta.put("isbn", txtIsbn);
        peta.put("pengarang", txtPengarang);
        peta.put("penerbit", txtPenerbit);
        peta.put("tahunTerbit", txtTahunTerbit);
        peta.put("edisi", txtEdisi);
        peta.put("penulis", txtPenulis);
        peta.put("tahun", txtTahun);
        peta.put("bidangIlmu", txtBidangIlmu);
        peta.put("pembimbing", txtPembimbing);
        return peta;
    }

    private Map<String, String> petaIsianKoleksi() {
        Map<String, String> isian = new LinkedHashMap<>();
        for (Map.Entry<String, JTextField> entry : petaFieldKoleksi().entrySet()) {
            isian.put(entry.getKey(), entry.getValue().getText());
        }
        return isian;
    }

    private List<KesalahanIsian> validasiKoleksi() {
        return ValidasiKoleksi.periksa(String.valueOf(cmbJenis.getSelectedItem()), petaIsianKoleksi());
    }

    private void bersihkanTandaError() {
        for (JTextField field : petaFieldKoleksi().values()) {
            Tema.tandaiError(field, false);
        }
        Tema.tandaiError(cmbJenis, false);
    }

    private void terapkanTandaError(List<KesalahanIsian> daftar) {
        bersihkanTandaError();
        Map<String, JTextField> peta = petaFieldKoleksi();
        for (KesalahanIsian kesalahan : daftar) {
            JTextField field = peta.get(kesalahan.getField());
            if (field != null) {
                Tema.tandaiError(field, true);
            }
        }
    }

    private void perbaruiTandaError() {
        terapkanTandaError(validasiKoleksi());
    }

    private void tampilkanJenis() {
        if ("Skripsi".equals(cmbJenis.getSelectedItem())) {
            kartuJenis.show(panelKartu, "Skripsi");
        } else {
            kartuJenis.show(panelKartu, "Buku");
        }
    }

    private void muatDataDanPilih(int id) {
        muatData(txtCari.getText());
        int indeks = -1;
        for (int i = 0; i < daftarKoleksi.size(); i++) {
            if (daftarKoleksi.get(i).getId() == id) {
                indeks = i;
                break;
            }
        }
        if (indeks >= 0) {
            mengabaikanSeleksi = true;
            try {
                tblKoleksi.setRowSelectionInterval(indeks, indeks);
            } finally {
                mengabaikanSeleksi = false;
            }
            isiFormDariTabel();
        }
    }

    private void fokusField(String field) {
        JTextField kontrol = petaFieldKoleksi().get(field);
        if (kontrol != null) {
            kontrol.requestFocusInWindow();
        }
    }

    private void simpanKoleksi() {
        sudahMencobaSimpan = true;
        List<KesalahanIsian> kesalahan = validasiKoleksi();
        terapkanTandaError(kesalahan);
        if (!kesalahan.isEmpty()) {
            String pesan = kesalahan.get(0).getPesan();
            if (kesalahan.size() > 1) {
                pesan += " (" + kesalahan.size() + " field belum valid.)";
            }
            aturPesan(pesan, true);
            fokusField(kesalahan.get(0).getField());
            return;
        }

        try {
            int stok = Integer.parseInt(txtStok.getText().trim());
            Koleksi koleksi;

            if ("Skripsi".equals(cmbJenis.getSelectedItem())) {
                int tahun = Integer.parseInt(txtTahun.getText().trim());
                koleksi = new Skripsi(idTerpilih, txtKode.getText(), txtNama.getText(), stok,
                        txtPenulis.getText(), tahun, txtBidangIlmu.getText(), txtPembimbing.getText());
            } else {
                int tahunTerbit = Integer.parseInt(txtTahunTerbit.getText().trim());
                int edisi = Integer.parseInt(txtEdisi.getText().trim());
                koleksi = new Buku(idTerpilih, txtKode.getText(), txtNama.getText(), stok,
                        txtIsbn.getText(), txtPengarang.getText(), txtPenerbit.getText(),
                        tahunTerbit, edisi);
            }

            if (koleksiDao.kodeSudahDipakai(koleksi.getKode(), idTerpilih)) {
                Tema.tandaiError(txtKode, true);
                aturPesan("Kode koleksi sudah dipakai.", true);
                txtKode.requestFocusInWindow();
                return;
            }

            if (idTerpilih == 0) {
                koleksiDao.simpan(koleksi);
                String kodeBaru = koleksi.getKode();
                sudahMencobaSimpan = false;
                muatData(txtCari.getText());
                aturPesan("Berhasil: Data koleksi " + kodeBaru + " berhasil ditambahkan.", false);
            } else {
                koleksiDao.ubah(koleksi);
                String kodeBaru = koleksi.getKode();
                sudahMencobaSimpan = false;
                muatDataDanPilih(idTerpilih);
                aturPesan("Berhasil: Data koleksi " + kodeBaru + " berhasil diperbarui.", false);
            }
        } catch (IllegalArgumentException e) {
            aturPesan(e.getMessage(), true);
            fokusFieldBermasalah(e.getMessage());
        } catch (SQLException e) {
            aturPesan("Gagal menyimpan koleksi. Periksa koneksi database lalu coba lagi.", true);
        }
    }

    private void fokusFieldBermasalah(String pesan) {
        String teks = pesan == null ? "" : pesan.toLowerCase();
        if (teks.contains("kode")) {
            txtKode.requestFocusInWindow();
        } else if (teks.contains("nama")) {
            txtNama.requestFocusInWindow();
        } else if (teks.contains("stok")) {
            txtStok.requestFocusInWindow();
        } else if (teks.contains("isbn")) {
            txtIsbn.requestFocusInWindow();
        } else if (teks.contains("pengarang")) {
            txtPengarang.requestFocusInWindow();
        } else if (teks.contains("penerbit")) {
            txtPenerbit.requestFocusInWindow();
        } else if (teks.contains("tahun terbit")) {
            txtTahunTerbit.requestFocusInWindow();
        } else if (teks.contains("edisi")) {
            txtEdisi.requestFocusInWindow();
        } else if (teks.contains("penulis")) {
            txtPenulis.requestFocusInWindow();
        } else if (teks.contains("tahun")) {
            if ("Skripsi".equals(cmbJenis.getSelectedItem())) {
                txtTahun.requestFocusInWindow();
            } else {
                txtTahunTerbit.requestFocusInWindow();
            }
        } else if (teks.contains("bidang ilmu")) {
            txtBidangIlmu.requestFocusInWindow();
        } else if (teks.contains("pembimbing")) {
            txtPembimbing.requestFocusInWindow();
        }
    }

    private void hapusKoleksi() {
        if (idTerpilih == 0) {
            aturPesan("Pilih data koleksi yang akan dihapus.", true);
            return;
        }

        Koleksi asli = koleksiAsliTerpilih();
        if (asli == null) {
            aturPesan("Data koleksi yang dipilih tidak ditemukan. Muat ulang data lalu coba lagi.", true);
            return;
        }

        String pesan = "Hapus koleksi " + asli.getKode() + " - " + asli.getNama() + "?";
        if (adaPerubahan()) {
            pesan += "\nPerubahan yang belum disimpan akan dibuang dan tidak ikut disimpan.";
        }
        if (!Tema.konfirmasiAksi(this, pesan, "Konfirmasi Hapus", "Hapus")) {
            return;
        }

        String kodeDihapus = asli.getKode();
        try {
            koleksiDao.hapus(asli.getId());
            muatData(txtCari.getText());
            aturPesan("Berhasil: Data koleksi " + kodeDihapus + " berhasil dihapus.", false);
        } catch (SQLException e) {
            String pesanError = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (pesanError.contains("foreign key") || pesanError.contains("constraint") || pesanError.contains("reference")) {
                aturPesan("Koleksi tidak dapat dihapus karena masih dipakai pada data peminjaman.", true);
            } else {
                aturPesan("Gagal menghapus koleksi. Periksa koneksi database lalu coba lagi.", true);
            }
        }
    }

    private int parseAngka(String teks, String label) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka.");
        }
    }

    private void aturPesan(String pesan, boolean error) {
        lblPesan.setText(pesan);
        lblPesan.setForeground(error ? Tema.MERAH : Tema.BIRU_TUA);
        lblPesan.setToolTipText(pesan);
    }
}
