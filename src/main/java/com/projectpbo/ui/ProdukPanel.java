package com.projectpbo.ui;

import com.projectpbo.model.Pakaian;
import com.projectpbo.service.TokoBajuService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Panel Kelola Produk Baju / Pakaian.
 */
public class ProdukPanel extends JPanel {
    private final MainFrame mainFrame;
    private final TokoBajuService service;

    private JTable tableProduk;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtSearch;
    private JTextField txtId;
    private JTextField txtNama;
    private JComboBox<String> cmbKategori;
    private JComboBox<String> cmbUkuran;
    private JTextField txtWarna;
    private JTextField txtBahan;
    private JTextField txtHargaBeli;
    private JTextField txtHargaJual;
    private JSpinner spnStok;

    /** NOTE: Constructor ProdukPanel: menginisialisasi tampilan manajemen produk baju dan memuat data produk dari database. | Keyword: constructor produkPanel crud pakaian gui */
    public ProdukPanel(MainFrame mainFrame, TokoBajuService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        initUI();
        refreshData();
    }

    /** NOTE: Membangun UI split-pane ProdukPanel: kiri tabel + kotak pencarian real-time (TableRowSorter), kanan form input dan tombol CRUD. | Keyword: initUI tabel search filter form produkPanel gui */
    private void initUI() {
        // Left Side: Tabel & Pencarian
        JPanel leftPanel = UIUtils.createCardPanel();
        leftPanel.setLayout(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
        searchPanel.setOpaque(false);
        JLabel lblSearch = new JLabel("🔍 Cari Pakaian: ");
        lblSearch.setFont(UIUtils.FONT_BOLD);
        lblSearch.setForeground(UIUtils.COLOR_TEXT_MAIN);
        txtSearch = UIUtils.createTextField(20);
        searchPanel.add(lblSearch, BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        JButton btnRefresh = UIUtils.createSecondaryButton("🔄 Refresh");
        btnRefresh.addActionListener(e -> refreshData());
        searchPanel.add(btnRefresh, BorderLayout.EAST);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Nama Produk", "Kategori", "Ukuran", "Warna", "Bahan", "Harga Beli", "Harga Jual", "Stok"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tableProduk = new JTable(tableModel);
        UIUtils.styleTable(tableProduk);
        sorter = new TableRowSorter<>(tableModel);
        tableProduk.setRowSorter(sorter);

        // Filter pencarian real-time
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = txtSearch.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        // Klik baris tabel mengisi form input
        tableProduk.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableProduk.getSelectedRow() != -1) {
                int modelRow = tableProduk.convertRowIndexToModel(tableProduk.getSelectedRow());
                txtId.setText(tableModel.getValueAt(modelRow, 0).toString());
                txtNama.setText(tableModel.getValueAt(modelRow, 1).toString());
                cmbKategori.setSelectedItem(tableModel.getValueAt(modelRow, 2).toString());
                cmbUkuran.setSelectedItem(tableModel.getValueAt(modelRow, 3).toString());
                txtWarna.setText(tableModel.getValueAt(modelRow, 4).toString());
                txtBahan.setText(tableModel.getValueAt(modelRow, 5).toString());

                String hb = tableModel.getValueAt(modelRow, 6).toString().replaceAll("[^0-9]", "");
                String hj = tableModel.getValueAt(modelRow, 7).toString().replaceAll("[^0-9]", "");
                txtHargaBeli.setText(hb);
                txtHargaJual.setText(hj);

                int stok = (int) tableModel.getValueAt(modelRow, 8);
                spnStok.setValue(stok);

                txtId.setEditable(false);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableProduk);
        leftPanel.add(scrollPane, BorderLayout.CENTER);

        // Right Side: Form Input Produk
        JPanel rightPanel = UIUtils.createCardPanel();
        rightPanel.setPreferredSize(new Dimension(360, 0));
        rightPanel.setLayout(new BorderLayout(10, 10));

        JLabel formTitle = new JLabel("Form Data Produk Baju");
        formTitle.setFont(UIUtils.FONT_HEADER);
        formTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);
        rightPanel.add(formTitle, BorderLayout.NORTH);

        JPanel formFields = new JPanel(new GridLayout(9, 2, 8, 8));
        formFields.setOpaque(false);

        txtId = UIUtils.createTextField(10);
        txtNama = UIUtils.createTextField(15);
        cmbKategori = new JComboBox<>(new String[]{"Kaos", "Kemeja", "Celana", "Jaket", "Gamis", "Hoodie", "Jas", "Lainnya"});
        UIUtils.styleComboBox(cmbKategori);

        cmbUkuran = new JComboBox<>(new String[]{"S", "M", "L", "XL", "XXL", "All Size"});
        UIUtils.styleComboBox(cmbUkuran);

        txtWarna = UIUtils.createTextField(10);
        txtBahan = UIUtils.createTextField(10);
        txtHargaBeli = UIUtils.createTextField(10);
        txtHargaJual = UIUtils.createTextField(10);
        spnStok = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        spnStok.setFont(UIUtils.FONT_REGULAR);

        formFields.add(UIUtils.createFormLabel("ID Produk:"));
        formFields.add(txtId);
        formFields.add(UIUtils.createFormLabel("Nama Produk:"));
        formFields.add(txtNama);
        formFields.add(UIUtils.createFormLabel("Kategori:"));
        formFields.add(cmbKategori);
        formFields.add(UIUtils.createFormLabel("Ukuran:"));
        formFields.add(cmbUkuran);
        formFields.add(UIUtils.createFormLabel("Warna:"));
        formFields.add(txtWarna);
        formFields.add(UIUtils.createFormLabel("Bahan:"));
        formFields.add(txtBahan);
        formFields.add(UIUtils.createFormLabel("Harga Beli (Modal):"));
        formFields.add(txtHargaBeli);
        formFields.add(UIUtils.createFormLabel("Harga Jual:"));
        formFields.add(txtHargaJual);
        formFields.add(UIUtils.createFormLabel("Stok:"));
        formFields.add(spnStok);

        rightPanel.add(formFields, BorderLayout.CENTER);

        // Buttons Form
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);

        JButton btnTambah = UIUtils.createSuccessButton("➕ Tambah");
        btnTambah.addActionListener(e -> tambahProduk());

        JButton btnUbah = UIUtils.createPrimaryButton("✏️ Ubah");
        btnUbah.addActionListener(e -> ubahProduk());

        JButton btnHapus = UIUtils.createDangerButton("🗑️ Hapus");
        btnHapus.addActionListener(e -> hapusProduk());

        JButton btnReset = UIUtils.createSecondaryButton("🔄 Reset Form");
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnTambah);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        rightPanel.add(btnPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.68);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);
    }

    /** NOTE: Memvalidasi input form produk (ID, nama, angka harga beli/jual), membuat objek Pakaian, lalu menyimpannya via ProdukDAO.insertProduk. | Keyword: tambahProduk create validasi pakaian produkPanel gui */
    private void tambahProduk() {
        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        if (id.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID dan Nama Produk wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            BigDecimal hb = new BigDecimal(txtHargaBeli.getText().trim());
            BigDecimal hj = new BigDecimal(txtHargaJual.getText().trim());
            int stok = (int) spnStok.getValue();
            String kat = (String) cmbKategori.getSelectedItem();
            String uk = (String) cmbUkuran.getSelectedItem();
            String warna = txtWarna.getText().trim();
            String bahan = txtBahan.getText().trim();

            Pakaian baru = new Pakaian(id, nama, hb, hj, stok, uk, warna, kat, bahan);
            boolean sukses = service.getProdukDAO().insertProduk(baru);
            if (sukses) {
                JOptionPane.showMessageDialog(this, "Produk pakaian berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                mainFrame.refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambahkan produk (Pastikan ID belum terdaftar).", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga beli dan harga jual harus berupa angka valid!", "Kesalahan Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** NOTE: Memperbarui data produk terpilih berdasarkan ID pada form melalui ProdukDAO.updateProduk dan me-refresh seluruh panel. | Keyword: ubahProduk update edit pakaian produkPanel gui */
    private void ubahProduk() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel yang ingin diubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String nama = txtNama.getText().trim();
            BigDecimal hb = new BigDecimal(txtHargaBeli.getText().trim());
            BigDecimal hj = new BigDecimal(txtHargaJual.getText().trim());
            int stok = (int) spnStok.getValue();
            String kat = (String) cmbKategori.getSelectedItem();
            String uk = (String) cmbUkuran.getSelectedItem();
            String warna = txtWarna.getText().trim();
            String bahan = txtBahan.getText().trim();

            Pakaian p = new Pakaian(id, nama, hb, hj, stok, uk, warna, kat, bahan);
            boolean sukses = service.getProdukDAO().updateProduk(p);
            if (sukses) {
                JOptionPane.showMessageDialog(this, "Data produk berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                mainFrame.refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui data produk.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga beli dan harga jual harus berupa angka valid!", "Kesalahan Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** NOTE: Meminta konfirmasi dialog lalu menghapus produk terpilih dari database melalui ProdukDAO.deleteProduk. | Keyword: hapusProduk delete konfirmasi produkPanel gui */
    private void hapusProduk() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus produk " + id + " (" + txtNama.getText() + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            boolean sukses = service.getProdukDAO().deleteProduk(id);
            if (sukses) {
                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                mainFrame.refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus produk dari database.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** NOTE: Mengosongkan seluruh field form produk, mengaktifkan kembali input ID, dan menghapus seleksi tabel. | Keyword: resetForm clear form produkPanel gui */
    private void resetForm() {
        txtId.setText("");
        txtId.setEditable(true);
        txtNama.setText("");
        txtWarna.setText("");
        txtBahan.setText("");
        txtHargaBeli.setText("");
        txtHargaJual.setText("");
        spnStok.setValue(0);
        cmbKategori.setSelectedIndex(0);
        cmbUkuran.setSelectedIndex(0);
        tableProduk.clearSelection();
    }

    /** NOTE: Mengambil ulang daftar seluruh Pakaian dari ProdukDAO dan mengisi ulang baris tabel produk dengan format Rupiah. | Keyword: refreshData muat tabel produkPanel gui */
    public void refreshData() {
        tableModel.setRowCount(0);
        List<Pakaian> list = service.getProdukDAO().getAllProduk();
        for (Pakaian p : list) {
            tableModel.addRow(new Object[]{
                    p.getIdProduk(),
                    p.getNamaProduk(),
                    p.getKategori(),
                    p.getUkuran(),
                    p.getWarna(),
                    p.getBahan(),
                    UIUtils.formatRupiah(p.getHargaBeli()),
                    UIUtils.formatRupiah(p.getHargaJual()),
                    p.getStok()
            });
        }
    }
}
