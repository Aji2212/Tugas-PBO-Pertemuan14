package minimarket;

public class PenjualanReguler implements Transaksi {
    @Override
    public void prosesTransaksi() {
        System.out.println("\n=== PENJUALAN REGULER ===");
        System.out.println("Proses penjualan biasa.");
    }
}
