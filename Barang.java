package minimarket;

public class Barang {
    private String idBarang;
    private String namaBarang;
    private double harga;
    private int stok;

    // Constructor, getter, setter

    public void kurangiStok(int jumlah) {
        if (stok >= jumlah) {
            stok -= jumlah;
        } else {
            throw new IllegalArgumentException(
                "Stok tidak mencukupi!");
        }
    }
}
