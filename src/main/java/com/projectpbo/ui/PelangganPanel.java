package com.projectpbo.ui;

import com.projectpbo.model.PelangganMember;
import com.projectpbo.service.TokoBajuService;
import com.unri.pbo.Pelanggan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel Kelola Pelanggan (Reguler & Member).
 */
public class PelangganPanel extends JPanel {
    private final MainFrame mainFrame;
    private final TokoBajuService service;

    private JTable tablePelanggan;
    private DefaultTableModel tableModel;

    private JTextField txtId;
    private JTextField txtNama;
    private JTextField txtAlamat;
    private JTextField txtTelepon;
    private JComboBox<String> cmbJenis;
    private JSpinner spnDiskon;
    private JSpinner spnPoin;

    /** NOTE: Constructor PelangganPanel: membangun antarmuka manajemen pelanggan Reguler & Member lalu memuat data dari database. | Keyword: constructor pelangganPanel crud member gui */
    public PelangganPanel(MainFrame mainFrame, TokoBajuService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        initUI();
        refreshData();
    }

    /** NOTE: Menyusun UI split-pane PelangganPanel: kiri tabel daftar pelanggan, kanan form input (aktifkan diskon/poin otomatis jika jenis Member) & tombol CRUD. | Keyword: initUI tabel form member pelangganPanel gui */
    private void initUI() {
        // Left Side: Tabel Pelanggan
        JPanel leftPanel = UIUtils.createCardPanel();
        leftPanel.setLayout(new BorderLayout(10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel lblHeader = new JLabel("Daftar Pelanggan Toko Baju");
        lblHeader.setFont(UIUtils.FONT_HEADER);
        lblHeader.setForeground(UIUtils.COLOR_PRIMARY_DARK);

        JButton btnRefresh = UIUtils.createSecondaryButton("🔄 Refresh");
        btnRefresh.addActionListener(e -> refreshData());
        topBar.add(lblHeader, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);
        leftPanel.add(topBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Nama Lengkap", "No. Telepon", "Jenis Pelanggan", "Poin", "Diskon (%)", "Alamat"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tablePelanggan = new JTable(tableModel);
        UIUtils.styleTable(tablePelanggan);

        tablePelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablePelanggan.getSelectedRow() != -1) {
                int row = tablePelanggan.getSelectedRow();
                txtId.setText(tableModel.getValueAt(row, 0).toString());
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                txtTelepon.setText(tableModel.getValueAt(row, 2).toString());
                String jenis = tableModel.getValueAt(row, 3).toString();
                cmbJenis.setSelectedItem(jenis);

                int poin = Integer.parseInt(tableModel.getValueAt(row, 4).toString());
                spnPoin.setValue(poin);

                double diskon = Double.parseDouble(tableModel.getValueAt(row, 5).toString().replace("%", "").trim());
                spnDiskon.setValue(diskon);

                txtAlamat.setText(tableModel.getValueAt(row, 6).toString());
                txtId.setEditable(false);
            }
        });

        leftPanel.add(new JScrollPane(tablePelanggan), BorderLayout.CENTER);

        // Right Side: Form Input
        JPanel rightPanel = UIUtils.createCardPanel();
        rightPanel.setPreferredSize(new Dimension(360, 0));
        rightPanel.setLayout(new BorderLayout(10, 10));

        JLabel formTitle = new JLabel("Form Data Pelanggan");
        formTitle.setFont(UIUtils.FONT_HEADER);
        formTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);
        rightPanel.add(formTitle, BorderLayout.NORTH);

        JPanel formFields = new JPanel(new GridLayout(7, 2, 8, 10));
        formFields.setOpaque(false);

        txtId = UIUtils.createTextField(10);
        txtNama = UIUtils.createTextField(15);
        txtTelepon = UIUtils.createTextField(12);
        txtAlamat = UIUtils.createTextField(15);
        cmbJenis = new JComboBox<>(new String[]{"Reguler", "Member"});
        UIUtils.styleComboBox(cmbJenis);

        spnDiskon = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 100.0, 0.5));
        spnPoin = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 10));

        spnDiskon.setEnabled(false);
        spnPoin.setEnabled(false);

        cmbJenis.addActionListener(e -> {
            boolean isMember = "Member".equalsIgnoreCase((String) cmbJenis.getSelectedItem());
            spnDiskon.setEnabled(isMember);
            spnPoin.setEnabled(isMember);
        });

        formFields.add(UIUtils.createFormLabel("ID Pelanggan:"));
        formFields.add(txtId);
        formFields.add(UIUtils.createFormLabel("Nama Lengkap:"));
        formFields.add(txtNama);
        formFields.add(UIUtils.createFormLabel("No. Telepon:"));
        formFields.add(txtTelepon);
        formFields.add(UIUtils.createFormLabel("Alamat:"));
        formFields.add(txtAlamat);
        formFields.add(UIUtils.createFormLabel("Jenis Pelanggan:"));
        formFields.add(cmbJenis);
        formFields.add(UIUtils.createFormLabel("Diskon Member (%):"));
        formFields.add(spnDiskon);
        formFields.add(UIUtils.createFormLabel("Poin Loyalitas:"));
        formFields.add(spnPoin);

        rightPanel.add(formFields, BorderLayout.CENTER);

        // Tombol Aksi
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);

        JButton btnTambah = UIUtils.createSuccessButton("➕ Tambah");
        btnTambah.addActionListener(e -> simpanPelanggan(true));

        JButton btnUbah = UIUtils.createPrimaryButton("✏️ Ubah");
        btnUbah.addActionListener(e -> simpanPelanggan(false));

        JButton btnHapus = UIUtils.createDangerButton("🗑️ Hapus");
        btnHapus.addActionListener(e -> hapusPelanggan());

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

    /** NOTE: Menambah atau mengubah data pelanggan (isNew=true untuk insert, false untuk update); otomatis instansiasi PelangganMember jika jenis "Member". | Keyword: simpanPelanggan tambah ubah member reguler pelangganPanel gui */
    private void simpanPelanggan(boolean isNew) {
        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String telp = txtTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();
        String jenis = (String) cmbJenis.getSelectedItem();

        if (id.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID dan Nama Pelanggan wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pelanggan p;
        if ("Member".equalsIgnoreCase(jenis)) {
            double diskon = (double) spnDiskon.getValue();
            int poin = (int) spnPoin.getValue();
            p = new PelangganMember(id, nama, alamat, telp, poin, diskon);
        } else {
            p = new Pelanggan(id, nama, alamat, telp, "Reguler");
        }

        boolean sukses = isNew ? service.getPelangganDAO().insertPelanggan(p)
                               : service.getPelangganDAO().updatePelanggan(p);

        if (sukses) {
            JOptionPane.showMessageDialog(this,
                    "Data pelanggan berhasil " + (isNew ? "ditambahkan!" : "diperbarui!"),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            mainFrame.refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal memproses data pelanggan di database.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** NOTE: Meminta konfirmasi lalu menghapus pelanggan terpilih melalui PelangganDAO.deletePelanggan. | Keyword: hapusPelanggan delete konfirmasi pelangganPanel gui */
    private void hapusPelanggan() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus pelanggan " + id + " (" + txtNama.getText() + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            boolean sukses = service.getPelangganDAO().deletePelanggan(id);
            if (sukses) {
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                mainFrame.refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus pelanggan.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** NOTE: Mengembalikan form pelanggan ke kondisi awal, menonaktifkan spinner poin/diskon, dan menghapus seleksi tabel. | Keyword: resetForm clear form pelangganPanel gui */
    private void resetForm() {
        txtId.setText("");
        txtId.setEditable(true);
        txtNama.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");
        cmbJenis.setSelectedIndex(0);
        spnDiskon.setValue(5.0);
        spnPoin.setValue(0);
        spnDiskon.setEnabled(false);
        spnPoin.setEnabled(false);
        tablePelanggan.clearSelection();
    }

    /** NOTE: Mengambil ulang data seluruh pelanggan dari PelangganDAO dan menampilkannya ke tabel beserta poin serta diskon member. | Keyword: refreshData muat tabel pelangganPanel gui */
    public void refreshData() {
        tableModel.setRowCount(0);
        List<Pelanggan> list = service.getPelangganDAO().getAllPelanggan();
        for (Pelanggan p : list) {
            int poin = (p instanceof PelangganMember pm) ? pm.getPoin() : 0;
            double diskon = (p instanceof PelangganMember pm) ? pm.getDiskonPersen() : 0.0;
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNama(),
                    p.getNoTelepon(),
                    p.getJenisPelanggan(),
                    poin,
                    String.format("%.1f%%", diskon),
                    p.getAlamat()
            });
        }
    }
}
