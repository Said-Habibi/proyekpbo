package com.projectpbo.dao;

import com.projectpbo.database.DatabaseConnection;
import com.projectpbo.model.Pakaian;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk entitas Produk / Pakaian.
 * Memisahkan operasi database (CRUD) dari logika bisnis dan UI.
 */
public class ProdukDAO {

    /** NOTE: Mengambil seluruh daftar produk pakaian dari tabel produk diurutkan berdasarkan id_produk ASC. | Keyword: getAllProduk select read list produk pakaian dao */
    public List<Pakaian> getAllProduk() {
        List<Pakaian> list = new ArrayList<>();
        String sql = "SELECT * FROM produk ORDER BY id_produk ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pakaian p = new Pakaian(
                        rs.getString("id_produk"),
                        rs.getString("nama_produk"),
                        rs.getBigDecimal("harga_beli"),
                        rs.getBigDecimal("harga_jual"),
                        rs.getInt("stok"),
                        rs.getString("ukuran"),
                        rs.getString("warna"),
                        rs.getString("kategori"),
                        rs.getString("bahan")
                );
                list.add(p);
            }
        } catch (SQLException e) {
            System.err.println("[ProdukDAO] Error getAllProduk: " + e.getMessage());
        }
        return list;
    }

    /** NOTE: Mencari satu data produk pakaian berdasarkan id_produk menggunakan PreparedStatement; mengembalikan null jika tidak ditemukan. | Keyword: getProdukById cari produk id dao */
    public Pakaian getProdukById(String idProduk) {
        String sql = "SELECT * FROM produk WHERE id_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pakaian(
                            rs.getString("id_produk"),
                            rs.getString("nama_produk"),
                            rs.getBigDecimal("harga_beli"),
                            rs.getBigDecimal("harga_jual"),
                            rs.getInt("stok"),
                            rs.getString("ukuran"),
                            rs.getString("warna"),
                            rs.getString("kategori"),
                            rs.getString("bahan")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[ProdukDAO] Error getProdukById: " + e.getMessage());
        }
        return null;
    }

    /** NOTE: Menyimpan data produk pakaian baru ke tabel produk (INSERT); mengembalikan true jika baris berhasil ditambahkan. | Keyword: insertProduk tambah create produk pakaian dao */
    public boolean insertProduk(Pakaian p) {
        String sql = "INSERT INTO produk (id_produk, nama_produk, harga_beli, harga_jual, stok, ukuran, warna, kategori, bahan) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getIdProduk());
            ps.setString(2, p.getNamaProduk());
            ps.setBigDecimal(3, p.getHargaBeli());
            ps.setBigDecimal(4, p.getHargaJual());
            ps.setInt(5, p.getStok());
            ps.setString(6, p.getUkuran());
            ps.setString(7, p.getWarna());
            ps.setString(8, p.getKategori());
            ps.setString(9, p.getBahan());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ProdukDAO] Error insertProduk: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Memperbarui seluruh kolom data produk pakaian yang sudah ada berdasarkan id_produk (UPDATE). | Keyword: updateProduk ubah edit produk pakaian dao */
    public boolean updateProduk(Pakaian p) {
        String sql = "UPDATE produk SET nama_produk = ?, harga_beli = ?, harga_jual = ?, stok = ?, "
                   + "ukuran = ?, warna = ?, kategori = ?, bahan = ? WHERE id_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNamaProduk());
            ps.setBigDecimal(2, p.getHargaBeli());
            ps.setBigDecimal(3, p.getHargaJual());
            ps.setInt(4, p.getStok());
            ps.setString(5, p.getUkuran());
            ps.setString(6, p.getWarna());
            ps.setString(7, p.getKategori());
            ps.setString(8, p.getBahan());
            ps.setString(9, p.getIdProduk());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ProdukDAO] Error updateProduk: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Memperbarui hanya kolom stok pada produk tertentu berdasarkan id_produk. | Keyword: updateStok stok produk dao */
    public boolean updateStok(String idProduk, int stokBaru) {
        String sql = "UPDATE produk SET stok = ? WHERE id_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, stokBaru);
            ps.setString(2, idProduk);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ProdukDAO] Error updateStok: " + e.getMessage());
            return false;
        }
    }

    /** NOTE: Menghapus data produk pakaian dari tabel produk berdasarkan id_produk (DELETE). | Keyword: deleteProduk hapus produk pakaian dao */
    public boolean deleteProduk(String idProduk) {
        String sql = "DELETE FROM produk WHERE id_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idProduk);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ProdukDAO] Error deleteProduk: " + e.getMessage());
            return false;
        }
    }
}
