package com.projectpbo.ui;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.database.DatabaseSetup;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel Pengaturan Koneksi Database MySQL / MariaDB (LAMP Ubuntu).
 */
public class PengaturanDbPanel extends JPanel {
    private final MainFrame mainFrame;

    private JTextField txtHost;
    private JTextField txtPort;
    private JTextField txtDbName;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblStatusKoneksi;
    private JTextArea txtLog;

    /** NOTE: Constructor PengaturanDbPanel: menyiapkan panel konfigurasi database MySQL LAMP dan memuat nilai konfigurasi aktif. | Keyword: constructor pengaturanDbPanel konfigurasi mysql gui */
    public PengaturanDbPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        initUI();
        muatKonfigurasiSaatIni();
    }

    /** NOTE: Menyusun UI PengaturanDbPanel: kiri form host/port/db/user/password + tombol Uji/Simpan/Inisialisasi, kanan konsol log diagnostik dan panduan LAMP Ubuntu. | Keyword: initUI form konfigurasi log lamp pengaturanDbPanel gui */
    private void initUI() {
        JPanel leftCard = UIUtils.createCardPanel();
        leftCard.setPreferredSize(new Dimension(460, 0));
        leftCard.setLayout(new BorderLayout(14, 14));

        JLabel title = new JLabel("Konfigurasi Database MySQL LAMP");
        title.setFont(UIUtils.FONT_HEADER);
        title.setForeground(UIUtils.COLOR_PRIMARY_DARK);
        leftCard.add(title, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridLayout(5, 2, 8, 12));
        formGrid.setOpaque(false);

        txtHost = UIUtils.createTextField(15);
        txtPort = UIUtils.createTextField(6);
        txtDbName = UIUtils.createTextField(15);
        txtUsername = UIUtils.createTextField(15);
        txtPassword = new JPasswordField(15);
        txtPassword.setFont(UIUtils.FONT_REGULAR);
        txtPassword.setBackground(Color.WHITE);
        txtPassword.setForeground(UIUtils.COLOR_TEXT_MAIN);
        txtPassword.setCaretColor(UIUtils.COLOR_TEXT_MAIN);

        formGrid.add(UIUtils.createFormLabel("Host Database:"));
        formGrid.add(txtHost);
        formGrid.add(UIUtils.createFormLabel("Port (Default 3306):"));
        formGrid.add(txtPort);
        formGrid.add(UIUtils.createFormLabel("Nama Database:"));
        formGrid.add(txtDbName);
        formGrid.add(UIUtils.createFormLabel("Username DB:"));
        formGrid.add(txtUsername);
        formGrid.add(UIUtils.createFormLabel("Password DB:"));
        formGrid.add(txtPassword);

        leftCard.add(formGrid, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        btnPanel.setOpaque(false);

        JButton btnTest = UIUtils.createSecondaryButton("🔌 Uji Koneksi Database");
        btnTest.addActionListener(e -> ujiKoneksi());

        JButton btnSave = UIUtils.createPrimaryButton("💾 Simpan Pengaturan");
        btnSave.addActionListener(e -> simpanKonfigurasi());

        JButton btnInit = UIUtils.createSuccessButton("🛠️ Inisialisasi Database & Data Sampel");
        btnInit.addActionListener(e -> inisialisasiDatabase());

        btnPanel.add(btnTest);
        btnPanel.add(btnSave);
        btnPanel.add(btnInit);

        leftCard.add(btnPanel, BorderLayout.SOUTH);
        add(leftCard, BorderLayout.WEST);

        // Right Side: Status & Log Konsol (Dark Terminal Theme)
        JPanel rightCard = UIUtils.createCardPanel();
        rightCard.setLayout(new BorderLayout(10, 10));

        JPanel statusHeader = new JPanel(new BorderLayout());
        statusHeader.setOpaque(false);
        JLabel lblLogTitle = new JLabel("Status Koneksi & Log Diagnostik");
        lblLogTitle.setFont(UIUtils.FONT_HEADER);
        lblLogTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);

        lblStatusKoneksi = new JLabel("Status: Memeriksa...");
        lblStatusKoneksi.setFont(UIUtils.FONT_BOLD);
        statusHeader.add(lblLogTitle, BorderLayout.WEST);
        statusHeader.add(lblStatusKoneksi, BorderLayout.EAST);

        rightCard.add(statusHeader, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setFont(UIUtils.FONT_MONO);
        txtLog.setEditable(false);
        txtLog.setBackground(new Color(15, 23, 42));       // Dark slate console
        txtLog.setForeground(new Color(56, 189, 248));     // Sky blue text
        txtLog.setCaretColor(Color.WHITE);
        txtLog.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollLog = new JScrollPane(txtLog);
        rightCard.add(scrollLog, BorderLayout.CENTER);

        // Panduan Linux Ubuntu / LAMP di bagian bawah log
        JPanel tipsPanel = new JPanel();
        tipsPanel.setLayout(new BoxLayout(tipsPanel, BoxLayout.Y_AXIS));
        tipsPanel.setOpaque(false);

        JLabel tipTitle = new JLabel("💡 Petunjuk Koneksi MariaDB / MySQL di Linux Ubuntu:");
        tipTitle.setFont(UIUtils.FONT_BOLD);
        tipTitle.setForeground(UIUtils.COLOR_PRIMARY_DARK);

        JLabel tip1 = new JLabel("1. Jalankan service: sudo service mariadb start (atau sudo service mysql start)");
        JLabel tip2 = new JLabel("2. Default LAMP: root tanpa password, port 3306, nama database toko_baju_db.");
        JLabel tip3 = new JLabel("3. Konfigurasi tersimpan otomatis di file database.properties.");
        tip1.setFont(UIUtils.FONT_SMALL);
        tip1.setForeground(UIUtils.COLOR_TEXT_MUTED);
        tip2.setFont(UIUtils.FONT_SMALL);
        tip2.setForeground(UIUtils.COLOR_TEXT_MUTED);
        tip3.setFont(UIUtils.FONT_SMALL);
        tip3.setForeground(UIUtils.COLOR_TEXT_MUTED);

        tipsPanel.add(tipTitle);
        tipsPanel.add(Box.createVerticalStrut(4));
        tipsPanel.add(tip1);
        tipsPanel.add(tip2);
        tipsPanel.add(tip3);

        rightCard.add(tipsPanel, BorderLayout.SOUTH);
        add(rightCard, BorderLayout.CENTER);
    }

    /** NOTE: Mengisi field input form dengan konfigurasi host, port, nama database, dan username dari DatabaseConnection lalu langsung menguji koneksi. | Keyword: muatKonfigurasiSaatIni load form pengaturanDbPanel */
    private void muatKonfigurasiSaatIni() {
        txtHost.setText(DatabaseConnection.getHost());
        txtPort.setText(String.valueOf(DatabaseConnection.getPort()));
        txtDbName.setText(DatabaseConnection.getDbName());
        txtUsername.setText(DatabaseConnection.getUsername());
        txtPassword.setText("");

        ujiKoneksi();
    }

    /** NOTE: Menguji koneksi ke server MySQL/MariaDB via DatabaseConnection.testConnection, mencatat hasilnya ke log diagnostik, dan memperbarui badge status di MainFrame. | Keyword: ujiKoneksi test koneksi database log pengaturanDbPanel */
    private void ujiKoneksi() {
        appendLog("Menguji koneksi ke " + txtHost.getText().trim() + ":" + txtPort.getText().trim() + "...");
        boolean ok = DatabaseConnection.testConnection();
        if (ok) {
            lblStatusKoneksi.setText("🟢 TERHUBUNG");
            lblStatusKoneksi.setForeground(UIUtils.COLOR_SUCCESS_DARK);
            appendLog("[SUKSES] Berhasil terhubung ke database MariaDB/MySQL LAMP (" + DatabaseConnection.getDbName() + ")!");
        } else {
            lblStatusKoneksi.setText("🔴 TERPUTUS");
            lblStatusKoneksi.setForeground(UIUtils.COLOR_DANGER);
            appendLog("[GAGAL] Tidak dapat terhubung ke MariaDB/MySQL!");
            appendLog("  Periksa apakah service MariaDB sudah aktif:");
            appendLog("  $ sudo service mariadb start (atau sudo service mysql start)");
        }
        mainFrame.updateStatusKoneksi(ok);
    }

    /** NOTE: Memvalidasi port angka lalu menyimpan konfigurasi koneksi baru ke database.properties dan me-refresh seluruh data aplikasi. | Keyword: simpanKonfigurasi save properties pengaturanDbPanel */
    private void simpanKonfigurasi() {
        try {
            String host = txtHost.getText().trim();
            int port = Integer.parseInt(txtPort.getText().trim());
            String db = txtDbName.getText().trim();
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());

            DatabaseConnection.saveConfig(host, port, db, user, pass);
            appendLog("[INFO] Konfigurasi berhasil disimpan ke database.properties.");
            JOptionPane.showMessageDialog(this, "Pengaturan berhasil disimpan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            ujiKoneksi();
            mainFrame.refreshAllData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port harus berupa angka (default: 3306)!", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** NOTE: Meminta konfirmasi pengguna lalu memanggil DatabaseSetup.inisialisasiDatabase() untuk membuat DB, tabel, dan data sampel otomatis. | Keyword: inisialisasiDatabase setup tabel sampel pengaturanDbPanel */
    private void inisialisasiDatabase() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Inisialisasi akan membuat database dan tabel otomatis (beserta data sampel awal).\nLanjutkan?",
                "Konfirmasi Inisialisasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            appendLog("Menjalankan inisialisasi tabel dan sample data otomatis...");
            boolean ok = DatabaseSetup.inisialisasiDatabase();
            if (ok) {
                appendLog("[SUKSES] Seluruh tabel dan data sampel pakaian, pelanggan, supplier, kasir berhasil dibuat!");
                JOptionPane.showMessageDialog(this, "Inisialisasi database dan data sampel berhasil!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                ujiKoneksi();
                mainFrame.refreshAllData();
            } else {
                appendLog("[GAGAL] Inisialisasi gagal. Pastikan service MariaDB LAMP sudah menyala.");
                JOptionPane.showMessageDialog(this, "Gagal menginisialisasi database. Pastikan koneksi MariaDB aktif.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** NOTE: Menambahkan baris pesan baru ke area log diagnostik dan menggulir kursor otomatis ke baris paling bawah. | Keyword: appendLog konsol diagnostik pengaturanDbPanel */
    private void appendLog(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
}
