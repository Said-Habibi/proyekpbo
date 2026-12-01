package com.projectpbo.dao;

import com.projectpbo.database.DatabaseConnection;
import com.unri.pbo.Supplier;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk entitas Supplier konveksi/distributor baju.
 */
public class SupplierDAO {

    /** NOTE: Mengambil seluruh daftar supplier konveksi dari tabel supplier diurutkan berdasarkan id_supplier ASC. | Keyword: getAllSupplier select read list supplier konveksi dao */
    public List<Supplier> getAllSupplier() {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT * FROM supplier ORDER BY id_supplier ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Supplier s = new Supplier(
                        rs.getString("id_supplier"),
                        rs.getString("nama"),
                        rs.getString("alamat"),
                        rs.getString("no_telepon"),
                        rs.getString("nama_perusahaan")
                );
                list.add(s);
            }
        } catch (SQLException e) {
            System.err.println("[SupplierDAO] Error getAllSupplier: " + e.getMessage());
        }
        return list;
    }

    /** NOTE: Mencari satu data supplier berdasarkan id_supplier; mengembalikan null jika tidak ditemukan. | Keyword: getSupplierById cari supplier id dao */
    public Supplier getSupplierById(String idSupplier) {
        String sql = "SELECT * FROM supplier WHERE id_supplier = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idSupplier);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Supplier(
                            rs.getString("id_supplier"),
                            rs.getString("nama"),
                            rs.getString("alamat"),
                            rs.getString("no_telepon"),
                            rs.getString("nama_perusahaan")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[SupplierDAO] Error getSupplierById: " + e.getMessage());
        }
        return null;
    }

    /** NOTE: Menyimpan data supplier konveksi baru ke tabel supplier (INSERT). | Keyword: insertSupplier tambah create supplier dao */
    public boolean insertSupplier(Supplier s) {
        String sql = "INSERT INTO supplier (id_supplier, nama, alamat, no_telepon, nama_perusahaan) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getId());
            ps.setString(2, s.getNama());
            ps.setString(3, s.getAlamat());
            ps.setString(4, s.getNoTelepon());
            ps.setString(5, s.getNamaPerusahaan());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SupplierDAO] Error insertSupplier: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Memperbarui data kontak, alamat, telepon, dan nama perusahaan supplier berdasarkan id_supplier (UPDATE). | Keyword: updateSupplier ubah edit supplier dao */
    public boolean updateSupplier(Supplier s) {
        String sql = "UPDATE supplier SET nama = ?, alamat = ?, no_telepon = ?, nama_perusahaan = ? "
                   + "WHERE id_supplier = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getNama());
            ps.setString(2, s.getAlamat());
            ps.setString(3, s.getNoTelepon());
            ps.setString(4, s.getNamaPerusahaan());
            ps.setString(5, s.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SupplierDAO] Error updateSupplier: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Menghapus data supplier dari tabel supplier berdasarkan id_supplier (DELETE). | Keyword: deleteSupplier hapus supplier dao */
    public boolean deleteSupplier(String idSupplier) {
        String sql = "DELETE FROM supplier WHERE id_supplier = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idSupplier);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SupplierDAO] Error deleteSupplier: " + e.getMessage());
            return false;
        }
    }
}
