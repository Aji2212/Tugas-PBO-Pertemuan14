package minimarket;

public class PenjualanMember implements Transaksi {
    @Override
    public void prosesTransaksi() {
        System.out.println("\n=== PENJUALAN MEMBER ===");
        System.out.println("Proses penjualan dengan diskon.");
    }
}
