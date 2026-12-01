package com.projectpbo.ui;

import com.projectpbo.dao.TransaksiDAO;
import com.projectpbo.service.TokoBajuService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Panel Laporan dan Riwayat Transaksi (Penjualan, Pembelian/Restock, dan Audit Trail).
 */
public class LaporanPanel extends JPanel {
    private final MainFrame mainFrame;
    private final TokoBajuService service;

    private DefaultTableModel modelPenjualan;
    private DefaultTableModel modelPembelian;
    private DefaultTableModel modelAudit;

    private JLabel lblTotalOmzet;
    private JLabel lblTotalRestock;

    /** NOTE: Constructor LaporanPanel: membangun tampilan laporan & audit trail transaksi serta memuat data awalnya. | Keyword: constructor laporanPanel riwayat audit gui */
    public LaporanPanel(MainFrame mainFrame, TokoBajuService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(14, 14));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        initUI();
        refreshData();
    }

    /** NOTE: Menyusun UI LaporanPanel: ringkasan total omzet/restock di atas dan JTabbedPane berisi 3 tabel (Riwayat Penjualan, Restock, Audit Trail). | Keyword: initUI tabel penjualan pembelian audit laporanPanel gui */
    private void initUI() {
        // Top Header
        JPanel topCard = UIUtils.createCardPanel();
        topCard.setLayout(new BorderLayout(10, 10));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 4, 4));
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Laporan & Riwayat Aktivitas Transaksi (Audit Trail)");
        lblTitle.setFont(UIUtils.FONT_TITLE);
        lblTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        summaryPanel.setOpaque(false);
        lblTotalOmzet = new JLabel("Total Penjualan: Rp 0");
        lblTotalOmzet.setFont(UIUtils.FONT_BOLD);
        lblTotalOmzet.setForeground(UIUtils.COLOR_SUCCESS_DARK);

        lblTotalRestock = new JLabel("Total Pengeluaran Restock: Rp 0");
        lblTotalRestock.setFont(UIUtils.FONT_BOLD);
        lblTotalRestock.setForeground(UIUtils.COLOR_PRIMARY_LIGHT);

        summaryPanel.add(lblTotalOmzet);
        summaryPanel.add(new JSeparator(SwingConstants.VERTICAL));
        summaryPanel.add(lblTotalRestock);

        titlePanel.add(lblTitle);
        titlePanel.add(summaryPanel);
        topCard.add(titlePanel, BorderLayout.CENTER);

        JButton btnRefresh = UIUtils.createSecondaryButton("🔄 Muat Ulang Laporan");
        btnRefresh.addActionListener(e -> refreshData());
        topCard.add(btnRefresh, BorderLayout.EAST);

        add(topCard, BorderLayout.NORTH);

        // Center: Tabbed Pane untuk 3 jenis laporan
        JTabbedPane reportTabs = new JTabbedPane();
        reportTabs.setFont(UIUtils.FONT_BOLD);
        reportTabs.setBackground(new Color(241, 245, 249));
        reportTabs.setForeground(UIUtils.COLOR_TEXT_MAIN);

        // Tab 1: Penjualan
        JPanel panelPenjualan = new JPanel(new BorderLayout());
        String[] colsPJ = {"ID Penjualan", "Tanggal", "Pelanggan", "Total (Rp)", "Status", "Kasir"};
        modelPenjualan = new DefaultTableModel(colsPJ, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablePJ = new JTable(modelPenjualan);
        UIUtils.styleTable(tablePJ);
        panelPenjualan.add(new JScrollPane(tablePJ), BorderLayout.CENTER);
        reportTabs.addTab("🛒 Riwayat Penjualan", panelPenjualan);

        // Tab 2: Pembelian / Restock
        JPanel panelPembelian = new JPanel(new BorderLayout());
        String[] colsPB = {"ID Pembelian", "Tanggal", "Supplier Konveksi", "Total (Rp)", "Status", "Petugas"};
        modelPembelian = new DefaultTableModel(colsPB, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablePB = new JTable(modelPembelian);
        UIUtils.styleTable(tablePB);
        panelPembelian.add(new JScrollPane(tablePB), BorderLayout.CENTER);
        reportTabs.addTab("📦 Riwayat Restock", panelPembelian);

        // Tab 3: Audit Trail Log
        JPanel panelAudit = new JPanel(new BorderLayout());
        String[] colsAudit = {"ID Log", "No. Transaksi", "Jenis", "Aktivitas", "Detail", "User", "Waktu"};
        modelAudit = new DefaultTableModel(colsAudit, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableAudit = new JTable(modelAudit);
        UIUtils.styleTable(tableAudit);
        panelAudit.add(new JScrollPane(tableAudit), BorderLayout.CENTER);
        reportTabs.addTab("📜 Audit Trail Aktivitas", panelAudit);

        add(reportTabs, BorderLayout.CENTER);
    }

    /** NOTE: Memuat ulang daftar penjualan, pembelian/restock, dan audit log dari TransaksiDAO serta mengakumulasi total omzet dan pengeluaran. | Keyword: refreshData omzet restock audit laporanPanel gui */
    public void refreshData() {
        // 1. Penjualan
        modelPenjualan.setRowCount(0);
        BigDecimal totalPJ = BigDecimal.ZERO;
        List<TransaksiDAO.LaporanPenjualanItem> listPJ = service.getTransaksiDAO().getDaftarPenjualan();
        for (TransaksiDAO.LaporanPenjualanItem item : listPJ) {
            totalPJ = totalPJ.add(item.total());
            modelPenjualan.addRow(new Object[]{
                    item.idPenjualan(),
                    item.tanggal(),
                    item.pelanggan(),
                    UIUtils.formatRupiah(item.total()),
                    item.status(),
                    item.kasir()
            });
        }
        lblTotalOmzet.setText("Total Omzet Penjualan: " + UIUtils.formatRupiah(totalPJ) + " (" + listPJ.size() + " transaksi)");

        // 2. Pembelian
        modelPembelian.setRowCount(0);
        BigDecimal totalPB = BigDecimal.ZERO;
        List<TransaksiDAO.LaporanPembelianItem> listPB = service.getTransaksiDAO().getDaftarPembelian();
        for (TransaksiDAO.LaporanPembelianItem item : listPB) {
            totalPB = totalPB.add(item.total());
            modelPembelian.addRow(new Object[]{
                    item.idPembelian(),
                    item.tanggal(),
                    item.supplier(),
                    UIUtils.formatRupiah(item.total()),
                    item.status(),
                    item.petugas()
            });
        }
        lblTotalRestock.setText("Total Restock: " + UIUtils.formatRupiah(totalPB) + " (" + listPB.size() + " pengadaan)");

        // 3. Audit Log
        modelAudit.setRowCount(0);
        List<TransaksiDAO.AuditLogItem> listAudit = service.getTransaksiDAO().getDaftarAuditLog();
        for (TransaksiDAO.AuditLogItem item : listAudit) {
            modelAudit.addRow(new Object[]{
                    item.idRiwayat(),
                    item.idTransaksi(),
                    item.jenis(),
                    item.aktivitas(),
                    item.detail(),
                    item.user(),
                    item.waktu()
            });
        }
    }
}
