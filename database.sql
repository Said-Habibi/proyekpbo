-- ===================================================
-- Skrip Database Toko Baju (PBO Project)
-- Database Server: MySQL / MariaDB (LAMP Ubuntu)
-- ===================================================

CREATE DATABASE IF NOT EXISTS toko_baju_db;
USE toko_baju_db;

-- 1. Tabel Produk / Pakaian
CREATE TABLE IF NOT EXISTS produk (
    id_produk VARCHAR(20) PRIMARY KEY,
    nama_produk VARCHAR(100) NOT NULL,
    harga_beli DECIMAL(15,2) NOT NULL,
    harga_jual DECIMAL(15,2) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    ukuran VARCHAR(10) DEFAULT '-',       -- S, M, L, XL, XXL
    warna VARCHAR(50) DEFAULT '-',        -- Merah, Hitam, Putih, dll
    kategori VARCHAR(50) DEFAULT 'Umum',  -- Kaos, Kemeja, Celana, Jaket, Gamis
    bahan VARCHAR(50) DEFAULT '-'         -- Katun, Denim, Sutra, dll
);

-- 2. Tabel Pelanggan
CREATE TABLE IF NOT EXISTS pelanggan (
    id_pelanggan VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(255),
    no_telepon VARCHAR(20),
    jenis_pelanggan VARCHAR(30) DEFAULT 'Reguler', -- Reguler / Member
    poin INT DEFAULT 0,
    diskon_persen DOUBLE DEFAULT 0.0
);

-- 3. Tabel Supplier
CREATE TABLE IF NOT EXISTS supplier (
    id_supplier VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(255),
    no_telepon VARCHAR(20),
    nama_perusahaan VARCHAR(100) NOT NULL
);

-- 4. Tabel Karyawan / Kasir (Turunan Orang)
CREATE TABLE IF NOT EXISTS karyawan (
    id_karyawan VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(255),
    no_telepon VARCHAR(20),
    jabatan VARCHAR(50) DEFAULT 'Kasir',
    shift VARCHAR(20) DEFAULT 'Pagi'
);

-- 5. Tabel Penjualan (Transaksi Penjualan ke Pelanggan)
CREATE TABLE IF NOT EXISTS penjualan (
    id_penjualan VARCHAR(30) PRIMARY KEY,
    id_pelanggan VARCHAR(20),
    tanggal DATE NOT NULL,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) DEFAULT 'SELESAI', -- SELESAI / DIBATALKAN
    kasir VARCHAR(50),
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan) ON DELETE SET NULL
);

-- 6. Tabel Detail Penjualan
CREATE TABLE IF NOT EXISTS detail_penjualan (
    id_detail VARCHAR(30) PRIMARY KEY,
    id_penjualan VARCHAR(30) NOT NULL,
    id_produk VARCHAR(20) NOT NULL,
    harga_jual DECIMAL(15,2) NOT NULL,
    jumlah INT NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (id_penjualan) REFERENCES penjualan(id_penjualan) ON DELETE CASCADE,
    FOREIGN KEY (id_produk) REFERENCES produk(id_produk) ON DELETE CASCADE
);

-- 7. Tabel Pembelian (Transaksi Kulakan / Restock dari Supplier)
CREATE TABLE IF NOT EXISTS pembelian (
    id_pembelian VARCHAR(30) PRIMARY KEY,
    id_supplier VARCHAR(20),
    tanggal DATE NOT NULL,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) DEFAULT 'SELESAI', -- SELESAI / DIBATALKAN
    petugas VARCHAR(50),
    FOREIGN KEY (id_supplier) REFERENCES supplier(id_supplier) ON DELETE SET NULL
);

-- 8. Tabel Detail Pembelian
CREATE TABLE IF NOT EXISTS detail_pembelian (
    id_detail VARCHAR(30) PRIMARY KEY,
    id_pembelian VARCHAR(30) NOT NULL,
    id_produk VARCHAR(20) NOT NULL,
    harga_beli DECIMAL(15,2) NOT NULL,
    jumlah INT NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (id_pembelian) REFERENCES pembelian(id_pembelian) ON DELETE CASCADE,
    FOREIGN KEY (id_produk) REFERENCES produk(id_produk) ON DELETE CASCADE
);

-- 9. Tabel Riwayat Transaksi (Audit Log)
CREATE TABLE IF NOT EXISTS riwayat_transaksi (
    id_riwayat VARCHAR(64) PRIMARY KEY,
    id_transaksi VARCHAR(50) NOT NULL,
    jenis_transaksi VARCHAR(30) NOT NULL,
    aktivitas VARCHAR(50),
    detail_aktivitas TEXT,
    jumlah_lama INT,
    jumlah_baru INT,
    total_lama DECIMAL(15,2),
    total_baru DECIMAL(15,2),
    pengguna VARCHAR(50),
    alasan VARCHAR(255),
    waktu TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===================================================
-- DATA AWAL / SAMPLE DATA UNTUK TOKO BAJU
-- ===================================================

-- Sample Produk Baju
INSERT IGNORE INTO produk (id_produk, nama_produk, harga_beli, harga_jual, stok, ukuran, warna, kategori, bahan) VALUES
('BJ001', 'Kemeja Flanel Kotak', 65000, 110000, 25, 'L', 'Merah-Hitam', 'Kemeja', 'Katun Wol'),
('BJ002', 'Kaos Polos Oversize', 35000, 65000, 40, 'XL', 'Hitam', 'Kaos', 'Cotton Combed 24s'),
('BJ003', 'Celana Chino Slim Fit', 80000, 140000, 20, '32', 'Khaki', 'Celana', 'Twill Stretch'),
('BJ004', 'Jaket Denim Vintage', 120000, 195000, 15, 'M', 'Biru Muda', 'Jaket', 'Denim 14oz'),
('BJ005', 'Gamis Katun Rayon', 75000, 135000, 18, 'All Size', 'Navy', 'Gamis', 'Rayon Premium');

-- Sample Pelanggan
INSERT IGNORE INTO pelanggan (id_pelanggan, nama, alamat, no_telepon, jenis_pelanggan, poin, diskon_persen) VALUES
('PL001', 'Ahmad Dani', 'Jl. Sudirman No. 12', '081234567890', 'Member', 150, 5.0),
('PL002', 'Siti Rahma', 'Jl. Melati No. 45', '082198765432', 'Member', 300, 10.0),
('PL003', 'Budi Santoso', 'Jl. Mawar No. 8', '085612349876', 'Reguler', 0, 0.0);

-- Sample Supplier
INSERT IGNORE INTO supplier (id_supplier, nama, alamat, no_telepon, nama_perusahaan) VALUES
('SP001', 'Hendra Wijaya', 'Kawasan Industri Bandung', '081122334455', 'CV Konveksi Bandung Jaya'),
('SP002', 'Dewi Lestari', 'Pasar Tanah Abang Blok A', '081377889900', 'PT Tekstil Nusantara');

-- Sample Karyawan
INSERT IGNORE INTO karyawan (id_karyawan, nama, alamat, no_telepon, jabatan, shift) VALUES
('KR001', 'Rian Pratama', 'Jl. Anggrek No. 10', '089912345678', 'Kasir', 'Pagi'),
('KR002', 'Lina Marlina', 'Jl. Dahlia No. 3', '089987654321', 'Kasir', 'Sore');
