package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.KoleksiDao;
import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;
import perpustakaan.model.peminjaman.StatusPeminjaman;
import perpustakaan.model.pengguna.Anggota;
import perpustakaan.model.pengguna.Dosen;
import perpustakaan.model.pengguna.Mahasiswa;
import perpustakaan.model.pengguna.Petugas;
import perpustakaan.service.InfoPeminjaman;
import perpustakaan.service.PeminjamanService;
import perpustakaan.util.FormatData;

public class FormTransaksi extends JFrame {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String SEMUA_STATUS = "Semua Status";

    private JTextField txtCari;
    private JButton btnCari;
    private JButton btnTampilSemua;
    private JButton btnKembalikan;
    private JButton btnDetail;
    private JComboBox<String> cmbFilterStatus;
    private JTable tblTransaksi;
    private DefaultTableModel modelTabel;

    private JLabel lblModeTransaksi;
    private JLabel lblStatusTransaksi;
    private JTextField txtFilterAnggota;
    private JTextField txtFilterKoleksi;
    private JComboBox<String> cmbAnggota;
    private JLabel lblInfoAnggota;
    private JComboBox<String> cmbKoleksi;
    private JTextField txtJumlah;
    private JButton btnTambahDetail;
    private JLabel lblInfoTotal;
    private JTable tblDetail;
    private DefaultTableModel modelDetail;
    private JButton btnHapusDetail;
    private JButton btnBersihkan;
    private JButton btnSimpan;
    private JLabel lblPesan;

    private final Petugas petugas;
    private final PeminjamanService service = new PeminjamanService();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final List<Peminjaman> daftarTransaksi = new ArrayList<>();
    private final List<Anggota> daftarAnggota = new ArrayList<>();
    private final List<Koleksi> daftarKoleksi = new ArrayList<>();
    private final List<Anggota> anggotaTampil = new ArrayList<>();
    private final List<Koleksi> koleksiTampil = new ArrayList<>();
    private final List<DetailPeminjaman> detailSementara = new ArrayList<>();
    private int jumlahTerpinjamAktif = 0;
    private boolean memuatPilihan = false;

    public FormTransaksi(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Transaksi Peminjaman - Perpustakaan Prodi");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        Tema.aturUkuranFrame(this, 1280, 860, 1040, 680);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                kembaliKeMenu();
            }
        });
        initComponents();
        muatPilihan();
        bersihkanForm();
        muatData("");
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

        JLabel lblJudul = new JLabel("Transaksi Peminjaman");
        lblJudul.setFont(Tema.FONT_JUDUL_BESAR);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSubJudul = new JLabel("Catat peminjaman baru dan proses pengembalian koleksi perpustakaan.");
        lblSubJudul.setFont(Tema.FONT_ISIAN);
        lblSubJudul.setForeground(Tema.TEKS_SEKUNDER);
        lblSubJudul.setAlignmentX(LEFT_ALIGNMENT);

        panelJudul.add(lblJudul);
        panelJudul.add(Box.createVerticalStrut(4));
        panelJudul.add(lblSubJudul);
        konten.add(panelJudul, BorderLayout.NORTH);

        JPanel panelUtama = new JPanel(new BorderLayout(0, 14));
        panelUtama.setOpaque(false);
        panelUtama.add(buatPanelDaftar(), BorderLayout.CENTER);
        panelUtama.add(buatPanelForm(), BorderLayout.SOUTH);
        konten.add(panelUtama, BorderLayout.CENTER);
        add(konten, BorderLayout.CENTER);

        txtCari.addActionListener(e -> muatData(txtCari.getText()));
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterStatus.setSelectedItem(SEMUA_STATUS);
            muatData("");
        });
        cmbFilterStatus.addActionListener(e -> muatData(txtCari.getText()));
        btnKembalikan.addActionListener(e -> kembalikanTransaksi());
        btnDetail.addActionListener(e -> tampilkanDetailTransaksi());
        tblTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiTombolKembalikan();
                perbaruiTombolDetail();
            }
        });
        tblTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblTransaksi.getSelectedRow() >= 0) {
                    tampilkanDetailTransaksi();
                }
            }
        });
        cmbAnggota.addActionListener(e -> {
            if (!memuatPilihan) {
                Tema.tandaiError(cmbAnggota, false);
                perbaruiInfoAnggota();
                perbaruiInfoTotal();
                perubahFormTransaksi();
            }
        });
        cmbKoleksi.addActionListener(e -> {
            if (!memuatPilihan) {
                Tema.tandaiError(cmbKoleksi, false);
                perubahFormTransaksi();
            }
        });
        tambahListenerFilter(txtFilterAnggota, this::terapkanFilterAnggota);
        tambahListenerFilter(txtFilterKoleksi, this::terapkanFilterKoleksi);
        txtJumlah.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                jumlahBerubah();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                jumlahBerubah();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                jumlahBerubah();
            }
        });
        btnTambahDetail.addActionListener(e -> tambahDetail());
        txtJumlah.addActionListener(e -> tambahDetail());
        tblDetail.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiTombolHapusDetail();
            }
        });
        btnHapusDetail.addActionListener(e -> hapusDetailTerpilih());
        btnBersihkan.addActionListener(e -> {
            if (adaPerubahan() && !Tema.konfirmasiBuang(this,
                    "Ada perubahan yang belum disimpan. Buang perubahan pada form transaksi?",
                    "Konfirmasi Bersihkan")) {
                return;
            }
            bersihkanForm();
            aturPesan("Form transaksi dikosongkan.", false);
        });
        btnSimpan.addActionListener(e -> simpanPeminjaman());

        getRootPane().registerKeyboardAction(e -> kembaliKeMenu(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void jumlahBerubah() {
        if (txtJumlah == null) {
            return;
        }
        if (Tema.memilikiError(txtJumlah)) {
            try {
                int jumlah = Integer.parseInt(txtJumlah.getText().trim());
                if (jumlah > 0) {
                    Tema.tandaiError(txtJumlah, false);
                }
            } catch (NumberFormatException e) {
                // Biarkan tanda merah tetap tampil sampai isian valid.
            }
        }
        perubahFormTransaksi();
    }

    private void perubahFormTransaksi() {
        if (lblModeTransaksi != null) {
            perbaruiModeTransaksi();
        }
    }

    private void tambahListenerFilter(JTextField field, Runnable aksi) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aksi.run();
            }
        });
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

    private JPanel buatPanelDaftar() {
        JPanel panelDaftar = Tema.kartuPutih(16);
        panelDaftar.setLayout(new BorderLayout(0, 10));

        JPanel panelCari = new JPanel(new BorderLayout(12, 0));
        panelCari.setOpaque(false);

        JPanel panelKataKunci = new JPanel(new BorderLayout(0, 4));
        panelKataKunci.setOpaque(false);

        JLabel lblCari = new JLabel("Cari nomor peminjaman atau nama anggota");
        lblCari.setFont(Tema.FONT_LABEL);
        lblCari.setForeground(Tema.TEKS_SEKUNDER);

        txtCari = Tema.buatField();
        lblCari.setLabelFor(txtCari);
        panelKataKunci.add(lblCari, BorderLayout.NORTH);
        panelKataKunci.add(txtCari, BorderLayout.CENTER);

        JPanel panelTombolCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombolCari.setOpaque(false);
        panelTombolCari.setBorder(BorderFactory.createEmptyBorder(19, 0, 0, 0));

        cmbFilterStatus = Tema.buatComboBox(SEMUA_STATUS, "Dipinjam", "Dikembalikan");
        cmbFilterStatus.setPreferredSize(new Dimension(135, 34));
        cmbFilterStatus.setToolTipText("Saring transaksi berdasarkan status");
        btnCari = Tema.tombolNavy("Cari");
        btnTampilSemua = Tema.tombolSekunder("Tampilkan Semua");
        btnDetail = Tema.tombolSekunder("Lihat Detail");
        btnDetail.setEnabled(false);
        btnKembalikan = Tema.tombolNavy("Kembalikan");
        btnKembalikan.setEnabled(false);
        panelTombolCari.add(cmbFilterStatus);
        panelTombolCari.add(btnCari);
        panelTombolCari.add(btnTampilSemua);
        panelTombolCari.add(btnDetail);
        panelTombolCari.add(btnKembalikan);

        panelCari.add(panelKataKunci, BorderLayout.CENTER);
        panelCari.add(panelTombolCari, BorderLayout.EAST);
        panelDaftar.add(panelCari, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new Object[]{"No. Peminjaman", "Tanggal", "Anggota", "Petugas",
                        "Jumlah Koleksi", "Jatuh Tempo", "Status", "Total Denda"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblTransaksi = new JTable(modelTabel);
        Tema.gayaTabel(tblTransaksi);
        tblTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTransaksi.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblTransaksi.getColumnModel().getColumn(0).setPreferredWidth(120);
        tblTransaksi.getColumnModel().getColumn(1).setPreferredWidth(88);
        tblTransaksi.getColumnModel().getColumn(2).setPreferredWidth(205);
        tblTransaksi.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblTransaksi.getColumnModel().getColumn(4).setPreferredWidth(98);
        tblTransaksi.getColumnModel().getColumn(5).setPreferredWidth(95);
        tblTransaksi.getColumnModel().getColumn(6).setPreferredWidth(165);
        tblTransaksi.getColumnModel().getColumn(7).setPreferredWidth(105);
        tblTransaksi.getColumnModel().getColumn(6).setCellRenderer(new RendererStatusTransaksi());

        JScrollPane scrollPane = new JScrollPane(tblTransaksi);
        Tema.gayaScrollPane(scrollPane);
        panelDaftar.add(scrollPane, BorderLayout.CENTER);
        return panelDaftar;
    }

    private JPanel buatPanelForm() {
        JPanel panelForm = Tema.kartuPutih(16);
        panelForm.setLayout(new BorderLayout(0, 10));

        JPanel panelJudulForm = new JPanel(new BorderLayout(12, 0));
        panelJudulForm.setOpaque(false);

        JLabel lblForm = new JLabel("Form Peminjaman Baru");
        lblForm.setFont(Tema.FONT_SEKSI);
        lblForm.setForeground(Tema.BIRU_TUA);

        lblModeTransaksi = new JLabel("Mode: Tambah Peminjaman");
        lblModeTransaksi.setFont(Tema.FONT_TOMBOL_KECIL);
        lblModeTransaksi.setForeground(Tema.JINGGA);
        lblModeTransaksi.setBorder(new EmptyBorder(0, 8, 0, 0));

        lblStatusTransaksi = new JLabel("Status: Tersimpan");
        lblStatusTransaksi.setFont(Tema.FONT_TOMBOL_KECIL);
        lblStatusTransaksi.setForeground(Tema.TEKS_SEKUNDER);

        JPanel panelMode = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelMode.setOpaque(false);
        panelMode.add(lblModeTransaksi);
        panelMode.add(lblStatusTransaksi);

        panelJudulForm.add(lblForm, BorderLayout.WEST);
        panelJudulForm.add(panelMode, BorderLayout.CENTER);
        panelJudulForm.add(Tema.buatPanelBantuan(
                "Pilih anggota, tambahkan koleksi ke daftar detail, lalu simpan."), BorderLayout.EAST);
        panelForm.add(panelJudulForm, BorderLayout.NORTH);

        JPanel panelIsi = new JPanel();
        panelIsi.setOpaque(false);
        panelIsi.setLayout(new BoxLayout(panelIsi, BoxLayout.Y_AXIS));

        cmbAnggota = Tema.buatComboBox("-- Pilih Anggota --");
        cmbKoleksi = Tema.buatComboBox("-- Pilih Koleksi --");
        txtJumlah = Tema.buatField();
        txtJumlah.setText("1");

        txtFilterAnggota = Tema.buatField();
        txtFilterAnggota.setToolTipText("Ketik nama, NIM, atau NIDN untuk menyaring pilihan anggota");
        txtFilterKoleksi = Tema.buatField();
        txtFilterKoleksi.setToolTipText("Ketik kode atau nama koleksi untuk menyaring pilihan koleksi");

        JPanel barisSaring = new JPanel(new GridBagLayout());
        barisSaring.setOpaque(false);
        barisSaring.setAlignmentX(LEFT_ALIGNMENT);
        GridBagConstraints gbcSaring = new GridBagConstraints();
        gbcSaring.gridy = 0;
        gbcSaring.fill = GridBagConstraints.HORIZONTAL;
        gbcSaring.gridx = 0;
        gbcSaring.weightx = 0.5;
        gbcSaring.insets = new Insets(0, 0, 0, 12);
        barisSaring.add(Tema.buatGrup("Saring anggota (nama / NIM / NIDN)", txtFilterAnggota), gbcSaring);
        gbcSaring.gridx = 1;
        gbcSaring.insets = new Insets(0, 0, 0, 0);
        barisSaring.add(Tema.buatGrup("Saring koleksi (kode / nama)", txtFilterKoleksi), gbcSaring);
        panelIsi.add(barisSaring);
        panelIsi.add(Box.createVerticalStrut(8));

        JPanel barisInput = new JPanel(new GridBagLayout());
        barisInput.setOpaque(false);
        barisInput.setAlignmentX(LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 12);
        barisInput.add(Tema.buatGrup("Anggota", cmbAnggota, true), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.38;
        barisInput.add(Tema.buatGrup("Koleksi", cmbKoleksi, true), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.10;
        barisInput.add(Tema.buatGrup("Jumlah", txtJumlah, true), gbc);

        JPanel panelTombolTambah = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombolTambah.setOpaque(false);
        panelTombolTambah.setBorder(BorderFactory.createEmptyBorder(19, 0, 0, 0));
        btnTambahDetail = Tema.tombolSekunder("Tambah Detail");
        panelTombolTambah.add(btnTambahDetail);

        gbc.gridx = 3;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        barisInput.add(panelTombolTambah, gbc);
        panelIsi.add(barisInput);
        panelIsi.add(Box.createVerticalStrut(6));

        JPanel barisInfo = new JPanel(new BorderLayout(12, 0));
        barisInfo.setOpaque(false);
        barisInfo.setAlignmentX(LEFT_ALIGNMENT);

        lblInfoAnggota = new JLabel("Pilih anggota untuk melihat batas pinjam.");
        lblInfoAnggota.setFont(Tema.FONT_KECIL);
        lblInfoAnggota.setForeground(Tema.TEKS_SEKUNDER);

        lblInfoTotal = new JLabel("Total koleksi: 0");
        lblInfoTotal.setFont(Tema.FONT_TOMBOL_KECIL);
        lblInfoTotal.setForeground(Tema.BIRU_TUA);

        barisInfo.add(lblInfoAnggota, BorderLayout.WEST);
        barisInfo.add(lblInfoTotal, BorderLayout.EAST);
        panelIsi.add(barisInfo);
        panelIsi.add(Box.createVerticalStrut(8));

        modelDetail = new DefaultTableModel(
                new Object[]{"Kode", "Nama Koleksi", "Jenis", "Jumlah"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblDetail = new JTable(modelDetail);
        Tema.gayaTabel(tblDetail);
        tblDetail.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDetail.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblDetail.getColumnModel().getColumn(0).setPreferredWidth(110);
        tblDetail.getColumnModel().getColumn(1).setPreferredWidth(480);
        tblDetail.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblDetail.getColumnModel().getColumn(3).setPreferredWidth(70);

        JScrollPane scrollDetail = new JScrollPane(tblDetail);
        Tema.gayaScrollPane(scrollDetail);
        scrollDetail.setPreferredSize(new Dimension(0, 96));
        scrollDetail.setAlignmentX(LEFT_ALIGNMENT);
        panelIsi.add(scrollDetail);

        panelForm.add(panelIsi, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(12, 0));
        panelBawah.setOpaque(false);

        lblPesan = new JLabel(" ");
        lblPesan.setFont(Tema.FONT_LABEL);
        lblPesan.setForeground(Tema.BIRU_TUA);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setOpaque(false);
        btnHapusDetail = Tema.tombolBahaya("Hapus Detail");
        btnHapusDetail.setEnabled(false);
        btnBersihkan = Tema.tombolHalus("Bersihkan");
        btnSimpan = Tema.tombolUtama("Simpan Peminjaman");
        panelTombol.add(btnHapusDetail);
        panelTombol.add(btnBersihkan);
        panelTombol.add(btnSimpan);

        panelBawah.add(lblPesan, BorderLayout.CENTER);
        panelBawah.add(panelTombol, BorderLayout.EAST);
        panelForm.add(panelBawah, BorderLayout.SOUTH);
        return panelForm;
    }

    private void muatPilihan() {
        memuatPilihan = true;
        try {
            daftarAnggota.clear();
            daftarAnggota.addAll(anggotaDao.cariSemua());
            daftarKoleksi.clear();
            daftarKoleksi.addAll(koleksiDao.cariSemua());
        } catch (SQLException e) {
            aturPesan("Gagal memuat pilihan transaksi: " + e.getMessage(), true);
        } finally {
            memuatPilihan = false;
        }
        terapkanFilterAnggota();
        terapkanFilterKoleksi();
    }

    private String labelAnggota(Anggota anggota) {
        String nomorInduk = anggota instanceof Mahasiswa
                ? ((Mahasiswa) anggota).getNim()
                : ((Dosen) anggota).getNidn();
        return anggota.getJenis() + " - " + anggota.getNama() + " (" + nomorInduk + ")";
    }

    private String labelKoleksi(Koleksi koleksi) {
        String stok = koleksi.getStok() == 0 ? "stok habis" : "stok " + koleksi.getStok();
        return koleksi.getKode() + " - " + koleksi.getNama()
                + " (" + koleksi.getJenis() + ", " + stok + ")";
    }

    private void terapkanFilterAnggota() {
        Anggota terpilih = anggotaTerpilih();
        String kunci = txtFilterAnggota.getText() == null
                ? ""
                : txtFilterAnggota.getText().trim().toLowerCase();
        List<Anggota> hasil = new ArrayList<>();
        for (Anggota anggota : daftarAnggota) {
            if (kunci.isEmpty() || labelAnggota(anggota).toLowerCase().contains(kunci)) {
                hasil.add(anggota);
            }
        }

        boolean sebelumnya = memuatPilihan;
        memuatPilihan = true;
        try {
            anggotaTampil.clear();
            anggotaTampil.addAll(hasil);
            cmbAnggota.removeAllItems();
            cmbAnggota.addItem("-- Pilih Anggota --");
            int indeksDipilih = 0;
            for (int i = 0; i < hasil.size(); i++) {
                cmbAnggota.addItem(labelAnggota(hasil.get(i)));
                if (terpilih != null && terpilih.getId() == hasil.get(i).getId()) {
                    indeksDipilih = i + 1;
                }
            }
            cmbAnggota.setSelectedIndex(indeksDipilih);
        } finally {
            memuatPilihan = sebelumnya;
        }
        if (!memuatPilihan) {
            perbaruiInfoAnggota();
            perbaruiInfoTotal();
        }
    }

    private void terapkanFilterKoleksi() {
        Koleksi terpilih = koleksiTerpilih();
        String kunci = txtFilterKoleksi.getText() == null
                ? ""
                : txtFilterKoleksi.getText().trim().toLowerCase();
        List<Koleksi> hasil = new ArrayList<>();
        for (Koleksi koleksi : daftarKoleksi) {
            if (kunci.isEmpty() || labelKoleksi(koleksi).toLowerCase().contains(kunci)) {
                hasil.add(koleksi);
            }
        }

        boolean sebelumnya = memuatPilihan;
        memuatPilihan = true;
        try {
            koleksiTampil.clear();
            koleksiTampil.addAll(hasil);
            cmbKoleksi.removeAllItems();
            cmbKoleksi.addItem("-- Pilih Koleksi --");
            int indeksDipilih = 0;
            for (int i = 0; i < hasil.size(); i++) {
                cmbKoleksi.addItem(labelKoleksi(hasil.get(i)));
                if (terpilih != null && terpilih.getId() == hasil.get(i).getId()) {
                    indeksDipilih = i + 1;
                }
            }
            cmbKoleksi.setSelectedIndex(indeksDipilih);
        } finally {
            memuatPilihan = sebelumnya;
        }
    }

    private boolean cocokFilterStatus(Peminjaman peminjaman) {
        Object filter = cmbFilterStatus.getSelectedItem();
        if (filter == null || SEMUA_STATUS.equals(filter)) {
            return true;
        }
        if ("Dipinjam".equals(filter)) {
            return peminjaman.getStatus() == StatusPeminjaman.DIPINJAM;
        }
        if ("Dikembalikan".equals(filter)) {
            return peminjaman.getStatus() == StatusPeminjaman.DIKEMBALIKAN;
        }
        return true;
    }

    private void muatData(String kataKunci) {
        try {
            List<Peminjaman> hasil;
            if (kataKunci == null || kataKunci.trim().isEmpty()) {
                hasil = service.cariSemua();
            } else {
                hasil = service.cari(kataKunci.trim());
            }

            daftarTransaksi.clear();
            for (Peminjaman peminjaman : hasil) {
                if (cocokFilterStatus(peminjaman)) {
                    daftarTransaksi.add(peminjaman);
                }
            }

            LocalDate hariIni = LocalDate.now();
            modelTabel.setRowCount(0);
            for (Peminjaman peminjaman : daftarTransaksi) {
                modelTabel.addRow(new Object[]{
                        peminjaman.getNoPeminjaman(),
                        peminjaman.getTanggal().format(FORMAT_TANGGAL),
                        peminjaman.getAnggota().getJenis() + " - " + peminjaman.getAnggota().getNama(),
                        peminjaman.getPetugas().getNama(),
                        peminjaman.getTotalKoleksi(),
                        InfoPeminjaman.jatuhTempo(peminjaman).format(FORMAT_TANGGAL),
                        InfoPeminjaman.statusTampil(peminjaman, hariIni),
                        FormatData.rupiah(InfoPeminjaman.estimasiDenda(peminjaman, hariIni))
                });
            }

            Object filterStatus = cmbFilterStatus.getSelectedItem();
            boolean pakaiFilter = filterStatus != null && !SEMUA_STATUS.equals(filterStatus);
            if (kataKunci != null && !kataKunci.trim().isEmpty() && daftarTransaksi.isEmpty()) {
                aturPesan("Transaksi dengan kata kunci tersebut tidak ditemukan.", false);
            } else if (daftarTransaksi.isEmpty() && pakaiFilter) {
                aturPesan("Tidak ada transaksi dengan status " + filterStatus + ".", false);
            } else if (daftarTransaksi.isEmpty()) {
                aturPesan("Belum ada transaksi peminjaman.", false);
            } else {
                aturPesan(daftarTransaksi.size() + " transaksi ditampilkan.", false);
            }
        } catch (SQLException e) {
            daftarTransaksi.clear();
            modelTabel.setRowCount(0);
            aturPesan("Gagal memuat transaksi: " + e.getMessage(), true);
        }
        perbaruiTombolKembalikan();
        perbaruiTombolDetail();
    }

    private void perbaruiInfoAnggota() {
        Anggota anggota = anggotaTerpilih();
        if (anggota == null) {
            jumlahTerpinjamAktif = 0;
            lblInfoAnggota.setText("Pilih anggota untuk melihat batas pinjam.");
            return;
        }

        try {
            jumlahTerpinjamAktif = service.totalKoleksiDipinjam(anggota.getId());
            lblInfoAnggota.setText("Batas pinjam: " + anggota.getBatasPinjam()
                    + " koleksi, " + anggota.getLamaPinjam() + " hari. Sedang dipinjam: "
                    + jumlahTerpinjamAktif + " koleksi.");
        } catch (SQLException e) {
            jumlahTerpinjamAktif = 0;
            lblInfoAnggota.setText("Gagal memuat jumlah pinjaman aktif.");
            aturPesan("Gagal memuat pinjaman aktif anggota: " + e.getMessage(), true);
        }
    }

    private void perbaruiInfoTotal() {
        Anggota anggota = anggotaTerpilih();
        int total = totalDetail();
        if (anggota == null) {
            lblInfoTotal.setText("Total koleksi: " + total);
            return;
        }
        int sisaBatas = anggota.getBatasPinjam() - jumlahTerpinjamAktif;
        int sisa = sisaBatas - total;
        lblInfoTotal.setText("Total koleksi: " + total + " / " + sisaBatas
                + " (sisa " + Math.max(sisa, 0) + ")");
    }

    private void perbaruiModeTransaksi() {
        int total = totalDetail();
        boolean berubah = adaPerubahan();
        if (total == 0 && !berubah) {
            lblModeTransaksi.setText("Mode: Tambah Peminjaman");
            lblModeTransaksi.setForeground(Tema.JINGGA);
        } else {
            lblModeTransaksi.setText("Mode: Draf Peminjaman - " + total + " koleksi");
            lblModeTransaksi.setForeground(Tema.BIRU_TUA);
        }
        if (lblStatusTransaksi != null) {
            if (berubah) {
                lblStatusTransaksi.setText("Status: Belum disimpan");
                lblStatusTransaksi.setForeground(Tema.JINGGA);
            } else {
                lblStatusTransaksi.setText("Status: Tersimpan");
                lblStatusTransaksi.setForeground(Tema.TEKS_SEKUNDER);
            }
        }
    }

    private void tambahDetail() {
        Anggota anggota = anggotaTerpilih();
        Koleksi koleksi = koleksiTerpilih();
        int jumlah = 0;
        String pesanJumlah = null;

        if (anggota == null) {
            Tema.tandaiError(cmbAnggota, true);
        }
        if (koleksi == null) {
            Tema.tandaiError(cmbKoleksi, true);
        }
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) {
                pesanJumlah = "Jumlah harus lebih dari 0.";
            }
        } catch (NumberFormatException e) {
            pesanJumlah = "Jumlah harus berupa angka.";
        }
        if (pesanJumlah != null) {
            Tema.tandaiError(txtJumlah, true);
        }

        if (anggota == null) {
            aturPesan("Pilih anggota terlebih dahulu.", true);
            txtFilterAnggota.requestFocusInWindow();
            return;
        }
        if (koleksi == null) {
            aturPesan("Pilih koleksi yang akan dipinjam.", true);
            txtFilterKoleksi.requestFocusInWindow();
            return;
        }
        if (pesanJumlah != null) {
            aturPesan(pesanJumlah, true);
            txtJumlah.requestFocusInWindow();
            return;
        }
        Tema.tandaiError(cmbAnggota, false);
        Tema.tandaiError(cmbKoleksi, false);
        Tema.tandaiError(txtJumlah, false);
        for (DetailPeminjaman detail : detailSementara) {
            if (detail.getKoleksi().getId() == koleksi.getId()) {
                aturPesan("Koleksi sudah ada dalam daftar detail.", true);
                return;
            }
        }
        if (jumlah > koleksi.getStok()) {
            aturPesan("Stok " + koleksi.getNama() + " tidak cukup (tersedia "
                    + koleksi.getStok() + ").", true);
            return;
        }

        int sisa = anggota.getBatasPinjam() - jumlahTerpinjamAktif - totalDetail();
        if (jumlah > sisa) {
            aturPesan("Batas pinjam " + anggota.getJenis() + " adalah "
                    + anggota.getBatasPinjam() + " koleksi. Sisa yang dapat dipinjam: "
                    + Math.max(sisa, 0) + " koleksi.", true);
            return;
        }

        detailSementara.add(new DetailPeminjaman(koleksi, jumlah));
        modelDetail.addRow(new Object[]{
                koleksi.getKode(),
                koleksi.getNama(),
                koleksi.getJenis(),
                jumlah
        });
        txtJumlah.setText("1");
        perbaruiInfoTotal();
        perbaruiTombolHapusDetail();
        perbaruiModeTransaksi();
        aturPesan("Detail ditambahkan ke daftar peminjaman.", false);
    }

    private void hapusDetailTerpilih() {
        int baris = tblDetail.getSelectedRow();
        if (baris < 0 || baris >= detailSementara.size()) {
            aturPesan("Pilih detail yang akan dihapus.", true);
            return;
        }

        detailSementara.remove(baris);
        modelDetail.removeRow(baris);
        perbaruiInfoTotal();
        perbaruiTombolHapusDetail();
        perbaruiModeTransaksi();
        aturPesan("Detail dihapus dari daftar peminjaman.", false);
    }

    private void simpanPeminjaman() {
        Anggota anggota = anggotaTerpilih();
        if (anggota == null) {
            Tema.tandaiError(cmbAnggota, true);
            aturPesan("Pilih anggota terlebih dahulu.", true);
            txtFilterAnggota.requestFocusInWindow();
            return;
        }
        Tema.tandaiError(cmbAnggota, false);
        if (detailSementara.isEmpty()) {
            aturPesan("Tambahkan minimal satu koleksi ke daftar detail.", true);
            return;
        }

        try {
            Peminjaman peminjaman = new Peminjaman("DRAFT", LocalDate.now(), anggota, petugas);
            for (DetailPeminjaman detail : detailSementara) {
                peminjaman.tambahDetail(new DetailPeminjaman(detail.getKoleksi(), detail.getJumlah()));
            }

            service.simpanPinjam(peminjaman);
            String nomor = peminjaman.getNoPeminjaman();
            muatPilihan();
            bersihkanForm();
            muatData(txtCari.getText());
            aturPesan("Berhasil: Peminjaman " + nomor + " berhasil disimpan.", false);
        } catch (IllegalArgumentException e) {
            aturPesan(e.getMessage(), true);
        } catch (SQLException e) {
            aturPesan("Gagal menyimpan peminjaman: " + e.getMessage()
                    + " Data detail tetap dipertahankan, silakan coba simpan lagi.", true);
        }
    }

    private String daftarKoleksiTeks(Peminjaman peminjaman) {
        StringBuilder sb = new StringBuilder();
        for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
            sb.append("  - ")
                    .append(detail.getKoleksi().getKode())
                    .append(" - ")
                    .append(detail.getKoleksi().getNama())
                    .append(" (")
                    .append(detail.getJumlah())
                    .append(")\n");
        }
        return sb.toString();
    }

    private LocalDate tanggalKembaliTersimpan(Peminjaman peminjaman) {
        for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
            if (detail.getTglKembali() != null) {
                return detail.getTglKembali();
            }
        }
        return null;
    }

    private void tampilkanDetailTransaksi() {
        int baris = tblTransaksi.getSelectedRow();
        if (baris < 0 || baris >= daftarTransaksi.size()) {
            aturPesan("Pilih transaksi terlebih dahulu.", true);
            return;
        }

        Peminjaman peminjaman = daftarTransaksi.get(baris);
        LocalDate hariIni = LocalDate.now();
        StringBuilder sb = new StringBuilder();
        sb.append("Nomor peminjaman: ").append(peminjaman.getNoPeminjaman()).append("\n");
        sb.append("Tanggal pinjam: ").append(peminjaman.getTanggal().format(FORMAT_TANGGAL)).append("\n");
        sb.append("Anggota: ").append(peminjaman.getAnggota().getJenis())
                .append(" - ").append(peminjaman.getAnggota().getNama()).append("\n");
        sb.append("Petugas: ").append(peminjaman.getPetugas().getNama()).append("\n");
        sb.append("Jatuh tempo: ").append(InfoPeminjaman.jatuhTempo(peminjaman).format(FORMAT_TANGGAL)).append("\n");
        sb.append("Status: ").append(InfoPeminjaman.statusTampil(peminjaman, hariIni)).append("\n");
        if (peminjaman.getStatus() == StatusPeminjaman.DIKEMBALIKAN) {
            LocalDate tanggalKembali = tanggalKembaliTersimpan(peminjaman);
            if (tanggalKembali != null) {
                sb.append("Tanggal kembali: ")
                        .append(tanggalKembali.format(FORMAT_TANGGAL)).append("\n");
            }
        }
        sb.append("\nDaftar koleksi:\n");
        sb.append(daftarKoleksiTeks(peminjaman));
        sb.append("\nTotal denda: ").append(FormatData.rupiah(InfoPeminjaman.estimasiDenda(peminjaman, hariIni)));

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(Tema.FONT_ISIAN);
        area.setForeground(Tema.TEKS);
        area.setBackground(Tema.PUTIH);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(area);
        Tema.gayaScrollPane(scroll);
        scroll.setPreferredSize(new Dimension(500, 300));

        JOptionPane.showMessageDialog(this, scroll,
                "Detail Peminjaman " + peminjaman.getNoPeminjaman(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void kembalikanTransaksi() {
        int baris = tblTransaksi.getSelectedRow();
        if (baris < 0 || baris >= daftarTransaksi.size()) {
            aturPesan("Pilih transaksi yang akan dikembalikan.", true);
            return;
        }

        Peminjaman peminjaman = daftarTransaksi.get(baris);
        if (peminjaman.getStatus() != StatusPeminjaman.DIPINJAM) {
            aturPesan("Transaksi ini sudah dikembalikan.", true);
            perbaruiTombolKembalikan();
            return;
        }

        LocalDate hariIni = LocalDate.now();
        int estimasiDenda = InfoPeminjaman.estimasiDenda(peminjaman, hariIni);
        String pesan = "Kembalikan peminjaman " + peminjaman.getNoPeminjaman() + "?\n"
                + "Anggota: " + peminjaman.getAnggota().getNama() + "\n"
                + "Jatuh tempo: " + InfoPeminjaman.jatuhTempo(peminjaman).format(FORMAT_TANGGAL) + "\n"
                + "Tanggal kembali: " + hariIni.format(FORMAT_TANGGAL) + "\n"
                + "Status: " + InfoPeminjaman.statusTampil(peminjaman, hariIni) + "\n"
                + "Daftar koleksi:\n" + daftarKoleksiTeks(peminjaman)
                + "Total denda: " + FormatData.rupiah(estimasiDenda);

        int pilihan = JOptionPane.showConfirmDialog(this, pesan,
                "Konfirmasi Pengembalian", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int denda = service.kembalikan(peminjaman.getId(), hariIni);
            muatPilihan();
            bersihkanForm();
            muatData(txtCari.getText());
            aturPesan("Berhasil: Peminjaman " + peminjaman.getNoPeminjaman()
                    + " dikembalikan. Denda: " + FormatData.rupiah(denda) + ".", false);
        } catch (IllegalArgumentException e) {
            aturPesan(e.getMessage(), true);
        } catch (SQLException e) {
            aturPesan("Gagal menyimpan pengembalian: " + e.getMessage(), true);
        }
    }

    private void bersihkanForm() {
        memuatPilihan = true;
        if (cmbAnggota.getItemCount() > 0) {
            cmbAnggota.setSelectedIndex(0);
        }
        if (cmbKoleksi.getItemCount() > 0) {
            cmbKoleksi.setSelectedIndex(0);
        }
        memuatPilihan = false;

        detailSementara.clear();
        modelDetail.setRowCount(0);
        txtJumlah.setText("1");
        jumlahTerpinjamAktif = 0;
        Tema.tandaiError(cmbAnggota, false);
        Tema.tandaiError(cmbKoleksi, false);
        Tema.tandaiError(txtJumlah, false);
        lblInfoAnggota.setText("Pilih anggota untuk melihat batas pinjam.");
        perbaruiInfoTotal();
        perbaruiTombolHapusDetail();
        if (lblModeTransaksi != null) {
            perbaruiModeTransaksi();
        }
    }

    private boolean adaPerubahan() {
        if (!detailSementara.isEmpty()) {
            return true;
        }
        if (cmbAnggota != null && cmbAnggota.getSelectedIndex() > 0) {
            return true;
        }
        if (cmbKoleksi != null && cmbKoleksi.getSelectedIndex() > 0) {
            return true;
        }
        if (txtJumlah != null) {
            String jumlah = txtJumlah.getText() == null ? "" : txtJumlah.getText().trim();
            return !jumlah.isEmpty() && !"1".equals(jumlah);
        }
        return false;
    }

    private void perbaruiTombolKembalikan() {
        int baris = tblTransaksi.getSelectedRow();
        boolean bisa = baris >= 0 && baris < daftarTransaksi.size()
                && daftarTransaksi.get(baris).getStatus() == StatusPeminjaman.DIPINJAM;
        btnKembalikan.setEnabled(bisa);
    }

    private void perbaruiTombolDetail() {
        int baris = tblTransaksi.getSelectedRow();
        boolean bisa = baris >= 0 && baris < daftarTransaksi.size();
        btnDetail.setEnabled(bisa);
    }

    private void perbaruiTombolHapusDetail() {
        int baris = tblDetail.getSelectedRow();
        boolean bisa = baris >= 0 && baris < detailSementara.size();
        btnHapusDetail.setEnabled(bisa);
    }

    private Anggota anggotaTerpilih() {
        int indeks = cmbAnggota.getSelectedIndex();
        if (indeks <= 0 || indeks > anggotaTampil.size()) {
            return null;
        }
        return anggotaTampil.get(indeks - 1);
    }

    private Koleksi koleksiTerpilih() {
        int indeks = cmbKoleksi.getSelectedIndex();
        if (indeks <= 0 || indeks > koleksiTampil.size()) {
            return null;
        }
        return koleksiTampil.get(indeks - 1);
    }

    private int totalDetail() {
        int total = 0;
        for (DetailPeminjaman detail : detailSementara) {
            total += detail.getJumlah();
        }
        return total;
    }

    private void kembaliKeMenu() {
        if (adaPerubahan() && !Tema.konfirmasiBuang(this,
                "Ada perubahan yang belum disimpan. Buang perubahan dan kembali ke menu?",
                "Konfirmasi Keluar")) {
            return;
        }
        dispose();
        new FormMenu(petugas).setVisible(true);
    }

    private void aturPesan(String pesan, boolean error) {
        lblPesan.setText(pesan);
        lblPesan.setForeground(error ? Tema.MERAH : Tema.BIRU_TUA);
        lblPesan.setToolTipText(pesan);
    }

    private static final class RendererStatusTransaksi extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus,
                    row, column);
            String teks = value == null ? "" : value.toString();
            Color latar = Tema.PUTIH;
            Color teksWarna = Tema.TEKS;
            if (teks.startsWith("Dikembalikan")) {
                latar = Tema.HIJAU_MUDA;
                teksWarna = Tema.HIJAU;
            } else if (teks.contains("terlambat")) {
                latar = Tema.JINGGA_MUDA;
                teksWarna = Tema.JINGGA;
            } else if (teks.startsWith("Dipinjam")) {
                latar = Tema.BIRU_LEMBUT;
                teksWarna = Tema.BIRU_TUA;
            }
            if (isSelected) {
                label.setBackground(Tema.BARIS_PILIH);
                label.setForeground(Tema.TEKS);
            } else {
                label.setBackground(latar);
                label.setForeground(teksWarna);
            }
            label.setFont(Tema.FONT_TOMBOL_KECIL);
            label.setBorder(new EmptyBorder(0, 12, 0, 12));
            label.setHorizontalAlignment(SwingConstants.LEFT);
            label.setOpaque(true);
            return label;
        }
    }
}
