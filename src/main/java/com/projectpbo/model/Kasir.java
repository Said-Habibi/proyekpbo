package com.projectpbo.model;

import com.unri.pbo.Orang;

/**
 * Kelas Kasir merupakan turunan (subclass) dari kelas abstrak Orang milik dosen.
 * Menerapkan konsep Inheritance dan mengimplementasikan abstract method aktivitas().
 * Merepresentasikan staf kasir pada toko baju.
 */
public class Kasir extends Orang {
    private String shift;    // Pagi, Siang, Malam

    public Kasir(String id, String nama, String alamat, String noTelepon, String shift) {
        super(id, nama, alamat, noTelepon);
        this.shift = (shift != null && !shift.isBlank()) ? shift : "Pagi";
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    /**
     * Implementasi dari abstract method aktivitas() pada kelas Orang
     */
    @Override
    public void aktivitas() {
        System.out.println("Kasir " + getNama() + " sedang aktif melayani transaksi kasir (Shift: " + shift + ").");
    }

    @Override
    public void tampilkanData() {
        super.tampilkanData();
        System.out.println("Jabatan    : Kasir Toko Baju");
        System.out.println("Shift      : " + shift);
    }
}
