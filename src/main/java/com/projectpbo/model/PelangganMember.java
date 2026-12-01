package com.projectpbo.model;

import com.unri.pbo.Pelanggan;
import java.math.BigDecimal;

/**
 * Kelas PelangganMember merupakan turunan (subclass) dari kelas Pelanggan.
 * Menerapkan konsep Inheritance (Pewarisan) dan Polymorphism (Overriding).
 * Menambahkan fitur poin loyalitas dan diskon belanja untuk member toko baju.
 */
public class PelangganMember extends Pelanggan {
    private int poin;
    private double diskonPersen;

    /** NOTE: Constructor lengkap PelangganMember; meneruskan data ke superclass Pelanggan dengan jenis "Member", lalu menyimpan poin dan persentase diskon. | Keyword: constructor member pelanggan inheritance */
    public PelangganMember(String id, String nama, String alamat, String noTelepon, int poin, double diskonPersen) {
        super(id, nama, alamat, noTelepon, "Member");
        this.poin = poin;
        this.diskonPersen = diskonPersen;
    }

    /** NOTE: Constructor overloading PelangganMember baru dengan nilai awal 0 poin dan diskon default 5%. | Keyword: constructor overloading member diskon default */
    public PelangganMember(String id, String nama, String alamat, String noTelepon) {
        this(id, nama, alamat, noTelepon, 0, 5.0); // Default diskon member 5%
    }

    /** NOTE: Mengambil jumlah poin loyalitas milik member. | Keyword: getter poin member */
    public int getPoin() {
        return poin;
    }

    /** NOTE: Mengatur jumlah poin loyalitas member secara langsung. | Keyword: setter poin member */
    public void setPoin(int poin) {
        this.poin = poin;
    }

    /** NOTE: Mengambil persentase diskon khusus member (misal 5.0 berarti 5%). | Keyword: getter diskon member */
    public double getDiskonPersen() {
        return diskonPersen;
    }

    /** NOTE: Mengubah persentase diskon khusus member. | Keyword: setter diskon member */
    public void setDiskonPersen(double diskonPersen) {
        this.diskonPersen = diskonPersen;
    }

    // Menambah poin belanja (misal tiap Rp 10.000 dapat 1 poin)
    /** NOTE: Menambahkan poin loyalitas member jika nilai tambahanPoin positif (> 0). | Keyword: tambahPoin poin loyalitas member */
    public void tambahPoin(int tambahanPoin) {
        if (tambahanPoin > 0) {
            this.poin += tambahanPoin;
        }
    }

    // Menggunakan poin untuk potongan belanja
    /** NOTE: Mengurangi poin member untuk ditukar potongan belanja jika poin mencukupi; mengembalikan true jika berhasil. | Keyword: gunakanPoin tukar poin member */
    public boolean gunakanPoin(int jumlahPoin) {
        if (jumlahPoin > 0 && this.poin >= jumlahPoin) {
            this.poin -= jumlahPoin;
            return true;
        }
        return false;
    }

    // Hitung nominal diskon berdasarkan total belanja
    /** NOTE: Menghitung nominal rupiah diskon member (totalBelanja * diskonPersen / 100), mengembalikan 0 jika diskon <= 0 atau total null. | Keyword: hitungNominalDiskon diskon member kalkulasi */
    public BigDecimal hitungNominalDiskon(BigDecimal totalBelanja) {
        if (diskonPersen <= 0 || totalBelanja == null) {
            return BigDecimal.ZERO;
        }
        return totalBelanja.multiply(BigDecimal.valueOf(diskonPersen / 100.0));
    }

    /** NOTE: Override tampilkanData() dari superclass Pelanggan untuk menampilkan informasi poin dan diskon khusus member. | Keyword: tampilkanData member overriding polymorphism */
    @Override
    public void tampilkanData() {
        super.tampilkanData();
        System.out.println("Poin Member     : " + poin);
        System.out.println("Diskon Khusus   : " + diskonPersen + "%");
    }
}
