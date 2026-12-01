package com.projectpbo.ui;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.database.DatabaseSetup;
import com.projectpbo.model.Kasir;
import com.projectpbo.service.TokoBajuService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/**
 * Jendela Utama (Main Frame) GUI Antarmuka Pengguna Toko Baju POS.
 * Mengintegrasikan seluruh modul: Dashboard, Produk, Pelanggan, Supplier, Kasir POS,
 * Restock Pembelian, Laporan Transaksi, dan Pengaturan Database.
 */
public class MainFrame extends JFrame {
    private final TokoBajuService service;
    private Kasir kasirAktif;

    private JTabbedPane tabbedPane;
    private JLabel lblDbStatusBadge;
    private JLabel lblKasirHeader;
    private JLabel lblStatusBar;

    private DashboardPanel dashboardPanel;
    private ProdukPanel produkPanel;
    private PelangganPanel pelangganPanel;
    private SupplierPanel supplierPanel;
    private PenjualanPanel penjualanPanel;
    private PembelianPanel pembelianPanel;
    private LaporanPanel laporanPanel;
    private PengaturanDbPanel pengaturanDbPanel;

    /** NOTE: Constructor MainFrame: menginisialisasi TokoBajuService, kasir default, frame utama, seluruh panel tab, dan memuat data awal. | Keyword: constructor mainframe gui inisialisasi */
    public MainFrame() {
        this.service = new TokoBajuService();
        // Default kasir aktif
        this.kasirAktif = new Kasir("KR001", "Rian Pratama", "Jl. Anggrek No. 10", "089912345678", "Pagi");

        initFrame();
        initPanels();
        refreshAllData();
    }

    /** NOTE: Membangun kerangka JFrame utama: ukuran jendela, listener penutup koneksi DB, header brand, info kasir, badge status DB, dan status bar bawah. | Keyword: initFrame layout header statusbar mainframe gui */
    private void initFrame() {
        setTitle("Sistem Kasir & Manajemen Toko Baju (POS) - Tugas Proyek PBO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                DatabaseConnection.closeConnection();
            }
        });
        setSize(1180, 750);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Atas dengan warna Royal Navy
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIUtils.COLOR_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        brandPanel.setOpaque(false);

        JLabel brandTitle = new JLabel("🛍️ SISTEM POS & MANAJEMEN TOKO BAJU");
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSubtitle = new JLabel("Tugas Akhir Pemrograman Berorientasi Objek (PBO) - Java & MySQL LAMP");
        brandSubtitle.setFont(UIUtils.FONT_SMALL);
        brandSubtitle.setForeground(new Color(224, 231, 255));

        brandPanel.add(brandTitle);
        brandPanel.add(brandSubtitle);
        headerPanel.add(brandPanel, BorderLayout.WEST);

        // Header Kanan: Status Kasir & Badge Koneksi Database
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        rightHeader.setOpaque(false);

        lblKasirHeader = new JLabel("👤 " + kasirAktif.getNama() + " (" + kasirAktif.getShift() + ")");
        lblKasirHeader.setFont(UIUtils.FONT_BOLD);
        lblKasirHeader.setForeground(Color.WHITE);
        lblKasirHeader.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblKasirHeader.setToolTipText("Klik untuk mengganti kasir / shift");
        lblKasirHeader.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                gantiKasir();
            }
        });

        JLabel separator = new JLabel(" | ");
        separator.setFont(UIUtils.FONT_BOLD);
        separator.setForeground(new Color(199, 210, 254)); // Light indigo, kontras tinggi

        lblDbStatusBadge = new JLabel("● Memeriksa DB...");
        lblDbStatusBadge.setFont(UIUtils.FONT_BOLD);
        lblDbStatusBadge.setForeground(Color.WHITE);
        lblDbStatusBadge.setOpaque(true);
        lblDbStatusBadge.setBackground(new Color(30, 58, 138));
        lblDbStatusBadge.setBorder(new CompoundBorder(
                new LineBorder(new Color(147, 197, 253), 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        lblDbStatusBadge.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblDbStatusBadge.setToolTipText("Klik untuk membuka Pengaturan Database");
        lblDbStatusBadge.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                pilihTab(7); // Buka tab Pengaturan DB
            }
        });

        rightHeader.add(lblKasirHeader);
        rightHeader.add(separator);
        rightHeader.add(lblDbStatusBadge);

        headerPanel.add(rightHeader, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Status Bar Bawah
        JPanel statusBarPanel = new JPanel(new BorderLayout());
        statusBarPanel.setBackground(new Color(248, 250, 252));
        statusBarPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIUtils.COLOR_BORDER),
                new EmptyBorder(6, 16, 6, 16)
        ));

        lblStatusBar = new JLabel("Sistem Siap Digunakan");
        lblStatusBar.setFont(UIUtils.FONT_SMALL);
        lblStatusBar.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JLabel lblCredit = new JLabel("Project POS Toko Baju • PBO UNRI");
        lblCredit.setFont(UIUtils.FONT_SMALL);
        lblCredit.setForeground(UIUtils.COLOR_TEXT_MUTED);

        statusBarPanel.add(lblStatusBar, BorderLayout.WEST);
        statusBarPanel.add(lblCredit, BorderLayout.EAST);
        add(statusBarPanel, BorderLayout.SOUTH);
    }

    /** NOTE: Membuat JTabbedPane berisi 8 modul panel dan memasang listener agar data tab otomatis di-refresh saat tab dipilih. | Keyword: initPanels tab modul navigasi mainframe gui */
    private void initPanels() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIUtils.FONT_BOLD);
        tabbedPane.setBackground(new Color(241, 245, 249));
        tabbedPane.setForeground(UIUtils.COLOR_TEXT_MAIN);

        dashboardPanel = new DashboardPanel(this, service);
        produkPanel = new ProdukPanel(this, service);
        pelangganPanel = new PelangganPanel(this, service);
        supplierPanel = new SupplierPanel(this, service);
        penjualanPanel = new PenjualanPanel(this, service);
        pembelianPanel = new PembelianPanel(this, service);
        laporanPanel = new LaporanPanel(this, service);
        pengaturanDbPanel = new PengaturanDbPanel(this);

        tabbedPane.addTab("📊 Dashboard", dashboardPanel);
        tabbedPane.addTab("👕 Produk Baju", produkPanel);
        tabbedPane.addTab("👥 Pelanggan", pelangganPanel);
        tabbedPane.addTab("🏭 Supplier Konveksi", supplierPanel);
        tabbedPane.addTab("🛒 Kasir POS", penjualanPanel);
        tabbedPane.addTab("📦 Restock Baju", pembelianPanel);
        tabbedPane.addTab("📈 Laporan & Audit", laporanPanel);
        tabbedPane.addTab("⚙️ Pengaturan DB", pengaturanDbPanel);

        // Listener saat tab berpindah untuk refresh data
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            switch (idx) {
                case 0 -> dashboardPanel.refreshData();
                case 1 -> produkPanel.refreshData();
                case 2 -> pelangganPanel.refreshData();
                case 3 -> supplierPanel.refreshData();
                case 4 -> penjualanPanel.refreshData();
                case 5 -> pembelianPanel.refreshData();
                case 6 -> laporanPanel.refreshData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    /** NOTE: Berpindah ke tab modul tertentu berdasarkan indeks tab (0=Dashboard .. 7=Pengaturan DB). | Keyword: pilihTab navigasi tab mainframe gui */
    public void pilihTab(int index) {
        if (index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(index);
        }
    }

    /** NOTE: Menguji koneksi database dan menyinkronkan ulang data di seluruh panel serta memperbarui status bar bawah. | Keyword: refreshAllData sinkron refresh semua panel mainframe gui */
    public void refreshAllData() {
        boolean dbOk = DatabaseConnection.testConnection();
        updateStatusKoneksi(dbOk);

        if (dashboardPanel != null) dashboardPanel.refreshData();
        if (produkPanel != null) produkPanel.refreshData();
        if (pelangganPanel != null) pelangganPanel.refreshData();
        if (supplierPanel != null) supplierPanel.refreshData();
        if (penjualanPanel != null) penjualanPanel.refreshData();
        if (pembelianPanel != null) pembelianPanel.refreshData();
        if (laporanPanel != null) laporanPanel.refreshData();

        lblStatusBar.setText("Status Data: Diperbarui (" + (dbOk ? "Terhubung MySQL LAMP" : "Offline / Belum Terhubung") + ")");
    }

    /** NOTE: Mengubah warna dan teks badge status koneksi MySQL pada header kanan (hijau Terhubung / merah Terputus). | Keyword: updateStatusKoneksi badge status database header gui */
    public void updateStatusKoneksi(boolean terhubung) {
        if (terhubung) {
            lblDbStatusBadge.setText("● DB MySQL: Terhubung");
            lblDbStatusBadge.setBackground(new Color(6, 95, 70)); // Emerald badge
            lblDbStatusBadge.setForeground(Color.WHITE);
            lblDbStatusBadge.setBorder(new CompoundBorder(
                    new LineBorder(new Color(52, 211, 153), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
        } else {
            lblDbStatusBadge.setText("● DB MySQL: Terputus");
            lblDbStatusBadge.setBackground(new Color(153, 27, 27)); // Crimson badge
            lblDbStatusBadge.setForeground(Color.WHITE);
            lblDbStatusBadge.setBorder(new CompoundBorder(
                    new LineBorder(new Color(248, 113, 113), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
        }
    }

    /** NOTE: Menampilkan dialog pop-up untuk mengganti nama dan shift kasir aktif lalu memperbarui tampilan header dan panel. | Keyword: gantiKasir dialog kasir shift mainframe gui */
    private void gantiKasir() {
        JTextField txtNama = UIUtils.createTextField(15);
        txtNama.setText(kasirAktif.getNama());
        JComboBox<String> cmbShift = new JComboBox<>(new String[]{"Pagi", "Siang", "Sore", "Malam"});
        UIUtils.styleComboBox(cmbShift);
        cmbShift.setSelectedItem(kasirAktif.getShift());

        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        panel.add(UIUtils.createFormLabel("Nama Kasir:"));
        panel.add(txtNama);
        panel.add(UIUtils.createFormLabel("Shift Kerja:"));
        panel.add(cmbShift);

        int res = JOptionPane.showConfirmDialog(this, panel, "Ganti Kasir Bertugas", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String nama = txtNama.getText().trim();
            if (!nama.isEmpty()) {
                kasirAktif = new Kasir("KR001", nama, "-", "-", (String) cmbShift.getSelectedItem());
                lblKasirHeader.setText("👤 " + kasirAktif.getNama() + " (" + kasirAktif.getShift() + ")");
                refreshAllData();
            }
        }
    }

    /** NOTE: Mengambil objek Kasir yang sedang bertugas saat ini. | Keyword: getter kasirAktif mainframe */
    public Kasir getKasirAktif() {
        return kasirAktif;
    }

    /** NOTE: Entry point mode GUI Swing: menerapkan Look & Feel Nimbus, menginisialisasi DB di thread terpisah, lalu menampilkan MainFrame di EDT. | Keyword: main swing edt gui startup mainframe */
    public static void main(String[] args) {
        // Terapkan Look and Feel Nimbus dengan palet kontras tinggi
        UIUtils.setupLookAndFeel();

        // Coba inisialisasi tabel di background
        new Thread(DatabaseSetup::inisialisasiDatabase).start();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
