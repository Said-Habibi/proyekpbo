package com.projectpbo.ui;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.service.TokoBajuService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel Dashboard: Ringkasan statistik sistem, status database, info kasir aktif,
 * dan tombol navigasi cepat dengan kontras warna terjamin.
 */
public class DashboardPanel extends JPanel {
    private final MainFrame mainFrame;
    private final TokoBajuService service;

    private JLabel lblTotalProduk;
    private JLabel lblTotalPelanggan;
    private JLabel lblTotalSupplier;
    private JLabel lblStatusDb;
    private JLabel lblKasirInfo;

    /** NOTE: Constructor DashboardPanel: mengatur layout dasar, membangun komponen UI ringkasan, dan langsung memuat statistik awal. | Keyword: constructor dashboardPanel statistik gui */
    public DashboardPanel(MainFrame mainFrame, TokoBajuService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initUI();
        refreshData();
    }

    /** NOTE: Menyusun tampilan Dashboard: kartu sambutan kasir, 4 kartu statistik (Produk, Pelanggan, Supplier, DB), tombol aksi cepat, dan ringkasan konsep PBO. | Keyword: initUI layout dashboard statistik navigasi pbo gui */
    private void initUI() {
        // Welcome Card
        JPanel topCard = UIUtils.createCardPanel();
        topCard.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Selamat Datang di Sistem POS & Manajemen Toko Baju");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(UIUtils.COLOR_PRIMARY_DARK);

        lblKasirInfo = new JLabel("Kasir Bertugas: " + mainFrame.getKasirAktif().getNama() +
                " (" + mainFrame.getKasirAktif().getShift() + ")");
        lblKasirInfo.setFont(UIUtils.FONT_REGULAR);
        lblKasirInfo.setForeground(UIUtils.COLOR_TEXT_MUTED);

        topCard.add(title, BorderLayout.NORTH);
        topCard.add(lblKasirInfo, BorderLayout.CENTER);

        add(topCard, BorderLayout.NORTH);

        // Center: Grid Statistik
        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setOpaque(false);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);

        lblTotalProduk = new JLabel("0", SwingConstants.CENTER);
        lblTotalPelanggan = new JLabel("0", SwingConstants.CENTER);
        lblTotalSupplier = new JLabel("0", SwingConstants.CENTER);
        lblStatusDb = new JLabel("Memeriksa...", SwingConstants.CENTER);

        statsGrid.add(createStatCard("👕 Total Produk Baju", lblTotalProduk, new Color(37, 99, 235)));
        statsGrid.add(createStatCard("👥 Pelanggan Terdaftar", lblTotalPelanggan, new Color(5, 150, 105)));
        statsGrid.add(createStatCard("🏭 Supplier Konveksi", lblTotalSupplier, new Color(217, 119, 6)));
        statsGrid.add(createStatCard("🗄️ Database LAMP", lblStatusDb, new Color(124, 58, 237)));

        centerPanel.add(statsGrid, BorderLayout.NORTH);

        // Quick Actions & Petunjuk Panel
        JPanel actionPanel = UIUtils.createCardPanel();
        actionPanel.setLayout(new BorderLayout(12, 12));

        JLabel actionTitle = new JLabel("Aksi Cepat & Navigasi Modul");
        actionTitle.setFont(UIUtils.FONT_HEADER);
        actionTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);
        actionPanel.add(actionTitle, BorderLayout.NORTH);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        btnGrid.setOpaque(false);

        JButton btnKasir = UIUtils.createSuccessButton("🛒 Buka Kasir POS (Penjualan)");
        btnKasir.addActionListener(e -> mainFrame.pilihTab(4));

        JButton btnProduk = UIUtils.createPrimaryButton("👕 Kelola Produk Pakaian");
        btnProduk.addActionListener(e -> mainFrame.pilihTab(1));

        JButton btnRestock = UIUtils.createButton("📦 Transaksi Restock / Pembelian", new Color(124, 58, 237), Color.WHITE);
        btnRestock.addActionListener(e -> mainFrame.pilihTab(5));

        JButton btnLaporan = UIUtils.createButton("📈 Lihat Laporan & Audit Trail", new Color(2, 132, 199), Color.WHITE);
        btnLaporan.addActionListener(e -> mainFrame.pilihTab(6));

        btnGrid.add(btnKasir);
        btnGrid.add(btnProduk);
        btnGrid.add(btnRestock);
        btnGrid.add(btnLaporan);

        actionPanel.add(btnGrid, BorderLayout.CENTER);

        // OOP Features Info Banner
        JPanel oopCard = UIUtils.createCardPanel();
        oopCard.setBackground(new Color(248, 250, 252));
        oopCard.setLayout(new BoxLayout(oopCard, BoxLayout.Y_AXIS));

        JLabel oopTitle = new JLabel("Penerapan Konsep Pemrograman Berorientasi Objek (PBO):");
        oopTitle.setFont(UIUtils.FONT_BOLD);
        oopTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);

        JLabel oopDesc1 = new JLabel("• Inheritance: Pakaian mewarisi Produk (dosen), PelangganMember mewarisi Pelanggan, Kasir mewarisi Orang.");
        JLabel oopDesc2 = new JLabel("• Polymorphism: Overriding tampilkanProduk(), tampilkanData(), dan implementasi aktivitas() pada Kasir.");
        JLabel oopDesc3 = new JLabel("• Encapsulation: Seluruh atribut private dengan validasi stok & mutasi data via method bisnis.");
        JLabel oopDesc4 = new JLabel("• Aggregation & Transaction: Penjualan & Pembelian tersusun dari daftar Detail dan RiwayatTransaksi.");

        oopDesc1.setFont(UIUtils.FONT_REGULAR);
        oopDesc1.setForeground(UIUtils.COLOR_TEXT_MAIN);

        oopDesc2.setFont(UIUtils.FONT_REGULAR);
        oopDesc2.setForeground(UIUtils.COLOR_TEXT_MAIN);

        oopDesc3.setFont(UIUtils.FONT_REGULAR);
        oopDesc3.setForeground(UIUtils.COLOR_TEXT_MAIN);

        oopDesc4.setFont(UIUtils.FONT_REGULAR);
        oopDesc4.setForeground(UIUtils.COLOR_TEXT_MAIN);

        oopCard.add(oopTitle);
        oopCard.add(Box.createVerticalStrut(6));
        oopCard.add(oopDesc1);
        oopCard.add(Box.createVerticalStrut(4));
        oopCard.add(oopDesc2);
        oopCard.add(Box.createVerticalStrut(4));
        oopCard.add(oopDesc3);
        oopCard.add(Box.createVerticalStrut(4));
        oopCard.add(oopDesc4);

        actionPanel.add(oopCard, BorderLayout.SOUTH);

        centerPanel.add(actionPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    /** NOTE: Helper pembuat kartu statistik ringkas berisi judul kecil di atas dan angka besar berwarna aksen di tengah. | Keyword: createStatCard kartu statistik dashboard gui */
    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BorderLayout(6, 6));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIUtils.FONT_SMALL);
        titleLbl.setForeground(UIUtils.COLOR_TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(accentColor);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    /** NOTE: Memperbarui status koneksi DB, menghitung total produk/pelanggan/supplier dari DAO, dan menampilkan info kasir aktif di Dashboard. | Keyword: refreshData statistik dashboard database kasir gui */
    public void refreshData() {
        boolean dbOk = DatabaseConnection.testConnection();
        lblStatusDb.setText(dbOk ? "TERKONEKSI" : "TERPUTUS");
        lblStatusDb.setForeground(dbOk ? UIUtils.COLOR_SUCCESS : UIUtils.COLOR_DANGER);

        if (dbOk) {
            try {
                int totalP = service.getProdukDAO().getAllProduk().size();
                int totalC = service.getPelangganDAO().getAllPelanggan().size();
                int totalS = service.getSupplierDAO().getAllSupplier().size();

                lblTotalProduk.setText(String.valueOf(totalP));
                lblTotalPelanggan.setText(String.valueOf(totalC));
                lblTotalSupplier.setText(String.valueOf(totalS));
            } catch (Exception e) {
                lblTotalProduk.setText("-");
                lblTotalPelanggan.setText("-");
                lblTotalSupplier.setText("-");
            }
        } else {
            lblTotalProduk.setText("Offline");
            lblTotalPelanggan.setText("Offline");
            lblTotalSupplier.setText("Offline");
        }

        lblKasirInfo.setText("Kasir Bertugas: " + mainFrame.getKasirAktif().getNama() +
                " (" + mainFrame.getKasirAktif().getShift() + ")");
    }
}
