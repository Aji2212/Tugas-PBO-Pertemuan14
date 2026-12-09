package minimarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Scanner;

public class MainMinimarket {

    private static String rupiah(double nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(new Locale("id", "ID"));
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0.##", simbol);
        return "Rp " + format.format(nilai);
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Connection conn = KoneksiDB.getConnection();

        if (conn == null) {
            System.out.println("Program dihentikan karena database belum terhubung.");
            input.close();
            return;
        }

        try {
            conn.setAutoCommit(false);

            System.out.println("=== INPUT DATA BARANG ===");
            System.out.print("ID Barang       : ");
            String id = input.nextLine().trim();

            System.out.print("Nama Barang     : ");
            String nama = input.nextLine().trim();

            System.out.print("Harga           : ");
            double harga = input.nextDouble();

            System.out.print("Stok            : ");
            int stok = input.nextInt();

            if (id.length() == 0 || nama.length() == 0 || harga < 0 || stok < 0) {
                throw new IllegalArgumentException("Data barang tidak valid.");
            }

            Barang barang = new Barang(id, nama, harga, stok);

            String sqlBarang = "INSERT INTO barang "
                    + "(id_barang, nama_barang, harga, stok) VALUES (?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE nama_barang=VALUES(nama_barang), "
                    + "harga=VALUES(harga), stok=VALUES(stok)";
            PreparedStatement psBarang = conn.prepareStatement(sqlBarang);
            psBarang.setString(1, barang.getIdBarang());
            psBarang.setString(2, barang.getNamaBarang());
            psBarang.setDouble(3, barang.getHarga());
            psBarang.setInt(4, barang.getStok());
            psBarang.executeUpdate();

            System.out.println("Data berhasil disimpan!");

            input.nextLine();
            System.out.println("\n=== TRANSAKSI PENJUALAN ===");
            System.out.print("Kode Member (kosong jika non-member): ");
            String member = input.nextLine().trim();

            System.out.print("Pilih Paket Bundling? (Y/T): ");
            String bundling = input.nextLine().trim();

            double total;
            String namaItem = barang.getNamaBarang();

            if (bundling.equalsIgnoreCase("Y")) {
                System.out.println("Pilihan Paket:");
                System.out.println("1. Hemat Sehat (Aqua + Roti) - Rp 8.000");
                System.out.print("Pilih Paket: ");
                int pilihan = input.nextInt();

                if (pilihan != 1) {
                    System.out.println("Pilihan paket tidak tersedia.");
                    conn.rollback();
                    return;
                }
                total = 8000.0;
                namaItem = "Paket Hemat Sehat";
            } else {
                total = barang.getHarga();
            }

            double diskon = member.length() > 0 ? total * 0.10 : 0.0;
            double totalBayar = total - diskon;

            Transaksi transaksi;
            if (member.length() > 0) {
                transaksi = new PenjualanMember();
            } else {
                transaksi = new PenjualanReguler();
            }
            transaksi.prosesTransaksi();

            System.out.println("Total Belanja : " + rupiah(total));
            System.out.println("Diskon Member : " + rupiah(diskon));
            System.out.println("Total Bayar   : " + rupiah(totalBayar));
            System.out.println("Metode Bayar  : Tunai");

            String kode = "TRS" + (System.currentTimeMillis() % 10000000L);

            String sqlTransaksi = "INSERT INTO transaksi "
                    + "(kode_transaksi, total, diskon, total_bayar, "
                    + "metode_pembayaran, status_member) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psTransaksi = conn.prepareStatement(
                    sqlTransaksi, Statement.RETURN_GENERATED_KEYS);
            psTransaksi.setString(1, kode);
            psTransaksi.setDouble(2, total);
            psTransaksi.setDouble(3, diskon);
            psTransaksi.setDouble(4, totalBayar);
            psTransaksi.setString(5, "Tunai");
            psTransaksi.setString(6, member.length() > 0 ? "MEMBER" : "NON-MEMBER");
            psTransaksi.executeUpdate();

            int idTransaksi = 0;
            ResultSet generatedKeys = psTransaksi.getGeneratedKeys();
            if (generatedKeys.next()) {
                idTransaksi = generatedKeys.getInt(1);
            } else {
                throw new SQLException("ID transaksi tidak berhasil dibuat.");
            }

            // Satu baris detail dicatat untuk item yang dimasukkan.
            // Untuk paket bundling, pengembangan lanjutan dapat mencatat
            // Aqua dan Roti sebagai dua detail barang terpisah.
            String sqlDetail = "INSERT INTO detail_transaksi "
                    + "(id_transaksi, id_barang, jumlah, harga, subtotal) "
                    + "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            psDetail.setInt(1, idTransaksi);
            psDetail.setString(2, barang.getIdBarang());
            psDetail.setInt(3, 1);
            psDetail.setDouble(4, total);
            psDetail.setDouble(5, total);
            psDetail.executeUpdate();

            // Stok barang yang diinput dikurangi satu untuk transaksi ini.
            barang.kurangiStok(1);
            String sqlStok = "UPDATE barang SET stok = ? WHERE id_barang = ?";
            PreparedStatement psStok = conn.prepareStatement(sqlStok);
            psStok.setInt(1, barang.getStok());
            psStok.setString(2, barang.getIdBarang());
            psStok.executeUpdate();

            conn.commit();

            System.out.println("\n=== STRUK TRANSAKSI ===");
            System.out.println("No. Transaksi : " + kode);
            System.out.println("Tanggal       : "
                    + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            System.out.println("Item          : " + namaItem + " x 1");
            System.out.println("Total         : " + rupiah(total));
            System.out.println("Diskon        : " + rupiah(diskon));
            System.out.println("Bayar         : " + rupiah(totalBayar));
            System.out.println("Terima Kasih!");

        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackError) {
                System.out.println("Rollback gagal: " + rollbackError.getMessage());
            }
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                System.out.println("Gagal menutup koneksi: " + e.getMessage());
            }
            input.close();
        }
    }
}
