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

    public PelangganMember(String id, String nama, String alamat, String noTelepon, int poin, double diskonPersen) {
        super(id, nama, alamat, noTelepon, "Member");
        this.poin = poin;
        this.diskonPersen = diskonPersen;
    }

    public PelangganMember(String id, String nama, String alamat, String noTelepon) {
        this(id, nama, alamat, noTelepon, 0, 5.0); // Default diskon member 5%
    }

    public int getPoin() {
        return poin;
    }

    public void setPoin(int poin) {
        this.poin = poin;
    }

    public double getDiskonPersen() {
        return diskonPersen;
    }

    public void setDiskonPersen(double diskonPersen) {
        this.diskonPersen = diskonPersen;
    }

    // Menambah poin belanja (misal tiap Rp 10.000 dapat 1 poin)
    public void tambahPoin(int tambahanPoin) {
        if (tambahanPoin > 0) {
            this.poin += tambahanPoin;
        }
    }

    // Menggunakan poin untuk potongan belanja
    public boolean gunakanPoin(int jumlahPoin) {
        if (jumlahPoin > 0 && this.poin >= jumlahPoin) {
            this.poin -= jumlahPoin;
            return true;
        }
        return false;
    }

    // Hitung nominal diskon berdasarkan total belanja
    public BigDecimal hitungNominalDiskon(BigDecimal totalBelanja) {
        if (diskonPersen <= 0 || totalBelanja == null) {
            return BigDecimal.ZERO;
        }
        return totalBelanja.multiply(BigDecimal.valueOf(diskonPersen / 100.0));
    }

    @Override
    public void tampilkanData() {
        super.tampilkanData();
        System.out.println("Poin Member     : " + poin);
        System.out.println("Diskon Khusus   : " + diskonPersen + "%");
    }
}
