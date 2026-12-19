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
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import perpustakaan.dao.AnggotaDao;
import perpustakaan.model.pengguna.Anggota;
import perpustakaan.model.pengguna.Dosen;
import perpustakaan.model.pengguna.Mahasiswa;
import perpustakaan.model.pengguna.Petugas;

public class FormAnggota extends JFrame {
    private JTextField txtCari;
    private JButton btnCari;
    private JButton btnTampilSemua;
    private JTable tblAnggota;
    private DefaultTableModel modelTabel;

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
    private JButton btnBersihkan;
    private JLabel lblPesan;

    private final Petugas petugas;
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final List<Anggota> daftarAnggota = new ArrayList<>();
    private int idTerpilih = 0;

    public FormAnggota(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Data Anggota - Perpustakaan Prodi");
        setSize(1120, 780);
        setMinimumSize(new Dimension(1020, 700));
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

        JLabel lblJudul = new JLabel("Data Anggota");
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
            aturPesan("Isi data anggota baru, lalu klik Simpan.", false);
        });
        btnSimpan.addActionListener(e -> simpanAnggota());
        btnHapus.addActionListener(e -> hapusAnggota());
        btnBersihkan.addActionListener(e -> {
            siapkanDataBaru();
            aturPesan("Form dikosongkan.", false);
        });
        tblAnggota.getSelectionModel().addListSelectionListener(e -> {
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

        JLabel lblCari = new JLabel("Cari nama, NIM, atau NIDN");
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
                new Object[]{"ID", "Jenis", "Nama", "No. HP", "NIM / NIDN", "Prodi / Unit", "Angkatan / Jabatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblAnggota = new JTable(modelTabel);
        tblAnggota.setRowHeight(28);
        tblAnggota.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tblAnggota.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAnggota.setGridColor(new Color(0xD6DCE4));
        tblAnggota.setShowGrid(true);
        tblAnggota.setFillsViewportHeight(true);
        tblAnggota.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblAnggota.getTableHeader().setReorderingAllowed(false);
        tblAnggota.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tblAnggota.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblAnggota.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
        tblAnggota.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        tblAnggota.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblAnggota.getColumnModel().getColumn(1).setPreferredWidth(80);
        tblAnggota.getColumnModel().getColumn(2).setPreferredWidth(190);
        tblAnggota.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblAnggota.getColumnModel().getColumn(4).setPreferredWidth(120);
        tblAnggota.getColumnModel().getColumn(5).setPreferredWidth(170);
        tblAnggota.getColumnModel().getColumn(6).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(tblAnggota);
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

        JLabel lblForm = new JLabel("Form Anggota");
        lblForm.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblForm.setForeground(new Color(0x1F3A5F));
        panelForm.add(lblForm, BorderLayout.NORTH);

        JPanel panelIsian = new JPanel(new GridBagLayout());
        panelIsian.setOpaque(false);

        cmbJenis = new JComboBox<>(new String[]{"Mahasiswa", "Dosen"});
        cmbJenis.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbJenis.setBackground(Color.WHITE);
        txtNama = buatField();
        txtNoHp = buatField();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 6, 8, 6);

        gbc.gridx = 0;
        gbc.weightx = 0.22;
        panelIsian.add(buatGrup("Jenis Anggota", cmbJenis), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.48;
        panelIsian.add(buatGrup("Nama", txtNama), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.30;
        panelIsian.add(buatGrup("No. HP", txtNoHp), gbc);

        kartuJenis = new CardLayout();
        panelKartu = new JPanel(kartuJenis);
        panelKartu.setOpaque(false);

        JPanel panelMahasiswa = new JPanel(new GridBagLayout());
        panelMahasiswa.setOpaque(false);
        txtNim = buatField();
        txtProdi = buatField();
        txtAngkatan = buatField();
        tambahField(panelMahasiswa, "NIM", txtNim, 0, 0.30);
        tambahField(panelMahasiswa, "Program Studi", txtProdi, 1, 0.45);
        tambahField(panelMahasiswa, "Angkatan", txtAngkatan, 2, 0.25);

        JPanel panelDosen = new JPanel(new GridBagLayout());
        panelDosen.setOpaque(false);
        txtNidn = buatField();
        txtUnit = buatField();
        txtJabatan = buatField();
        tambahField(panelDosen, "NIDN", txtNidn, 0, 0.30);
        tambahField(panelDosen, "Unit", txtUnit, 1, 0.45);
        tambahField(panelDosen, "Jabatan", txtJabatan, 2, 0.25);

        panelKartu.add(panelMahasiswa, "Mahasiswa");
        panelKartu.add(panelDosen, "Dosen");

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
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
            daftarAnggota.clear();
            if (kataKunci == null || kataKunci.trim().isEmpty()) {
                daftarAnggota.addAll(anggotaDao.cariSemua());
            } else {
                daftarAnggota.addAll(anggotaDao.cari(kataKunci.trim()));
            }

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
                        anggota.getId(),
                        anggota.getJenis(),
                        anggota.getNama(),
                        anggota.getNoHp(),
                        nomorInduk,
                        unit,
                        keterangan
                });
            }

            if (kataKunci != null && !kataKunci.trim().isEmpty() && daftarAnggota.isEmpty()) {
                aturPesan("Data anggota dengan kata kunci tersebut tidak ditemukan.", false);
            } else if (daftarAnggota.isEmpty()) {
                aturPesan("Belum ada data anggota.", false);
            } else {
                aturPesan(daftarAnggota.size() + " data anggota ditampilkan.", false);
            }
        } catch (SQLException e) {
            daftarAnggota.clear();
            modelTabel.setRowCount(0);
            aturPesan("Gagal memuat data: " + e.getMessage(), true);
        }
    }

    private void isiFormDariTabel() {
        int baris = tblAnggota.getSelectedRow();
        if (baris < 0 || baris >= daftarAnggota.size()) {
            return;
        }

        Anggota anggota = daftarAnggota.get(baris);
        idTerpilih = anggota.getId();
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
        aturPesan("Data anggota dipilih untuk diubah atau dihapus.", false);
    }

    private void siapkanDataBaru() {
        idTerpilih = 0;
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
    }

    private void tampilkanJenis() {
        if ("Dosen".equals(cmbJenis.getSelectedItem())) {
            kartuJenis.show(panelKartu, "Dosen");
        } else {
            kartuJenis.show(panelKartu, "Mahasiswa");
        }
    }

    private void simpanAnggota() {
        try {
            Anggota anggota;
            if ("Dosen".equals(cmbJenis.getSelectedItem())) {
                anggota = new Dosen(idTerpilih, txtNama.getText(), txtNoHp.getText(),
                        txtNidn.getText(), txtUnit.getText(), txtJabatan.getText());
            } else {
                int angkatan;
                try {
                    angkatan = Integer.parseInt(txtAngkatan.getText().trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Angkatan harus berupa angka.");
                }
                anggota = new Mahasiswa(idTerpilih, txtNama.getText(), txtNoHp.getText(),
                        txtNim.getText(), txtProdi.getText(), angkatan);
            }

            if (idTerpilih == 0) {
                anggotaDao.simpan(anggota);
                muatData(txtCari.getText());
                siapkanDataBaru();
                aturPesan("Data anggota berhasil ditambahkan.", false);
            } else {
                anggotaDao.ubah(anggota);
                muatData(txtCari.getText());
                siapkanDataBaru();
                aturPesan("Data anggota berhasil diperbarui.", false);
            }
        } catch (IllegalArgumentException e) {
            aturPesan(e.getMessage(), true);
        } catch (SQLException e) {
            aturPesan("Gagal menyimpan anggota: " + e.getMessage(), true);
        }
    }

    private void hapusAnggota() {
        if (idTerpilih == 0) {
            aturPesan("Pilih data anggota yang akan dihapus.", true);
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus anggota " + txtNama.getText().trim() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            anggotaDao.hapus(idTerpilih);
            muatData(txtCari.getText());
            siapkanDataBaru();
            aturPesan("Data anggota berhasil dihapus.", false);
        } catch (SQLException e) {
            aturPesan("Gagal menghapus anggota: " + e.getMessage(), true);
        }
    }

    private void aturPesan(String pesan, boolean error) {
        lblPesan.setText(pesan);
        lblPesan.setForeground(error ? new Color(0xB91C1C) : new Color(0x1F3A5F));
        lblPesan.setToolTipText(pesan);
    }
}
