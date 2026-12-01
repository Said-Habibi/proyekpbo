package com.projectpbo.service;

import com.projectpbo.dao.PelangganDAO;
import com.projectpbo.dao.ProdukDAO;
import com.projectpbo.dao.SupplierDAO;
import com.projectpbo.dao.TransaksiDAO;
import com.projectpbo.model.Kasir;
import com.projectpbo.model.Pakaian;
import com.projectpbo.model.PelangganMember;
import com.unri.pbo.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service Layer untuk Toko Baju.
 * Menghubungkan kelas-kelas dari dosen (Penjualan, Pembelian, RiwayatTransaksi, Produk, Pelanggan, Supplier)
 * dengan lapisan DAO database dan kelas turunan Toko Baju (Pakaian, PelangganMember, Kasir).
 */
public class TokoBajuService {
    private final ProdukDAO produkDAO;
    private final PelangganDAO pelangganDAO;
    private final SupplierDAO supplierDAO;
    private final TransaksiDAO transaksiDAO;

    /** NOTE: Constructor TokoBajuService untuk menginisialisasi seluruh objek DAO (Produk, Pelanggan, Supplier, Transaksi). | Keyword: constructor service dao inisialisasi */
    public TokoBajuService() {
        this.produkDAO = new ProdukDAO();
        this.pelangganDAO = new PelangganDAO();
        this.supplierDAO = new SupplierDAO();
        this.transaksiDAO = new TransaksiDAO();
    }

    /** NOTE: Mengambil instance ProdukDAO untuk operasi CRUD produk pakaian. | Keyword: getter produkDAO service */
    public ProdukDAO getProdukDAO() { return produkDAO; }
    /** NOTE: Mengambil instance PelangganDAO untuk operasi CRUD pelanggan dan poin member. | Keyword: getter pelangganDAO service */
    public PelangganDAO getPelangganDAO() { return pelangganDAO; }
    /** NOTE: Mengambil instance SupplierDAO untuk operasi CRUD supplier konveksi. | Keyword: getter supplierDAO service */
    public SupplierDAO getSupplierDAO() { return supplierDAO; }
    /** NOTE: Mengambil instance TransaksiDAO untuk menyimpan dan membaca laporan transaksi. | Keyword: getter transaksiDAO service */
    public TransaksiDAO getTransaksiDAO() { return transaksiDAO; }

    /**
     * Memproses transaksi penjualan pakaian di kasir toko baju.
     * Menggunakan kelas Penjualan dan Produk milik dosen.
     * NOTE: Memproses penjualan mode CLI: validasi keranjang & stok, hitung diskon + poin member (1 poin/Rp10rb), finalisasi, simpan DB, dan cetak nota konsol. | Keyword: prosesPenjualan kasir cli diskon poin stok transaksi service */
    public boolean prosesPenjualan(String idPenjualan, Pelanggan pelanggan,
                                   List<ItemPesanan> daftarItem, Kasir kasir) {
        if (daftarItem == null || daftarItem.isEmpty()) {
            System.out.println("[Gagal] Keranjang belanja kosong.");
            return false;
        }

        // Buat objek Penjualan dari kelas dosen
        Penjualan penjualan = new Penjualan(idPenjualan, pelanggan);

        // Tambahkan produk-produk belanjaan ke objek Penjualan
        for (ItemPesanan item : daftarItem) {
            Pakaian p = item.pakaian();
            int qty = item.jumlah();

            // Validasi stok di toko
            if (p.getStok() < qty) {
                System.out.println("[Gagal] Stok produk '" + p.getNamaProduk() + "' tidak mencukupi! (Sisa: " + p.getStok() + ")");
                return false;
            }

            penjualan.tambahPenjualan(p, qty, kasir.getNama(), "Pembelian baju di kasir");
        }

        // Terapkan diskon member jika pelanggan adalah PelangganMember
        if (pelanggan instanceof PelangganMember member) {
            BigDecimal subtotalAwal = penjualan.hitungTotal();
            BigDecimal diskon = member.hitungNominalDiskon(subtotalAwal);
            if (diskon.compareTo(BigDecimal.ZERO) > 0) {
                System.out.println(">> Diskon Member " + member.getDiskonPersen() + "% : -Rp " + String.format("%,.0f", diskon));
            }
            // Tambahkan poin loyalitas member (1 poin per Rp 10.000)
            int tambahanPoin = subtotalAwal.divide(BigDecimal.valueOf(10000), RoundingMode.FLOOR).intValue();
            member.tambahPoin(tambahanPoin);
            pelangganDAO.updatePoin(member.getId(), member.getPoin());
            System.out.println(">> Pelanggan mendapatkan +" + tambahanPoin + " poin member! (Total: " + member.getPoin() + ")");
        }

        // Finalisasi transaksi menggunakan method dari kelas dosen
        penjualan.finalisasiTransaksi(kasir.getNama());

        // Simpan transaksi penjualan, detail, dan audit log ke database LAMP
        boolean suksesDB = transaksiDAO.simpanPenjualan(penjualan, pelanggan.getId(), kasir.getNama());
        if (suksesDB) {
            System.out.println("\n[Sukses] Transaksi berhasil disimpan ke database LAMP!");
            penjualan.cetakNota();
            return true;
        } else {
            System.err.println("[Peringatan] Transaksi selesai di memori namun gagal disimpan ke database.");
            return false;
        }
    }

    /**
     * Memproses restock / kulakan pakaian dari supplier konveksi.
     * Menggunakan kelas Pembelian dan Produk milik dosen.
     * NOTE: Memproses pembelian/restock mode CLI: validasi daftar item, catat ke objek Pembelian, finalisasi, simpan DB (tambah stok), dan cetak bukti. | Keyword: prosesPembelian restock cli supplier stok transaksi service */
    public boolean prosesPembelian(String idPembelian, Supplier supplier,
                                   List<ItemPesanan> daftarItem, String petugas) {
        if (daftarItem == null || daftarItem.isEmpty()) {
            System.out.println("[Gagal] Daftar barang restock kosong.");
            return false;
        }

        // Buat objek Pembelian dari kelas dosen
        Pembelian pembelian = new Pembelian(idPembelian, supplier);

        for (ItemPesanan item : daftarItem) {
            pembelian.tambahPembelian(item.pakaian(), item.jumlah(), petugas, "Restock barang dari konveksi");
        }

        // Finalisasi transaksi restock
        pembelian.finalisasiTransaksi(petugas);

        // Simpan transaksi restock ke database LAMP
        boolean suksesDB = transaksiDAO.simpanPembelian(pembelian, supplier.getId(), petugas);
        if (suksesDB) {
            System.out.println("\n[Sukses] Restock berhasil dicatat ke database LAMP!");
            pembelian.cetakBuktiPembelian();
            return true;
        } else {
            System.err.println("[Peringatan] Restock selesai di memori namun gagal disimpan ke database.");
            return false;
        }
    }

    /** NOTE: Membuat ID transaksi unik berformat "<prefix>-yyMMddHHmmss" (misal PJ-261201... atau PB-261201...). | Keyword: generateIdTransaksi id generator prefix timestamp service */
    public static String generateIdTransaksi(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        return prefix + "-" + timestamp;
    }

    // Helper Record untuk item pesanan dan hasil transaksi GUI
    public record ItemPesanan(Pakaian pakaian, int jumlah) {}
    public record HasilTransaksi(boolean sukses, String pesan, String nota) {}

    /**
     * Memproses transaksi penjualan untuk antarmuka GUI,
     * mengembalikan status, pesan, dan struk/nota belanja dalam bentuk teks siap cetak.
     * NOTE: Memproses penjualan mode GUI: validasi stok, hitung subtotal, diskon & poin member, cek kecukupan tunai & kembalian, simpan ke DB, dan susun teks struk nota. | Keyword: prosesPenjualanGUI kasir gui diskon poin tunai kembalian nota service */
    public HasilTransaksi prosesPenjualanGUI(String idPenjualan, Pelanggan pelanggan,
                                            List<ItemPesanan> daftarItem, Kasir kasir, BigDecimal tunai) {
        if (daftarItem == null || daftarItem.isEmpty()) {
            return new HasilTransaksi(false, "Keranjang belanja masih kosong!", "");
        }

        for (ItemPesanan item : daftarItem) {
            if (item.pakaian().getStok() < item.jumlah()) {
                return new HasilTransaksi(false,
                        "Stok produk '" + item.pakaian().getNamaProduk() + "' tidak mencukupi (Sisa: " + item.pakaian().getStok() + ")", "");
            }
        }

        Penjualan penjualan = new Penjualan(idPenjualan, pelanggan);
        for (ItemPesanan item : daftarItem) {
            penjualan.tambahPenjualan(item.pakaian(), item.jumlah(), kasir.getNama(), "Penjualan Kasir POS");
        }

        BigDecimal subtotal = penjualan.hitungTotal();
        BigDecimal diskon = BigDecimal.ZERO;
        int tambahanPoin = 0;
        int totalPoin = 0;

        if (pelanggan instanceof PelangganMember member) {
            diskon = member.hitungNominalDiskon(subtotal);
            tambahanPoin = subtotal.divide(BigDecimal.valueOf(10000), RoundingMode.FLOOR).intValue();
            member.tambahPoin(tambahanPoin);
            totalPoin = member.getPoin();
            pelangganDAO.updatePoin(member.getId(), member.getPoin());
        }

        BigDecimal totalAkhir = subtotal.subtract(diskon);
        if (tunai.compareTo(totalAkhir) < 0) {
            return new HasilTransaksi(false,
                    "Uang pembayaran kurang! Total: Rp " + String.format("%,.0f", totalAkhir) +
                    ", Tunai: Rp " + String.format("%,.0f", tunai), "");
        }
        BigDecimal kembalian = tunai.subtract(totalAkhir);

        penjualan.finalisasiTransaksi(kasir.getNama());
        boolean suksesDB = transaksiDAO.simpanPenjualan(penjualan, pelanggan.getId(), kasir.getNama());

        // Susun teks nota belanja
        StringBuilder nota = new StringBuilder();
        nota.append("===================================================\n");
        nota.append("             SISTEM KASIR TOKO BAJU (POS)         \n");
        nota.append("===================================================\n");
        nota.append(String.format("No. Transaksi : %s\n", idPenjualan));
        nota.append(String.format("Waktu         : %s\n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))));
        nota.append(String.format("Kasir         : %s (%s)\n", kasir.getNama(), kasir.getShift()));
        nota.append(String.format("Pelanggan     : %s [%s]\n", pelanggan.getNama(), pelanggan.getJenisPelanggan()));
        nota.append("---------------------------------------------------\n");
        nota.append(String.format("%-22s %5s %10s %10s\n", "Produk", "Qty", "Harga", "Subtotal"));
        nota.append("---------------------------------------------------\n");

        for (DetailPenjualan d : penjualan.getDaftarDetail()) {
            String namaP = d.getProduk().getNamaProduk();
            if (namaP.length() > 22) namaP = namaP.substring(0, 19) + "...";
            nota.append(String.format("%-22s %5d %10.0f %10.0f\n",
                    namaP, d.getJumlah(), d.getHargaJual(), d.getSubtotal()));
        }
        nota.append("---------------------------------------------------\n");
        nota.append(String.format("Subtotal                 : Rp %,12.0f\n", subtotal));
        if (diskon.compareTo(BigDecimal.ZERO) > 0) {
            nota.append(String.format("Diskon Member            : -Rp %,11.0f\n", diskon));
        }
        nota.append(String.format("TOTAL AKHIR              : Rp %,12.0f\n", totalAkhir));
        nota.append(String.format("Tunai Diterima           : Rp %,12.0f\n", tunai));
        nota.append(String.format("Kembalian                : Rp %,12.0f\n", kembalian));
        if (tambahanPoin > 0) {
            nota.append("---------------------------------------------------\n");
            nota.append(String.format("Poin Didapat             : +%d poin (Total: %d)\n", tambahanPoin, totalPoin));
        }
        nota.append("===================================================\n");
        nota.append("        Terima kasih atas kunjungan Anda!          \n");
        nota.append("===================================================\n");

        if (suksesDB) {
            return new HasilTransaksi(true, "Transaksi penjualan berhasil disimpan!", nota.toString());
        } else {
            return new HasilTransaksi(true, "Transaksi selesai di memori (Peringatan: Gagal simpan ke DB)", nota.toString());
        }
    }

    /**
     * Memproses transaksi pembelian/restock untuk antarmuka GUI,
     * mengembalikan status, pesan, dan bukti penerimaan barang.
     * NOTE: Memproses restock/pembelian mode GUI: catat daftar barang masuk ke objek Pembelian, simpan transaksi ke DB, dan susun teks bukti penerimaan barang. | Keyword: prosesPembelianGUI restock gui supplier bukti transaksi service */
    public HasilTransaksi prosesPembelianGUI(String idPembelian, Supplier supplier,
                                            List<ItemPesanan> daftarItem, String petugas) {
        if (daftarItem == null || daftarItem.isEmpty()) {
            return new HasilTransaksi(false, "Daftar barang restock masih kosong!", "");
        }

        Pembelian pembelian = new Pembelian(idPembelian, supplier);
        for (ItemPesanan item : daftarItem) {
            pembelian.tambahPembelian(item.pakaian(), item.jumlah(), petugas, "Restock Barang Konveksi");
        }

        pembelian.finalisasiTransaksi(petugas);
        boolean suksesDB = transaksiDAO.simpanPembelian(pembelian, supplier.getId(), petugas);

        StringBuilder bukti = new StringBuilder();
        bukti.append("===================================================\n");
        bukti.append("         BUKTI PENERIMAAN RESTOCK BARANG          \n");
        bukti.append("===================================================\n");
        bukti.append(String.format("No. Pembelian : %s\n", idPembelian));
        bukti.append(String.format("Waktu         : %s\n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))));
        bukti.append(String.format("Supplier      : %s (%s)\n", supplier.getNama(), supplier.getNamaPerusahaan()));
        bukti.append(String.format("Petugas Masuk : %s\n", petugas));
        bukti.append("---------------------------------------------------\n");
        bukti.append(String.format("%-22s %5s %10s %10s\n", "Produk", "Qty", "Harga Beli", "Subtotal"));
        bukti.append("---------------------------------------------------\n");

        for (DetailPembelian d : pembelian.getDaftarDetail()) {
            String namaP = d.getProduk().getNamaProduk();
            if (namaP.length() > 22) namaP = namaP.substring(0, 19) + "...";
            bukti.append(String.format("%-22s %5d %10.0f %10.0f\n",
                    namaP, d.getJumlah(), d.getHargaBeli(), d.getSubtotal()));
        }
        bukti.append("---------------------------------------------------\n");
        bukti.append(String.format("TOTAL PEMBELIAN          : Rp %,12.0f\n", pembelian.hitungTotal()));
        bukti.append("===================================================\n");
        bukti.append("           Stok Berhasil Ditambahkan               \n");
        bukti.append("===================================================\n");

        if (suksesDB) {
            return new HasilTransaksi(true, "Transaksi restock berhasil dicatat ke database!", bukti.toString());
        } else {
            return new HasilTransaksi(true, "Restock selesai di memori (Peringatan: Gagal simpan ke DB)", bukti.toString());
        }
    }
}
