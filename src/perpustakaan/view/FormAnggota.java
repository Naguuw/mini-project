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

import perpustakaan.dao.AnggotaDao;
import perpustakaan.model.pengguna.Anggota;
import perpustakaan.model.pengguna.Dosen;
import perpustakaan.model.pengguna.Mahasiswa;
import perpustakaan.model.pengguna.Petugas;
import perpustakaan.util.KesalahanIsian;
import perpustakaan.util.ValidasiAnggota;

public class FormAnggota extends JFrame {
    private JTextField txtCari;
    private JButton btnCari;
    private JButton btnTampilSemua;
    private JTable tblAnggota;
    private DefaultTableModel modelTabel;
    private CardLayout kartuTabel;
    private JPanel panelTabelIsi;
    private JLabel lblTabelKosong;

    private JLabel lblMode;
    private JLabel lblStatus;
    private JLabel lblKunci;
    private JComboBox<String> cmbJenis;
    private JTextField txtNama;
    private JTextField txtNoHp;
    private JPanel panelKartu;
    private CardLayout kartuJenis;
    private JTextField txtNim;
    private JTextField txtProdi;
    private JTextField txtAngkatan;
    private JTextField txtNidn;
    private JTextField txtUnit;
    private JTextField txtJabatan;

    private JButton btnTambah;
    private JButton btnSimpan;
    private JButton btnHapus;
    private JLabel lblPesan;

    private final Petugas petugas;
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final List<Anggota> daftarAnggota = new ArrayList<>();
    private int idTerpilih = 0;
    private String snapshotAwal = "";
    private int barisTerpilih = -1;
    private boolean mengabaikanSeleksi = false;
    private boolean memuatTabel = false;
    private boolean mengisiForm = false;
    private boolean sudahMencobaSimpan = false;

    public FormAnggota(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Data Anggota - Perpustakaan Prodi");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        Tema.aturUkuranFrame(this, 1220, 790, 1000, 640);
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

        JLabel lblJudul = new JLabel("Data Anggota");
        lblJudul.setFont(Tema.FONT_JUDUL_BESAR);
        lblJudul.setForeground(Tema.BIRU_TUA);
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSubJudul = new JLabel("Kelola data mahasiswa dan dosen perpustakaan prodi.");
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
            aturPesan("Isi data anggota baru, lalu klik Simpan.", false);
            txtNama.requestFocusInWindow();
        });
        btnSimpan.addActionListener(e -> simpanAnggota());
        btnHapus.addActionListener(e -> hapusAnggota());
        tblAnggota.getSelectionModel().addListSelectionListener(e -> {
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

        JLabel lblCari = new JLabel("Cari nama, NIM, atau NIDN");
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
                new Object[]{"Jenis", "Nama", "No. HP", "NIM / NIDN", "Prodi / Unit", "Angkatan / Jabatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblAnggota = new JTable(modelTabel);
        Tema.gayaTabel(tblAnggota);
        tblAnggota.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAnggota.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblAnggota.getColumnModel().getColumn(0).setPreferredWidth(90);
        tblAnggota.getColumnModel().getColumn(1).setPreferredWidth(230);
        tblAnggota.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblAnggota.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblAnggota.getColumnModel().getColumn(4).setPreferredWidth(200);
        tblAnggota.getColumnModel().getColumn(5).setPreferredWidth(150);

        JScrollPane scrollPane = new JScrollPane(tblAnggota);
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

        JLabel lblForm = new JLabel("Form Anggota");
        lblForm.setFont(Tema.FONT_SEKSI);
        lblForm.setForeground(Tema.BIRU_TUA);

        lblMode = new JLabel("Mode: Tambah Anggota");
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
                "Pilih baris tabel untuk mengubah data atau isi untuk menambah anggota baru."), BorderLayout.EAST);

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

        cmbJenis = Tema.buatComboBox("Mahasiswa", "Dosen");
        txtNama = Tema.buatField();
        txtNoHp = Tema.buatField();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 0.22;
        gbc.insets = new Insets(0, 0, 10, 16);
        panelIsian.add(buatGrup("Jenis Anggota", cmbJenis), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.48;
        panelIsian.add(buatGrup("Nama", txtNama), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.30;
        gbc.insets = new Insets(0, 0, 10, 0);
        panelIsian.add(buatGrup("No. HP", txtNoHp), gbc);

        kartuJenis = new CardLayout();
        panelKartu = new JPanel(kartuJenis);
        panelKartu.setOpaque(false);

        JPanel panelMahasiswa = new JPanel(new GridBagLayout());
        panelMahasiswa.setOpaque(false);
        txtNim = Tema.buatField();
        txtProdi = Tema.buatField();
        txtAngkatan = Tema.buatField();
        tambahField(panelMahasiswa, "NIM", txtNim, 0, 0.30, false);
        tambahField(panelMahasiswa, "Program Studi", txtProdi, 1, 0.45, false);
        tambahField(panelMahasiswa, "Angkatan", txtAngkatan, 2, 0.25, true);

        JPanel panelDosen = new JPanel(new GridBagLayout());
        panelDosen.setOpaque(false);
        txtNidn = Tema.buatField();
        txtUnit = Tema.buatField();
        txtJabatan = Tema.buatField();
        tambahField(panelDosen, "NIDN", txtNidn, 0, 0.30, false);
        tambahField(panelDosen, "Unit", txtUnit, 1, 0.45, false);
        tambahField(panelDosen, "Jabatan", txtJabatan, 2, 0.25, true);

        panelKartu.add(panelMahasiswa, "Mahasiswa");
        panelKartu.add(panelDosen, "Dosen");

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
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
        JTextField[] fields = {txtNama, txtNoHp, txtNim, txtProdi, txtAngkatan, txtNidn, txtUnit, txtJabatan};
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
                + txtNama.getText() + "|" + txtNoHp.getText() + "|"
                + txtNim.getText() + "|" + txtProdi.getText() + "|" + txtAngkatan.getText() + "|"
                + txtNidn.getText() + "|" + txtUnit.getText() + "|" + txtJabatan.getText();
    }

    private void muatData(String kataKunci) {
        try {
            daftarAnggota.clear();
            if (kataKunci == null || kataKunci.trim().isEmpty()) {
                daftarAnggota.addAll(anggotaDao.cariSemua());
            } else {
                daftarAnggota.addAll(anggotaDao.cari(kataKunci.trim()));
            }

            memuatTabel = true;
            try {
            modelTabel.setRowCount(0);
            for (Anggota anggota : daftarAnggota) {
                String nomorInduk = "";
                String unit = "";
                String keterangan = "";

                if (anggota instanceof Mahasiswa) {
                    Mahasiswa mahasiswa = (Mahasiswa) anggota;
                    nomorInduk = mahasiswa.getNim();
                    unit = mahasiswa.getProdi();
                    keterangan = String.valueOf(mahasiswa.getAngkatan());
                } else if (anggota instanceof Dosen) {
                    Dosen dosen = (Dosen) anggota;
                    nomorInduk = dosen.getNidn();
                    unit = dosen.getUnit();
                    keterangan = dosen.getJabatan();
                }

                modelTabel.addRow(new Object[]{
                        anggota.getJenis(),
                        anggota.getNama(),
                        anggota.getNoHp(),
                        nomorInduk,
                        unit,
                        keterangan
                });
            }
            } finally {
                memuatTabel = false;
            }

            boolean adaKataKunci = kataKunci != null && !kataKunci.trim().isEmpty();
            if (daftarAnggota.isEmpty()) {
                if (adaKataKunci) {
                    lblTabelKosong.setText("<html><center><b>Tidak ada hasil</b><br>"
                            + "Coba kata kunci lain atau klik Tampilkan Semua.</center></html>");
                    aturPesan("Data anggota dengan kata kunci tersebut tidak ditemukan.", false);
                } else {
                    lblTabelKosong.setText("<html><center><b>Belum ada data anggota</b><br>"
                            + "Isi form di bawah untuk menambah anggota baru.</center></html>");
                    aturPesan("Belum ada data anggota.", false);
                }
                kartuTabel.show(panelTabelIsi, "kosong");
            } else {
                kartuTabel.show(panelTabelIsi, "tabel");
                aturPesan(daftarAnggota.size() + " data anggota ditampilkan.", false);
            }
            siapkanDataBaru();
        } catch (SQLException e) {
            memuatTabel = true;
            try {
                daftarAnggota.clear();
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
        int barisBaru = tblAnggota.getSelectedRow();
        if (barisBaru < 0 || barisBaru >= daftarAnggota.size()) {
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
            if (barisTerpilih >= 0 && barisTerpilih < tblAnggota.getRowCount()) {
                tblAnggota.setRowSelectionInterval(barisTerpilih, barisTerpilih);
            } else {
                tblAnggota.clearSelection();
            }
        } finally {
            mengabaikanSeleksi = false;
        }
    }

    private void isiFormDariTabel() {
        int baris = tblAnggota.getSelectedRow();
        if (baris < 0 || baris >= daftarAnggota.size()) {
            return;
        }

        Anggota anggota = daftarAnggota.get(baris);
        mengisiForm = true;
        try {
            idTerpilih = anggota.getId();
            barisTerpilih = baris;
            txtNama.setText(anggota.getNama());
            txtNoHp.setText(anggota.getNoHp());

            if (anggota instanceof Mahasiswa) {
                Mahasiswa mahasiswa = (Mahasiswa) anggota;
                cmbJenis.setSelectedItem("Mahasiswa");
                txtNim.setText(mahasiswa.getNim());
                txtProdi.setText(mahasiswa.getProdi());
                txtAngkatan.setText(String.valueOf(mahasiswa.getAngkatan()));
                txtNidn.setText("");
                txtUnit.setText("");
                txtJabatan.setText("");
            } else if (anggota instanceof Dosen) {
                Dosen dosen = (Dosen) anggota;
                cmbJenis.setSelectedItem("Dosen");
                txtNidn.setText(dosen.getNidn());
                txtUnit.setText(dosen.getUnit());
                txtJabatan.setText(dosen.getJabatan());
                txtNim.setText("");
                txtProdi.setText("");
                txtAngkatan.setText("");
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
            aturPesan("Data anggota dipilih untuk diubah atau dihapus.", false);
        } finally {
            mengisiForm = false;
        }
        aturKunciAnggota(anggota);
        perbaruiStatusDirty();
    }

    private void siapkanDataBaru() {
        mengisiForm = true;
        mengabaikanSeleksi = true;
        try {
            idTerpilih = 0;
            barisTerpilih = -1;
            tblAnggota.clearSelection();
            cmbJenis.setSelectedIndex(0);
            txtNama.setText("");
            txtNoHp.setText("");
            txtNim.setText("");
            txtProdi.setText("");
            txtAngkatan.setText("");
            txtNidn.setText("");
            txtUnit.setText("");
            txtJabatan.setText("");
            tampilkanJenis();
            snapshotAwal = snapshotForm();
            lblMode.setText("Mode: Tambah Anggota");
            lblMode.setForeground(Tema.JINGGA);
            btnHapus.setEnabled(false);
            btnSimpan.setText("Simpan");
            perbaruiLabelTombolTambah();
            bersihkanTandaError();
            sudahMencobaSimpan = false;
            aturKunciAnggota(null);
        } finally {
            mengabaikanSeleksi = false;
            mengisiForm = false;
        }
        perbaruiStatusDirty();
    }

    private void perbaruiLabelTombolTambah() {
        if (idTerpilih != 0) {
            btnTambah.setText("Batal Ubah");
            btnTambah.setToolTipText("Batalkan perubahan lalu kembali ke mode tambah anggota.");
        } else {
            btnTambah.setText("Kosongkan Form");
            btnTambah.setToolTipText("Kosongkan isian form anggota.");
        }
    }

    private Anggota anggotaAsliTerpilih() {
        for (Anggota anggota : daftarAnggota) {
            if (anggota.getId() == idTerpilih) {
                return anggota;
            }
        }
        return null;
    }

    private void aturKunciAnggota(Anggota anggota) {
        boolean kunci = false;
        if (anggota != null) {
            try {
                kunci = anggotaDao.punyaPinjamanAktif(anggota.getId());
            } catch (SQLException e) {
                kunci = false;
            }
        }
        cmbJenis.setEnabled(!kunci);
        if (kunci) {
            lblKunci.setText("Jenis anggota dikunci karena masih ada pinjaman aktif.");
            lblKunci.setVisible(true);
        } else {
            lblKunci.setText("");
            lblKunci.setVisible(false);
        }
    }

    private Map<String, JTextField> petaFieldAnggota() {
        Map<String, JTextField> peta = new LinkedHashMap<>();
        peta.put("nama", txtNama);
        peta.put("noHp", txtNoHp);
        peta.put("nim", txtNim);
        peta.put("prodi", txtProdi);
        peta.put("angkatan", txtAngkatan);
        peta.put("nidn", txtNidn);
        peta.put("unit", txtUnit);
        peta.put("jabatan", txtJabatan);
        return peta;
    }

    private Map<String, String> petaIsianAnggota() {
        Map<String, String> isian = new LinkedHashMap<>();
        for (Map.Entry<String, JTextField> entry : petaFieldAnggota().entrySet()) {
            isian.put(entry.getKey(), entry.getValue().getText());
        }
        return isian;
    }

    private List<KesalahanIsian> validasiAnggota() {
        return ValidasiAnggota.periksa(String.valueOf(cmbJenis.getSelectedItem()), petaIsianAnggota());
    }

    private void bersihkanTandaError() {
        for (JTextField field : petaFieldAnggota().values()) {
            Tema.tandaiError(field, false);
        }
        Tema.tandaiError(cmbJenis, false);
    }

    private void terapkanTandaError(List<KesalahanIsian> daftar) {
        bersihkanTandaError();
        Map<String, JTextField> peta = petaFieldAnggota();
        for (KesalahanIsian kesalahan : daftar) {
            JTextField field = peta.get(kesalahan.getField());
            if (field != null) {
                Tema.tandaiError(field, true);
            }
        }
    }

    private void perbaruiTandaError() {
        terapkanTandaError(validasiAnggota());
    }

    private void tampilkanJenis() {
        if ("Dosen".equals(cmbJenis.getSelectedItem())) {
            kartuJenis.show(panelKartu, "Dosen");
        } else {
            kartuJenis.show(panelKartu, "Mahasiswa");
        }
    }

    private void muatDataDanPilih(int id) {
        muatData(txtCari.getText());
        int indeks = -1;
        for (int i = 0; i < daftarAnggota.size(); i++) {
            if (daftarAnggota.get(i).getId() == id) {
                indeks = i;
                break;
            }
        }
        if (indeks >= 0) {
            mengabaikanSeleksi = true;
            try {
                tblAnggota.setRowSelectionInterval(indeks, indeks);
            } finally {
                mengabaikanSeleksi = false;
            }
            isiFormDariTabel();
        }
    }

    private void fokusField(String field) {
        JTextField kontrol = petaFieldAnggota().get(field);
        if (kontrol != null) {
            kontrol.requestFocusInWindow();
        }
    }

    private void simpanAnggota() {
        sudahMencobaSimpan = true;
        List<KesalahanIsian> kesalahan = validasiAnggota();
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
            Anggota anggota;
            if ("Dosen".equals(cmbJenis.getSelectedItem())) {
                anggota = new Dosen(idTerpilih, txtNama.getText(), txtNoHp.getText(),
                        txtNidn.getText(), txtUnit.getText(), txtJabatan.getText());
            } else {
                int angkatan = Integer.parseInt(txtAngkatan.getText().trim());
                anggota = new Mahasiswa(idTerpilih, txtNama.getText(), txtNoHp.getText(),
                        txtNim.getText(), txtProdi.getText(), angkatan);
            }

            if (idTerpilih == 0) {
                anggotaDao.simpan(anggota);
                String namaBaru = anggota.getNama();
                sudahMencobaSimpan = false;
                muatData(txtCari.getText());
                aturPesan("Berhasil: Data anggota " + namaBaru + " berhasil ditambahkan.", false);
            } else {
                anggotaDao.ubah(anggota);
                String namaBaru = anggota.getNama();
                sudahMencobaSimpan = false;
                muatDataDanPilih(idTerpilih);
                aturPesan("Berhasil: Data anggota " + namaBaru + " berhasil diperbarui.", false);
            }
        } catch (IllegalArgumentException e) {
            aturPesan(e.getMessage(), true);
            fokusFieldBermasalah(e.getMessage());
        } catch (SQLException e) {
            aturPesan("Gagal menyimpan anggota. Periksa koneksi database lalu coba lagi.", true);
        }
    }

    private void fokusFieldBermasalah(String pesan) {
        String teks = pesan == null ? "" : pesan.toLowerCase();
        if (teks.contains("nama")) {
            txtNama.requestFocusInWindow();
        } else if (teks.contains("no. hp")) {
            txtNoHp.requestFocusInWindow();
        } else if (teks.contains("nim")) {
            txtNim.requestFocusInWindow();
        } else if (teks.contains("program studi")) {
            txtProdi.requestFocusInWindow();
        } else if (teks.contains("angkatan")) {
            txtAngkatan.requestFocusInWindow();
        } else if (teks.contains("nidn")) {
            txtNidn.requestFocusInWindow();
        } else if (teks.contains("unit")) {
            txtUnit.requestFocusInWindow();
        } else if (teks.contains("jabatan")) {
            txtJabatan.requestFocusInWindow();
        }
    }

    private void hapusAnggota() {
        if (idTerpilih == 0) {
            aturPesan("Pilih data anggota yang akan dihapus.", true);
            return;
        }

        Anggota asli = anggotaAsliTerpilih();
        if (asli == null) {
            aturPesan("Data anggota yang dipilih tidak ditemukan. Muat ulang data lalu coba lagi.", true);
            return;
        }

        String pesan = "Hapus anggota " + asli.getNama() + "?";
        if (adaPerubahan()) {
            pesan += "\nPerubahan yang belum disimpan akan dibuang dan tidak ikut disimpan.";
        }
        if (!Tema.konfirmasiAksi(this, pesan, "Konfirmasi Hapus", "Hapus")) {
            return;
        }

        String namaDihapus = asli.getNama();
        try {
            anggotaDao.hapus(asli.getId());
            muatData(txtCari.getText());
            aturPesan("Berhasil: Data anggota " + namaDihapus + " berhasil dihapus.", false);
        } catch (SQLException e) {
            String pesanError = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (pesanError.contains("foreign key") || pesanError.contains("constraint") || pesanError.contains("reference")) {
                aturPesan("Anggota tidak dapat dihapus karena masih dipakai pada data peminjaman.", true);
            } else {
                aturPesan("Gagal menghapus anggota. Periksa koneksi database lalu coba lagi.", true);
            }
        }
    }

    private void aturPesan(String pesan, boolean error) {
        lblPesan.setText(pesan);
        lblPesan.setForeground(error ? Tema.MERAH : Tema.BIRU_TUA);
        lblPesan.setToolTipText(pesan);
    }
}
