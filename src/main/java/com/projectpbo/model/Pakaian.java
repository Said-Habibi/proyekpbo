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
    /** NOTE: Constructor lengkap Pakaian; memanggil constructor superclass Produk lalu mengisi atribut khusus baju (ukuran, warna, kategori, bahan) dengan nilai default bila kosong. | Keyword: constructor pakaian produk inheritance */
    public Pakaian(String idProduk, String namaProduk, BigDecimal hargaBeli, BigDecimal hargaJual,
                   int stok, String ukuran, String warna, String kategori, String bahan) {
        super(idProduk, namaProduk, hargaBeli, hargaJual, stok);
        this.ukuran = (ukuran != null && !ukuran.isBlank()) ? ukuran : "-";
        this.warna = (warna != null && !warna.isBlank()) ? warna : "-";
        this.kategori = (kategori != null && !kategori.isBlank()) ? kategori : "Umum";
        this.bahan = (bahan != null && !bahan.isBlank()) ? bahan : "-";
    }

    // Constructor sederhana jika atribut pakaian belum lengkap
    /** NOTE: Constructor overloading Pakaian dengan parameter dasar (harga & stok), mengisi ukuran/warna/kategori/bahan dengan nilai default. | Keyword: constructor overloading pakaian default */
    public Pakaian(String idProduk, String namaProduk, BigDecimal hargaBeli, BigDecimal hargaJual, int stok) {
        this(idProduk, namaProduk, hargaBeli, hargaJual, stok, "-", "-", "Umum", "-");
    }

    // Getter dan Setter
    /** NOTE: Mengambil ukuran pakaian (S, M, L, XL, XXL, All Size). | Keyword: getter ukuran pakaian */
    public String getUkuran() {
        return ukuran;
    }

    /** NOTE: Mengubah ukuran pakaian. | Keyword: setter ukuran pakaian */
    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    /** NOTE: Mengambil warna pakaian. | Keyword: getter warna pakaian */
    public String getWarna() {
        return warna;
    }

    /** NOTE: Mengubah warna pakaian. | Keyword: setter warna pakaian */
    public void setWarna(String warna) {
        this.warna = warna;
    }

    /** NOTE: Mengambil kategori pakaian (Kaos, Kemeja, Celana, Jaket, Gamis, dll). | Keyword: getter kategori pakaian */
    public String getKategori() {
        return kategori;
    }

    /** NOTE: Mengubah kategori pakaian. | Keyword: setter kategori pakaian */
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /** NOTE: Mengambil jenis bahan kain pakaian (Katun, Denim, Rayon, dll). | Keyword: getter bahan pakaian */
    public String getBahan() {
        return bahan;
    }

    /** NOTE: Mengubah jenis bahan kain pakaian. | Keyword: setter bahan pakaian */
    public void setBahan(String bahan) {
        this.bahan = bahan;
    }

    /**
     * Menerapkan Polymorphism (Method Overriding).
     * Meng-override method tampilkanProduk() dari superclass Produk
     * untuk menampilkan atribut spesifik pakaian.
     * NOTE: Override tampilkanProduk() dari superclass Produk untuk menampilkan detail umum produk plus ukuran, warna, kategori, dan bahan pakaian. | Keyword: tampilkanProduk polymorphism overriding pakaian */
    @Override
    public void tampilkanProduk() {
        super.tampilkanProduk();
        System.out.println("Ukuran     : " + ukuran);
        System.out.println("Warna      : " + warna);
        System.out.println("Kategori   : " + kategori);
        System.out.println("Bahan      : " + bahan);
    }

    /** NOTE: Mengubah representasi objek Pakaian menjadi teks ringkas berisi ID, nama, kategori, ukuran, warna, stok, dan harga jual. | Keyword: toString format pakaian */
    @Override
    public String toString() {
        return String.format("[%s] %s | Kat: %s | Uk: %s | Warna: %s | Stok: %d | Rp %,.0f",
                getIdProduk(), getNamaProduk(), kategori, ukuran, warna, getStok(), getHargaJual());
    }
}
