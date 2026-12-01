package com.projectpbo.model;

import com.unri.pbo.Orang;

/**
 * Kelas Kasir merupakan turunan (subclass) dari kelas abstrak Orang milik dosen.
 * Menerapkan konsep Inheritance dan mengimplementasikan abstract method aktivitas().
 * Merepresentasikan staf kasir pada toko baju.
 */
public class Kasir extends Orang {
    private String shift;    // Pagi, Siang, Malam

    /** NOTE: Constructor Kasir untuk menginisialisasi data identitas dari superclass Orang serta shift kerja (default "Pagi" jika kosong). | Keyword: constructor kasir orang shift inheritance */
    public Kasir(String id, String nama, String alamat, String noTelepon, String shift) {
        super(id, nama, alamat, noTelepon);
        this.shift = (shift != null && !shift.isBlank()) ? shift : "Pagi";
    }

    /** NOTE: Mengambil jadwal shift kerja kasir (Pagi/Siang/Sore/Malam). | Keyword: getter shift kasir */
    public String getShift() {
        return shift;
    }

    /** NOTE: Mengubah jadwal shift kerja kasir. | Keyword: setter shift kasir */
    public void setShift(String shift) {
        this.shift = shift;
    }

    /**
     * Implementasi dari abstract method aktivitas() pada kelas Orang
     * NOTE: Implementasi abstract method aktivitas() dari superclass Orang untuk menampilkan status kasir yang sedang melayani transaksi. | Keyword: aktivitas kasir abstract polymorphism overriding orang
     */
    @Override
    public void aktivitas() {
        System.out.println("Kasir " + getNama() + " sedang aktif melayani transaksi kasir (Shift: " + shift + ").");
    }

    /** NOTE: Override tampilkanData() dari Orang untuk mencetak data kasir beserta jabatan dan shift kerja ke konsol. | Keyword: tampilkanData kasir overriding polymorphism */
    @Override
    public void tampilkanData() {
        super.tampilkanData();
        System.out.println("Jabatan    : Kasir Toko Baju");
        System.out.println("Shift      : " + shift);
    }
}
