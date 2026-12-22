package perpustakaan.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public final class Tema {
    public static final Color BIRU_TUA = new Color(0x1F3A5F);
    public static final Color BIRU_TUA_GELAP = new Color(0x162B4D);
    public static final Color BIRU_TUA_TEKAN = new Color(0x10203B);
    public static final Color BIRU_LEMBUT = new Color(0xE8F0FA);
    public static final Color GARIS_BIRU = new Color(0xC8D8EA);
    public static final Color ABU_LATAR = new Color(0xF4F6F8);
    public static final Color PUTIH = Color.WHITE;
    public static final Color GARIS = new Color(0xD6DCE4);
    public static final Color GARIS_LEMBUT = new Color(0xE5EAF0);
    public static final Color GARIS_INPUT = new Color(0x7F8FA3);
    public static final Color TEKS = new Color(0x1B2430);
    public static final Color TEKS_SEKUNDER = new Color(0x4B5563);
    public static final Color JINGGA = new Color(0xB45309);
    public static final Color JINGGA_HOVER = new Color(0x92400E);
    public static final Color JINGGA_TEKAN = new Color(0x7C2D12);
    public static final Color KREM = new Color(0xFDF3E7);
    public static final Color GARIS_KREM = new Color(0xE8CCAA);
    public static final Color MERAH = new Color(0xB91C1C);
    public static final Color MERAH_MUDA = new Color(0xFDECEC);
    public static final Color HIJAU = new Color(0x166534);
    public static final Color HIJAU_MUDA = new Color(0xDCFCE7);
    public static final Color JINGGA_MUDA = new Color(0xFEF3C7);
    public static final Color BARIS_SELANG = new Color(0xF8FAFC);
    public static final Color BARIS_PILIH = new Color(0xDCE6F2);
    public static final Color HOVER_NETRAL = new Color(0xEDF2F7);
    public static final Color TEKAN_NETRAL = new Color(0xE2E8F0);

    public static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 17);
    public static final Font FONT_JUDUL_BESAR = new Font("SansSerif", Font.BOLD, 26);
    public static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_KARTU_BESAR = new Font("SansSerif", Font.BOLD, 30);
    public static final Font FONT_KARTU = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SEKSI = new Font("SansSerif", Font.BOLD, 17);
    public static final Font FONT_ISIAN = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_KECIL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_TOMBOL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TOMBOL_KECIL = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_ANGKA = new Font("SansSerif", Font.BOLD, 38);

    private static final String PROP_ERROR = "perpustakaan.isianError";

    private Tema() {
    }

    public static void aturUkuranFrame(JFrame frame, int lebar, int tinggi, int lebarMin, int tinggiMin) {
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        GraphicsConfiguration konfigurasi = frame.getGraphicsConfiguration();
        Insets inset = konfigurasi != null
                ? Toolkit.getDefaultToolkit().getScreenInsets(konfigurasi)
                : new Insets(0, 0, 0, 0);
        int lebarTersedia = Math.max(640, layar.width - inset.left - inset.right - 32);
        int tinggiTersedia = Math.max(480, layar.height - inset.top - inset.bottom - 48);
        int lebarAkhir = Math.min(lebar, lebarTersedia);
        int tinggiAkhir = Math.min(tinggi, tinggiTersedia);
        frame.setMinimumSize(new Dimension(Math.min(lebarMin, lebarAkhir), Math.min(tinggiMin, tinggiAkhir)));
        frame.setSize(lebarAkhir, tinggiAkhir);
        frame.setLocationRelativeTo(null);
    }

    public static JPanel kartu(Color latar, Color garis, int radius, int padding) {
        return new PanelKartu(latar, garis, radius, padding);
    }

    public static JPanel kartuPutih(int padding) {
        return kartu(PUTIH, GARIS, 16, padding);
    }

    public static JPanel buatGrup(String label, JComponent komponen) {
        return buatGrup(label, komponen, false);
    }

    public static JPanel buatGrup(String label, JComponent komponen, boolean wajib) {
        JPanel grup = new JPanel(new BorderLayout(0, 5));
        grup.setOpaque(false);

        JPanel barisLabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisLabel.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEKS_SEKUNDER);
        lbl.setLabelFor(komponen);
        barisLabel.add(lbl);

        if (wajib) {
            JLabel bintang = new JLabel("*");
            bintang.setFont(FONT_TOMBOL_KECIL);
            bintang.setForeground(MERAH);
            bintang.setBorder(new EmptyBorder(0, 3, 0, 0));
            barisLabel.add(bintang);
        }

        grup.add(barisLabel, BorderLayout.NORTH);
        grup.add(komponen, BorderLayout.CENTER);
        return grup;
    }

    public static JLabel labelKeteranganWajib() {
        JLabel label = new JLabel("<html><span style='color:#B91C1C'>*</span> wajib diisi.</html>");
        label.setFont(FONT_LABEL);
        label.setForeground(TEKS_SEKUNDER);
        return label;
    }

    public static JPanel buatPanelBantuan(String teks) {
        JPanel panel = new JPanel(new BorderLayout(0, 1));
        panel.setOpaque(false);

        JLabel label = new JLabel(teks);
        label.setFont(FONT_LABEL);
        label.setForeground(TEKS_SEKUNDER);

        JPanel barisAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barisAtas.setOpaque(false);
        barisAtas.add(label);

        JPanel barisBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barisBawah.setOpaque(false);
        barisBawah.add(labelKeteranganWajib());

        panel.add(barisAtas, BorderLayout.NORTH);
        panel.add(barisBawah, BorderLayout.SOUTH);
        return panel;
    }

    public static boolean konfirmasiBuang(Component induk, String pesan, String judul) {
        return konfirmasiAksi(induk, pesan, judul, "Buang");
    }

    public static boolean konfirmasiAksi(Component induk, String pesan, String judul, String teksAksi) {
        Object[] opsi = {teksAksi, "Batal"};
        int pilihan = JOptionPane.showOptionDialog(induk, pesan, judul,
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opsi, opsi[1]);
        return pilihan == 0;
    }

    public static JButton tombolUtama(String teks) {
        return new Tombol(teks, JINGGA, JINGGA_HOVER, JINGGA_TEKAN, JINGGA, PUTIH, PUTIH);
    }

    public static JButton tombolNavy(String teks) {
        return new Tombol(teks, BIRU_TUA, BIRU_TUA_GELAP, BIRU_TUA_TEKAN, BIRU_TUA, PUTIH, PUTIH);
    }

    public static JButton tombolSekunder(String teks) {
        return new Tombol(teks, PUTIH, HOVER_NETRAL, TEKAN_NETRAL, BIRU_TUA, BIRU_TUA, JINGGA);
    }

    public static JButton tombolBahaya(String teks) {
        return new Tombol(teks, PUTIH, MERAH_MUDA, new Color(0xFAD4D4), MERAH, MERAH, JINGGA);
    }

    public static JButton tombolHalus(String teks) {
        return new Tombol(teks, PUTIH, HOVER_NETRAL, TEKAN_NETRAL, GARIS_INPUT, TEKS_SEKUNDER, JINGGA);
    }

    public static JTextField buatField() {
        return new FieldTeks();
    }

    public static JPasswordField buatFieldSandi() {
        return new FieldSandi();
    }

    public static void tandaiError(JTextField field, boolean error) {
        if (field == null) {
            return;
        }
        field.putClientProperty(PROP_ERROR, Boolean.valueOf(error));
        field.repaint();
    }

    public static boolean memilikiError(JTextField field) {
        return field != null && Boolean.TRUE.equals(field.getClientProperty(PROP_ERROR));
    }

    public static void tandaiError(JComboBox<?> combo, boolean error) {
        if (combo == null) {
            return;
        }
        combo.putClientProperty(PROP_ERROR, Boolean.valueOf(error));
        aturBorderCombo(combo, combo.isFocusOwner());
    }

    public static boolean memilikiError(JComboBox<?> combo) {
        return combo != null && Boolean.TRUE.equals(combo.getClientProperty(PROP_ERROR));
    }

    public static JComboBox<String> buatComboBox(String... opsi) {
        JComboBox<String> combo = new JComboBox<>(opsi);
        combo.setFont(FONT_ISIAN);
        combo.setForeground(TEKS);
        combo.setBackground(PUTIH);
        combo.setFocusable(true);
        combo.setPreferredSize(new Dimension(120, 34));
        aturBorderCombo(combo, false);
        combo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                aturBorderCombo(combo, true);
            }

            @Override
            public void focusLost(FocusEvent e) {
                aturBorderCombo(combo, false);
            }
        });
        ListCellRenderer<? super String> renderer = combo.getRenderer();
        if (renderer instanceof DefaultListCellRenderer) {
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected,
                            cellHasFocus);
                    label.setBorder(new EmptyBorder(4, 8, 4, 8));
                    label.setBackground(isSelected ? BARIS_PILIH : PUTIH);
                    label.setForeground(TEKS);
                    return label;
                }
            });
        }
        return combo;
    }

    private static void aturBorderCombo(JComboBox<?> combo, boolean fokus) {
        boolean error = memilikiError(combo);
        boolean tebalGaris = fokus || error;
        int tebal = tebalGaris ? 2 : 1;
        int padVertikal = tebalGaris ? 1 : 2;
        int padKiri = tebalGaris ? 8 : 9;
        Color warna = error ? MERAH : (fokus ? JINGGA : GARIS_INPUT);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warna, tebal, true),
                BorderFactory.createEmptyBorder(padVertikal, padKiri, padVertikal, 4)));
    }

    public static void gayaTabel(JTable tabel) {
        tabel.setRowHeight(34);
        tabel.setFont(FONT_ISIAN);
        tabel.setForeground(TEKS);
        tabel.setBackground(PUTIH);
        tabel.setSelectionBackground(BARIS_PILIH);
        tabel.setSelectionForeground(TEKS);
        tabel.setShowGrid(false);
        tabel.setShowHorizontalLines(true);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(GARIS_LEMBUT);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 38));
        tabel.getTableHeader().setBackground(BIRU_LEMBUT);
        tabel.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus,
                        row, column);
                label.setBackground(BIRU_LEMBUT);
                label.setForeground(BIRU_TUA);
                label.setFont(FONT_TOMBOL_KECIL);
                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setOpaque(true);
                return label;
            }
        });
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus,
                        row, column);
                if (isSelected) {
                    label.setBackground(BARIS_PILIH);
                    label.setForeground(TEKS);
                } else {
                    label.setBackground(row % 2 == 0 ? PUTIH : BARIS_SELANG);
                    label.setForeground(TEKS);
                }
                label.setFont(FONT_ISIAN);
                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setOpaque(true);
                return label;
            }
        });
    }

    public static void gayaScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(GARIS_LEMBUT));
        scrollPane.getViewport().setBackground(PUTIH);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    }

    private static void siapkanField(JTextField field) {
        field.setOpaque(false);
        field.setFont(FONT_ISIAN);
        field.setForeground(TEKS);
        field.setCaretColor(BIRU_TUA);
        field.setSelectionColor(BARIS_PILIH);
        field.setSelectedTextColor(TEKS);
        field.setBorder(new EmptyBorder(9, 12, 9, 12));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
    }

    private static void gambarLatarField(JTextField field, Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int lebar = field.getWidth();
        int tinggi = field.getHeight();
        int arc = 16;
        g2.setColor(PUTIH);
        g2.fillRoundRect(0, 0, lebar - 1, tinggi - 1, arc, arc);
        if (memilikiError(field)) {
            g2.setColor(MERAH);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, lebar - 3, tinggi - 3, arc - 2, arc - 2);
        } else if (field.isFocusOwner()) {
            g2.setColor(JINGGA);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, lebar - 3, tinggi - 3, arc - 2, arc - 2);
        } else {
            g2.setColor(GARIS_INPUT);
            g2.drawRoundRect(0, 0, lebar - 1, tinggi - 1, arc, arc);
        }
        g2.dispose();
    }

    private static final class PanelKartu extends JPanel {
        private final Color latar;
        private final Color garis;
        private final int radius;

        private PanelKartu(Color latar, Color garis, int radius, int padding) {
            this.latar = latar;
            this.garis = garis;
            this.radius = radius;
            setOpaque(false);
            setBorder(new EmptyBorder(padding, padding, padding, padding));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = radius * 2;
            int lebar = getWidth();
            int tinggi = getHeight();
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, lebar - 1, tinggi - 1, arc, arc);
            if (garis != null) {
                g2.setColor(garis);
                g2.drawRoundRect(0, 0, lebar - 1, tinggi - 1, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class Tombol extends JButton {
        private final Color latar;
        private final Color latarHover;
        private final Color latarTekan;
        private final Color garis;
        private final Color cincinFokus;
        private final Color teksNormal;

        private Tombol(String teks, Color latar, Color latarHover, Color latarTekan, Color garis, Color teksWarna,
                Color cincinFokus) {
            super(teks);
            this.latar = latar;
            this.latarHover = latarHover;
            this.latarTekan = latarTekan;
            this.garis = garis;
            this.cincinFokus = cincinFokus;
            this.teksNormal = teksWarna;
            setFont(FONT_TOMBOL);
            setForeground(teksWarna);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
            getModel().addChangeListener(e -> repaint());
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        public Color getForeground() {
            return isEnabled() ? teksNormal : GARIS_INPUT;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int lebar = getWidth();
            int tinggi = getHeight();
            int arc = 16;
            Color isi = latar;
            Color garisGambar = garis;
            if (!isEnabled()) {
                isi = HOVER_NETRAL;
                garisGambar = GARIS;
            } else if (getModel().isPressed()) {
                isi = latarTekan;
            } else if (getModel().isRollover()) {
                isi = latarHover;
            }
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, lebar - 1, tinggi - 1, arc, arc);
            if (garisGambar != null) {
                g2.setColor(garisGambar);
                g2.drawRoundRect(0, 0, lebar - 1, tinggi - 1, arc, arc);
            }
            if (isFocusOwner() && isEnabled()) {
                g2.setColor(cincinFokus);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(2, 2, lebar - 5, tinggi - 5, arc - 4, arc - 4);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class FieldTeks extends JTextField {
        private FieldTeks() {
            siapkanField(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            gambarLatarField(this, g);
            super.paintComponent(g);
        }
    }

    private static final class FieldSandi extends JPasswordField {
        private FieldSandi() {
            siapkanField(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            gambarLatarField(this, g);
            super.paintComponent(g);
        }
    }
}
