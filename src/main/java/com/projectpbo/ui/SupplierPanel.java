package com.projectpbo.ui;

import com.projectpbo.service.TokoBajuService;
import com.unri.pbo.Supplier;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel Kelola Data Supplier Konveksi / Distributor Baju.
 */
public class SupplierPanel extends JPanel {
    private final MainFrame mainFrame;
    private final TokoBajuService service;

    private JTable tableSupplier;
    private DefaultTableModel tableModel;

    private JTextField txtId;
    private JTextField txtPic;
    private JTextField txtPerusahaan;
    private JTextField txtTelepon;
    private JTextField txtAlamat;

    /** NOTE: Constructor SupplierPanel: membangun antarmuka kelola data supplier konveksi dan memuat daftar supplier dari DB. | Keyword: constructor supplierPanel crud konveksi gui */
    public SupplierPanel(MainFrame mainFrame, TokoBajuService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        initUI();
        refreshData();
    }

    /** NOTE: Menyusun UI split-pane SupplierPanel: kiri tabel daftar supplier, kanan form data PIC/perusahaan/telepon/alamat dan tombol CRUD. | Keyword: initUI tabel form supplierPanel gui */
    private void initUI() {
        // Left Side: Tabel Supplier
        JPanel leftPanel = UIUtils.createCardPanel();
        leftPanel.setLayout(new BorderLayout(10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel lblHeader = new JLabel("Daftar Supplier Konveksi & Distributor");
        lblHeader.setFont(UIUtils.FONT_HEADER);
        lblHeader.setForeground(UIUtils.COLOR_PRIMARY_DARK);

        JButton btnRefresh = UIUtils.createSecondaryButton("🔄 Refresh");
        btnRefresh.addActionListener(e -> refreshData());
        topBar.add(lblHeader, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);
        leftPanel.add(topBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Kontak PIC", "Nama Perusahaan Konveksi", "No. Telepon", "Alamat"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tableSupplier = new JTable(tableModel);
        UIUtils.styleTable(tableSupplier);

        tableSupplier.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableSupplier.getSelectedRow() != -1) {
                int row = tableSupplier.getSelectedRow();
                txtId.setText(tableModel.getValueAt(row, 0).toString());
                txtPic.setText(tableModel.getValueAt(row, 1).toString());
                txtPerusahaan.setText(tableModel.getValueAt(row, 2).toString());
                txtTelepon.setText(tableModel.getValueAt(row, 3).toString());
                txtAlamat.setText(tableModel.getValueAt(row, 4).toString());
                txtId.setEditable(false);
            }
        });

        leftPanel.add(new JScrollPane(tableSupplier), BorderLayout.CENTER);

        // Right Side: Form Input
        JPanel rightPanel = UIUtils.createCardPanel();
        rightPanel.setPreferredSize(new Dimension(360, 0));
        rightPanel.setLayout(new BorderLayout(10, 10));

        JLabel formTitle = new JLabel("Form Data Supplier");
        formTitle.setFont(UIUtils.FONT_HEADER);
        formTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);
        rightPanel.add(formTitle, BorderLayout.NORTH);

        JPanel formFields = new JPanel(new GridLayout(5, 2, 8, 12));
        formFields.setOpaque(false);

        txtId = UIUtils.createTextField(10);
        txtPic = UIUtils.createTextField(15);
        txtPerusahaan = UIUtils.createTextField(15);
        txtTelepon = UIUtils.createTextField(12);
        txtAlamat = UIUtils.createTextField(15);

        formFields.add(UIUtils.createFormLabel("ID Supplier:"));
        formFields.add(txtId);
        formFields.add(UIUtils.createFormLabel("Nama Kontak PIC:"));
        formFields.add(txtPic);
        formFields.add(UIUtils.createFormLabel("Nama Perusahaan:"));
        formFields.add(txtPerusahaan);
        formFields.add(UIUtils.createFormLabel("No. Telepon:"));
        formFields.add(txtTelepon);
        formFields.add(UIUtils.createFormLabel("Alamat:"));
        formFields.add(txtAlamat);

        rightPanel.add(formFields, BorderLayout.CENTER);

        // Tombol Aksi
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);

        JButton btnTambah = UIUtils.createSuccessButton("➕ Tambah");
        btnTambah.addActionListener(e -> simpanSupplier(true));

        JButton btnUbah = UIUtils.createPrimaryButton("✏️ Ubah");
        btnUbah.addActionListener(e -> simpanSupplier(false));

        JButton btnHapus = UIUtils.createDangerButton("🗑️ Hapus");
        btnHapus.addActionListener(e -> hapusSupplier());

        JButton btnReset = UIUtils.createSecondaryButton("🔄 Reset Form");
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnTambah);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        rightPanel.add(btnPanel, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setResizeWeight(0.68);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    /** NOTE: Menyimpan data supplier baru (isNew=true) atau memperbarui supplier yang ada (isNew=false) melalui SupplierDAO setelah validasi ID & nama perusahaan. | Keyword: simpanSupplier tambah ubah supplierPanel gui */
    private void simpanSupplier(boolean isNew) {
        String id = txtId.getText().trim();
        String pic = txtPic.getText().trim();
        String per = txtPerusahaan.getText().trim();
        String telp = txtTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (id.isEmpty() || per.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID dan Nama Perusahaan wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Supplier s = new Supplier(id, pic, alamat, telp, per);
        boolean sukses = isNew ? service.getSupplierDAO().insertSupplier(s)
                               : service.getSupplierDAO().updateSupplier(s);

        if (sukses) {
            JOptionPane.showMessageDialog(this,
                    "Data supplier berhasil " + (isNew ? "ditambahkan!" : "diperbarui!"),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            mainFrame.refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal memproses supplier di database.", "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** NOTE: Meminta konfirmasi lalu menghapus data supplier terpilih melalui SupplierDAO.deleteSupplier. | Keyword: hapusSupplier delete konfirmasi supplierPanel gui */
    private void hapusSupplier() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih supplier yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus supplier " + id + " (" + txtPerusahaan.getText() + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            boolean sukses = service.getSupplierDAO().deleteSupplier(id);
            if (sukses) {
                JOptionPane.showMessageDialog(this, "Supplier berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                mainFrame.refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus supplier.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** NOTE: Mengosongkan form input supplier, membuka kembali edit ID, dan membersihkan seleksi tabel. | Keyword: resetForm clear form supplierPanel gui */
    private void resetForm() {
        txtId.setText("");
        txtId.setEditable(true);
        txtPic.setText("");
        txtPerusahaan.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");
        tableSupplier.clearSelection();
    }

    /** NOTE: Memuat ulang daftar supplier dari SupplierDAO ke tabel SupplierPanel. | Keyword: refreshData muat tabel supplierPanel gui */
    public void refreshData() {
        tableModel.setRowCount(0);
        List<Supplier> list = service.getSupplierDAO().getAllSupplier();
        for (Supplier s : list) {
            tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getNama(),
                    s.getNamaPerusahaan(),
                    s.getNoTelepon(),
                    s.getAlamat()
            });
        }
    }
}
