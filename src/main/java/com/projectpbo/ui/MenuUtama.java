package com.projectpbo.ui;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.database.DatabaseSetup;
import com.projectpbo.model.Kasir;
import com.projectpbo.model.Pakaian;
import com.projectpbo.model.PelangganMember;
import com.projectpbo.service.TokoBajuService;
import com.unri.pbo.Pelanggan;
import com.unri.pbo.Supplier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Tampilan Antarmuka Pengguna (Console / CLI) Interaktif untuk Toko Baju.
 * Memisahkan interaksi input-output pengguna dari logika bisnis dan database.
 */
public class MenuUtama {
    private final TokoBajuService service;
    private final Scanner scanner;
    private Kasir kasirAktif;

    /** NOTE: Constructor MenuUtama (mode CLI): menginisialisasi TokoBajuService, Scanner input konsol, dan kasir default. | Keyword: constructor menuUtama cli scanner kasir */
    public MenuUtama() {
        this.service = new TokoBajuService();
        this.scanner = new Scanner(System.in);
        // Default kasir yang sedang bertugas
        this.kasirAktif = new Kasir("KR001", "Rian Pratama", "Jl. Anggrek No. 10", "089912345678", "Pagi");
    }

    /** NOTE: Loop utama antarmuka CLI; menampilkan menu navigasi [0-7] dan mengarahkan ke sub-menu hingga pengguna memilih keluar (0). | Keyword: mulai loop menu utama cli navigasi */
    public void mulai() {
        boolean berjalan = true;
        while (berjalan) {
            tampilkanBanner();
            System.out.println("Kasir Aktif: " + kasirAktif.getNama() + " (" + kasirAktif.getShift() + ")");
            System.out.println("Status DB  : " + (DatabaseConnection.testConnection() ? "[TERHUBUNG - LAMP]" : "[TERPUTUS]"));
            System.out.println("-------------------------------------------------------");
            System.out.println("1. Kelola Data Pakaian / Produk Baju");
            System.out.println("2. Kelola Data Pelanggan");
            System.out.println("3. Kelola Data Supplier Konveksi");
            System.out.println("4. Transaksi Penjualan Baju (Kasir POS)");
            System.out.println("5. Transaksi Pembelian / Restock Baju");
            System.out.println("6. Laporan & Riwayat Transaksi");
            System.out.println("7. Pengaturan Koneksi Database LAMP");
            System.out.println("0. Keluar");
            System.out.println("-------------------------------------------------------");
            System.out.print("Pilih menu [0-7]: ");

            String pilihan = scanner.nextLine().trim();
            switch (pilihan) {
                case "1" -> menuProduk();
                case "2" -> menuPelanggan();
                case "3" -> menuSupplier();
                case "4" -> menuTransaksiPenjualan();
                case "5" -> menuTransaksiPembelian();
                case "6" -> menuLaporan();
                case "7" -> menuPengaturanDatabase();
                case "0" -> {
                    berjalan = false;
                    System.out.println("\nTerima kasih telah menggunakan Sistem Toko Baju!");
                    DatabaseConnection.closeConnection();
                }
                default -> System.out.println("[Peringatan] Pilihan tidak valid, silakan coba lagi.");
            }
            if (berjalan) {
                tekanEnter();
            }
        }
    }

    /** NOTE: Mencetak header judul aplikasi POS Toko Baju pada tampilan terminal CLI. | Keyword: tampilkanBanner header cli */
    private void tampilkanBanner() {
        System.out.println("\n=======================================================");
        System.out.println("        SISTEM KASIR & MANAJEMEN TOKO BAJU (POS)       ");
        System.out.println("           Tugas Proyek PBO - Java & MySQL LAMP        ");
        System.out.println("=======================================================");
    }

    // =========================================================================
    // MENU 1: KELOLA PRODUK / PAKAIAN
    // =========================================================================
    /** NOTE: Sub-menu CLI kelola produk pakaian (lihat daftar, tambah, ubah, hapus). | Keyword: menuProduk cli produk pakaian */
    private void menuProduk() {
        System.out.println("\n--- [ KELOLA PRODUK / PAKAIAN ] ---");
        System.out.println("1. Tampilkan Semua Produk Baju");
        System.out.println("2. Tambah Produk Baju Baru");
        System.out.println("3. Ubah Data Produk Baju");
        System.out.println("4. Hapus Produk Baju");
        System.out.print("Pilih opsi [1-4]: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> tampilkanTabelProduk();
            case "2" -> tambahProdukBaru();
            case "3" -> ubahProduk();
            case "4" -> hapusProduk();
            default -> System.out.println("[Peringatan] Opsi tidak valid.");
        }
    }

    /** NOTE: Mengambil seluruh produk dari ProdukDAO dan mencetak tabel terformat ke konsol CLI. | Keyword: tampilkanTabelProduk list produk cli */
    private void tampilkanTabelProduk() {
        List<Pakaian> list = service.getProdukDAO().getAllProduk();
        if (list.isEmpty()) {
            System.out.println("Tidak ada produk baju di database.");
            return;
        }
        System.out.println("\n========================================================================================================================");
        System.out.printf("%-8s | %-22s | %-12s | %-8s | %-12s | %-14s | %-12s | %-12s | %-5s\n",
                "ID", "Nama Produk", "Kategori", "Ukuran", "Warna", "Bahan", "Harga Beli", "Harga Jual", "Stok");
        System.out.println("------------------------------------------------------------------------------------------------------------------------");
        for (Pakaian p : list) {
            System.out.printf("%-8s | %-22s | %-12s | %-8s | %-12s | %-14s | Rp %-9s | Rp %-9s | %-5d\n",
                    p.getIdProduk(),
                    potongString(p.getNamaProduk(), 22),
                    p.getKategori(),
                    p.getUkuran(),
                    p.getWarna(),
                    potongString(p.getBahan(), 14),
                    String.format("%,.0f", p.getHargaBeli()),
                    String.format("%,.0f", p.getHargaJual()),
                    p.getStok());
        }
        System.out.println("========================================================================================================================");
    }

    /** NOTE: Membaca input produk baru dari terminal CLI, membuat objek Pakaian, dan menyimpannya lewat ProdukDAO.insertProduk. | Keyword: tambahProdukBaru create produk cli */
    private void tambahProdukBaru() {
        System.out.println("\n-- Tambah Produk Baju Baru --");
        System.out.print("ID Produk (contoh: BJ006): ");
        String id = scanner.nextLine().trim();
        System.out.print("Nama Produk: ");
        String nama = scanner.nextLine().trim();
        System.out.print("Kategori (Kemeja/Kaos/Celana/Jaket/Gamis): ");
        String kategori = scanner.nextLine().trim();
        System.out.print("Ukuran (S/M/L/XL/XXL/All Size): ");
        String ukuran = scanner.nextLine().trim();
        System.out.print("Warna: ");
        String warna = scanner.nextLine().trim();
        System.out.print("Bahan (Katun/Denim/dll): ");
        String bahan = scanner.nextLine().trim();
        System.out.print("Harga Beli (modal): ");
        BigDecimal hargaBeli = new BigDecimal(scanner.nextLine().trim());
        System.out.print("Harga Jual: ");
        BigDecimal hargaJual = new BigDecimal(scanner.nextLine().trim());
        System.out.print("Stok Awal: ");
        int stok = Integer.parseInt(scanner.nextLine().trim());

        Pakaian pakaianBaru = new Pakaian(id, nama, hargaBeli, hargaJual, stok, ukuran, warna, kategori, bahan);
        boolean berhasil = service.getProdukDAO().insertProduk(pakaianBaru);
        if (berhasil) {
            System.out.println("[Sukses] Produk baju baru berhasil ditambahkan!");
        } else {
            System.out.println("[Gagal] Gagal menambahkan produk (Pastikan ID belum pernah dipakai).");
        }
    }

    /** NOTE: Mencari produk berdasarkan ID di CLI, mengizinkan pembaruan parsial tiap field (kosongkan untuk tetap), lalu menyimpan via ProdukDAO.updateProduk. | Keyword: ubahProduk edit update produk cli */
    private void ubahProduk() {
        System.out.print("\nMasukkan ID Produk yang ingin diubah: ");
        String id = scanner.nextLine().trim();
        Pakaian p = service.getProdukDAO().getProdukById(id);
        if (p == null) {
            System.out.println("[Gagal] Produk dengan ID " + id + " tidak ditemukan.");
            return;
        }

        System.out.println("Data saat ini: " + p);
        System.out.print("Nama baru (kosongkan jika tidak diubah): ");
        String nama = scanner.nextLine().trim();
        if (!nama.isBlank()) p.setNamaProduk(nama);

        System.out.print("Kategori baru: ");
        String kategori = scanner.nextLine().trim();
        if (!kategori.isBlank()) p.setKategori(kategori);

        System.out.print("Ukuran baru: ");
        String ukuran = scanner.nextLine().trim();
        if (!ukuran.isBlank()) p.setUkuran(ukuran);

        System.out.print("Warna baru: ");
        String warna = scanner.nextLine().trim();
        if (!warna.isBlank()) p.setWarna(warna);

        System.out.print("Bahan baru: ");
        String bahan = scanner.nextLine().trim();
        if (!bahan.isBlank()) p.setBahan(bahan);

        System.out.print("Harga Beli baru: ");
        String hb = scanner.nextLine().trim();
        if (!hb.isBlank()) p.setHargaBeli(new BigDecimal(hb));

        System.out.print("Harga Jual baru: ");
        String hj = scanner.nextLine().trim();
        if (!hj.isBlank()) p.setHargaJual(new BigDecimal(hj));

        System.out.print("Stok baru: ");
        String st = scanner.nextLine().trim();
        if (!st.isBlank()) {
            int stokBaru = Integer.parseInt(st);
            p.kurangiStok(p.getStok()); // reset
            p.tambahStok(stokBaru);
        }

        boolean berhasil = service.getProdukDAO().updateProduk(p);
        if (berhasil) {
            System.out.println("[Sukses] Data produk berhasil diperbarui!");
        } else {
            System.out.println("[Gagal] Gagal memperbarui produk di database.");
        }
    }

    /** NOTE: Menghapus produk pakaian berdasarkan ID setelah konfirmasi y/n di terminal CLI. | Keyword: hapusProduk delete produk cli */
    private void hapusProduk() {
        System.out.print("\nMasukkan ID Produk yang ingin dihapus: ");
        String id = scanner.nextLine().trim();
        System.out.print("Yakin ingin menghapus produk " + id + "? (y/n): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
            boolean berhasil = service.getProdukDAO().deleteProduk(id);
            if (berhasil) {
                System.out.println("[Sukses] Produk berhasil dihapus dari database.");
            } else {
                System.out.println("[Gagal] Gagal menghapus produk.");
            }
        }
    }

    // =========================================================================
    // MENU 2: KELOLA PELANGGAN
    // =========================================================================
    /** NOTE: Sub-menu CLI kelola pelanggan (tampilkan daftar, tambah baru, hapus). | Keyword: menuPelanggan cli pelanggan */
    private void menuPelanggan() {
        System.out.println("\n--- [ KELOLA PELANGGAN ] ---");
        System.out.println("1. Tampilkan Semua Pelanggan");
        System.out.println("2. Tambah Pelanggan Baru");
        System.out.println("3. Hapus Pelanggan");
        System.out.print("Pilih opsi [1-3]: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> tampilkanTabelPelanggan();
            case "2" -> tambahPelangganBaru();
            case "3" -> hapusPelanggan();
            default -> System.out.println("[Peringatan] Opsi tidak valid.");
        }
    }

    /** NOTE: Menampilkan tabel daftar pelanggan (Reguler & Member beserta poin/diskon) ke konsol CLI. | Keyword: tampilkanTabelPelanggan list pelanggan member cli */
    private void tampilkanTabelPelanggan() {
        List<Pelanggan> list = service.getPelangganDAO().getAllPelanggan();
        if (list.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }
        System.out.println("\n=============================================================================================");
        System.out.printf("%-8s | %-20s | %-14s | %-10s | %-8s | %-12s | %-18s\n",
                "ID", "Nama", "No Telepon", "Jenis", "Poin", "Diskon (%)", "Alamat");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Pelanggan p : list) {
            int poin = (p instanceof PelangganMember pm) ? pm.getPoin() : 0;
            double diskon = (p instanceof PelangganMember pm) ? pm.getDiskonPersen() : 0.0;

            System.out.printf("%-8s | %-20s | %-14s | %-10s | %-8d | %-12.1f | %-18s\n",
                    p.getId(),
                    potongString(p.getNama(), 20),
                    p.getNoTelepon(),
                    p.getJenisPelanggan(),
                    poin,
                    diskon,
                    potongString(p.getAlamat(), 18));
        }
        System.out.println("=============================================================================================");
    }

    /** NOTE: Membaca input pelanggan baru dari CLI (pilihan Reguler atau Member dengan diskon) dan menyimpannya lewat PelangganDAO. | Keyword: tambahPelangganBaru create pelanggan member cli */
    private void tambahPelangganBaru() {
        System.out.println("\n-- Tambah Pelanggan Baru --");
        System.out.print("ID Pelanggan (contoh: PL004): ");
        String id = scanner.nextLine().trim();
        System.out.print("Nama Lengkap: ");
        String nama = scanner.nextLine().trim();
        System.out.print("Alamat: ");
        String alamat = scanner.nextLine().trim();
        System.out.print("No Telepon: ");
        String telp = scanner.nextLine().trim();
        System.out.print("Jenis Pelanggan (1. Reguler, 2. Member): ");
        String tipe = scanner.nextLine().trim();

        Pelanggan p;
        if ("2".equals(tipe)) {
            System.out.print("Diskon Khusus Member (%): ");
            double diskon = Double.parseDouble(scanner.nextLine().trim());
            p = new PelangganMember(id, nama, alamat, telp, 0, diskon);
        } else {
            p = new Pelanggan(id, nama, alamat, telp, "Reguler");
        }

        boolean berhasil = service.getPelangganDAO().insertPelanggan(p);
        if (berhasil) {
            System.out.println("[Sukses] Pelanggan berhasil didaftarkan!");
        } else {
            System.out.println("[Gagal] Gagal mendaftarkan pelanggan.");
        }
    }

    /** NOTE: Menghapus data pelanggan berdasarkan ID yang dimasukkan di terminal CLI. | Keyword: hapusPelanggan delete pelanggan cli */
    private void hapusPelanggan() {
        System.out.print("\nMasukkan ID Pelanggan yang ingin dihapus: ");
        String id = scanner.nextLine().trim();
        if (service.getPelangganDAO().deletePelanggan(id)) {
            System.out.println("[Sukses] Data pelanggan berhasil dihapus.");
        } else {
            System.out.println("[Gagal] Gagal menghapus pelanggan.");
        }
    }

    // =========================================================================
    // MENU 3: KELOLA SUPPLIER
    // =========================================================================
    /** NOTE: Sub-menu CLI kelola supplier konveksi (tampilkan, tambah, hapus). | Keyword: menuSupplier cli supplier */
    private void menuSupplier() {
        System.out.println("\n--- [ KELOLA SUPPLIER KONVEKSI ] ---");
        System.out.println("1. Tampilkan Semua Supplier");
        System.out.println("2. Tambah Supplier Baru");
        System.out.println("3. Hapus Supplier");
        System.out.print("Pilih opsi [1-3]: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> tampilkanTabelSupplier();
            case "2" -> tambahSupplierBaru();
            case "3" -> hapusSupplier();
            default -> System.out.println("[Peringatan] Opsi tidak valid.");
        }
    }

    /** NOTE: Menampilkan tabel daftar supplier konveksi ke konsol CLI. | Keyword: tampilkanTabelSupplier list supplier cli */
    private void tampilkanTabelSupplier() {
        List<Supplier> list = service.getSupplierDAO().getAllSupplier();
        if (list.isEmpty()) {
            System.out.println("Belum ada data supplier.");
            return;
        }
        System.out.println("\n=============================================================================================");
        System.out.printf("%-8s | %-20s | %-26s | %-14s | %-20s\n",
                "ID", "Kontak Person", "Nama Perusahaan", "No Telepon", "Alamat");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Supplier s : list) {
            System.out.printf("%-8s | %-20s | %-26s | %-14s | %-20s\n",
                    s.getId(),
                    potongString(s.getNama(), 20),
                    potongString(s.getNamaPerusahaan(), 26),
                    s.getNoTelepon(),
                    potongString(s.getAlamat(), 20));
        }
        System.out.println("=============================================================================================");
    }

    /** NOTE: Membaca input data supplier baru dari terminal CLI dan menyimpannya melalui SupplierDAO.insertSupplier. | Keyword: tambahSupplierBaru create supplier cli */
    private void tambahSupplierBaru() {
        System.out.println("\n-- Tambah Supplier Konveksi Baru --");
        System.out.print("ID Supplier (contoh: SP003): ");
        String id = scanner.nextLine().trim();
        System.out.print("Nama Kontak / PIC: ");
        String nama = scanner.nextLine().trim();
        System.out.print("Nama Perusahaan Konveksi: ");
        String perusahaan = scanner.nextLine().trim();
        System.out.print("No Telepon: ");
        String telp = scanner.nextLine().trim();
        System.out.print("Alamat: ");
        String alamat = scanner.nextLine().trim();

        Supplier s = new Supplier(id, nama, alamat, telp, perusahaan);
        if (service.getSupplierDAO().insertSupplier(s)) {
            System.out.println("[Sukses] Supplier berhasil didaftarkan!");
        } else {
            System.out.println("[Gagal] Gagal mendaftarkan supplier.");
        }
    }

    /** NOTE: Menghapus supplier berdasarkan ID yang dimasukkan di terminal CLI. | Keyword: hapusSupplier delete supplier cli */
    private void hapusSupplier() {
        System.out.print("\nMasukkan ID Supplier yang ingin dihapus: ");
        String id = scanner.nextLine().trim();
        if (service.getSupplierDAO().deleteSupplier(id)) {
            System.out.println("[Sukses] Data supplier berhasil dihapus.");
        } else {
            System.out.println("[Gagal] Gagal menghapus supplier.");
        }
    }

    // =========================================================================
    // MENU 4: TRANSAKSI PENJUALAN BAJU (KASIR POS)
    // =========================================================================
    /** NOTE: Alur transaksi penjualan kasir di CLI: panggil kasirAktif.aktivitas(), pilih pelanggan/tamu, input produk & qty berulang sampai 'SELESAI', lalu panggil service.prosesPenjualan. | Keyword: menuTransaksiPenjualan kasir penjualan cli transaksi */
    private void menuTransaksiPenjualan() {
        System.out.println("\n--- [ TRANSAKSI PENJUALAN BAJU (KASIR POS) ] ---");
        kasirAktif.aktivitas(); // Implementasi method aktivitas() polymorphism

        // 1. Pilih Pelanggan
        tampilkanTabelPelanggan();
        System.out.print("\nMasukkan ID Pelanggan (atau tekan Enter untuk Pelanggan Umum/Tamu): ");
        String idPelanggan = scanner.nextLine().trim();

        Pelanggan pelanggan;
        if (idPelanggan.isBlank()) {
            pelanggan = new Pelanggan("PL-GUEST", "Pelanggan Umum", "-", "-", "Reguler");
        } else {
            pelanggan = service.getPelangganDAO().getPelangganById(idPelanggan);
            if (pelanggan == null) {
                System.out.println("[Peringatan] ID tidak ditemukan, menggunakan Pelanggan Tamu.");
                pelanggan = new Pelanggan("PL-GUEST", "Pelanggan Tamu", "-", "-", "Reguler");
            }
        }
        System.out.println("Pelanggan Terpilih: " + pelanggan.getNama() + " (" + pelanggan.getJenisPelanggan() + ")");

        // 2. Pilih Produk Baju yang dibeli
        List<TokoBajuService.ItemPesanan> daftarItem = new ArrayList<>();
        tampilkanTabelProduk();

        while (true) {
            System.out.print("\nMasukkan ID Produk Baju yang dibeli (ketik 'SELESAI' jika cukup): ");
            String idProduk = scanner.nextLine().trim();
            if ("SELESAI".equalsIgnoreCase(idProduk)) {
                break;
            }

            Pakaian p = service.getProdukDAO().getProdukById(idProduk);
            if (p == null) {
                System.out.println("[Gagal] ID Produk tidak ditemukan.");
                continue;
            }

            System.out.print("Jumlah yang dibeli (Stok: " + p.getStok() + "): ");
            int qty;
            try {
                qty = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[Gagal] Masukkan angka jumlah yang valid.");
                continue;
            }

            if (qty <= 0) {
                System.out.println("[Gagal] Jumlah harus lebih dari 0.");
                continue;
            }
            if (qty > p.getStok()) {
                System.out.println("[Gagal] Stok tidak mencukupi!");
                continue;
            }

            daftarItem.add(new TokoBajuService.ItemPesanan(p, qty));
            System.out.println(">> Ditambahkan ke keranjang: " + p.getNamaProduk() + " x" + qty);
        }

        if (daftarItem.isEmpty()) {
            System.out.println("[Batal] Transaksi dibatalkan (keranjang kosong).");
            return;
        }

        String idPenjualan = TokoBajuService.generateIdTransaksi("PJ");
        System.out.println("\nMemproses transaksi dengan ID: " + idPenjualan + " ...");
        service.prosesPenjualan(idPenjualan, pelanggan, daftarItem, kasirAktif);
    }

    // =========================================================================
    // MENU 5: TRANSAKSI PEMBELIAN / RESTOCK BAJU
    // =========================================================================
    /** NOTE: Alur transaksi restock di CLI: pilih supplier & panggil supplier.aktivitas(), input barang masuk berulang hingga 'SELESAI', lalu panggil service.prosesPembelian. | Keyword: menuTransaksiPembelian restock supplier cli transaksi */
    private void menuTransaksiPembelian() {
        System.out.println("\n--- [ TRANSAKSI PEMBELIAN / RESTOCK DARI KONVEKSI ] ---");

        // 1. Pilih Supplier
        tampilkanTabelSupplier();
        System.out.print("\nMasukkan ID Supplier Konveksi: ");
        String idSupplier = scanner.nextLine().trim();
        Supplier supplier = service.getSupplierDAO().getSupplierById(idSupplier);
        if (supplier == null) {
            System.out.println("[Gagal] Supplier tidak ditemukan.");
            return;
        }

        supplier.aktivitas(); // Implementasi aktivitas supplier

        // 2. Pilih Produk Baju yang dipasok
        List<TokoBajuService.ItemPesanan> daftarItem = new ArrayList<>();
        tampilkanTabelProduk();

        while (true) {
            System.out.print("\nMasukkan ID Produk Baju yang dipasok (ketik 'SELESAI' jika cukup): ");
            String idProduk = scanner.nextLine().trim();
            if ("SELESAI".equalsIgnoreCase(idProduk)) {
                break;
            }

            Pakaian p = service.getProdukDAO().getProdukById(idProduk);
            if (p == null) {
                System.out.println("[Gagal] ID Produk tidak ditemukan.");
                continue;
            }

            System.out.print("Jumlah unit restock yang diterima: ");
            int qty;
            try {
                qty = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[Gagal] Masukkan angka jumlah yang valid.");
                continue;
            }

            if (qty <= 0) {
                System.out.println("[Gagal] Jumlah harus lebih dari 0.");
                continue;
            }

            daftarItem.add(new TokoBajuService.ItemPesanan(p, qty));
            System.out.println(">> Ditambahkan ke daftar restock: " + p.getNamaProduk() + " x" + qty);
        }

        if (daftarItem.isEmpty()) {
            System.out.println("[Batal] Restock dibatalkan (daftar barang kosong).");
            return;
        }

        String idPembelian = TokoBajuService.generateIdTransaksi("PB");
        System.out.println("\nMemproses restock dengan ID: " + idPembelian + " ...");
        service.prosesPembelian(idPembelian, supplier, daftarItem, kasirAktif.getNama());
    }

    // =========================================================================
    // MENU 6: LAPORAN & RIWAYAT TRANSAKSI
    // =========================================================================
    /** NOTE: Sub-menu CLI laporan untuk mencetak riwayat penjualan, pembelian/restock, atau audit log ke terminal. | Keyword: menuLaporan laporan audit cli */
    private void menuLaporan() {
        System.out.println("\n--- [ LAPORAN & RIWAYAT TRANSAKSI ] ---");
        System.out.println("1. Laporan Riwayat Transaksi Penjualan");
        System.out.println("2. Laporan Riwayat Transaksi Pembelian / Restock");
        System.out.println("3. Audit Log Aktivitas Transaksi (Audit Trail)");
        System.out.print("Pilih opsi [1-3]: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> service.getTransaksiDAO().cetakLaporanPenjualan();
            case "2" -> service.getTransaksiDAO().cetakLaporanPembelian();
            case "3" -> service.getTransaksiDAO().cetakSemuaAuditLog();
            default -> System.out.println("[Peringatan] Opsi tidak valid.");
        }
    }

    // =========================================================================
    // MENU 7: PENGATURAN DATABASE LAMP
    // =========================================================================
    /** NOTE: Sub-menu CLI pengaturan database: menampilkan konfigurasi aktif, menguji koneksi, mengubah host/port/user/pass, atau menginisialisasi ulang tabel DB. | Keyword: menuPengaturanDatabase database konfigurasi cli */
    private void menuPengaturanDatabase() {
        System.out.println("\n--- [ PENGATURAN KONEKSI DATABASE LAMP MYSQL ] ---");
        System.out.println("Host       : " + DatabaseConnection.getHost());
        System.out.println("Port       : " + DatabaseConnection.getPort());
        System.out.println("Database   : " + DatabaseConnection.getDbName());
        System.out.println("Username   : " + DatabaseConnection.getUsername());
        System.out.println("Status     : " + (DatabaseConnection.testConnection() ? "[BERHASIL TERKONEKSI]" : "[GAGAL KONEKSI]"));
        System.out.println("--------------------------------------------------");
        System.out.println("1. Uji Ulang Koneksi");
        System.out.println("2. Ubah Pengaturan Koneksi (Host, Port, User, Password)");
        System.out.println("3. Inisialisasi Ulang Tabel & Data Sampel Database");
        System.out.print("Pilih opsi [1-3]: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> {
                if (DatabaseConnection.testConnection()) {
                    System.out.println("[Sukses] Koneksi ke MySQL LAMP berhasil!");
                } else {
                    System.out.println("[Gagal] Tidak dapat terhubung ke MySQL LAMP. Pastikan service MySQL/MariaDB sudah aktif!");
                    System.out.println("Petunjuk terminal Linux Ubuntu: sudo service mariadb start (atau sudo service mysql start)");
                }
            }
            case "2" -> {
                System.out.print("Host [" + DatabaseConnection.getHost() + "]: ");
                String host = scanner.nextLine().trim();
                if (host.isBlank()) host = DatabaseConnection.getHost();

                System.out.print("Port [" + DatabaseConnection.getPort() + "]: ");
                String portStr = scanner.nextLine().trim();
                int port = portStr.isBlank() ? DatabaseConnection.getPort() : Integer.parseInt(portStr);

                System.out.print("Nama Database [" + DatabaseConnection.getDbName() + "]: ");
                String db = scanner.nextLine().trim();
                if (db.isBlank()) db = DatabaseConnection.getDbName();

                System.out.print("Username DB [" + DatabaseConnection.getUsername() + "]: ");
                String user = scanner.nextLine().trim();
                if (user.isBlank()) user = DatabaseConnection.getUsername();

                System.out.print("Password DB: ");
                String pass = scanner.nextLine();

                DatabaseConnection.saveConfig(host, port, db, user, pass);
                System.out.println("[Sukses] Konfigurasi disimpan ke database.properties!");
                if (DatabaseConnection.testConnection()) {
                    System.out.println("[Sukses] Berhasil terhubung dengan konfigurasi baru!");
                } else {
                    System.out.println("[Peringatan] Konfigurasi disimpan, namun tes koneksi masih belum berhasil.");
                }
            }
            case "3" -> {
                System.out.print("Jalankan inisialisasi tabel otomatis? (y/n): ");
                if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                    boolean ok = DatabaseSetup.inisialisasiDatabase();
                    if (ok) {
                        System.out.println("[Sukses] Tabel dan data sampel berhasil diinisialisasi di MySQL!");
                    } else {
                        System.out.println("[Gagal] Gagal inisialisasi tabel.");
                    }
                }
            }
            default -> System.out.println("[Peringatan] Opsi tidak valid.");
        }
    }

    /** NOTE: Menjeda eksekusi CLI hingga pengguna menekan Enter sebelum kembali ke menu utama. | Keyword: tekanEnter pause cli */
    private void tekanEnter() {
        System.out.print("\nTekan [Enter] untuk melanjutkan...");
        scanner.nextLine();
    }

    /** NOTE: Memotong teks yang melebihi batas panjang maxLen dan menambahkan "..." agar tabel CLI tetap rapi. | Keyword: potongString truncate format teks cli */
    private String potongString(String str, int maxLen) {
        if (str == null) return "-";
        if (str.length() <= maxLen) return str;
        return str.substring(0, maxLen - 3) + "...";
    }
}
