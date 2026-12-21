package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import perpustakaan.dao.PetugasDao;
import perpustakaan.model.pengguna.Petugas;

public class FormLogin extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkTampilkanPassword;
    private JButton btnMasuk;
    private JLabel lblPesan;

    private final PetugasDao petugasDao = new PetugasDao();

    public FormLogin() {
        setTitle("Login Petugas - Perpustakaan Prodi");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.ABU_LATAR);

        add(buatPanelIdentitas(), BorderLayout.WEST);
        add(buatPanelForm(), BorderLayout.CENTER);
    }

    private JPanel buatPanelIdentitas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.BIRU_TUA);
        panel.setPreferredSize(new Dimension(380, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(36, 34, 32, 34));

        JPanel panelAtas = new JPanel();
        panelAtas.setOpaque(false);
        panelAtas.setLayout(new BoxLayout(panelAtas, BoxLayout.Y_AXIS));

        JLabel lblMerek = new JLabel("Perpustakaan Prodi");
        lblMerek.setFont(new Font(Tema.FONT_JUDUL_BESAR.getFamily(), Font.BOLD, 26));
        lblMerek.setForeground(Color.WHITE);
        lblMerek.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSubMerek = new JLabel("Sistem Perpustakaan Program Studi");
        lblSubMerek.setFont(Tema.FONT_LABEL);
        lblSubMerek.setForeground(new Color(0xD6DCE4));
        lblSubMerek.setAlignmentX(LEFT_ALIGNMENT);

        panelAtas.add(lblMerek);
        panelAtas.add(Box.createVerticalStrut(6));
        panelAtas.add(lblSubMerek);
        panel.add(panelAtas, BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new GridBagLayout());
        panelTengah.setOpaque(false);

        JPanel panelAjak = new JPanel();
        panelAjak.setOpaque(false);
        panelAjak.setLayout(new BoxLayout(panelAjak, BoxLayout.Y_AXIS));

        JLabel lblAjak = new JLabel("Kelola data anggota");
        lblAjak.setFont(new Font(Tema.FONT_JUDUL.getFamily(), Font.BOLD, 24));
        lblAjak.setForeground(Color.WHITE);
        lblAjak.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblAjakLanjut = new JLabel("dan koleksi dengan rapi.");
        lblAjakLanjut.setFont(new Font(Tema.FONT_JUDUL.getFamily(), Font.BOLD, 24));
        lblAjakLanjut.setForeground(Color.WHITE);
        lblAjakLanjut.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblAjakSub = new JLabel("Sistem administrasi untuk petugas");
        lblAjakSub.setFont(Tema.FONT_ISIAN);
        lblAjakSub.setForeground(new Color(0xD6DCE4));
        lblAjakSub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblAjakSubLanjut = new JLabel("perpustakaan program studi.");
        lblAjakSubLanjut.setFont(Tema.FONT_ISIAN);
        lblAjakSubLanjut.setForeground(new Color(0xD6DCE4));
        lblAjakSubLanjut.setAlignmentX(LEFT_ALIGNMENT);

        panelAjak.add(lblAjak);
        panelAjak.add(Box.createVerticalStrut(2));
        panelAjak.add(lblAjakLanjut);
        panelAjak.add(Box.createVerticalStrut(14));
        panelAjak.add(lblAjakSub);
        panelAjak.add(Box.createVerticalStrut(2));
        panelAjak.add(lblAjakSubLanjut);
        panelTengah.add(panelAjak);
        panel.add(panelTengah, BorderLayout.CENTER);

        JLabel lblCatatan = new JLabel("Gunakan akun petugas yang terdaftar.");
        lblCatatan.setFont(Tema.FONT_KECIL);
        lblCatatan.setForeground(new Color(0xD6DCE4));
        panel.add(lblCatatan, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelForm() {
        JPanel panelKanan = new JPanel(new GridBagLayout());
        panelKanan.setBackground(Tema.ABU_LATAR);
        panelKanan.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));

        JPanel kartu = Tema.kartuPutih(30);
        kartu.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblJudul = new JLabel("Login Petugas");
        lblJudul.setFont(Tema.FONT_JUDUL);
        lblJudul.setForeground(Tema.BIRU_TUA);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        kartu.add(lblJudul, gbc);

        JLabel lblSub = new JLabel("Masuk untuk mengelola data perpustakaan.");
        lblSub.setFont(Tema.FONT_ISIAN);
        lblSub.setForeground(Tema.TEKS_SEKUNDER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        kartu.add(lblSub, gbc);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(Tema.FONT_LABEL);
        lblUsername.setForeground(Tema.TEKS_SEKUNDER);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        kartu.add(lblUsername, gbc);

        txtUsername = Tema.buatField();
        lblUsername.setLabelFor(txtUsername);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        kartu.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(Tema.FONT_LABEL);
        lblPassword.setForeground(Tema.TEKS_SEKUNDER);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        kartu.add(lblPassword, gbc);

        txtPassword = Tema.buatFieldSandi();
        lblPassword.setLabelFor(txtPassword);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        kartu.add(txtPassword, gbc);

        lblPesan = new JLabel(" ");
        lblPesan.setFont(Tema.FONT_LABEL);
        lblPesan.setForeground(Tema.MERAH);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        kartu.add(lblPesan, gbc);

        chkTampilkanPassword = new JCheckBox("Tampilkan password");
        chkTampilkanPassword.setOpaque(false);
        chkTampilkanPassword.setFont(Tema.FONT_LABEL);
        chkTampilkanPassword.setForeground(Tema.TEKS_SEKUNDER);
        chkTampilkanPassword.setFocusPainted(false);
        chkTampilkanPassword.setBorder(new EmptyBorder(0, 0, 0, 0));
        chkTampilkanPassword.addItemListener(e -> {
            char echoAwal = txtPassword.getEchoChar();
            if (chkTampilkanPassword.isSelected()) {
                if (echoAwal != 0) {
                    txtPassword.putClientProperty("echoAwal", echoAwal);
                }
                txtPassword.setEchoChar((char) 0);
            } else {
                Object tersimpan = txtPassword.getClientProperty("echoAwal");
                txtPassword.setEchoChar(tersimpan instanceof Character ? (Character) tersimpan : '\u2022');
            }
        });
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 10, 0);
        kartu.add(chkTampilkanPassword, gbc);

        btnMasuk = Tema.tombolUtama("Masuk");
        btnMasuk.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 0, 0);
        kartu.add(btnMasuk, gbc);

        GridBagConstraints gbcKartu = new GridBagConstraints();
        gbcKartu.gridx = 0;
        gbcKartu.gridy = 0;
        gbcKartu.weightx = 1.0;
        gbcKartu.fill = GridBagConstraints.HORIZONTAL;
        gbcKartu.anchor = GridBagConstraints.CENTER;
        panelKanan.add(kartu, gbcKartu);

        btnMasuk.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnMasuk);
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
        return panelKanan;
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            if (username.isEmpty()) {
                tampilkanPesan("Username wajib diisi.");
                txtUsername.requestFocusInWindow();
            } else {
                tampilkanPesan("Password wajib diisi.");
                txtPassword.requestFocusInWindow();
            }
            return;
        }

        try {
            Petugas petugas = petugasDao.cariByUsername(username);
            if (petugas == null || !petugas.getPassword().equals(password)) {
                tampilkanPesan("Username atau password salah.");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }
            dispose();
            new FormMenu(petugas).setVisible(true);
        } catch (SQLException e) {
            lblPesan.setText("Tidak dapat terhubung ke database. Periksa pengaturan koneksi lalu coba lagi.");
            lblPesan.setToolTipText(e.getMessage());
        }
    }

    private void tampilkanPesan(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.setToolTipText(pesan);
    }
}
