package com.projectpbo.dao;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.model.PelangganMember;
import com.unri.pbo.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk Transaksi Penjualan dan Pembelian Toko Baju.
 * Menyimpan data objek Penjualan, Pembelian, Detail, dan RiwayatTransaksi ke database.
 * Menerapkan Database Transaction (commit/rollback) untuk integritas data.
 */
public class TransaksiDAO {

    /** NOTE: Menyimpan transaksi penjualan secara atomik (commit/rollback): insert header penjualan, detail_penjualan, kurangi stok produk, dan simpan audit log riwayat_transaksi. | Keyword: simpanPenjualan transaksi commit rollback stok detail audit dao */
    public boolean simpanPenjualan(Penjualan p, String idPelanggan, String kasir) {
        String sqlPenjualan = "INSERT INTO penjualan (id_penjualan, id_pelanggan, tanggal, total, status, kasir) "
                            + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_penjualan (id_detail, id_penjualan, id_produk, harga_jual, jumlah, subtotal) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE produk SET stok = stok - ? WHERE id_produk = ?";
        String sqlRiwayat = "INSERT INTO riwayat_transaksi (id_riwayat, id_transaksi, jenis_transaksi, aktivitas, "
                          + "detail_aktivitas, jumlah_lama, jumlah_baru, total_lama, total_baru, pengguna, alasan, waktu) "
                          + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai transaksi database

            // 1. Simpan header penjualan
            try (PreparedStatement ps = conn.prepareStatement(sqlPenjualan)) {
                ps.setString(1, p.getIdPenjualan());
                if (idPelanggan == null || idPelanggan.isBlank() || "PL-GUEST".equalsIgnoreCase(idPelanggan)) {
                    ps.setNull(2, Types.VARCHAR);
                } else {
                    ps.setString(2, idPelanggan);
                }
                ps.setDate(3, Date.valueOf(LocalDate.now()));
                ps.setBigDecimal(4, p.hitungTotal());
                ps.setString(5, "SELESAI");
                ps.setString(6, kasir);
                ps.executeUpdate();
            }

            // 2. Simpan setiap item detail penjualan & kurangi stok produk
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {

                for (DetailPenjualan detail : p.getDaftarDetail()) {
                    psDetail.setString(1, detail.getIdDetailPenjualan());
                    psDetail.setString(2, p.getIdPenjualan());
                    psDetail.setString(3, detail.getProduk().getIdProduk());
                    psDetail.setBigDecimal(4, detail.getHargaJual());
                    psDetail.setInt(5, detail.getJumlah());
                    psDetail.setBigDecimal(6, detail.getSubtotal());
                    psDetail.executeUpdate();

                    // Kurangi stok di database
                    psStok.setInt(1, detail.getJumlah());
                    psStok.setString(2, detail.getProduk().getIdProduk());
                    psStok.executeUpdate();
                }
            }

            // 3. Simpan riwayat transaksi (audit log)
            try (PreparedStatement psRiwayat = conn.prepareStatement(sqlRiwayat)) {
                for (RiwayatTransaksi r : p.getDaftarRiwayat()) {
                    String idRiw = r.getIdRiwayat();
                    if (idRiw != null && idRiw.length() > 64) idRiw = idRiw.substring(0, 64);
                    psRiwayat.setString(1, idRiw);
                    psRiwayat.setString(2, r.getIdTransaksi());
                    psRiwayat.setString(3, r.getJenisTransaksi());
                    psRiwayat.setString(4, r.getAktivitas());
                    psRiwayat.setString(5, r.getDetailAktivitas());
                    psRiwayat.setObject(6, r.getJumlahLama(), Types.INTEGER);
                    psRiwayat.setObject(7, r.getJumlahBaru(), Types.INTEGER);
                    psRiwayat.setBigDecimal(8, r.getTotalLama());
                    psRiwayat.setBigDecimal(9, r.getTotalBaru());
                    psRiwayat.setString(10, r.getPengguna());
                    psRiwayat.setString(11, r.getAlasan());
                    psRiwayat.setTimestamp(12, Timestamp.valueOf(r.getWaktu()));
                    psRiwayat.executeUpdate();
                }
            }

            conn.commit(); // Berhasil: commit perubahan
            return true;
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error simpanPenjualan: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // Gagal: rollback perubahan
                } catch (SQLException ex) {
                    System.err.println("[TransaksiDAO] Rollback gagal: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /** NOTE: Menyimpan transaksi pembelian/restock secara atomik (commit/rollback): insert header pembelian, detail_pembelian, tambah stok produk, dan simpan audit log. | Keyword: simpanPembelian restock transaksi commit rollback stok audit dao */
    public boolean simpanPembelian(Pembelian p, String idSupplier, String petugas) {
        String sqlPembelian = "INSERT INTO pembelian (id_pembelian, id_supplier, tanggal, total, status, petugas) "
                            + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_pembelian (id_detail, id_pembelian, id_produk, harga_beli, jumlah, subtotal) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE produk SET stok = stok + ? WHERE id_produk = ?";
        String sqlRiwayat = "INSERT INTO riwayat_transaksi (id_riwayat, id_transaksi, jenis_transaksi, aktivitas, "
                          + "detail_aktivitas, jumlah_lama, jumlah_baru, total_lama, total_baru, pengguna, alasan, waktu) "
                          + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Simpan header pembelian
            try (PreparedStatement ps = conn.prepareStatement(sqlPembelian)) {
                ps.setString(1, p.getIdPembelian());
                ps.setString(2, idSupplier);
                ps.setDate(3, Date.valueOf(LocalDate.now()));
                ps.setBigDecimal(4, p.hitungTotal());
                ps.setString(5, "SELESAI");
                ps.setString(6, petugas);
                ps.executeUpdate();
            }

            // 2. Simpan detail pembelian & tambah stok produk
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {

                for (DetailPembelian detail : p.getDaftarDetail()) {
                    psDetail.setString(1, detail.getIdDetailPembelian());
                    psDetail.setString(2, p.getIdPembelian());
                    psDetail.setString(3, detail.getProduk().getIdProduk());
                    psDetail.setBigDecimal(4, detail.getHargaBeli());
                    psDetail.setInt(5, detail.getJumlah());
                    psDetail.setBigDecimal(6, detail.getSubtotal());
                    psDetail.executeUpdate();

                    // Tambah stok di database
                    psStok.setInt(1, detail.getJumlah());
                    psStok.setString(2, detail.getProduk().getIdProduk());
                    psStok.executeUpdate();
                }
            }

            // 3. Simpan riwayat transaksi
            try (PreparedStatement psRiwayat = conn.prepareStatement(sqlRiwayat)) {
                for (RiwayatTransaksi r : p.getDaftarRiwayat()) {
                    String idRiw = r.getIdRiwayat();
                    if (idRiw != null && idRiw.length() > 64) idRiw = idRiw.substring(0, 64);
                    psRiwayat.setString(1, idRiw);
                    psRiwayat.setString(2, r.getIdTransaksi());
                    psRiwayat.setString(3, r.getJenisTransaksi());
                    psRiwayat.setString(4, r.getAktivitas());
                    psRiwayat.setString(5, r.getDetailAktivitas());
                    psRiwayat.setObject(6, r.getJumlahLama(), Types.INTEGER);
                    psRiwayat.setObject(7, r.getJumlahBaru(), Types.INTEGER);
                    psRiwayat.setBigDecimal(8, r.getTotalLama());
                    psRiwayat.setBigDecimal(9, r.getTotalBaru());
                    psRiwayat.setString(10, r.getPengguna());
                    psRiwayat.setString(11, r.getAlasan());
                    psRiwayat.setTimestamp(12, Timestamp.valueOf(r.getWaktu()));
                    psRiwayat.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error simpanPembelian: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("[TransaksiDAO] Rollback gagal: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /** NOTE: Mengambil data penjualan (JOIN pelanggan) dan mencetak tabel laporan riwayat penjualan ke konsol untuk mode CLI. | Keyword: cetakLaporanPenjualan laporan penjualan cli konsol dao */
    public void cetakLaporanPenjualan() {
        String sql = """
            SELECT p.id_penjualan, p.tanggal, pel.nama AS nama_pelanggan, p.total, p.status, p.kasir
            FROM penjualan p
            LEFT JOIN pelanggan pel ON p.id_pelanggan = pel.id_pelanggan
            ORDER BY p.tanggal DESC, p.id_penjualan DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n==========================================================================");
            System.out.println("                         LAPORAN RIWAYAT PENJUALAN                        ");
            System.out.println("==========================================================================");
            System.out.printf("%-12s | %-12s | %-20s | %-14s | %-10s | %-10s\n",
                    "ID Penjualan", "Tanggal", "Pelanggan", "Total (Rp)", "Status", "Kasir");
            System.out.println("--------------------------------------------------------------------------");

            boolean ada = false;
            while (rs.next()) {
                ada = true;
                System.out.printf("%-12s | %-12s | %-20s | %-14s | %-10s | %-10s\n",
                        rs.getString("id_penjualan"),
                        rs.getString("tanggal"),
                        rs.getString("nama_pelanggan") != null ? rs.getString("nama_pelanggan") : "Umum",
                        String.format("%,.0f", rs.getBigDecimal("total")),
                        rs.getString("status"),
                        rs.getString("kasir"));
            }
            if (!ada) {
                System.out.println("Belum ada riwayat penjualan.");
            }
            System.out.println("==========================================================================\n");
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error cetakLaporanPenjualan: " + e.getMessage());
        }
    }

    /** NOTE: Mengambil data pembelian/restock (JOIN supplier) dan mencetak tabel laporan riwayat pembelian ke konsol untuk mode CLI. | Keyword: cetakLaporanPembelian laporan restock pembelian cli konsol dao */
    public void cetakLaporanPembelian() {
        String sql = """
            SELECT p.id_pembelian, p.tanggal, s.nama_perusahaan, p.total, p.status, p.petugas
            FROM pembelian p
            LEFT JOIN supplier s ON p.id_supplier = s.id_supplier
            ORDER BY p.tanggal DESC, p.id_pembelian DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n==========================================================================");
            System.out.println("                         LAPORAN RIWAYAT PEMBELIAN                        ");
            System.out.println("==========================================================================");
            System.out.printf("%-12s | %-12s | %-24s | %-14s | %-10s | %-10s\n",
                    "ID Pembelian", "Tanggal", "Supplier", "Total (Rp)", "Status", "Petugas");
            System.out.println("--------------------------------------------------------------------------");

            boolean ada = false;
            while (rs.next()) {
                ada = true;
                System.out.printf("%-12s | %-12s | %-24s | %-14s | %-10s | %-10s\n",
                        rs.getString("id_pembelian"),
                        rs.getString("tanggal"),
                        rs.getString("nama_perusahaan") != null ? rs.getString("nama_perusahaan") : "-",
                        String.format("%,.0f", rs.getBigDecimal("total")),
                        rs.getString("status"),
                        rs.getString("petugas"));
            }
            if (!ada) {
                System.out.println("Belum ada riwayat pembelian.");
            }
            System.out.println("==========================================================================\n");
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error cetakLaporanPembelian: " + e.getMessage());
        }
    }

    /** NOTE: Mengambil 50 log aktivitas terbaru dari tabel riwayat_transaksi dan mencetak tabel audit trail ke konsol untuk mode CLI. | Keyword: cetakSemuaAuditLog audit log riwayat cli konsol dao */
    public void cetakSemuaAuditLog() {
        String sql = "SELECT * FROM riwayat_transaksi ORDER BY waktu DESC LIMIT 50";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n=================================================================================================");
            System.out.println("                               AUDIT LOG / RIWAYAT AKTIVITAS TRANSAKSI                           ");
            System.out.println("=================================================================================================");
            System.out.printf("%-10s | %-12s | %-10s | %-15s | %-25s | %-10s | %-18s\n",
                    "ID Log", "Transaksi", "Jenis", "Aktivitas", "Detail", "User", "Waktu");
            System.out.println("-------------------------------------------------------------------------------------------------");

            boolean ada = false;
            while (rs.next()) {
                ada = true;
                System.out.printf("%-10s | %-12s | %-10s | %-15s | %-25s | %-10s | %-18s\n",
                        rs.getString("id_riwayat"),
                        rs.getString("id_transaksi"),
                        rs.getString("jenis_transaksi"),
                        rs.getString("aktivitas"),
                        rs.getString("detail_aktivitas"),
                        rs.getString("pengguna"),
                        rs.getString("waktu"));
            }
            if (!ada) {
                System.out.println("Belum ada audit log.");
            }
            System.out.println("=================================================================================================\n");
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error cetakSemuaAuditLog: " + e.getMessage());
        }
    }

    // Record untuk data tabel GUI
    public record LaporanPenjualanItem(String idPenjualan, String tanggal, String pelanggan, BigDecimal total, String status, String kasir) {}
    public record LaporanPembelianItem(String idPembelian, String tanggal, String supplier, BigDecimal total, String status, String petugas) {}
    public record AuditLogItem(String idRiwayat, String idTransaksi, String jenis, String aktivitas, String detail, String user, String waktu) {}

    /** NOTE: Mengambil daftar riwayat penjualan beserta nama pelanggan untuk ditampilkan pada tabel laporan GUI. | Keyword: getDaftarPenjualan laporan penjualan list gui dao */
    public List<LaporanPenjualanItem> getDaftarPenjualan() {
        List<LaporanPenjualanItem> list = new ArrayList<>();
        String sql = """
            SELECT p.id_penjualan, p.tanggal, pel.nama AS nama_pelanggan, p.total, p.status, p.kasir
            FROM penjualan p
            LEFT JOIN pelanggan pel ON p.id_pelanggan = pel.id_pelanggan
            ORDER BY p.tanggal DESC, p.id_penjualan DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LaporanPenjualanItem(
                    rs.getString("id_penjualan"),
                    rs.getString("tanggal"),
                    rs.getString("nama_pelanggan") != null ? rs.getString("nama_pelanggan") : "Umum",
                    rs.getBigDecimal("total"),
                    rs.getString("status"),
                    rs.getString("kasir")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error getDaftarPenjualan: " + e.getMessage());
        }
        return list;
    }

    /** NOTE: Mengambil daftar riwayat pembelian/restock beserta nama perusahaan supplier untuk ditampilkan pada tabel laporan GUI. | Keyword: getDaftarPembelian laporan restock pembelian list gui dao */
    public List<LaporanPembelianItem> getDaftarPembelian() {
        List<LaporanPembelianItem> list = new ArrayList<>();
        String sql = """
            SELECT p.id_pembelian, p.tanggal, s.nama_perusahaan, p.total, p.status, p.petugas
            FROM pembelian p
            LEFT JOIN supplier s ON p.id_supplier = s.id_supplier
            ORDER BY p.tanggal DESC, p.id_pembelian DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LaporanPembelianItem(
                    rs.getString("id_pembelian"),
                    rs.getString("tanggal"),
                    rs.getString("nama_perusahaan") != null ? rs.getString("nama_perusahaan") : "-",
                    rs.getBigDecimal("total"),
                    rs.getString("status"),
                    rs.getString("petugas")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error getDaftarPembelian: " + e.getMessage());
        }
        return list;
    }

    /** NOTE: Mengambil maksimal 100 catatan audit trail terbaru dari riwayat_transaksi untuk ditampilkan pada tabel audit GUI. | Keyword: getDaftarAuditLog audit trail log list gui dao */
    public List<AuditLogItem> getDaftarAuditLog() {
        List<AuditLogItem> list = new ArrayList<>();
        String sql = "SELECT * FROM riwayat_transaksi ORDER BY waktu DESC LIMIT 100";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AuditLogItem(
                    rs.getString("id_riwayat"),
                    rs.getString("id_transaksi"),
                    rs.getString("jenis_transaksi"),
                    rs.getString("aktivitas"),
                    rs.getString("detail_aktivitas"),
                    rs.getString("pengguna"),
                    rs.getString("waktu")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO] Error getDaftarAuditLog: " + e.getMessage());
        }
        return list;
    }
}
