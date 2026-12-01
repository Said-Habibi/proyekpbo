package com.projectpbo.ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * Utilitas Desain dan Styling untuk Antarmuka Java Swing Toko Baju POS.
 * Menjamin kontras warna tinggi, tidak ada warna bertabrakan, dan kompatibel
 * baik di Linux (Ubuntu / GTK), Windows, maupun macOS.
 */
public class UIUtils {
    // Palet Warna Kontras Tinggi (High-Contrast Professional Palette)
    public static final Color COLOR_PRIMARY = new Color(24, 43, 89);        // Deep Royal Navy (#182B59)
    public static final Color COLOR_PRIMARY_LIGHT = new Color(37, 99, 235);  // Vibrant Royal Blue (#2563EB)
    public static final Color COLOR_PRIMARY_DARK = new Color(15, 23, 42);    // Slate 900 (#0F172A)
    public static final Color COLOR_SUCCESS = new Color(16, 149, 103);       // Emerald Green (#109567)
    public static final Color COLOR_SUCCESS_DARK = new Color(5, 122, 85);    // Dark Emerald (#057A55)
    public static final Color COLOR_DANGER = new Color(220, 38, 38);         // Crimson Red (#DC2626)
    public static final Color COLOR_WARNING = new Color(217, 119, 6);        // Dark Amber (#D97706)
    public static final Color COLOR_BG = new Color(241, 245, 249);           // Slate 100 Background (#F1F5F9)
    public static final Color COLOR_CARD = Color.WHITE;                      // Pure White (#FFFFFF)
    public static final Color COLOR_TEXT_MAIN = new Color(15, 23, 42);       // Slate 900 (#0F172A) - Sangat Tajam
    public static final Color COLOR_TEXT_MUTED = new Color(71, 85, 105);     // Slate 600 (#475569) - Kontras jelas
    public static final Color COLOR_BORDER = new Color(203, 213, 225);       // Slate 300 (#CBD5E1)

    // Tipografi
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    private static final DecimalFormat CURRENCY_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        CURRENCY_FORMAT = new DecimalFormat("Rp #,##0", symbols);
    }

    /**
     * Mengatur Look and Feel ke Nimbus dengan penyesuaian warna global,
     * untuk mencegah tabrakan warna dari tema OS (misal: GTK Dark theme pada Ubuntu).
     * NOTE: Mengaktifkan tema Nimbus Swing dan menimpa warna default komponen UIManager agar tampilan konsisten dan kontras tinggi di semua OS. | Keyword: setupLookAndFeel tema nimbus warna swing ui */
    public static void setupLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equalsIgnoreCase(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                // Gunakan default
            }
        }

        // Kustomisasi UIManager defaults agar konsisten dan kontras tinggi
        UIManager.put("Panel.background", COLOR_BG);
        UIManager.put("Label.foreground", COLOR_TEXT_MAIN);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", COLOR_TEXT_MAIN);
        UIManager.put("TextField.caretForeground", COLOR_TEXT_MAIN);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", COLOR_TEXT_MAIN);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", COLOR_TEXT_MAIN);
        UIManager.put("ComboBox.selectionBackground", COLOR_PRIMARY_LIGHT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", COLOR_TEXT_MAIN);
        UIManager.put("Table.gridColor", COLOR_BORDER);
        UIManager.put("Table.selectionBackground", COLOR_PRIMARY_LIGHT);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", new Color(226, 232, 240));
        UIManager.put("TableHeader.foreground", COLOR_TEXT_MAIN);
        UIManager.put("TabbedPane.background", new Color(226, 232, 240));
        UIManager.put("TabbedPane.foreground", COLOR_TEXT_MAIN);
        UIManager.put("TabbedPane.selected", Color.WHITE);
    }

    /** NOTE: Memformat nilai BigDecimal menjadi string mata uang Rupiah (contoh: "Rp 110.000"); mengembalikan "Rp 0" jika null. | Keyword: formatRupiah mata uang bigdecimal ui */
    public static String formatRupiah(BigDecimal amount) {
        if (amount == null) return "Rp 0";
        return CURRENCY_FORMAT.format(amount);
    }

    /** NOTE: Overload formatRupiah untuk nilai bertipe double menjadi string Rupiah. | Keyword: formatRupiah double overload ui */
    public static String formatRupiah(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }

    /**
     * Membuat tombol solid bergaya modern dengan kontras tinggi yang tidak terpengaruh tema OS.
     * NOTE: Factory helper untuk membuat JButton berwarna solid dengan border membulat, padding, dan kursor tangan. | Keyword: createButton tombol factory button swing ui */
    public static JButton createButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bgColor);
        btn.setForeground(fgColor);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(bgColor.darker(), 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    /** NOTE: Membuat tombol aksi utama berwarna biru cerah (Primary). | Keyword: createPrimaryButton tombol biru ui */
    public static JButton createPrimaryButton(String text) {
        return createButton(text, COLOR_PRIMARY_LIGHT, Color.WHITE);
    }

    /** NOTE: Membuat tombol konfirmasi/sukses berwarna hijau emerald (Success). | Keyword: createSuccessButton tombol hijau simpan bayar ui */
    public static JButton createSuccessButton(String text) {
        return createButton(text, COLOR_SUCCESS, Color.WHITE);
    }

    /** NOTE: Membuat tombol aksi destruktif/hapus berwarna merah crimson (Danger). | Keyword: createDangerButton tombol merah hapus ui */
    public static JButton createDangerButton(String text) {
        return createButton(text, COLOR_DANGER, Color.WHITE);
    }

    /** NOTE: Membuat tombol sekunder berwarna abu terang dengan border halus (misal Reset/Refresh). | Keyword: createSecondaryButton tombol sekunder reset ui */
    public static JButton createSecondaryButton(String text) {
        JButton btn = createButton(text, new Color(241, 245, 249), COLOR_TEXT_MAIN);
        btn.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    /** NOTE: Membuat panel kartu putih ber-border abu muda dengan padding 16px untuk membungkus konten UI. | Keyword: createCardPanel panel kartu card ui */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(COLOR_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        return card;
    }

    /** NOTE: Menyeragamkan gaya JTable (font, tinggi baris 28px, warna grid, header tebal, dan perataan tengah untuk angka Integer). | Keyword: styleTable jtable tabel styling ui */
    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setBackground(Color.WHITE);
        table.setForeground(COLOR_TEXT_MAIN);
        table.setRowHeight(28);
        table.setGridColor(COLOR_BORDER);
        table.setShowGrid(true);
        table.setSelectionBackground(COLOR_PRIMARY_LIGHT);
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(226, 232, 240));
        header.setForeground(COLOR_TEXT_MAIN);
        header.setPreferredSize(new Dimension(0, 34));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_BORDER));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setBackground(Color.WHITE);
        centerRenderer.setForeground(COLOR_TEXT_MAIN);
        table.setDefaultRenderer(Integer.class, centerRenderer);
    }

    /** NOTE: Membuat JTextField dengan border tegas, padding, dan warna teks kontras tinggi. | Keyword: createTextField input field form ui */
    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_REGULAR);
        field.setBackground(Color.WHITE);
        field.setForeground(COLOR_TEXT_MAIN);
        field.setCaretColor(COLOR_TEXT_MAIN);
        field.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return field;
    }

    /** NOTE: Membuat JLabel tebal berwarna gelap untuk label input form. | Keyword: createFormLabel label form ui */
    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD);
        label.setForeground(COLOR_TEXT_MAIN);
        return label;
    }

    /** NOTE: Menyeragamkan gaya JComboBox beserta custom renderer agar warna item terpilih kontras dan jelas. | Keyword: styleComboBox dropdown combobox renderer ui */
    public static <T> void styleComboBox(JComboBox<T> box) {
        box.setFont(FONT_REGULAR);
        box.setBackground(Color.WHITE);
        box.setForeground(COLOR_TEXT_MAIN);
        box.setRenderer(new BasicComboBoxRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    setBackground(COLOR_PRIMARY_LIGHT);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(COLOR_TEXT_MAIN);
                }
                setBorder(new EmptyBorder(4, 6, 4, 6));
                return this;
            }
        });
    }
}
