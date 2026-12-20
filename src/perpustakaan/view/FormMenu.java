package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import perpustakaan.model.pengguna.Petugas;

public class FormMenu extends JFrame {
    private final Petugas petugas;
    private JButton btnAnggota;
    private JButton btnKoleksi;
    private JButton btnKeluar;
    private JButton btnBukaAnggota;
    private JButton btnBukaKoleksi;

    public FormMenu(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Perpustakaan Prodi");
        setSize(920, 600);
        setMinimumSize(new Dimension(820, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0xF4F6F8));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(0x1F3A5F));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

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

        JLabel lblPetugas = new JLabel("Petugas: " + petugas.getNama());
        lblPetugas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPetugas.setForeground(Color.WHITE);

        panelHeader.add(panelJudul, BorderLayout.WEST);
        panelHeader.add(lblPetugas, BorderLayout.EAST);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelSidebar = new JPanel();
        panelSidebar.setBackground(new Color(0x1F3A5F));
        panelSidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));
        panelSidebar.setLayout(new BoxLayout(panelSidebar, BoxLayout.Y_AXIS));
        panelSidebar.setPreferredSize(new Dimension(210, 0));

        JLabel lblMenu = new JLabel("MENU");
        lblMenu.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblMenu.setForeground(new Color(0xD6DCE4));
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelSidebar.add(lblMenu);
        panelSidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        btnAnggota = new JButton("Data Anggota");
        btnAnggota.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAnggota.setBackground(new Color(0xF4F6F8));
        btnAnggota.setForeground(new Color(0x1F3A5F));
        btnAnggota.setFocusPainted(false);
        btnAnggota.setHorizontalAlignment(SwingConstants.LEFT);
        btnAnggota.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAnggota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAnggota.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        btnAnggota.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panelSidebar.add(btnAnggota);
        panelSidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        btnKoleksi = new JButton("Data Koleksi");
        btnKoleksi.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnKoleksi.setBackground(new Color(0xF4F6F8));
        btnKoleksi.setForeground(new Color(0x1F3A5F));
        btnKoleksi.setFocusPainted(false);
        btnKoleksi.setHorizontalAlignment(SwingConstants.LEFT);
        btnKoleksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnKoleksi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnKoleksi.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        btnKoleksi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panelSidebar.add(btnKoleksi);

        panelSidebar.add(Box.createVerticalGlue());

        btnKeluar = new JButton("Keluar");
        btnKeluar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnKeluar.setBackground(new Color(0x1F3A5F));
        btnKeluar.setForeground(Color.WHITE);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setHorizontalAlignment(SwingConstants.LEFT);
        btnKeluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnKeluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnKeluar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        btnKeluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panelSidebar.add(btnKeluar);

        add(panelSidebar, BorderLayout.WEST);

        JPanel panelKonten = new JPanel(new BorderLayout());
        panelKonten.setBackground(new Color(0xF4F6F8));
        panelKonten.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        JPanel panelKartu = new JPanel();
        panelKartu.setBackground(Color.WHITE);
        panelKartu.setLayout(new BoxLayout(panelKartu, BoxLayout.Y_AXIS));
        panelKartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD6DCE4)),
                BorderFactory.createEmptyBorder(24, 26, 24, 26)));

        JLabel lblKartuJudul = new JLabel("Menu Utama");
        lblKartuJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblKartuJudul.setForeground(new Color(0x1F3A5F));
        lblKartuJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKartuIsi = new JLabel("Kelola data anggota dan koleksi perpustakaan prodi.");
        lblKartuIsi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblKartuIsi.setForeground(new Color(0x4B5563));
        lblKartuIsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnBukaAnggota = new JButton("Buka Data Anggota");
        btnBukaAnggota.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnBukaAnggota.setBackground(new Color(0xB45309));
        btnBukaAnggota.setForeground(Color.WHITE);
        btnBukaAnggota.setFocusPainted(false);
        btnBukaAnggota.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBukaAnggota.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnBukaAnggota.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnBukaKoleksi = new JButton("Buka Data Koleksi");
        btnBukaKoleksi.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnBukaKoleksi.setBackground(new Color(0xB45309));
        btnBukaKoleksi.setForeground(Color.WHITE);
        btnBukaKoleksi.setFocusPainted(false);
        btnBukaKoleksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBukaKoleksi.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnBukaKoleksi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panelKartu.add(lblKartuJudul);
        panelKartu.add(Box.createRigidArea(new Dimension(0, 6)));
        panelKartu.add(lblKartuIsi);
        panelKartu.add(Box.createRigidArea(new Dimension(0, 20)));
        panelKartu.add(btnBukaAnggota);
        panelKartu.add(Box.createRigidArea(new Dimension(0, 10)));
        panelKartu.add(btnBukaKoleksi);

        panelKonten.add(panelKartu, BorderLayout.NORTH);
        add(panelKonten, BorderLayout.CENTER);

        btnAnggota.addActionListener(e -> bukaFormAnggota());
        btnKoleksi.addActionListener(e -> bukaFormKoleksi());
        btnBukaAnggota.addActionListener(e -> bukaFormAnggota());
        btnBukaKoleksi.addActionListener(e -> bukaFormKoleksi());
        btnKeluar.addActionListener(e -> keluar());
    }

    private void bukaFormAnggota() {
        new FormAnggota(petugas).setVisible(true);
    }

    private void bukaFormKoleksi() {
        new FormKoleksi(petugas).setVisible(true);
    }

    private void keluar() {
        dispose();
        new FormLogin().setVisible(true);
    }
}
