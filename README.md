# Proyek Akhir PBO: Sistem Kasir & Manajemen Toko Baju (POS)

Proyek ini dibangun untuk memenuhi tugas akhir mata kuliah **Pemrograman Berorientasi Objek (PBO)** dengan tema **Toko Baju**. Proyek ini menggunakan basis library kelas dosen (`ProjectPOS.jar`) via Maven, mengimplementasikan konsep-konsep inti PBO (Pewarisan/Inheritance, Polimorfisme, Enkapsulasi, dan Abstraksi), terhubung ke database **MySQL / MariaDB** pada stack **LAMP di Linux Ubuntu**, serta memiliki antarmuka grafis (**GUI Java Swing**) yang modern dan bersih serta antarmuka konsol (**CLI**).

---

## 1. Struktur Proyek & Pemisahan File Java

Kode sumber disusun secara modular dalam package `com.projectpbo`:

```
proyekpbo/
├── lib/
│   └── ProjectPOS.jar               # Library kelas dosen (com.unri.pbo.*)
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── projectpbo/
│                   ├── Main.java                        # Titik masuk utama program (Peluncur GUI & CLI)
│                   ├── database/
│                   │   ├── DatabaseConnection.java      # Singleton koneksi JDBC MySQL LAMP
│                   │   └── DatabaseSetup.java           # Auto-create database, tabel, & sample data
│                   ├── model/
│                   │   ├── Pakaian.java                 # Subclass Produk (Inheritance & Polymorphism)
│                   │   ├── PelangganMember.java         # Subclass Pelanggan (Poin loyalitas & diskon)
│                   │   └── Kasir.java                   # Subclass Orang (Implementasi aktivitas())
│                   ├── dao/
│                   │   ├── ProdukDAO.java               # CRUD produk/pakaian ke database
│                   │   ├── PelangganDAO.java            # CRUD pelanggan ke database
│                   │   ├── SupplierDAO.java             # CRUD supplier konveksi ke database
│                   │   └── TransaksiDAO.java            # Transaksi DB (Penjualan, Pembelian, Riwayat)
│                   ├── service/
│                   │   └── TokoBajuService.java         # Logika bisnis transaksi toko baju
│                   └── ui/
│                       ├── MainFrame.java               # Jendela Utama GUI Java Swing (Tabbed Navigation)
│                       ├── UIUtils.java                 # Palet warna, tipografi, dan helper styling modern
│                       ├── DashboardPanel.java          # Panel ringkasan statistik & aksi cepat
│                       ├── ProdukPanel.java             # Panel manajemen produk pakaian (Tabel + Form)
│                       ├── PelangganPanel.java          # Panel kelola pelanggan reguler & member
│                       ├── SupplierPanel.java           # Panel kelola supplier konveksi
│                       ├── PenjualanPanel.java          # Panel kasir POS (Pilih baju, diskon, hitung total, bayar)
│                       ├── PembelianPanel.java          # Panel restock kulakan baju dari konveksi
│                       ├── LaporanPanel.java            # Panel riwayat penjualan, restock & audit trail
│                       ├── PengaturanDbPanel.java       # Panel konfigurasi MySQL LAMP & tes koneksi
│                       ├── NotaDialog.java              # Dialog cetak / pratinjau nota belanja kasir
│                       └── MenuUtama.java               # Antarmuka CLI interaktif (Terminal)
├── database.sql                                         # Skrip skema database & seed data
├── pom.xml                                              # Konfigurasi Maven (Dependency & Build)
└── README.md                                            # Dokumentasi proyek
```

---

## 2. Pemetaan & Penjelasan Fungsi Tiap File Java

| File Java | Package | Fungsi Utama |
|---|---|---|
| **`Main.java`** | `com.projectpbo` | Entry point aplikasi: mendeteksi display grafis dan meluncurkan GUI Swing secara default, atau CLI jika flag `--cli` diberikan. |
| **`MainFrame.java`** | `com.projectpbo.ui` | Jendela utama GUI dengan navigasi tab modern, badge status database real-time, header kasir aktif, dan status bar. |
| **`UIUtils.java`** | `com.projectpbo.ui` | Kumpulan konstanta desain UI: tema warna profesional (Navy, Emerald, Rose), font, format mata uang Rupiah, dan style tabel. |
| **`DashboardPanel.java`** | `com.projectpbo.ui` | Tampilan beranda dengan 4 kartu statistik (total produk, pelanggan, supplier, status DB), ringkasan konsep OOP, dan tombol aksi cepat. |
| **`ProdukPanel.java`** | `com.projectpbo.ui` | Modul CRUD pakaian: tabel filter real-time, form tambah produk baru, ubah data baju, dan hapus produk. |
| **`PelangganPanel.java`** | `com.projectpbo.ui` | Modul CRUD pelanggan: mendukung pelanggan tipe Reguler maupun Member (dengan diskon belanja dan poin loyalitas). |
| **`SupplierPanel.java`** | `com.projectpbo.ui` | Modul CRUD distributor/konveksi baju dengan kontak PIC dan nomor telepon. |
| **`PenjualanPanel.java`** | `com.projectpbo.ui` | Kasir POS kasir: pemilihan produk, validasi stok, keranjang belanja, kalkulasi diskon member otomatis, hitung kembalian, dan cetak nota. |
| **`PembelianPanel.java`** | `com.projectpbo.ui` | Modul restock pakaian dari supplier konveksi, kalkulasi total modal, dan pencatatan penambahan stok ke database. |
| **`LaporanPanel.java`** | `com.projectpbo.ui` | Tampilan riwayat penjualan kasir, riwayat pembelian restock, serta audit log aktivitas transaksi. |
| **`PengaturanDbPanel.java`**| `com.projectpbo.ui` | Panel konfigurasi host/port/user/password database MySQL, uji koneksi, dan inisialisasi database otomatis. |
| **`NotaDialog.java`** | `com.projectpbo.ui` | Dialog pratinjau struk / nota belanja kasir dengan fitur salin teks ke clipboard. |
| **`MenuUtama.java`** | `com.projectpbo.ui` | Antarmuka berbasis konsol/terminal interaktif sebagai alternatif GUI. |
| **`Pakaian.java`** | `com.projectpbo.model` | **Turunan dari `com.unri.pbo.Produk`**. Menambahkan atribut khusus toko baju: ukuran, warna, kategori, dan bahan. Meng-override `tampilkanProduk()`. |
| **`PelangganMember.java`** | `com.projectpbo.model` | **Turunan dari `com.unri.pbo.Pelanggan`**. Menambahkan poin reward member dan persentase diskon belanja. Meng-override `tampilkanData()`. |
| **`Kasir.java`** | `com.projectpbo.model` | **Turunan dari kelas abstrak `com.unri.pbo.Orang`**. Menyimpan data kasir (shift kerja) dan mengimplementasikan method abstrak `aktivitas()`. |
| **`DatabaseConnection.java`** | `com.projectpbo.database` | Mengatur koneksi JDBC MySQL/MariaDB dengan pola Singleton dan membaca/menyimpan konfigurasi dari `database.properties`. |
| **`DatabaseSetup.java`** | `com.projectpbo.database` | Membuat database `toko_baju_db`, seluruh tabel, dan data sampel secara otomatis saat pertama kali dijalankan. |
| **`ProdukDAO.java`** | `com.projectpbo.dao` | DAO untuk operasi CRUD data pakaian ke database MySQL. |
| **`PelangganDAO.java`** | `com.projectpbo.dao` | DAO untuk operasi CRUD data pelanggan (mendukung polimorfisme Reguler & Member). |
| **`SupplierDAO.java`** | `com.projectpbo.dao` | DAO untuk operasi CRUD supplier konveksi. |
| **`TransaksiDAO.java`** | `com.projectpbo.dao` | DAO transaksi database menggunakan **ACID Database Transaction (commit/rollback)** untuk penjualan, restock, dan audit log. |
| **`TokoBajuService.java`** | `com.projectpbo.service` | Layer logika bisnis: menghubungkan kelas-kelas library dosen (`Penjualan`, `Pembelian`) dengan DAO dan GUI. |

---

## 3. Penerapan Konsep PBO (OOP) untuk Presentasi Dosen

1. **Inheritance (Pewarisan)**:
   - `Pakaian` mewarisi seluruh atribut (`idProduk`, `namaProduk`, `hargaBeli`, `hargaJual`, `stok`) dan method dari superclass dosen `com.unri.pbo.Produk`.
   - `PelangganMember` mewarisi `com.unri.pbo.Pelanggan` (yang merupakan turunan dari `com.unri.pbo.Orang`).
   - `Kasir` mewarisi kelas abstrak `com.unri.pbo.Orang`.
2. **Polymorphism (Polimorfisme)**:
   - **Method Overriding**:
     - `Pakaian.tampilkanProduk()` meng-override method superclass untuk menampilkan ukuran, warna, bahan, dan kategori.
     - `PelangganMember.tampilkanData()` meng-override method superclass untuk menampilkan poin loyalitas dan diskon member.
     - `Kasir.aktivitas()` mengimplementasikan method abstrak `aktivitas()` dari kelas `Orang`.
   - **Dynamic Polymorphism**:
     - `PelangganDAO.getAllPelanggan()` mengembalikan list bertipe `Pelanggan`, yang secara dinamis dapat berupa instansiasi `Pelanggan` atau `PelangganMember`.
3. **Encapsulation (Enkapsulasi)**:
   - Seluruh atribut pada kelas model bersifat `private`. Akses data diatur melalui *getter* dan *setter* serta validasi method bisnis (misal: validasi stok, pengurangan poin).
4. **Abstraction (Abstraksi)**:
   - Menggunakan kelas abstrak `com.unri.pbo.Orang` sebagai cetak biru untuk entitas manusia (`Pelanggan`, `Supplier`, `Kasir`).
5. **Composition & Aggregation (Relasi Objek)**:
   - `Penjualan` mengagregasikan `Pelanggan`, daftar `DetailPenjualan` (yang memuat `Produk`/`Pakaian`), dan `RiwayatTransaksi`.
   - `Pembelian` mengagregasikan `Supplier`, daftar `DetailPembelian`, dan `RiwayatTransaksi`.

---

## 4. Panduan Menjalankan di Linux Ubuntu (LAMP)

### A. Mengaktifkan Database MySQL / MariaDB di Ubuntu
Di terminal Linux Ubuntu, pastikan service MariaDB/MySQL telah berjalan:
```bash
sudo service mariadb start
# atau jika menggunakan MySQL bawaan:
sudo service mysql start
```

*Catatan: Port default adalah `3306`, database `toko_baju_db`, dan user default LAMP Ubuntu adalah `root` tanpa password.*

### B. Menyiapkan Database
Ada 2 cara:
1. **Otomatis**: Jalankan aplikasi, sistem akan membuat database `toko_baju_db` dan tabel-tabelnya secara otomatis jika service MySQL aktif (bisa juga ditekan tombol *Inisialisasi Database* di tab Pengaturan DB).
2. **Manual (via Terminal / phpMyAdmin)**:
   ```bash
   sudo mysql < database.sql
   ```
   Atau buka phpMyAdmin (`http://localhost/phpmyadmin`), buat database `toko_baju_db`, dan impor file `database.sql`.

### C. Menjalankan Aplikasi

#### 1. Menjalankan Mode GUI (Antarmuka Grafis Swing - Rekomendasi)
```bash
mvn compile exec:java
```
Aplikasi akan langsung membuka jendela GUI Java Swing modern dengan seluruh modul (Dashboard, Produk, Pelanggan, Supplier, Kasir POS, Restock, Laporan, Pengaturan DB).

#### 2. Menjalankan Mode CLI (Konsol Terminal)
Jika ingin menggunakan antarmuka teks terminal (atau dijalankan di server tanpa display grafis):
```bash
mvn compile exec:java -Dexec.args="--cli"
```

---

## 5. Fitur-Fitur Antarmuka Grafis (GUI)

1. **Dashboard Modern**:
   - Menampilkan 4 kartu ringkasan: Total Produk Baju, Pelanggan Terdaftar, Supplier Konveksi, dan Status Database.
   - Tombol navigasi aksi cepat ke modul kasir, produk, restock, dan laporan.
   - Kotak informasi penerapan konsep OOP pada aplikasi.
2. **Kelola Produk Baju**:
   - Tabel interaktif dengan pencarian / filter real-time berdasarkan nama baju atau kategori.
   - Form input produk lengkap: ID, Nama, Kategori, Ukuran, Warna, Bahan, Harga Beli, Harga Jual, dan Stok.
   - Tombol Tambah, Ubah, Hapus, dan Reset Form (klik baris tabel otomatis mengisi form).
3. **Kelola Pelanggan**:
   - Registrasi pelanggan Reguler maupun Member.
   - Input khusus Member untuk persentase diskon belanja dan saldo poin loyalitas.
4. **Kelola Supplier Konveksi**:
   - Pencatatan distributor pakaian beserta nama PIC, nama perusahaan, telepon, dan alamat konveksi.
5. **Kasir POS (Transaksi Penjualan)**:
   - Pilih pelanggan (otomatis mendeteksi status Member dan diskon yang berhak diperoleh).
   - Pemilihan baju dengan validasi sisa stok saat ditambahkan ke keranjang belanja.
   - Keranjang belanja interaktif dengan subtotal dan tombol hapus/kosongkan.
   - Kalkulasi otomatis total belanja, diskon member, input uang tunai, tombol pecahan tunai cepat, dan nominal kembalian.
   - Tombol **BAYAR & CETAK NOTA**: Menyimpan ke database transaksi dan menampilkan popup nota struk belanja siap salin/cetak.
6. **Restock Baju (Transaksi Pembelian)**:
   - Pilih supplier konveksi pengirim barang.
   - Masukkan daftar baju dan jumlah unit restock.
   - Kalkulasi total biaya modal pengadaan.
   - Menambah stok baju di database secara otomatis dan menampilkan bukti penerimaan barang.
7. **Laporan & Audit Log**:
   - Sub-tab Laporan Penjualan (omzet total, kasir, tanggal, pelanggan).
   - Sub-tab Laporan Restock Pengadaan Barang.
   - Sub-tab Audit Trail aktivitas transaksi secara real-time.
8. **Pengaturan Database MySQL LAMP**:
   - Pengujian koneksi JDBC langsung dari UI.
   - Konfigurasi host, port, database, user, password yang tersimpan permanen di `database.properties`.
   - Tombol inisialisasi tabel dan sample data otomatis dengan 1 klik.
