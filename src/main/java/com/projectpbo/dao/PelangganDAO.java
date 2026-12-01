package com.projectpbo.dao;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.model.PelangganMember;
import com.unri.pbo.Pelanggan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk entitas Pelanggan dan PelangganMember.
 * Menangani operasi database pelanggan Toko Baju.
 */
public class PelangganDAO {

    /** NOTE: Mengambil seluruh daftar pelanggan dari DB; otomatis memetakan baris "Member" menjadi objek PelangganMember dan selainnya menjadi Pelanggan reguler (polymorphism). | Keyword: getAllPelanggan select read list member reguler dao */
    public List<Pelanggan> getAllPelanggan() {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan ORDER BY id_pelanggan ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String jenis = rs.getString("jenis_pelanggan");
                if ("Member".equalsIgnoreCase(jenis)) {
                    PelangganMember member = new PelangganMember(
                            rs.getString("id_pelanggan"),
                            rs.getString("nama"),
                            rs.getString("alamat"),
                            rs.getString("no_telepon"),
                            rs.getInt("poin"),
                            rs.getDouble("diskon_persen")
                    );
                    list.add(member);
                } else {
                    Pelanggan reguler = new Pelanggan(
                            rs.getString("id_pelanggan"),
                            rs.getString("nama"),
                            rs.getString("alamat"),
                            rs.getString("no_telepon"),
                            jenis
                    );
                    list.add(reguler);
                }
            }
        } catch (SQLException e) {
            System.err.println("[PelangganDAO] Error getAllPelanggan: " + e.getMessage());
        }
        return list;
    }

    /** NOTE: Mencari satu data pelanggan berdasarkan id_pelanggan dan mengembalikannya sebagai PelangganMember atau Pelanggan biasa. | Keyword: getPelangganById cari pelanggan id member dao */
    public Pelanggan getPelangganById(String idPelanggan) {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String jenis = rs.getString("jenis_pelanggan");
                    if ("Member".equalsIgnoreCase(jenis)) {
                        return new PelangganMember(
                                rs.getString("id_pelanggan"),
                                rs.getString("nama"),
                                rs.getString("alamat"),
                                rs.getString("no_telepon"),
                                rs.getInt("poin"),
                                rs.getDouble("diskon_persen")
                        );
                    } else {
                        return new Pelanggan(
                                rs.getString("id_pelanggan"),
                                rs.getString("nama"),
                                rs.getString("alamat"),
                                rs.getString("no_telepon"),
                                jenis
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[PelangganDAO] Error getPelangganById: " + e.getMessage());
        }
        return null;
    }

    /** NOTE: Menambahkan pelanggan baru ke tabel pelanggan; jika objek bertipe PelangganMember maka ikut menyimpan poin dan diskon_persen. | Keyword: insertPelanggan tambah create pelanggan member dao */
    public boolean insertPelanggan(Pelanggan p) {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama, alamat, no_telepon, jenis_pelanggan, poin, diskon_persen) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getId());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getNoTelepon());
            ps.setString(5, p.getJenisPelanggan());

            if (p instanceof PelangganMember pm) {
                ps.setInt(6, pm.getPoin());
                ps.setDouble(7, pm.getDiskonPersen());
            } else {
                ps.setInt(6, 0);
                ps.setDouble(7, 0.0);
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PelangganDAO] Error insertPelanggan: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Memperbarui data pelanggan di database termasuk poin dan diskon bila bertipe PelangganMember. | Keyword: updatePelanggan ubah edit pelanggan member dao */
    public boolean updatePelanggan(Pelanggan p) {
        String sql = "UPDATE pelanggan SET nama = ?, alamat = ?, no_telepon = ?, jenis_pelanggan = ?, poin = ?, diskon_persen = ? "
                   + "WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getNoTelepon());
            ps.setString(4, p.getJenisPelanggan());

            if (p instanceof PelangganMember pm) {
                ps.setInt(5, pm.getPoin());
                ps.setDouble(6, pm.getDiskonPersen());
            } else {
                ps.setInt(5, 0);
                ps.setDouble(6, 0.0);
            }
            ps.setString(7, p.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PelangganDAO] Error updatePelanggan: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Memperbarui jumlah poin loyalitas pelanggan di database setelah transaksi penjualan member. | Keyword: updatePoin poin loyalitas member dao */
    public boolean updatePoin(String idPelanggan, int poinBaru) {
        String sql = "UPDATE pelanggan SET poin = ? WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, poinBaru);
            ps.setString(2, idPelanggan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PelangganDAO] Error updatePoin: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Menghapus data pelanggan dari tabel pelanggan berdasarkan id_pelanggan. | Keyword: deletePelanggan hapus pelanggan dao */
    public boolean deletePelanggan(String idPelanggan) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPelanggan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PelangganDAO] Error deletePelanggan: " + e.getMessage());
            return false;
        }
    }
}
