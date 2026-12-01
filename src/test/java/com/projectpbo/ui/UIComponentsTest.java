package com.projectpbo.ui;

import com.projectpbo.service.TokoBajuService;
import java.math.BigDecimal;

/**
 * Uji Komponen dan Format UI Toko Baju.
 */
public class UIComponentsTest {
    /** NOTE: Pengujian komponen UI & logika kasir (format Rupiah, DAO, generator ID, parser nominal uang, dan tombol/akumulasi keranjang PenjualanPanel). | Keyword: main test verifikasi komponen ui penjualanPanel */
    public static void main(String[] args) {
        System.out.println("Memulai verifikasi komponen UI...");

        // 1. Uji Utilitas UI
        String rupiah = UIUtils.formatRupiah(new BigDecimal("125000"));
        assert rupiah.contains("125") : "Format rupiah salah!";
        System.out.println("Format rupiah: " + rupiah + " [OK]");

        // 2. Uji Instansiasi Service
        TokoBajuService service = new TokoBajuService();
        assert service.getProdukDAO() != null : "ProdukDAO null!";
        System.out.println("Inisialisasi Service & DAO [OK]");

        // 3. Uji ID Transaksi Generator
        String idPj = TokoBajuService.generateIdTransaksi("PJ");
        assert idPj.startsWith("PJ-") : "Format ID transaksi salah: " + idPj;
        System.out.println("Generator ID Transaksi: " + idPj + " [OK]");

        // 4. Uji Parse Nominal Uang Kasir
        BigDecimal u1 = PenjualanPanel.parseUang("150.000");
        assert u1.compareTo(new BigDecimal("150000")) == 0 : "Parse 150.000 gagal: " + u1;
        BigDecimal u2 = PenjualanPanel.parseUang("Rp 250,000.00");
        assert u2.compareTo(new BigDecimal("250000")) == 0 : "Parse Rp 250,000.00 gagal: " + u2;
        System.out.println("Parser Nominal Kasir [OK]");

        // 5. Uji Tombol Tambah Pesanan di Kasir POS (PenjualanPanel)
        PenjualanPanel penjualanPanel = new PenjualanPanel(null, service);
        assert penjualanPanel.getCmbProduk() != null : "ComboBox Produk null!";
        assert penjualanPanel.getSpnJumlah() != null : "Spinner Jumlah null!";
        assert penjualanPanel.getKeranjang() != null : "Keranjang null!";

        if (penjualanPanel.getCmbProduk().getItemCount() > 0) {
            int awalKeranjang = penjualanPanel.getKeranjang().size();
            penjualanPanel.getSpnJumlah().setValue(2);
            penjualanPanel.tambahKeKeranjang();

            assert penjualanPanel.getKeranjang().size() == awalKeranjang + 1 : "Pesanan gagal masuk ke keranjang!";
            assert (int) penjualanPanel.getSpnJumlah().getValue() == 1 : "Spinner jumlah tidak ter-reset ke 1 setelah tambah pesanan!";
            assert penjualanPanel.getKeranjang().get(0).jumlah() == 2 : "Jumlah item pesanan salah!";
            assert penjualanPanel.getTableModel().getRowCount() == awalKeranjang + 1 : "Tabel keranjang tidak terupdate!";

            // Uji tambah pesanan produk yang sama (akumulasi jumlah)
            penjualanPanel.getSpnJumlah().setValue(1);
            penjualanPanel.tambahKeKeranjang();
            assert penjualanPanel.getKeranjang().size() == awalKeranjang + 1 : "Harusnya bertambah jumlahnya, bukan nambah baris baru!";
            assert penjualanPanel.getKeranjang().get(0).jumlah() == 3 : "Akumulasi jumlah pesanan gagal!";
            System.out.println("Tombol & Logika Tambah Pesanan Kasir POS [OK]");
        } else {
            System.out.println("Produk kosong di database (Skip uji klik tambah pesanan)");
        }

        System.out.println("Semua pengujian fungsionalitas UI berhasil lolos!");
    }
}
