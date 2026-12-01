package com.projectpbo;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.database.DatabaseSetup;
import com.projectpbo.ui.MainFrame;
import com.projectpbo.ui.MenuUtama;

import java.awt.GraphicsEnvironment;

/**
 * Entry Point Utama Aplikasi Sistem Kasir & Manajemen Toko Baju (POS).
 * Tugas Proyek Pemrograman Berorientasi Objek (PBO).
 *
 * Menjalankan GUI Swing secara default jika display grafis tersedia,
 * atau beralih ke CLI jika dijalankan dengan argumen '--cli' atau di lingkungan headless.
 */
public class Main {
    /**
     * NOTE: Titik masuk utama aplikasi; cek argumen '--cli'/'-c' dan mode headless untuk memilih jalan di mode CLI (MenuUtama) atau GUI Swing (MainFrame), lalu inisialisasi DB bila terkoneksi. | Keyword: main entrypoint cli gui headless startup
     */
    public static void main(String[] args) {
        boolean forceCli = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                forceCli = true;
                break;
            }
        }

        // Coba inisialisasi tabel database di awal
        if (DatabaseConnection.testConnection()) {
            DatabaseSetup.inisialisasiDatabase();
        }

        // Deteksi apakah lingkungan mendukung GUI grafis
        boolean isHeadless = GraphicsEnvironment.isHeadless();

        if (forceCli || isHeadless) {
            if (isHeadless && !forceCli) {
                System.out.println("[Info] Lingkungan Headless terdeteksi (tanpa display GUI). Menjalankan mode CLI (Terminal)...");
            }
            MenuUtama menu = new MenuUtama();
            menu.mulai();
        } else {
            // Jalankan Antarmuka Grafis (GUI Swing)
            MainFrame.main(args);
        }
    }
}
