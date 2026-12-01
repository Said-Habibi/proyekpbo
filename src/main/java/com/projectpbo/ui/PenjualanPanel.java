package com.projectpbo.ui;

import com.projectpbo.model.Pakaian;
import com.projectpbo.model.PelangganMember;
import com.projectpbo.service.TokoBajuService;
import com.unri.pbo.Pelanggan;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel Kasir POS (Point of Sale) untuk Transaksi Penjualan Pakaian.
 * Dilengkapi validasi stok, keranjang belanja, kalkulasi diskon member otomatis,
 * tombol nominal cepat yang fleksibel, dan cetak struk nota belanja.
 */
public class PenjualanPanel extends JPanel {
    private final MainFrame mainFrame;
    private final TokoBajuService service;

    private JComboBox<PelangganItem> cmbPelanggan;
    private JLabel lblStatusMember;
    private JComboBox<PakaianItem> cmbProduk;
    private JSpinner spnJumlah;
    private JLabel lblInfoStok;

    private JTable tableKeranjang;
    private DefaultTableModel tableModel;
    private final List<TokoBajuService.ItemPesanan> keranjang = new ArrayList<>();

    private JLabel lblSubtotal;
    private JLabel lblDiskon;
    private JLabel lblTotalAkhir;
    private JTextField txtTunai;
    private JLabel lblKembalian;

    private BigDecimal currentTotal = BigDecimal.ZERO;
    private BigDecimal currentDiskon = BigDecimal.ZERO;
    private BigDecimal currentSubtotal = BigDecimal.ZERO;

    /** NOTE: Constructor PenjualanPanel: membangun antarmuka kasir POS dan memuat daftar pelanggan serta produk pakaian. | Keyword: constructor penjualanPanel kasir pos gui */
    public PenjualanPanel(MainFrame mainFrame, TokoBajuService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        initUI();
        refreshData();
    }

    /** NOTE: Menyusun UI Kasir POS: atas pilih pelanggan + badge member, tengah tabel keranjang + input item/qty, kanan ringkasan diskon, tombol nominal cepat, & tombol bayar. | Keyword: initUI kasir pos keranjang pembayaran penjualanPanel gui */
    private void initUI() {
        // Top: Pemilihan Pelanggan
        JPanel topCard = UIUtils.createCardPanel();
        topCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        JLabel lblPelangganTitle = new JLabel("Pilih Pelanggan:");
        lblPelangganTitle.setFont(UIUtils.FONT_BOLD);
        lblPelangganTitle.setForeground(UIUtils.COLOR_TEXT_MAIN);

        cmbPelanggan = new JComboBox<>();
        cmbPelanggan.setPreferredSize(new Dimension(300, 34));
        UIUtils.styleComboBox(cmbPelanggan);

        lblStatusMember = new JLabel(" [Pelanggan Reguler] ");
        lblStatusMember.setFont(UIUtils.FONT_BOLD);
        lblStatusMember.setOpaque(true);
        lblStatusMember.setBackground(new Color(241, 245, 249));
        lblStatusMember.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblStatusMember.setBorder(new CompoundBorder(
                new LineBorder(UIUtils.COLOR_BORDER, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        cmbPelanggan.addActionListener(e -> updateInfoPelanggan());

        topCard.add(lblPelangganTitle);
        topCard.add(cmbPelanggan);
        topCard.add(lblStatusMember);

        add(topCard, BorderLayout.NORTH);

        // Center: Kiri (Pilih Item + Tabel Keranjang), Kanan (Billing Panel)
        JPanel centerPanel = new JPanel(new BorderLayout(14, 14));
        centerPanel.setOpaque(false);

        // Kiri: Input Item & Keranjang
        JPanel cartPanel = UIUtils.createCardPanel();
        cartPanel.setLayout(new BorderLayout(10, 10));

        JPanel addBar = new JPanel();
        addBar.setLayout(new BoxLayout(addBar, BoxLayout.Y_AXIS));
        addBar.setOpaque(false);
        addBar.setBorder(new EmptyBorder(0, 0, 4, 0));

        // Baris 1: Pemilihan Produk & Label Info Sisa Stok
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row1.setOpaque(false);

        JLabel lblBaju = new JLabel("Produk Pakaian:");
        lblBaju.setFont(UIUtils.FONT_BOLD);
        lblBaju.setForeground(UIUtils.COLOR_TEXT_MAIN);

        cmbProduk = new JComboBox<>();
        cmbProduk.setPreferredSize(new Dimension(380, 34));
        UIUtils.styleComboBox(cmbProduk);

        lblInfoStok = new JLabel("Stok: 0");
        lblInfoStok.setFont(UIUtils.FONT_REGULAR);
        lblInfoStok.setForeground(UIUtils.COLOR_TEXT_MUTED);

        cmbProduk.addActionListener(e -> updateInfoStok());

        row1.add(lblBaju);
        row1.add(cmbProduk);
        row1.add(lblInfoStok);

        // Baris 2: Input Qty & Tombol Tambah Pesanan (Tampil penuh dan proporsional)
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row2.setOpaque(false);

        JLabel lblQty = new JLabel("Jumlah (Qty):");
        lblQty.setFont(UIUtils.FONT_BOLD);
        lblQty.setForeground(UIUtils.COLOR_TEXT_MAIN);

        spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spnJumlah.setPreferredSize(new Dimension(80, 34));
        spnJumlah.setFont(UIUtils.FONT_REGULAR);

        // Support tekan tombol Enter pada field input jumlah untuk langsung menambah pesanan
        JComponent editor = spnJumlah.getEditor();
        if (editor instanceof JSpinner.DefaultEditor de) {
            de.getTextField().addActionListener(e -> tambahKeKeranjang());
        }

        JButton btnTambahItem = UIUtils.createPrimaryButton("➕ Tambah Pesanan");
        btnTambahItem.setPreferredSize(new Dimension(180, 34));
        btnTambahItem.setToolTipText("Tambahkan produk pakaian terpilih ke daftar pesanan kasir");
        btnTambahItem.addActionListener(e -> tambahKeKeranjang());

        JLabel lblHint = new JLabel("(Atau tekan Enter di kolom Qty)");
        lblHint.setFont(UIUtils.FONT_SMALL);
        lblHint.setForeground(UIUtils.COLOR_TEXT_MUTED);

        row2.add(lblQty);
        row2.add(spnJumlah);
        row2.add(btnTambahItem);
        row2.add(lblHint);

        addBar.add(row1);
        addBar.add(row2);

        cartPanel.add(addBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Produk", "Ukuran", "Harga Satuan", "Jumlah", "Subtotal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableKeranjang = new JTable(tableModel);
        UIUtils.styleTable(tableKeranjang);
        cartPanel.add(new JScrollPane(tableKeranjang), BorderLayout.CENTER);

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        cartActions.setOpaque(false);

        JButton btnHapusItem = UIUtils.createDangerButton("❌ Hapus Item");
        btnHapusItem.addActionListener(e -> hapusItemKeranjang());

        JButton btnKosongkan = UIUtils.createSecondaryButton("🗑️ Kosongkan Keranjang");
        btnKosongkan.addActionListener(e -> kosongkanKeranjang());

        cartActions.add(btnHapusItem);
        cartActions.add(btnKosongkan);
        cartPanel.add(cartActions, BorderLayout.SOUTH);

        centerPanel.add(cartPanel, BorderLayout.CENTER);

        // Kanan: Billing & Pembayaran
        JPanel billPanel = UIUtils.createCardPanel();
        billPanel.setPreferredSize(new Dimension(380, 0));
        billPanel.setLayout(new BorderLayout(12, 12));

        JLabel billTitle = new JLabel("Ringkasan Kasir & Pembayaran");
        billTitle.setFont(UIUtils.FONT_HEADER);
        billTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);
        billPanel.add(billTitle, BorderLayout.NORTH);

        JPanel billDetails = new JPanel();
        billDetails.setLayout(new BoxLayout(billDetails, BoxLayout.Y_AXIS));
        billDetails.setOpaque(false);

        lblSubtotal = new JLabel("Subtotal: Rp 0");
        lblSubtotal.setFont(UIUtils.FONT_BOLD);
        lblSubtotal.setForeground(UIUtils.COLOR_TEXT_MAIN);

        lblDiskon = new JLabel("Diskon Member: Rp 0");
        lblDiskon.setFont(UIUtils.FONT_BOLD);
        lblDiskon.setForeground(UIUtils.COLOR_SUCCESS_DARK);

        lblTotalAkhir = new JLabel("TOTAL: Rp 0");
        lblTotalAkhir.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTotalAkhir.setForeground(UIUtils.COLOR_PRIMARY);

        JPanel tunaiPanel = new JPanel(new BorderLayout(6, 6));
        tunaiPanel.setOpaque(false);
        JLabel lblTunaiPrompt = new JLabel("Tunai Diterima (Rp):");
        lblTunaiPrompt.setFont(UIUtils.FONT_BOLD);
        lblTunaiPrompt.setForeground(UIUtils.COLOR_TEXT_MAIN);

        txtTunai = UIUtils.createTextField(10);
        txtTunai.setFont(new Font("SansSerif", Font.BOLD, 16));
        tunaiPanel.add(lblTunaiPrompt, BorderLayout.NORTH);
        tunaiPanel.add(txtTunai, BorderLayout.CENTER);

        // Tombol Nominal Cepat yang intuitif
        JPanel quickCash = new JPanel(new GridLayout(2, 3, 6, 6));
        quickCash.setOpaque(false);
        JButton btnPas = UIUtils.createSecondaryButton("Uang Pas");
        JButton btnPlus50 = UIUtils.createSecondaryButton("+50rb");
        JButton btnPlus100 = UIUtils.createSecondaryButton("+100rb");
        JButton btn200 = UIUtils.createSecondaryButton("200rb");
        JButton btn500 = UIUtils.createSecondaryButton("500rb");
        JButton btnClear = UIUtils.createSecondaryButton("Reset");

        btnPas.addActionListener(e -> {
            if (currentTotal.compareTo(BigDecimal.ZERO) > 0) {
                txtTunai.setText(currentTotal.setScale(0, RoundingMode.HALF_UP).toPlainString());
            } else {
                txtTunai.setText("0");
            }
        });

        btnPlus50.addActionListener(e -> tambahNominalTunai(50000));
        btnPlus100.addActionListener(e -> tambahNominalTunai(100000));
        btn200.addActionListener(e -> setNominalTunai(200000));
        btn500.addActionListener(e -> setNominalTunai(500000));
        btnClear.addActionListener(e -> {
            txtTunai.setText("");
            lblKembalian.setText("Kembalian: Rp 0");
            lblKembalian.setForeground(UIUtils.COLOR_TEXT_MUTED);
        });

        quickCash.add(btnPas);
        quickCash.add(btnPlus50);
        quickCash.add(btnPlus100);
        quickCash.add(btn200);
        quickCash.add(btn500);
        quickCash.add(btnClear);

        tunaiPanel.add(quickCash, BorderLayout.SOUTH);

        lblKembalian = new JLabel("Kembalian: Rp 0");
        lblKembalian.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblKembalian.setForeground(UIUtils.COLOR_SUCCESS_DARK);

        txtTunai.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { hitungKembalian(); }
            @Override public void removeUpdate(DocumentEvent e) { hitungKembalian(); }
            @Override public void changedUpdate(DocumentEvent e) { hitungKembalian(); }
        });

        billDetails.add(lblSubtotal);
        billDetails.add(Box.createVerticalStrut(6));
        billDetails.add(lblDiskon);
        billDetails.add(Box.createVerticalStrut(10));
        billDetails.add(lblTotalAkhir);
        billDetails.add(Box.createVerticalStrut(14));
        billDetails.add(tunaiPanel);
        billDetails.add(Box.createVerticalStrut(12));
        billDetails.add(lblKembalian);

        billPanel.add(billDetails, BorderLayout.CENTER);

        JButton btnBayar = UIUtils.createSuccessButton("💳 BAYAR & CETAK NOTA");
        btnBayar.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnBayar.setPreferredSize(new Dimension(0, 48));
        btnBayar.addActionListener(e -> prosesPembayaran());
        billPanel.add(btnBayar, BorderLayout.SOUTH);

        centerPanel.add(billPanel, BorderLayout.EAST);
        add(centerPanel, BorderLayout.CENTER);
    }

    /** NOTE: Menambahkan nominal cepat (misal +50rb atau +100rb) ke nilai uang tunai yang sudah tertulis di input kasir. | Keyword: tambahNominalTunai tombol cepat tunai kasir penjualanPanel gui */
    private void tambahNominalTunai(long nominal) {
        BigDecimal current = parseUang(txtTunai.getText());
        BigDecimal baru = current.add(BigDecimal.valueOf(nominal));
        txtTunai.setText(baru.toPlainString());
    }

    /** NOTE: Mengatur nilai input uang tunai kasir langsung ke nominal tertentu (misal 200rb atau 500rb). | Keyword: setNominalTunai tombol cepat tunai kasir penjualanPanel gui */
    private void setNominalTunai(long nominal) {
        txtTunai.setText(String.valueOf(nominal));
    }

    /**
     * Mem-parsing string uang secara aman, mendukung format polos (150000),
     * format bertitik (150.000), berkoma (150,000), maupun awalan Rp.
     * NOTE: Mengonversi teks nominal uang (mendukung "Rp", titik/koma ribuan, dan desimal ,00/.00) menjadi BigDecimal aman tanpa error. | Keyword: parseUang parser nominal rupiah tunai kasir */
    public static BigDecimal parseUang(String text) {
        if (text == null) return BigDecimal.ZERO;
        String s = text.trim();
        if (s.isEmpty()) return BigDecimal.ZERO;

        s = s.replaceAll("(?i)^rp\\.?\\s*", "");
        if (s.endsWith(",00") || s.endsWith(".00")) {
            s = s.substring(0, s.length() - 3);
        }
        String clean = s.replaceAll("[^0-9]", "");
        if (clean.isEmpty()) return BigDecimal.ZERO;

        try {
            return new BigDecimal(clean);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /** NOTE: Memperbarui badge status pelanggan (hijau dengan persen diskon & poin jika Member, abu jika Reguler) lalu menghitung ulang total belanja. | Keyword: updateInfoPelanggan member diskon badge penjualanPanel gui */
    private void updateInfoPelanggan() {
        PelangganItem pi = (PelangganItem) cmbPelanggan.getSelectedItem();
        if (pi == null || pi.pelanggan == null) return;

        Pelanggan p = pi.pelanggan;
        if (p instanceof PelangganMember pm) {
            lblStatusMember.setText(String.format(" ⭐ MEMBER [%.1f%% Diskon | Poin: %d] ",
                    pm.getDiskonPersen(), pm.getPoin()));
            lblStatusMember.setBackground(new Color(220, 252, 231));
            lblStatusMember.setForeground(new Color(22, 101, 52));
            lblStatusMember.setBorder(new CompoundBorder(
                    new LineBorder(new Color(134, 239, 172), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
        } else {
            lblStatusMember.setText(" [Pelanggan Reguler] ");
            lblStatusMember.setBackground(new Color(241, 245, 249));
            lblStatusMember.setForeground(UIUtils.COLOR_TEXT_MUTED);
            lblStatusMember.setBorder(new CompoundBorder(
                    new LineBorder(UIUtils.COLOR_BORDER, 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
        }
        hitungTotalBelanja();
    }

    /** NOTE: Menghitung sisa stok tersedia real-time (stok DB dikurangi jumlah di keranjang) dan memberi warna merah jika habis atau <= 3 pcs. | Keyword: updateInfoStok cek sisa stok keranjang penjualanPanel gui */
    public void updateInfoStok() {
        PakaianItem pi = (PakaianItem) cmbProduk.getSelectedItem();
        if (pi != null && pi.pakaian != null) {
            Pakaian p = pi.pakaian;
            Pakaian fresh = service.getProdukDAO().getProdukById(p.getIdProduk());
            int stokDb = (fresh != null) ? fresh.getStok() : p.getStok();

            int qtyDiKeranjang = 0;
            for (TokoBajuService.ItemPesanan ip : keranjang) {
                if (ip.pakaian().getIdProduk().equals(p.getIdProduk())) {
                    qtyDiKeranjang += ip.jumlah();
                }
            }

            int sisaTersedia = stokDb - qtyDiKeranjang;
            if (sisaTersedia <= 0) {
                lblInfoStok.setText("Stok: Habis (0)");
                lblInfoStok.setForeground(UIUtils.COLOR_DANGER);
            } else {
                lblInfoStok.setText("Sisa Stok: " + sisaTersedia + " pcs");
                if (sisaTersedia <= 3) {
                    lblInfoStok.setForeground(UIUtils.COLOR_DANGER);
                } else {
                    lblInfoStok.setForeground(UIUtils.COLOR_TEXT_MUTED);
                }
            }
        } else {
            lblInfoStok.setText("Stok: 0");
            lblInfoStok.setForeground(UIUtils.COLOR_TEXT_MUTED);
        }
    }

    /** NOTE: Memvalidasi qty & stok terbaru dari DB, menambahkan/mengakumulasi produk ke keranjang, mereset spinner ke 1, dan memperbarui tabel serta total. | Keyword: tambahKeKeranjang validasi stok akumulasi keranjang kasir pos */
    public void tambahKeKeranjang() {
        PakaianItem item = (PakaianItem) cmbProduk.getSelectedItem();
        if (item == null || item.pakaian == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih produk pakaian terlebih dahulu!\n(Pastikan data produk sudah ada di database)",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qty;
        try {
            spnJumlah.commitEdit();
            Object val = spnJumlah.getValue();
            if (val instanceof Number num) {
                qty = num.intValue();
            } else {
                qty = Integer.parseInt(val.toString().trim());
            }
        } catch (Exception ex) {
            try {
                JComponent editor = spnJumlah.getEditor();
                if (editor instanceof JSpinner.DefaultEditor de) {
                    qty = Integer.parseInt(de.getTextField().getText().trim());
                } else {
                    qty = 1;
                }
            } catch (Exception e2) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah pesanan harus berupa angka bulat positif!",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                spnJumlah.setValue(1);
                return;
            }
        }

        if (qty <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah produk yang dipesan harus minimal 1!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            spnJumlah.setValue(1);
            return;
        }

        Pakaian p = item.pakaian;
        // Ambil data produk terbaru dari database untuk memastikan akurasi stok
        Pakaian fresh = service.getProdukDAO().getProdukById(p.getIdProduk());
        if (fresh != null) {
            p = fresh;
        }

        int qtySudahAda = 0;
        for (TokoBajuService.ItemPesanan ip : keranjang) {
            if (ip.pakaian().getIdProduk().equals(p.getIdProduk())) {
                qtySudahAda += ip.jumlah();
            }
        }

        int sisaBisaDipesan = p.getStok() - qtySudahAda;
        if (p.getStok() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Stok produk '" + p.getNamaProduk() + "' saat ini sedang habis (0 pcs)!\n" +
                    "Silakan lakukan restock produk terlebih dahulu di menu Pembelian/Restock.",
                    "Stok Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (qty > sisaBisaDipesan) {
            JOptionPane.showMessageDialog(this,
                    "Stok tidak mencukupi untuk menambah pesanan ini!\n" +
                    "Total Stok di Toko  : " + p.getStok() + " pcs\n" +
                    "Sudah di Keranjang  : " + qtySudahAda + " pcs\n" +
                    "Sisa yang Tersedia  : " + Math.max(0, sisaBisaDipesan) + " pcs\n" +
                    "Jumlah Diminta      : " + qty + " pcs",
                    "Stok Kurang", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean updated = false;
        int targetRow = -1;
        for (int i = 0; i < keranjang.size(); i++) {
            TokoBajuService.ItemPesanan ip = keranjang.get(i);
            if (ip.pakaian().getIdProduk().equals(p.getIdProduk())) {
                keranjang.set(i, new TokoBajuService.ItemPesanan(p, ip.jumlah() + qty));
                updated = true;
                targetRow = i;
                break;
            }
        }
        if (!updated) {
            keranjang.add(new TokoBajuService.ItemPesanan(p, qty));
            targetRow = keranjang.size() - 1;
        }

        // Reset spinner ke nilai 1 setelah berhasil menambah pesanan
        spnJumlah.setValue(1);

        updateTabelKeranjang();
        hitungTotalBelanja();
        updateInfoStok();

        // Sorot baris item di tabel keranjang
        if (targetRow >= 0 && targetRow < tableKeranjang.getRowCount()) {
            tableKeranjang.setRowSelectionInterval(targetRow, targetRow);
            tableKeranjang.scrollRectToVisible(tableKeranjang.getCellRect(targetRow, 0, true));
        }
    }

    /** NOTE: Menghapus baris item yang dipilih dari keranjang belanja lalu menghitung ulang total, kembalian, dan sisa stok. | Keyword: hapusItemKeranjang keranjang penjualanPanel gui */
    private void hapusItemKeranjang() {
        int row = tableKeranjang.getSelectedRow();
        if (row != -1 && row < keranjang.size()) {
            keranjang.remove(row);
            updateTabelKeranjang();
            hitungTotalBelanja();
            updateInfoStok();
        } else {
            JOptionPane.showMessageDialog(this, "Klik baris item di tabel keranjang yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** NOTE: Mengosongkan seluruh isi keranjang belanja, input tunai, serta mereset tampilan total dan kembalian ke Rp 0. | Keyword: kosongkanKeranjang reset keranjang penjualanPanel gui */
    private void kosongkanKeranjang() {
        keranjang.clear();
        updateTabelKeranjang();
        hitungTotalBelanja();
        updateInfoStok();
        txtTunai.setText("");
        lblKembalian.setText("Kembalian: Rp 0");
        lblKembalian.setForeground(UIUtils.COLOR_TEXT_MUTED);
    }

    /** NOTE: Menyinkronkan isi List keranjang ke DefaultTableModel tabel kasir lengkap dengan perhitungan subtotal per baris. | Keyword: updateTabelKeranjang tabel keranjang kasir penjualanPanel */
    private void updateTabelKeranjang() {
        tableModel.setRowCount(0);
        for (TokoBajuService.ItemPesanan ip : keranjang) {
            Pakaian p = ip.pakaian();
            BigDecimal sub = p.getHargaJual().multiply(BigDecimal.valueOf(ip.jumlah()));
            tableModel.addRow(new Object[]{
                    p.getIdProduk(),
                    p.getNamaProduk(),
                    p.getUkuran(),
                    UIUtils.formatRupiah(p.getHargaJual()),
                    ip.jumlah(),
                    UIUtils.formatRupiah(sub)
            });
        }
    }

    /** NOTE: Menghitung subtotal seluruh item di keranjang, potongan diskon jika pelanggan adalah PelangganMember, total akhir, dan memperbarui label kembalian. | Keyword: hitungTotalBelanja kalkulasi subtotal diskon member total kasir */
    private void hitungTotalBelanja() {
        currentSubtotal = BigDecimal.ZERO;
        for (TokoBajuService.ItemPesanan ip : keranjang) {
            BigDecimal sub = ip.pakaian().getHargaJual().multiply(BigDecimal.valueOf(ip.jumlah()));
            currentSubtotal = currentSubtotal.add(sub);
        }

        currentDiskon = BigDecimal.ZERO;
        PelangganItem pi = (PelangganItem) cmbPelanggan.getSelectedItem();
        if (pi != null && pi.pelanggan instanceof PelangganMember pm) {
            currentDiskon = pm.hitungNominalDiskon(currentSubtotal);
        }

        currentTotal = currentSubtotal.subtract(currentDiskon);
        if (currentTotal.compareTo(BigDecimal.ZERO) < 0) {
            currentTotal = BigDecimal.ZERO;
        }

        lblSubtotal.setText("Subtotal: " + UIUtils.formatRupiah(currentSubtotal));
        lblDiskon.setText("Diskon Member: -" + UIUtils.formatRupiah(currentDiskon));
        lblTotalAkhir.setText("TOTAL: " + UIUtils.formatRupiah(currentTotal));

        hitungKembalian();
    }

    /** NOTE: Menghitung selisih uang tunai dengan total belanja secara live; tampilkan "Kembalian" (hijau) atau "Kurang" (merah). | Keyword: hitungKembalian tunai kembalian kurang kasir pos */
    private void hitungKembalian() {
        String tunaiStr = txtTunai.getText().trim();
        if (tunaiStr.isEmpty()) {
            lblKembalian.setText("Kembalian: Rp 0");
            lblKembalian.setForeground(UIUtils.COLOR_TEXT_MUTED);
            return;
        }

        BigDecimal tunai = parseUang(tunaiStr);
        BigDecimal kembalian = tunai.subtract(currentTotal);
        if (kembalian.compareTo(BigDecimal.ZERO) >= 0) {
            lblKembalian.setText("Kembalian: " + UIUtils.formatRupiah(kembalian));
            lblKembalian.setForeground(UIUtils.COLOR_SUCCESS_DARK);
        } else {
            lblKembalian.setText("Kurang: " + UIUtils.formatRupiah(kembalian.abs()));
            lblKembalian.setForeground(UIUtils.COLOR_DANGER);
        }
    }

    /** NOTE: Memvalidasi keranjang & kecukupan uang tunai, memanggil TokoBajuService.prosesPenjualanGUI, menampilkan NotaDialog struk, lalu mereset keranjang. | Keyword: prosesPembayaran bayar checkout nota transaksi kasir pos */
    private void prosesPembayaran() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Keranjang belanja masih kosong!\nSilakan tambahkan pakaian ke keranjang terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tunaiStr = txtTunai.getText().trim();
        BigDecimal tunai = parseUang(tunaiStr);

        if (tunai.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan nominal uang tunai yang diterima dari pembeli!",
                    "Input Tunai Kosong", JOptionPane.WARNING_MESSAGE);
            txtTunai.requestFocus();
            return;
        }

        if (tunai.compareTo(currentTotal) < 0) {
            JOptionPane.showMessageDialog(this,
                    "Uang tunai tidak mencukupi!\n" +
                    "Total Belanja : " + UIUtils.formatRupiah(currentTotal) + "\n" +
                    "Uang Tunai    : " + UIUtils.formatRupiah(tunai) + "\n" +
                    "Kekurangan    : " + UIUtils.formatRupiah(currentTotal.subtract(tunai)),
                    "Uang Kurang", JOptionPane.WARNING_MESSAGE);
            txtTunai.requestFocus();
            return;
        }

        PelangganItem pi = (PelangganItem) cmbPelanggan.getSelectedItem();
        Pelanggan pelanggan = (pi != null && pi.pelanggan != null)
                ? pi.pelanggan
                : new Pelanggan("PL-GUEST", "Pelanggan Umum", "-", "-", "Reguler");

        String idPenjualan = TokoBajuService.generateIdTransaksi("PJ");

        try {
            TokoBajuService.HasilTransaksi hasil = service.prosesPenjualanGUI(
                    idPenjualan, pelanggan, new ArrayList<>(keranjang), mainFrame.getKasirAktif(), tunai);

            if (hasil.sukses()) {
                // Tampilkan Dialog Nota Pratinjau Struk
                NotaDialog dlg = new NotaDialog(mainFrame, "Nota Penjualan Kasir - " + idPenjualan, hasil.nota());
                dlg.setVisible(true);

                // Bersihkan keranjang dan input tunai
                kosongkanKeranjang();
                mainFrame.refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, hasil.pesan(), "Transaksi Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Terjadi kesalahan saat memproses transaksi:\n" + ex.getMessage(),
                    "Kesalahan Sistem", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** NOTE: Memuat ulang daftar pelanggan (termasuk Pelanggan Umum) dan produk baju ke dropdown tanpa menghilangkan item yang sedang dipilih. | Keyword: refreshData dropdown pelanggan produk penjualanPanel gui */
    public void refreshData() {
        Pelanggan selectedP = null;
        if (cmbPelanggan.getSelectedItem() != null) {
            selectedP = ((PelangganItem) cmbPelanggan.getSelectedItem()).pelanggan;
        }

        cmbPelanggan.removeAllItems();
        Pelanggan guest = new Pelanggan("PL-GUEST", "Pelanggan Umum / Tamu", "-", "-", "Reguler");
        cmbPelanggan.addItem(new PelangganItem(guest));

        List<Pelanggan> listP = service.getPelangganDAO().getAllPelanggan();
        for (Pelanggan p : listP) {
            if ("PL-GUEST".equalsIgnoreCase(p.getId())) continue;
            PelangganItem item = new PelangganItem(p);
            cmbPelanggan.addItem(item);
            if (selectedP != null && p.getId().equals(selectedP.getId())) {
                cmbPelanggan.setSelectedItem(item);
            }
        }

        // Simpan produk pakaian yang sebelumnya dipilih agar seleksi tidak hilang
        Pakaian selectedB = null;
        if (cmbProduk.getSelectedItem() != null) {
            selectedB = ((PakaianItem) cmbProduk.getSelectedItem()).pakaian;
        }

        cmbProduk.removeAllItems();
        List<Pakaian> listBaju = service.getProdukDAO().getAllProduk();
        PakaianItem itemToSelect = null;
        for (Pakaian b : listBaju) {
            PakaianItem pi = new PakaianItem(b);
            cmbProduk.addItem(pi);
            if (selectedB != null && b.getIdProduk().equals(selectedB.getIdProduk())) {
                itemToSelect = pi;
            }
        }
        if (itemToSelect != null) {
            cmbProduk.setSelectedItem(itemToSelect);
        }

        updateInfoStok();
        updateInfoPelanggan();
    }

    /** NOTE: Mengambil list item pesanan di keranjang kasir (digunakan juga untuk unit testing). | Keyword: getter keranjang penjualanPanel */
    public List<TokoBajuService.ItemPesanan> getKeranjang() {
        return keranjang;
    }

    /** NOTE: Mengambil komponen JComboBox daftar produk pakaian pada panel kasir. | Keyword: getter cmbProduk penjualanPanel */
    public JComboBox<PakaianItem> getCmbProduk() {
        return cmbProduk;
    }

    /** NOTE: Mengambil komponen JSpinner jumlah beli pada panel kasir. | Keyword: getter spnJumlah penjualanPanel */
    public JSpinner getSpnJumlah() {
        return spnJumlah;
    }

    /** NOTE: Mengambil label informasi sisa stok produk pada panel kasir. | Keyword: getter lblInfoStok penjualanPanel */
    public JLabel getLblInfoStok() {
        return lblInfoStok;
    }

    /** NOTE: Mengambil komponen JTable keranjang belanja kasir. | Keyword: getter tableKeranjang penjualanPanel */
    public JTable getTableKeranjang() {
        return tableKeranjang;
    }

    /** NOTE: Mengambil model tabel keranjang belanja kasir. | Keyword: getter tableModel penjualanPanel */
    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    private record PelangganItem(Pelanggan pelanggan) {
        /** NOTE: Memformat tampilan item pelanggan pada JComboBox dropdown kasir. | Keyword: toString pelangganItem combobox penjualanPanel */
        @Override
        public String toString() {
            if ("PL-GUEST".equals(pelanggan.getId())) return "👤 " + pelanggan.getNama();
            return pelanggan.getId() + " - " + pelanggan.getNama() + " (" + pelanggan.getJenisPelanggan() + ")";
        }
    }

    private record PakaianItem(Pakaian pakaian) {
        /** NOTE: Memformat tampilan item pakaian (ID, nama, ukuran, harga jual) pada JComboBox dropdown kasir. | Keyword: toString pakaianItem combobox penjualanPanel */
        @Override
        public String toString() {
            return pakaian.getIdProduk() + " - " + pakaian.getNamaProduk() +
                    " [" + pakaian.getUkuran() + "] - " + UIUtils.formatRupiah(pakaian.getHargaJual());
        }
    }
}
