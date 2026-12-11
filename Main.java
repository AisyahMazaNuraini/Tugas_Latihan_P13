package minimarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        Connection conn = KoneksiDB.getConnection();

        if (conn == null) {
            System.out.println("Koneksi database gagal!");
            return;
        }

        try {

            DecimalFormat format = new DecimalFormat(
                "#,###",
                new DecimalFormatSymbols(new Locale("id", "ID"))
            );

            System.out.println("=== INPUT DATA BARANG ===");

            System.out.print("ID Barang   : ");
            String idBarang = input.nextLine();

            System.out.print("Nama Barang : ");
            String namaBarang = input.nextLine();

            System.out.print("Harga       : ");
            double harga = input.nextDouble();

            System.out.print("Stok        : ");
            int stok = input.nextInt();
            input.nextLine();

            String sqlBarang = "INSERT INTO barang "
                    + "(id_barang, nama_barang, harga, stok) "
                    + "VALUES (?, ?, ?, ?)";

            PreparedStatement psBarang =
                    conn.prepareStatement(sqlBarang);

            psBarang.setString(1, idBarang);
            psBarang.setString(2, namaBarang);
            psBarang.setDouble(3, harga);
            psBarang.setInt(4, stok);

            psBarang.executeUpdate();

            System.out.println("Data barang berhasil disimpan!");

            System.out.println();
            System.out.println("=== TRANSAKSI PENJUALAN ===");

            System.out.print("Kode Member (kosong jika non-member): ");
            String kodeMember = input.nextLine();

            boolean member = !kodeMember.isEmpty();

            System.out.print("Pilih Paket Bundling? (Y/T): ");
            String pilihan = input.nextLine();

            double total;
            int jumlahBarang = 1;

            if (pilihan.equalsIgnoreCase("Y")) {

                System.out.println(
                    "Pilih Paket: 1. Hemat Sehat "
                    + "(Aqua + Roti) - Rp 8.000"
                );

                total = 8000;

            } else {

                System.out.print("Jumlah Barang: ");
                jumlahBarang = input.nextInt();
                input.nextLine();

                if (jumlahBarang > stok || jumlahBarang <= 0) {
                    System.out.println("Stok tidak mencukupi!");
                    return;
                }

                total = harga * jumlahBarang;

                String sqlStok = "UPDATE barang "
                        + "SET stok = stok - ? "
                        + "WHERE id_barang = ?";

                PreparedStatement psStok =
                        conn.prepareStatement(sqlStok);

                psStok.setInt(1, jumlahBarang);
                psStok.setString(2, idBarang);

                psStok.executeUpdate();
            }

            double diskon = 0;

            if (member) {
                diskon = total * 0.10;
            }

            double totalBayar = total - diskon;

            System.out.println("Total Belanja : Rp "
                    + format.format(total));

            System.out.println("Diskon Member : Rp "
                    + format.format(diskon));

            System.out.println("Total Bayar   : Rp "
                    + format.format(totalBayar));

            System.out.print("Metode Bayar  : ");
            String metode = input.nextLine();

            String kodeTransaksi = "TRS001";

            String sqlTransaksi = "INSERT INTO transaksi "
                    + "(kode_transaksi, total, diskon, "
                    + "total_bayar, metode_pembayaran, status_member) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement psTransaksi =
                    conn.prepareStatement(sqlTransaksi);

            psTransaksi.setString(1, kodeTransaksi);
            psTransaksi.setDouble(2, total);
            psTransaksi.setDouble(3, diskon);
            psTransaksi.setDouble(4, totalBayar);
            psTransaksi.setString(5, metode);

            psTransaksi.setString(6,
                    member ? "Member" : "Non-member");

            psTransaksi.executeUpdate();

            String sqlId = "SELECT id_transaksi FROM transaksi "
                    + "WHERE kode_transaksi = ?";

            PreparedStatement psId =
                    conn.prepareStatement(sqlId);

            psId.setString(1, kodeTransaksi);

            ResultSet rs = psId.executeQuery();

            int idTransaksi = 0;

            if (rs.next()) {
                idTransaksi = rs.getInt("id_transaksi");
            }

            String sqlDetail = "INSERT INTO detail_transaksi "
                    + "(id_transaksi, id_barang, jumlah, harga, subtotal) "
                    + "VALUES (?, ?, ?, ?, ?)";

            PreparedStatement psDetail =
                    conn.prepareStatement(sqlDetail);

            psDetail.setInt(1, idTransaksi);
            psDetail.setString(2, idBarang);
            psDetail.setInt(3, jumlahBarang);

            psDetail.setDouble(4,
                    pilihan.equalsIgnoreCase("Y") ? total : harga);

            psDetail.setDouble(5, total);

            psDetail.executeUpdate();

            DateTimeFormatter dtf =
                    DateTimeFormatter.ofPattern(
                        "dd-MM-yyyy HH:mm:ss"
                    );

            String tanggal =
                    LocalDateTime.now().format(dtf);

            System.out.println();
            System.out.println("=== STRUK TRANSAKSI ===");

            System.out.println("No. Transaksi : " + kodeTransaksi);
            System.out.println("Tanggal       : " + tanggal);

            System.out.println("Item          : "
                    + namaBarang + " x " + jumlahBarang);

            System.out.println("Total         : Rp "
                    + format.format(total));

            System.out.println("Diskon        : Rp "
                    + format.format(diskon));

            System.out.println("Bayar         : Rp "
                    + format.format(totalBayar));

            System.out.println("Terima Kasih...");

        } catch (SQLException e) {

            System.out.println("Terjadi kesalahan: "
                    + e.getMessage());

        }
    }
}