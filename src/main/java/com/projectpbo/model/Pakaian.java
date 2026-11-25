package com.projectpbo.model;

import com.unri.pbo.Produk;
import java.math.BigDecimal;

/**
 * Kelas Pakaian merupakan turunan (subclass) dari kelas Produk milik dosen.
 * Menerapkan konsep Inheritance (Pewarisan) dalam PBO.
 * Menambahkan atribut khusus toko baju: ukuran, warna, kategori, dan bahan.
 */
public class Pakaian extends Produk {
    private String ukuran;    // S, M, L, XL, XXL, All Size
    private String warna;     // Merah, Hitam, Putih, Navy, dll.
    private String kategori;  // Kemeja, Kaos, Celana, Jaket, Gamis, dll.
    private String bahan;     // Katun, Denim, Rayon, Linen, dll.

    // Constructor lengkap
    public Pakaian(String idProduk, String namaProduk, BigDecimal hargaBeli, BigDecimal hargaJual,
                   int stok, String ukuran, String warna, String kategori, String bahan) {
        super(idProduk, namaProduk, hargaBeli, hargaJual, stok);
        this.ukuran = (ukuran != null && !ukuran.isBlank()) ? ukuran : "-";
        this.warna = (warna != null && !warna.isBlank()) ? warna : "-";
        this.kategori = (kategori != null && !kategori.isBlank()) ? kategori : "Umum";
        this.bahan = (bahan != null && !bahan.isBlank()) ? bahan : "-";
    }

    // Constructor sederhana jika atribut pakaian belum lengkap
    public Pakaian(String idProduk, String namaProduk, BigDecimal hargaBeli, BigDecimal hargaJual, int stok) {
        this(idProduk, namaProduk, hargaBeli, hargaJual, stok, "-", "-", "Umum", "-");
    }

    // Getter dan Setter
    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    public String getWarna() {
        return warna;
    }

    public void setWarna(String warna) {
        this.warna = warna;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getBahan() {
        return bahan;
    }

    public void setBahan(String bahan) {
        this.bahan = bahan;
    }

    /**
     * Menerapkan Polymorphism (Method Overriding).
     * Meng-override method tampilkanProduk() dari superclass Produk
     * untuk menampilkan atribut spesifik pakaian.
     */
    @Override
    public void tampilkanProduk() {
        super.tampilkanProduk();
        System.out.println("Ukuran     : " + ukuran);
        System.out.println("Warna      : " + warna);
        System.out.println("Kategori   : " + kategori);
        System.out.println("Bahan      : " + bahan);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Kat: %s | Uk: %s | Warna: %s | Stok: %d | Rp %,.0f",
                getIdProduk(), getNamaProduk(), kategori, ukuran, warna, getStok(), getHargaJual());
    }
}
