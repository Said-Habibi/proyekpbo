package com.projectpbo.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

/**
 * Dialog Pratinjau dan Cetak Nota / Bukti Transaksi.
 */
public class NotaDialog extends JDialog {

    /** NOTE: Constructor NotaDialog: menampilkan jendela modal pratinjau struk/nota font monospaced lengkap dengan tombol Salin ke Clipboard dan Tutup. | Keyword: constructor notaDialog struk nota clipboard cetak gui */
    public NotaDialog(Frame parent, String title, String isiNota) {
        super(parent, title, true);
        setSize(500, 580);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIUtils.COLOR_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("📄 " + title);
        titleLabel.setFont(UIUtils.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        JTextArea txtNota = new JTextArea(isiNota);
        txtNota.setFont(UIUtils.FONT_MONO);
        txtNota.setEditable(false);
        txtNota.setBackground(Color.WHITE);
        txtNota.setForeground(UIUtils.COLOR_TEXT_MAIN);
        txtNota.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(txtNota);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIUtils.COLOR_BORDER));
        add(scrollPane, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footerPanel.setBackground(UIUtils.COLOR_BG);

        JButton btnCopy = UIUtils.createSecondaryButton("📋 Salin ke Clipboard");
        btnCopy.addActionListener(e -> {
            StringSelection selection = new StringSelection(isiNota);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            JOptionPane.showMessageDialog(this, "Teks nota berhasil disalin ke clipboard!", "Informasi", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton btnClose = UIUtils.createPrimaryButton("Tutup");
        btnClose.addActionListener(e -> dispose());

        footerPanel.add(btnCopy);
        footerPanel.add(btnClose);
        add(footerPanel, BorderLayout.SOUTH);
    }
}
