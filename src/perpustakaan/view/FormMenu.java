package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.KoleksiDao;
import perpustakaan.model.pengguna.Petugas;

public class FormMenu extends JFrame {
    private JButton btnAnggota;
    private JButton btnKoleksi;
    private JButton btnTransaksi;
    private JButton btnLaporan;
    private JButton btnKeluar;
    private JLabel lblJumlahAnggota;
    private JLabel lblKeteranganAnggota;
    private JLabel lblJumlahKoleksi;
    private JLabel lblKeteranganKoleksi;

    private final Petugas petugas;

    public FormMenu(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Perpustakaan Prodi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Tema.aturUkuranFrame(this, 1120, 720, 900, 600);
        initComponents();
        muatRingkasan();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.ABU_LATAR);

        add(buatHeader(), BorderLayout.NORTH);

        JPanel konten = new JPanel(new BorderLayout(0, 16));
        konten.setBackground(Tema.ABU_LATAR);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel panelJudul = new JPanel();
        panelJudul.setOpaque(false);
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));

        JLabel lblMenu = new JLabel("Menu Utama");
        lblMenu.setFont(Tema.FONT_JUDUL_BESAR);
        lblMenu.setForeground(Tema.BIRU_TUA);
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKeterangan = new JLabel("Pilih modul untuk mengelola data perpustakaan prodi.");
        lblKeterangan.setFont(Tema.FONT_ISIAN);
        lblKeterangan.setForeground(Tema.TEKS_SEKUNDER);
        lblKeterangan.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelJudul.add(lblMenu);
        panelJudul.add(Box.createVerticalStrut(4));
        panelJudul.add(lblKeterangan);
        konten.add(panelJudul, BorderLayout.NORTH);
        konten.add(buatGridBento(), BorderLayout.CENTER);
        add(konten, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Tema.PUTIH);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS_LEMBUT),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));

        JPanel panelMerek = new JPanel();
        panelMerek.setOpaque(false);
        panelMerek.setLayout(new BoxLayout(panelMerek, BoxLayout.Y_AXIS));

        JLabel lblMerek = new JLabel("Perpustakaan Prodi");
        lblMerek.setFont(Tema.FONT_BRAND);
        lblMerek.setForeground(Tema.BIRU_TUA);
        lblMerek.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubMerek = new JLabel("Sistem Perpustakaan Program Studi");
        lblSubMerek.setFont(Tema.FONT_KECIL);
        lblSubMerek.setForeground(Tema.TEKS_SEKUNDER);
        lblSubMerek.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelMerek.add(lblMerek);
        panelMerek.add(Box.createVerticalStrut(2));
        panelMerek.add(lblSubMerek);

        JPanel panelKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        panelKanan.setOpaque(false);

        JPanel panelPetugas = new JPanel(new GridLayout(2, 1, 0, 1));
        panelPetugas.setOpaque(false);

        JLabel lblLabelPetugas = new JLabel("Petugas");
        lblLabelPetugas.setFont(Tema.FONT_KECIL);
        lblLabelPetugas.setForeground(Tema.TEKS_SEKUNDER);
        lblLabelPetugas.setHorizontalAlignment(JLabel.RIGHT);

        JLabel lblNamaPetugas = new JLabel(petugas.getNama());
        lblNamaPetugas.setFont(Tema.FONT_TOMBOL_KECIL);
        lblNamaPetugas.setForeground(Tema.BIRU_TUA);
        lblNamaPetugas.setHorizontalAlignment(JLabel.RIGHT);

        panelPetugas.add(lblLabelPetugas);
        panelPetugas.add(lblNamaPetugas);

        btnKeluar = Tema.tombolSekunder("Keluar");
        btnKeluar.addActionListener(e -> keluar());

        panelKanan.add(panelPetugas);
        panelKanan.add(btnKeluar);

        header.add(panelMerek, BorderLayout.WEST);
        header.add(panelKanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatGridBento() {
        lblJumlahAnggota = new JLabel("--");
        lblKeteranganAnggota = new JLabel("Memuat data...");
        lblJumlahKoleksi = new JLabel("--");
        lblKeteranganKoleksi = new JLabel("Memuat data...");

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        GridBagConstraints atas = new GridBagConstraints();
        atas.gridx = 0;
        atas.gridy = 0;
        atas.gridwidth = 2;
        atas.weightx = 1.0;
        atas.weighty = 0.66;
        atas.fill = GridBagConstraints.BOTH;
        atas.insets = new Insets(0, 0, 8, 0);
        grid.add(buatBagianAtas(), atas);

        GridBagConstraints bawah = new GridBagConstraints();
        bawah.gridx = 0;
        bawah.gridy = 1;
        bawah.gridwidth = 2;
        bawah.weightx = 1.0;
        bawah.weighty = 0.34;
        bawah.fill = GridBagConstraints.BOTH;
        bawah.insets = new Insets(8, 0, 0, 0);
        grid.add(buatBagianBawah(), bawah);
        return grid;
    }

    private JPanel buatBagianBawah() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 0));
        panel.setOpaque(false);
        panel.add(buatKartuTransaksi());
        panel.add(buatKartuLaporan());
        return panel;
    }

    private JPanel buatBagianAtas() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = 0;
        kiri.weightx = 0.5;
        kiri.weighty = 1.0;
        kiri.fill = GridBagConstraints.BOTH;
        kiri.insets = new Insets(0, 0, 0, 8);
        grid.add(buatKartuAnggota(), kiri);

        JPanel kolomKanan = new JPanel(new GridBagLayout());
        kolomKanan.setOpaque(false);

        GridBagConstraints atas = new GridBagConstraints();
        atas.gridx = 0;
        atas.gridy = 0;
        atas.weightx = 1.0;
        atas.weighty = 0.5;
        atas.fill = GridBagConstraints.BOTH;
        atas.insets = new Insets(0, 0, 8, 0);
        kolomKanan.add(buatKartuKoleksi(), atas);

        JPanel barisBawah = new JPanel(new GridLayout(1, 2, 16, 0));
        barisBawah.setOpaque(false);
        barisBawah.add(buatKartuAngka("Anggota", lblJumlahAnggota, lblKeteranganAnggota));
        barisBawah.add(buatKartuAngka("Koleksi", lblJumlahKoleksi, lblKeteranganKoleksi));

        GridBagConstraints bawah = new GridBagConstraints();
        bawah.gridx = 0;
        bawah.gridy = 1;
        bawah.weightx = 1.0;
        bawah.weighty = 0.5;
        bawah.fill = GridBagConstraints.BOTH;
        bawah.insets = new Insets(8, 0, 0, 0);
        kolomKanan.add(barisBawah, bawah);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = 0;
        kanan.weightx = 0.5;
        kanan.weighty = 1.0;
        kanan.fill = GridBagConstraints.BOTH;
        kanan.insets = new Insets(0, 8, 0, 0);
        grid.add(kolomKanan, kanan);
        return grid;
    }

    private JPanel buatKartuAnggota() {
        JPanel kartu = Tema.kartu(Tema.BIRU_LEMBUT, Tema.GARIS_BIRU, 18, 28);
        kartu.setLayout(new BorderLayout(0, 18));

        JPanel panelTeks = new JPanel();
        panelTeks.setOpaque(false);
        panelTeks.setLayout(new BoxLayout(panelTeks, BoxLayout.Y_AXIS));

        JLabel lblKategori = new JLabel("Modul Anggota");
        lblKategori.setFont(Tema.FONT_TOMBOL_KECIL);
        lblKategori.setForeground(Tema.BIRU_TUA);
        lblKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblJudul = new JLabel("Data Anggota");
        lblJudul.setFont(Tema.FONT_KARTU_BESAR);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDeskripsi = new JLabel("Kelola data mahasiswa dan dosen program studi.");
        lblDeskripsi.setFont(Tema.FONT_ISIAN);
        lblDeskripsi.setForeground(Tema.TEKS_SEKUNDER);
        lblDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelTeks.add(lblKategori);
        panelTeks.add(Box.createVerticalStrut(8));
        panelTeks.add(lblJudul);
        panelTeks.add(Box.createVerticalStrut(10));
        panelTeks.add(lblDeskripsi);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombol.setOpaque(false);
        btnAnggota = Tema.tombolNavy("Buka Data Anggota");
        btnAnggota.addActionListener(e -> bukaFormAnggota());
        panelTombol.add(btnAnggota);

        kartu.add(panelTeks, BorderLayout.CENTER);
        kartu.add(panelTombol, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatKartuKoleksi() {
        JPanel kartu = Tema.kartuPutih(20);
        kartu.setLayout(new BorderLayout(0, 10));

        JPanel panelTeks = new JPanel();
        panelTeks.setOpaque(false);
        panelTeks.setLayout(new BoxLayout(panelTeks, BoxLayout.Y_AXIS));

        JLabel lblKategori = new JLabel("Modul Koleksi");
        lblKategori.setFont(Tema.FONT_TOMBOL_KECIL);
        lblKategori.setForeground(Tema.BIRU_TUA);
        lblKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblJudul = new JLabel("Data Koleksi");
        lblJudul.setFont(Tema.FONT_KARTU);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDeskripsi = new JLabel("Kelola buku dan skripsi perpustakaan.");
        lblDeskripsi.setFont(Tema.FONT_ISIAN);
        lblDeskripsi.setForeground(Tema.TEKS_SEKUNDER);
        lblDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelTeks.add(lblKategori);
        panelTeks.add(Box.createVerticalStrut(4));
        panelTeks.add(lblJudul);
        panelTeks.add(Box.createVerticalStrut(6));
        panelTeks.add(lblDeskripsi);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombol.setOpaque(false);
        btnKoleksi = Tema.tombolSekunder("Buka Data Koleksi");
        btnKoleksi.addActionListener(e -> bukaFormKoleksi());
        panelTombol.add(btnKoleksi);

        kartu.add(panelTeks, BorderLayout.CENTER);
        kartu.add(panelTombol, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatKartuTransaksi() {
        JPanel kartu = Tema.kartuPutih(20);
        kartu.setLayout(new BorderLayout(0, 10));

        JPanel panelTeks = new JPanel();
        panelTeks.setOpaque(false);
        panelTeks.setLayout(new BoxLayout(panelTeks, BoxLayout.Y_AXIS));

        JLabel lblKategori = new JLabel("Modul Transaksi");
        lblKategori.setFont(Tema.FONT_TOMBOL_KECIL);
        lblKategori.setForeground(Tema.BIRU_TUA);
        lblKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblJudul = new JLabel("Transaksi Peminjaman");
        lblJudul.setFont(Tema.FONT_KARTU);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDeskripsi = new JLabel("Catat peminjaman baru dan proses pengembalian koleksi.");
        lblDeskripsi.setFont(Tema.FONT_ISIAN);
        lblDeskripsi.setForeground(Tema.TEKS_SEKUNDER);
        lblDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelTeks.add(lblKategori);
        panelTeks.add(Box.createVerticalStrut(4));
        panelTeks.add(lblJudul);
        panelTeks.add(Box.createVerticalStrut(6));
        panelTeks.add(lblDeskripsi);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombol.setOpaque(false);
        btnTransaksi = Tema.tombolUtama("Buka Transaksi Peminjaman");
        btnTransaksi.addActionListener(e -> bukaFormTransaksi());
        panelTombol.add(btnTransaksi);

        kartu.add(panelTeks, BorderLayout.CENTER);
        kartu.add(panelTombol, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatKartuLaporan() {
        JPanel kartu = Tema.kartu(Tema.BIRU_LEMBUT, Tema.GARIS_BIRU, 16, 20);
        kartu.setLayout(new BorderLayout(0, 10));

        JPanel panelTeks = new JPanel();
        panelTeks.setOpaque(false);
        panelTeks.setLayout(new BoxLayout(panelTeks, BoxLayout.Y_AXIS));

        JLabel lblKategori = new JLabel("Modul Laporan");
        lblKategori.setFont(Tema.FONT_TOMBOL_KECIL);
        lblKategori.setForeground(Tema.BIRU_TUA);
        lblKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblJudul = new JLabel("Laporan Peminjaman");
        lblJudul.setFont(Tema.FONT_KARTU);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDeskripsi = new JLabel("Cetak bukti peminjaman dan rekap transaksi per periode.");
        lblDeskripsi.setFont(Tema.FONT_ISIAN);
        lblDeskripsi.setForeground(Tema.TEKS_SEKUNDER);
        lblDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelTeks.add(lblKategori);
        panelTeks.add(Box.createVerticalStrut(4));
        panelTeks.add(lblJudul);
        panelTeks.add(Box.createVerticalStrut(6));
        panelTeks.add(lblDeskripsi);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombol.setOpaque(false);
        btnLaporan = Tema.tombolNavy("Buka Laporan");
        btnLaporan.addActionListener(e -> bukaFormLaporan());
        panelTombol.add(btnLaporan);

        kartu.add(panelTeks, BorderLayout.CENTER);
        kartu.add(panelTombol, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatKartuAngka(String judul, JLabel lblJumlah, JLabel lblKeterangan) {
        JPanel kartu = Tema.kartu(Tema.KREM, Tema.GARIS_KREM, 16, 20);
        kartu.setLayout(new BorderLayout(0, 4));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Tema.FONT_TOMBOL_KECIL);
        lblJudul.setForeground(Tema.TEKS_SEKUNDER);

        lblJumlah.setFont(Tema.FONT_ANGKA);
        lblJumlah.setForeground(Tema.BIRU_TUA);

        lblKeterangan.setFont(Tema.FONT_KECIL);
        lblKeterangan.setForeground(Tema.TEKS_SEKUNDER);

        kartu.add(lblJudul, BorderLayout.NORTH);
        kartu.add(lblJumlah, BorderLayout.CENTER);
        kartu.add(lblKeterangan, BorderLayout.SOUTH);
        return kartu;
    }

    private void muatRingkasan() {
        lblJumlahAnggota.setText("--");
        lblJumlahKoleksi.setText("--");
        lblKeteranganAnggota.setText("Memuat data...");
        lblKeteranganKoleksi.setText("Memuat data...");
        lblKeteranganAnggota.setForeground(Tema.TEKS_SEKUNDER);
        lblKeteranganKoleksi.setForeground(Tema.TEKS_SEKUNDER);

        new SwingWorker<int[], Void>() {
            @Override
            protected int[] doInBackground() throws Exception {
                return new int[]{
                        new AnggotaDao().hitungSemua(),
                        new KoleksiDao().hitungSemua()
                };
            }

            @Override
            protected void done() {
                try {
                    int[] hasil = get();
                    lblJumlahAnggota.setText(String.valueOf(hasil[0]));
                    lblJumlahKoleksi.setText(String.valueOf(hasil[1]));
                    lblKeteranganAnggota.setText("Total anggota terdaftar");
                    lblKeteranganKoleksi.setText("Total judul koleksi terdaftar");
                    lblKeteranganAnggota.setForeground(Tema.TEKS_SEKUNDER);
                    lblKeteranganKoleksi.setForeground(Tema.TEKS_SEKUNDER);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilkanRingkasanGagal();
                } catch (ExecutionException e) {
                    tampilkanRingkasanGagal();
                }
            }
        }.execute();
    }

    private void tampilkanRingkasanGagal() {
        lblJumlahAnggota.setText("--");
        lblJumlahKoleksi.setText("--");
        lblKeteranganAnggota.setText("<html>Gagal memuat data.<br>Periksa koneksi database.</html>");
        lblKeteranganKoleksi.setText("<html>Gagal memuat data.<br>Periksa koneksi database.</html>");
        lblKeteranganAnggota.setForeground(Tema.MERAH);
        lblKeteranganKoleksi.setForeground(Tema.MERAH);
        lblKeteranganAnggota.setToolTipText("Ringkasan tidak tersedia. Menu tetap dapat digunakan.");
        lblKeteranganKoleksi.setToolTipText("Ringkasan tidak tersedia. Menu tetap dapat digunakan.");
    }

    private void bukaFormAnggota() {
        dispose();
        new FormAnggota(petugas).setVisible(true);
    }

    private void bukaFormKoleksi() {
        dispose();
        new FormKoleksi(petugas).setVisible(true);
    }

    private void bukaFormTransaksi() {
        dispose();
        new FormTransaksi(petugas).setVisible(true);
    }

    private void bukaFormLaporan() {
        dispose();
        new FormLaporan(petugas).setVisible(true);
    }

    private void keluar() {
        dispose();
        new FormLogin().setVisible(true);
    }
}
