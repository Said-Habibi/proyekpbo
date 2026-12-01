package com.projectpbo.ui;

import com.projectpbo.model.Pakaian;
import com.projectpbo.service.TokoBajuService;
import com.unri.pbo.Supplier;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel Transaksi Pembelian / Restock Pakaian dari Supplier Konveksi.
 */
public class PembelianPanel extends JPanel {
    private final MainFrame mainFrame;
    private final TokoBajuService service;

    private JComboBox<SupplierItem> cmbSupplier;
    private JComboBox<PakaianItem> cmbProduk;
    private JSpinner spnJumlah;
    private JTable tableRestock;
    private DefaultTableModel tableModel;

    private final List<TokoBajuService.ItemPesanan> daftarRestock = new ArrayList<>();
    private JLabel lblTotalBiaya;
    private BigDecimal currentTotal = BigDecimal.ZERO;

    /** NOTE: Constructor PembelianPanel: membangun antarmuka restock barang dari supplier dan memuat pilihan supplier serta produk. | Keyword: constructor pembelianPanel restock supplier gui */
    public PembelianPanel(MainFrame mainFrame, TokoBajuService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        initUI();
        refreshData();
    }

    /** NOTE: Menyusun UI PembelianPanel: atas pilih supplier, tengah input produk/qty & tabel daftar restock, kanan ringkasan biaya serta tombol proses restock. | Keyword: initUI restock pembelianPanel supplier gui */
    private void initUI() {
        // Top: Pilih Supplier
        JPanel topCard = UIUtils.createCardPanel();
        topCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        JLabel lblSup = new JLabel("Pilih Supplier Konveksi:");
        lblSup.setFont(UIUtils.FONT_BOLD);
        lblSup.setForeground(UIUtils.COLOR_TEXT_MAIN);

        cmbSupplier = new JComboBox<>();
        cmbSupplier.setPreferredSize(new Dimension(360, 34));
        UIUtils.styleComboBox(cmbSupplier);

        topCard.add(lblSup);
        topCard.add(cmbSupplier);
        add(topCard, BorderLayout.NORTH);

        // Center: Tabel Restock & Input
        JPanel centerPanel = new JPanel(new BorderLayout(14, 14));
        centerPanel.setOpaque(false);

        JPanel inputCard = UIUtils.createCardPanel();
        inputCard.setLayout(new BorderLayout(10, 10));

        JPanel addBar = new JPanel();
        addBar.setLayout(new BoxLayout(addBar, BoxLayout.Y_AXIS));
        addBar.setOpaque(false);
        addBar.setBorder(new EmptyBorder(0, 0, 4, 0));

        // Baris 1: Pilih Produk Pakaian
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row1.setOpaque(false);

        JLabel lblBaju = new JLabel("Pilih Pakaian:");
        lblBaju.setFont(UIUtils.FONT_BOLD);
        lblBaju.setForeground(UIUtils.COLOR_TEXT_MAIN);

        cmbProduk = new JComboBox<>();
        cmbProduk.setPreferredSize(new Dimension(380, 34));
        UIUtils.styleComboBox(cmbProduk);

        row1.add(lblBaju);
        row1.add(cmbProduk);

        // Baris 2: Qty Restock & Tombol Tambah
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row2.setOpaque(false);

        JLabel lblQty = new JLabel("Qty Restock:");
        lblQty.setFont(UIUtils.FONT_BOLD);
        lblQty.setForeground(UIUtils.COLOR_TEXT_MAIN);

        spnJumlah = new JSpinner(new SpinnerNumberModel(10, 1, 5000, 5));
        spnJumlah.setPreferredSize(new Dimension(80, 34));
        spnJumlah.setFont(UIUtils.FONT_REGULAR);

        JComponent editor = spnJumlah.getEditor();
        if (editor instanceof JSpinner.DefaultEditor de) {
            de.getTextField().addActionListener(e -> tambahKeRestock());
        }

        JButton btnTambah = UIUtils.createPrimaryButton("➕ Tambah ke Restock");
        btnTambah.setPreferredSize(new Dimension(190, 34));
        btnTambah.addActionListener(e -> tambahKeRestock());

        row2.add(lblQty);
        row2.add(spnJumlah);
        row2.add(btnTambah);

        addBar.add(row1);
        addBar.add(row2);

        inputCard.add(addBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Produk Baju", "Ukuran", "Harga Modal (Beli)", "Jumlah Restock", "Subtotal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableRestock = new JTable(tableModel);
        UIUtils.styleTable(tableRestock);
        inputCard.add(new JScrollPane(tableRestock), BorderLayout.CENTER);

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        cartActions.setOpaque(false);

        JButton btnHapus = UIUtils.createDangerButton("❌ Hapus Item");
        btnHapus.addActionListener(e -> hapusItem());

        JButton btnClear = UIUtils.createSecondaryButton("🗑️ Kosongkan");
        btnClear.addActionListener(e -> kosongkanDaftar());

        cartActions.add(btnHapus);
        cartActions.add(btnClear);
        inputCard.add(cartActions, BorderLayout.SOUTH);

        centerPanel.add(inputCard, BorderLayout.CENTER);

        // Right: Ringkasan Biaya Restock
        JPanel rightCard = UIUtils.createCardPanel();
        rightCard.setPreferredSize(new Dimension(320, 0));
        rightCard.setLayout(new BorderLayout(12, 12));

        JLabel rightTitle = new JLabel("Ringkasan Restock");
        rightTitle.setFont(UIUtils.FONT_HEADER);
        rightTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);
        rightCard.add(rightTitle, BorderLayout.NORTH);

        JPanel summaryBody = new JPanel();
        summaryBody.setLayout(new BoxLayout(summaryBody, BoxLayout.Y_AXIS));
        summaryBody.setOpaque(false);

        JLabel lblInfoPetugas = new JLabel("Petugas Penerima: " + mainFrame.getKasirAktif().getNama());
        lblInfoPetugas.setFont(UIUtils.FONT_REGULAR);
        lblInfoPetugas.setForeground(UIUtils.COLOR_TEXT_MUTED);

        lblTotalBiaya = new JLabel("Total Biaya: Rp 0");
        lblTotalBiaya.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTotalBiaya.setForeground(UIUtils.COLOR_PRIMARY);

        summaryBody.add(lblInfoPetugas);
        summaryBody.add(Box.createVerticalStrut(16));
        summaryBody.add(lblTotalBiaya);
        rightCard.add(summaryBody, BorderLayout.CENTER);

        JButton btnProses = UIUtils.createButton("📦 PROSES RESTOCK & SIMPAN", new Color(124, 58, 237), Color.WHITE);
        btnProses.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnProses.setPreferredSize(new Dimension(0, 48));
        btnProses.addActionListener(e -> prosesRestock());
        rightCard.add(btnProses, BorderLayout.SOUTH);

        centerPanel.add(rightCard, BorderLayout.EAST);
        add(centerPanel, BorderLayout.CENTER);
    }

    /** NOTE: Menambahkan atau mengakumulasi jumlah produk pakaian ke daftar restock sementara lalu memperbarui tabel dan total biaya beli. | Keyword: tambahKeRestock restock daftar pembelianPanel gui */
    private void tambahKeRestock() {
        PakaianItem item = (PakaianItem) cmbProduk.getSelectedItem();
        if (item == null || item.pakaian == null) {
            JOptionPane.showMessageDialog(this, "Pilih pakaian yang akan direstock!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            spnJumlah.commitEdit();
        } catch (Exception ignored) {
        }

        int qty = (int) spnJumlah.getValue();
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah restock harus minimal 1!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pakaian p = item.pakaian;

        boolean updated = false;
        for (int i = 0; i < daftarRestock.size(); i++) {
            TokoBajuService.ItemPesanan ip = daftarRestock.get(i);
            if (ip.pakaian().getIdProduk().equals(p.getIdProduk())) {
                daftarRestock.set(i, new TokoBajuService.ItemPesanan(p, ip.jumlah() + qty));
                updated = true;
                break;
            }
        }
        if (!updated) {
            daftarRestock.add(new TokoBajuService.ItemPesanan(p, qty));
        }

        updateTabel();
    }

    /** NOTE: Menghapus item restock yang dipilih di tabel dari daftar sementara. | Keyword: hapusItem restock pembelianPanel gui */
    private void hapusItem() {
        int row = tableRestock.getSelectedRow();
        if (row != -1 && row < daftarRestock.size()) {
            daftarRestock.remove(row);
            updateTabel();
        }
    }

    /** NOTE: Mengosongkan seluruh daftar barang restock sementara dan mereset total biaya ke Rp 0. | Keyword: kosongkanDaftar clear restock pembelianPanel gui */
    private void kosongkanDaftar() {
        daftarRestock.clear();
        updateTabel();
    }

    /** NOTE: Menghitung subtotal berdasarkan harga beli (modal) tiap item restock, mengisi ulang tabel, dan memperbarui total biaya restock. | Keyword: updateTabel kalkulasi harga beli restock pembelianPanel */
    private void updateTabel() {
        tableModel.setRowCount(0);
        currentTotal = BigDecimal.ZERO;

        for (TokoBajuService.ItemPesanan ip : daftarRestock) {
            Pakaian p = ip.pakaian();
            BigDecimal sub = p.getHargaBeli().multiply(BigDecimal.valueOf(ip.jumlah()));
            currentTotal = currentTotal.add(sub);

            tableModel.addRow(new Object[]{
                    p.getIdProduk(),
                    p.getNamaProduk(),
                    p.getUkuran(),
                    UIUtils.formatRupiah(p.getHargaBeli()),
                    ip.jumlah(),
                    UIUtils.formatRupiah(sub)
            });
        }
        lblTotalBiaya.setText("Total Biaya: " + UIUtils.formatRupiah(currentTotal));
    }

    /** NOTE: Memvalidasi daftar restock & supplier terpilih, memanggil TokoBajuService.prosesPembelianGUI untuk menambah stok di DB, dan menampilkan bukti penerimaan barang. | Keyword: prosesRestock simpan pembelian stok supplier pembelianPanel gui */
    private void prosesRestock() {
        if (daftarRestock.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Daftar restock masih kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SupplierItem si = (SupplierItem) cmbSupplier.getSelectedItem();
        if (si == null || si.supplier == null) {
            JOptionPane.showMessageDialog(this, "Pilih supplier konveksi terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idPembelian = TokoBajuService.generateIdTransaksi("PB");
        TokoBajuService.HasilTransaksi hasil = service.prosesPembelianGUI(
                idPembelian, si.supplier, new ArrayList<>(daftarRestock), mainFrame.getKasirAktif().getNama());

        if (hasil.sukses()) {
            NotaDialog dlg = new NotaDialog(mainFrame, "Bukti Pembelian Restock - " + idPembelian, hasil.nota());
            dlg.setVisible(true);

            kosongkanDaftar();
            mainFrame.refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this, hasil.pesan(), "Gagal Restock", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** NOTE: Mengisi ulang dropdown supplier konveksi dan produk pakaian dari database. | Keyword: refreshData dropdown supplier produk pembelianPanel gui */
    public void refreshData() {
        cmbSupplier.removeAllItems();
        List<Supplier> listS = service.getSupplierDAO().getAllSupplier();
        for (Supplier s : listS) {
            cmbSupplier.addItem(new SupplierItem(s));
        }

        cmbProduk.removeAllItems();
        List<Pakaian> listP = service.getProdukDAO().getAllProduk();
        for (Pakaian p : listP) {
            cmbProduk.addItem(new PakaianItem(p));
        }
    }

    private record SupplierItem(Supplier supplier) {
        /** NOTE: Memformat tampilan item supplier (ID, perusahaan, PIC) di dropdown restock. | Keyword: toString supplierItem combobox pembelianPanel */
        @Override
        public String toString() {
            return supplier.getId() + " - " + supplier.getNamaPerusahaan() + " (PIC: " + supplier.getNama() + ")";
        }
    }

    private record PakaianItem(Pakaian pakaian) {
        /** NOTE: Memformat tampilan item pakaian (ID, nama, harga beli, stok) di dropdown restock. | Keyword: toString pakaianItem combobox pembelianPanel */
        @Override
        public String toString() {
            return pakaian.getIdProduk() + " - " + pakaian.getNamaProduk() +
                    " [Beli: " + UIUtils.formatRupiah(pakaian.getHargaBeli()) + "] (Stok: " + pakaian.getStok() + ")";
        }
    }
}
