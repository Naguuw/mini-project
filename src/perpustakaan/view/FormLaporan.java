package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import perpustakaan.model.laporan.RekapAnggota;
import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;
import perpustakaan.model.pengguna.Petugas;
import perpustakaan.service.InfoPeminjaman;
import perpustakaan.service.LaporanPdf;
import perpustakaan.service.LaporanService;
import perpustakaan.util.FormatData;

public class FormLaporan extends JFrame {
    private static final String PLACEHOLDER_NOMOR = "Pilih nomor peminjaman";

    private JComboBox<String> cmbNomor;
    private JButton btnTampilkanBukti;
    private JButton btnCetakBukti;
    private JButton btnEksporBukti;
    private JTable tblBukti;
    private DefaultTableModel modelBukti;
    private JLabel lblInfoBukti;
    private JLabel lblTotalDendaBukti;
    private JLabel lblPesanBukti;

    private JTextField txtTanggalAwal;
    private JTextField txtTanggalAkhir;
    private JButton btnTampilkanRekap;
    private JButton btnCetakRekap;
    private JButton btnEksporRekap;
    private JTable tblRekap;
    private DefaultTableModel modelRekap;
    private JLabel lblTotalRekap;
    private JLabel lblPesanRekap;

    private final Petugas petugas;
    private final LaporanService laporanService = new LaporanService();
    private Peminjaman buktiTerpilih;
    private String nomorTampil;
    private LocalDate periodeAwal;
    private LocalDate periodeAkhir;
    private List<RekapAnggota> rekapTerpilih = Collections.emptyList();

    public FormLaporan(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Laporan - Perpustakaan Prodi");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        Tema.aturUkuranFrame(this, 1280, 850, 1040, 700);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                kembaliKeMenu();
            }
        });
        initComponents();
        muatNomorPeminjaman();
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

        JLabel lblJudul = new JLabel("Laporan Perpustakaan");
        lblJudul.setFont(Tema.FONT_JUDUL_BESAR);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSubJudul = new JLabel("Lihat, cetak, dan ekspor bukti peminjaman serta rekap transaksi per periode.");
        lblSubJudul.setFont(Tema.FONT_ISIAN);
        lblSubJudul.setForeground(Tema.TEKS_SEKUNDER);
        lblSubJudul.setAlignmentX(LEFT_ALIGNMENT);

        panelJudul.add(lblJudul);
        panelJudul.add(Box.createVerticalStrut(4));
        panelJudul.add(lblSubJudul);
        konten.add(panelJudul, BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(Tema.FONT_TOMBOL);
        tab.setForeground(Tema.BIRU_TUA);
        tab.setBackground(Tema.ABU_LATAR);
        tab.addTab("Bukti Peminjaman", buatPanelBukti());
        tab.addTab("Rekap Periode", buatPanelRekap());
        konten.add(tab, BorderLayout.CENTER);

        add(konten, BorderLayout.CENTER);

        btnTampilkanBukti.addActionListener(e -> tampilkanBukti());
        cmbNomor.addActionListener(e -> {
            if (nomorTampil != null && !nomorTampil.equals(cmbNomor.getSelectedItem())) {
                bersihkanBukti();
                aturPesanBukti("Pilih nomor peminjaman lalu klik Tampilkan.", false);
            }
        });
        btnCetakBukti.addActionListener(e -> cetakBukti());
        btnEksporBukti.addActionListener(e -> pilihEksporBukti());

        btnTampilkanRekap.addActionListener(e -> tampilkanRekap());
        txtTanggalAwal.addActionListener(e -> tampilkanRekap());
        txtTanggalAkhir.addActionListener(e -> tampilkanRekap());
        btnCetakRekap.addActionListener(e -> cetakRekap());
        btnEksporRekap.addActionListener(e -> pilihEksporRekap());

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

    private JPanel buatPanelBukti() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.ABU_LATAR);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel kartu = Tema.kartuPutih(18);
        kartu.setLayout(new BorderLayout(0, 12));

        JPanel panelAtas = new JPanel(new BorderLayout(0, 10));
        panelAtas.setOpaque(false);

        JPanel panelKontrol = new JPanel(new BorderLayout(12, 0));
        panelKontrol.setOpaque(false);

        JPanel panelPilih = new JPanel(new BorderLayout(0, 5));
        panelPilih.setOpaque(false);

        JLabel lblNomor = new JLabel("Nomor Peminjaman");
        lblNomor.setFont(Tema.FONT_LABEL);
        lblNomor.setForeground(Tema.TEKS_SEKUNDER);

        cmbNomor = Tema.buatComboBox();
        cmbNomor.setPreferredSize(new Dimension(360, 36));
        lblNomor.setLabelFor(cmbNomor);

        panelPilih.add(lblNomor, BorderLayout.NORTH);
        panelPilih.add(cmbNomor, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setOpaque(false);
        panelTombol.setBorder(new EmptyBorder(19, 0, 0, 0));

        btnTampilkanBukti = Tema.tombolNavy("Tampilkan");
        btnCetakBukti = Tema.tombolSekunder("Cetak");
        btnCetakBukti.setEnabled(false);
        btnEksporBukti = Tema.tombolUtama("Ekspor PDF");
        btnEksporBukti.setEnabled(false);
        panelTombol.add(btnTampilkanBukti);
        panelTombol.add(btnCetakBukti);
        panelTombol.add(btnEksporBukti);

        panelKontrol.add(panelPilih, BorderLayout.CENTER);
        panelKontrol.add(panelTombol, BorderLayout.EAST);

        lblInfoBukti = new JLabel("Pilih nomor peminjaman lalu klik Tampilkan untuk melihat rincian.");
        lblInfoBukti.setFont(Tema.FONT_ISIAN);
        lblInfoBukti.setForeground(Tema.TEKS_SEKUNDER);

        panelAtas.add(panelKontrol, BorderLayout.NORTH);
        panelAtas.add(lblInfoBukti, BorderLayout.SOUTH);
        kartu.add(panelAtas, BorderLayout.NORTH);

        modelBukti = new DefaultTableModel(
                new Object[]{"Kode", "Nama Koleksi", "Jumlah", "Tgl Kembali", "Denda"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBukti = new JTable(modelBukti);
        Tema.gayaTabel(tblBukti);
        tblBukti.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBukti.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblBukti.getColumnModel().getColumn(0).setPreferredWidth(100);
        tblBukti.getColumnModel().getColumn(1).setPreferredWidth(380);
        tblBukti.getColumnModel().getColumn(2).setPreferredWidth(80);
        tblBukti.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblBukti.getColumnModel().getColumn(4).setPreferredWidth(130);

        JScrollPane scrollBukti = new JScrollPane(tblBukti);
        Tema.gayaScrollPane(scrollBukti);
        kartu.add(scrollBukti, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(12, 0));
        panelBawah.setOpaque(false);

        JPanel panelRingkasan = new JPanel(new GridLayout(2, 1, 0, 4));
        panelRingkasan.setOpaque(false);

        lblTotalDendaBukti = new JLabel("Total denda: -");
        lblTotalDendaBukti.setFont(Tema.FONT_SEKSI);
        lblTotalDendaBukti.setForeground(Tema.BIRU_TUA);

        lblPesanBukti = new JLabel("Memuat daftar transaksi...");
        lblPesanBukti.setFont(Tema.FONT_LABEL);
        lblPesanBukti.setForeground(Tema.TEKS_SEKUNDER);

        panelRingkasan.add(lblTotalDendaBukti);
        panelRingkasan.add(lblPesanBukti);
        panelBawah.add(panelRingkasan, BorderLayout.CENTER);
        kartu.add(panelBawah, BorderLayout.SOUTH);

        panel.add(kartu, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelRekap() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.ABU_LATAR);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel kartu = Tema.kartuPutih(18);
        kartu.setLayout(new BorderLayout(0, 12));

        JPanel panelKontrol = new JPanel(new BorderLayout(12, 0));
        panelKontrol.setOpaque(false);

        JPanel panelTanggal = new JPanel(new GridBagLayout());
        panelTanggal.setOpaque(false);

        txtTanggalAwal = Tema.buatField();
        txtTanggalAwal.setPreferredSize(new Dimension(150, 36));
        txtTanggalAwal.setToolTipText("Format dd-MM-yyyy, contoh 01-01-2026");
        txtTanggalAwal.setText(FormatData.tanggal(LocalDate.now().withDayOfYear(1)));

        txtTanggalAkhir = Tema.buatField();
        txtTanggalAkhir.setPreferredSize(new Dimension(150, 36));
        txtTanggalAkhir.setToolTipText("Format dd-MM-yyyy, contoh 31-12-2026");
        txtTanggalAkhir.setText(FormatData.tanggal(LocalDate.now()));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 16);
        panelTanggal.add(buatGrup("Tanggal Awal (dd-MM-yyyy)", txtTanggalAwal), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelTanggal.add(buatGrup("Tanggal Akhir (dd-MM-yyyy)", txtTanggalAkhir), gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setOpaque(false);
        panelTombol.setBorder(new EmptyBorder(19, 0, 0, 0));

        btnTampilkanRekap = Tema.tombolNavy("Tampilkan");
        btnCetakRekap = Tema.tombolSekunder("Cetak");
        btnCetakRekap.setEnabled(false);
        btnEksporRekap = Tema.tombolUtama("Ekspor PDF");
        btnEksporRekap.setEnabled(false);
        panelTombol.add(btnTampilkanRekap);
        panelTombol.add(btnCetakRekap);
        panelTombol.add(btnEksporRekap);

        panelKontrol.add(panelTanggal, BorderLayout.WEST);
        panelKontrol.add(panelTombol, BorderLayout.EAST);
        kartu.add(panelKontrol, BorderLayout.NORTH);

        modelRekap = new DefaultTableModel(
                new Object[]{"Nama Anggota", "Jenis", "Jumlah Transaksi", "Total Koleksi", "Total Denda"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRekap = new JTable(modelRekap);
        Tema.gayaTabel(tblRekap);
        tblRekap.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRekap.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblRekap.getColumnModel().getColumn(0).setPreferredWidth(320);
        tblRekap.getColumnModel().getColumn(1).setPreferredWidth(110);
        tblRekap.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblRekap.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblRekap.getColumnModel().getColumn(4).setPreferredWidth(140);

        JScrollPane scrollRekap = new JScrollPane(tblRekap);
        Tema.gayaScrollPane(scrollRekap);
        kartu.add(scrollRekap, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(12, 0));
        panelBawah.setOpaque(false);

        JPanel panelRingkasan = new JPanel(new GridLayout(2, 1, 0, 4));
        panelRingkasan.setOpaque(false);

        lblTotalRekap = new JLabel("Total: -");
        lblTotalRekap.setFont(Tema.FONT_SEKSI);
        lblTotalRekap.setForeground(Tema.BIRU_TUA);

        lblPesanRekap = new JLabel("Pilih periode lalu klik Tampilkan.");
        lblPesanRekap.setFont(Tema.FONT_LABEL);
        lblPesanRekap.setForeground(Tema.TEKS_SEKUNDER);

        panelRingkasan.add(lblTotalRekap);
        panelRingkasan.add(lblPesanRekap);
        panelBawah.add(panelRingkasan, BorderLayout.CENTER);
        kartu.add(panelBawah, BorderLayout.SOUTH);

        panel.add(kartu, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatGrup(String label, JComponent komponen) {
        JPanel grup = new JPanel(new BorderLayout(0, 5));
        grup.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(Tema.FONT_LABEL);
        lbl.setForeground(Tema.TEKS_SEKUNDER);
        lbl.setLabelFor(komponen);

        grup.add(lbl, BorderLayout.NORTH);
        grup.add(komponen, BorderLayout.CENTER);
        return grup;
    }

    private void muatNomorPeminjaman() {
        cmbNomor.addItem(PLACEHOLDER_NOMOR);
        try {
            List<String> daftar = laporanService.daftarNomorPeminjaman();
            for (String nomor : daftar) {
                cmbNomor.addItem(nomor);
            }
            aturPesanBukti(daftar.size() + " transaksi tersedia untuk dicetak.", false);
        } catch (SQLException e) {
            btnTampilkanBukti.setEnabled(false);
            aturPesanBukti("Gagal memuat daftar transaksi. Periksa koneksi atau konfigurasi database.", true);
            lblPesanBukti.setToolTipText(e.getMessage());
        }
    }

    private void tampilkanBukti() {
        Object pilihan = cmbNomor.getSelectedItem();
        if (pilihan == null || PLACEHOLDER_NOMOR.equals(pilihan)) {
            bersihkanBukti();
            aturPesanBukti("Pilih nomor peminjaman terlebih dahulu.", true);
            cmbNomor.requestFocusInWindow();
            return;
        }

        try {
            Peminjaman peminjaman = laporanService.buktiPeminjaman(pilihan.toString());
            if (peminjaman == null) {
                bersihkanBukti();
                aturPesanBukti("Transaksi tidak ditemukan.", true);
                return;
            }
            buktiTerpilih = peminjaman;
            nomorTampil = peminjaman.getNoPeminjaman();
            isiBukti(peminjaman);
            aturPesanBukti("Bukti peminjaman siap dicetak atau diekspor.", false);
        } catch (SQLException e) {
            bersihkanBukti();
            aturPesanBukti("Gagal memuat bukti peminjaman. Periksa koneksi database lalu coba lagi.", true);
            lblPesanBukti.setToolTipText(e.getMessage());
        }
    }

    private void isiBukti(Peminjaman peminjaman) {
        modelBukti.setRowCount(0);
        for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
            modelBukti.addRow(new Object[]{
                    detail.getKoleksi().getKode(),
                    detail.getKoleksi().getNama(),
                    detail.getJumlah(),
                    FormatData.tanggal(detail.getTglKembali()),
                    FormatData.rupiah(detail.getDenda())
            });
        }

        lblInfoBukti.setText("<html><b>" + FormatData.escapeHtml(peminjaman.getNoPeminjaman()) + "</b>"
                + " &nbsp;|&nbsp; Tanggal: " + FormatData.tanggal(peminjaman.getTanggal())
                + " &nbsp;|&nbsp; Anggota: " + FormatData.escapeHtml(peminjaman.getAnggota().getNama())
                + " (" + FormatData.escapeHtml(peminjaman.getAnggota().getJenis()) + ")"
                + " &nbsp;|&nbsp; Petugas: " + FormatData.escapeHtml(peminjaman.getPetugas().getNama())
                + " &nbsp;|&nbsp; Status: "
                + FormatData.escapeHtml(InfoPeminjaman.statusTampil(peminjaman, LocalDate.now()))
                + "</html>");
        lblTotalDendaBukti.setText("Total denda: "
                + FormatData.rupiah(LaporanService.totalDendaTersimpan(peminjaman)));
        btnCetakBukti.setEnabled(true);
        btnEksporBukti.setEnabled(true);
    }

    private void bersihkanBukti() {
        buktiTerpilih = null;
        nomorTampil = null;
        modelBukti.setRowCount(0);
        lblInfoBukti.setText("Pilih nomor peminjaman lalu klik Tampilkan untuk melihat rincian.");
        lblTotalDendaBukti.setText("Total denda: -");
        btnCetakBukti.setEnabled(false);
        btnEksporBukti.setEnabled(false);
    }

    private void cetakBukti() {
        if (buktiTerpilih == null) {
            aturPesanBukti("Tampilkan bukti peminjaman sebelum mencetak.", true);
            return;
        }
        String header = buatHeaderBukti(buktiTerpilih);
        String footer = "Total denda: "
                + FormatData.rupiah(LaporanService.totalDendaTersimpan(buktiTerpilih))
                + " | Halaman {0}";
        try {
            boolean selesai = tblBukti.print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(header), new MessageFormat(footer));
            if (selesai) {
                aturPesanBukti("Bukti peminjaman dikirim ke pencetak.", false);
            }
        } catch (PrinterException e) {
            aturPesanBukti("Tidak dapat mencetak. Periksa printer yang tersedia lalu coba lagi.", true);
            lblPesanBukti.setToolTipText(e.getMessage());
        }
    }

    private String buatHeaderBukti(Peminjaman peminjaman) {
        return "BUKTI PEMINJAMAN " + peminjaman.getNoPeminjaman()
                + " - " + peminjaman.getAnggota().getNama()
                + " - " + FormatData.tanggal(peminjaman.getTanggal())
                + " - Petugas: " + peminjaman.getPetugas().getNama()
                + " - Status: " + InfoPeminjaman.statusTampil(peminjaman, LocalDate.now());
    }

    private void pilihEksporBukti() {
        if (buktiTerpilih == null) {
            aturPesanBukti("Tampilkan bukti peminjaman sebelum mengekspor PDF.", true);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Bukti Peminjaman");
        chooser.setSelectedFile(new File("Bukti-" + buktiTerpilih.getNoPeminjaman() + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            eksporBuktiKe(pastikanEkstensiPdf(chooser.getSelectedFile()));
        }
    }

    private void eksporBuktiKe(File file) {
        if (buktiTerpilih == null) {
            aturPesanBukti("Tampilkan bukti peminjaman sebelum mengekspor PDF.", true);
            return;
        }
        try {
            LaporanPdf.tulisBukti(file, buktiTerpilih);
            aturPesanBukti("PDF berhasil disimpan: " + file.getAbsolutePath(), false);
        } catch (IOException | IllegalArgumentException e) {
            aturPesanBukti("Gagal membuat PDF bukti. Pastikan lokasi penyimpanan dapat ditulis.", true);
            lblPesanBukti.setToolTipText(e.getMessage());
        }
    }

    private void tampilkanRekap() {
        try {
            LocalDate awal = laporanService.parseTanggal(txtTanggalAwal.getText(), "Tanggal awal");
            LocalDate akhir = laporanService.parseTanggal(txtTanggalAkhir.getText(), "Tanggal akhir");
            List<RekapAnggota> hasil = laporanService.rekapPeriode(awal, akhir);

            periodeAwal = awal;
            periodeAkhir = akhir;
            rekapTerpilih = hasil;

            modelRekap.setRowCount(0);
            for (RekapAnggota baris : hasil) {
                modelRekap.addRow(new Object[]{
                        baris.getNama(),
                        baris.getJenis(),
                        baris.getJumlahTransaksi(),
                        baris.getTotalKoleksi(),
                        FormatData.rupiah(baris.getTotalDenda())
                });
            }

            lblTotalRekap.setText("Total: " + LaporanService.totalTransaksi(hasil) + " transaksi, "
                    + LaporanService.totalKoleksi(hasil) + " koleksi, "
                    + FormatData.rupiah(LaporanService.totalDenda(hasil)));

            boolean adaData = !hasil.isEmpty();
            btnCetakRekap.setEnabled(adaData);
            btnEksporRekap.setEnabled(adaData);
            if (adaData) {
                aturPesanRekap(hasil.size() + " anggota memiliki transaksi pada periode ini.", false);
            } else {
                aturPesanRekap("Tidak ada transaksi pada periode tersebut.", false);
            }
        } catch (IllegalArgumentException e) {
            bersihkanRekap();
            aturPesanRekap(e.getMessage(), true);
        } catch (SQLException e) {
            bersihkanRekap();
            aturPesanRekap("Gagal memuat rekap dari database. Periksa koneksi atau konfigurasi lalu coba lagi.", true);
            lblPesanRekap.setToolTipText(e.getMessage());
        }
    }

    private void bersihkanRekap() {
        periodeAwal = null;
        periodeAkhir = null;
        rekapTerpilih = Collections.emptyList();
        modelRekap.setRowCount(0);
        lblTotalRekap.setText("Total: -");
        btnCetakRekap.setEnabled(false);
        btnEksporRekap.setEnabled(false);
    }

    private void cetakRekap() {
        if (rekapTerpilih.isEmpty() || periodeAwal == null || periodeAkhir == null) {
            aturPesanRekap("Tampilkan rekap periode sebelum mencetak.", true);
            return;
        }
        String header = "REKAP PEMINJAMAN PERIODE "
                + FormatData.tanggal(periodeAwal) + " s.d. " + FormatData.tanggal(periodeAkhir);
        String footer = lblTotalRekap.getText() + " | Halaman {0}";
        try {
            boolean selesai = tblRekap.print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(header), new MessageFormat(footer));
            if (selesai) {
                aturPesanRekap("Rekap peminjaman dikirim ke pencetak.", false);
            }
        } catch (PrinterException e) {
            aturPesanRekap("Tidak dapat mencetak. Periksa printer yang tersedia lalu coba lagi.", true);
            lblPesanRekap.setToolTipText(e.getMessage());
        }
    }

    private void pilihEksporRekap() {
        if (rekapTerpilih.isEmpty() || periodeAwal == null || periodeAkhir == null) {
            aturPesanRekap("Tampilkan rekap periode sebelum mengekspor PDF.", true);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Rekap Peminjaman");
        chooser.setSelectedFile(new File("Rekap-Peminjaman-"
                + FormatData.tanggal(periodeAwal) + "-s.d.-" + FormatData.tanggal(periodeAkhir) + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            eksporRekapKe(pastikanEkstensiPdf(chooser.getSelectedFile()));
        }
    }

    private void eksporRekapKe(File file) {
        if (rekapTerpilih.isEmpty() || periodeAwal == null || periodeAkhir == null) {
            aturPesanRekap("Tampilkan rekap periode sebelum mengekspor PDF.", true);
            return;
        }
        try {
            LaporanPdf.tulisRekap(file, periodeAwal, periodeAkhir, rekapTerpilih);
            aturPesanRekap("PDF berhasil disimpan: " + file.getAbsolutePath(), false);
        } catch (IOException | IllegalArgumentException e) {
            aturPesanRekap("Gagal membuat PDF rekap. Pastikan lokasi penyimpanan dapat ditulis.", true);
            lblPesanRekap.setToolTipText(e.getMessage());
        }
    }

    private File pastikanEkstensiPdf(File file) {
        if (file == null) {
            return null;
        }
        if (file.getName().toLowerCase().endsWith(".pdf")) {
            return file;
        }
        return new File(file.getPath() + ".pdf");
    }

    private void aturPesanBukti(String pesan, boolean error) {
        lblPesanBukti.setText(pesan);
        lblPesanBukti.setForeground(error ? Tema.MERAH : Tema.BIRU_TUA);
        lblPesanBukti.setToolTipText(error ? pesan : null);
    }

    private void aturPesanRekap(String pesan, boolean error) {
        lblPesanRekap.setText(pesan);
        lblPesanRekap.setForeground(error ? Tema.MERAH : Tema.BIRU_TUA);
        lblPesanRekap.setToolTipText(error ? pesan : null);
    }

    private void kembaliKeMenu() {
        dispose();
        new FormMenu(petugas).setVisible(true);
    }
}
