package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

import perpustakaan.dao.PetugasDao;
import perpustakaan.model.pengguna.Petugas;

public class FormLogin extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnMasuk;
    private JLabel lblPesan;

    private final PetugasDao petugasDao = new PetugasDao();

    public FormLogin() {
        setTitle("Login Petugas - Perpustakaan Prodi");
        setSize(420, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0xF4F6F8));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(0x1F3A5F));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 0, 2));
        panelJudul.setOpaque(false);

        JLabel lblJudul = new JLabel("Perpustakaan Prodi");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Sistem Perpustakaan Program Studi");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(0xD6DCE4));

        panelJudul.add(lblJudul);
        panelJudul.add(lblSub);
        panelHeader.add(panelJudul, BorderLayout.WEST);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelPembungkus = new JPanel(new GridBagLayout());
        panelPembungkus.setBackground(new Color(0xF4F6F8));
        panelPembungkus.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 6, 0);

        JLabel lblForm = new JLabel("Login Petugas");
        lblForm.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblForm.setForeground(new Color(0x1F3A5F));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        panelForm.add(lblForm, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblUsername.setForeground(new Color(0x4B5563));
        panelForm.add(lblUsername, gbc);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        panelForm.add(txtUsername, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPassword.setForeground(new Color(0x4B5563));
        panelForm.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        panelForm.add(txtPassword, gbc);

        lblPesan = new JLabel(" ");
        lblPesan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPesan.setForeground(new Color(0xB91C1C));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        panelForm.add(lblPesan, gbc);

        btnMasuk = new JButton("Masuk");
        btnMasuk.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnMasuk.setBackground(new Color(0xB45309));
        btnMasuk.setForeground(Color.WHITE);
        btnMasuk.setFocusPainted(false);
        btnMasuk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMasuk.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelForm.add(btnMasuk, gbc);

        panelPembungkus.add(panelForm);
        add(panelPembungkus, BorderLayout.CENTER);

        btnMasuk.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnMasuk);
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            tampilkanPesan("Username dan password wajib diisi.");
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
            tampilkanPesan("Gagal terhubung ke database: " + e.getMessage());
        }
    }

    private void tampilkanPesan(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.setToolTipText(pesan);
    }
}
