import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class TokoRetailCLI {

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int pilihan;

        do {
            tampilkanMenu();
            System.out.print("Pilihan : ");
            pilihan = getIntInput();

            switch (pilihan) {
                case 1:
                    tampilSemuaData();
                    break;
                case 2:
                    tambahData();
                    break;
                case 3:
                    cariData();
                    break;
                case 4:
                    ubahData();
                    break;
                case 5:
                    hapusData();
                    break;
                case 0:
                    System.out.println("Terima kasih. Program selesai.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
            System.out.println();

        } while (pilihan != 0);

        scanner.close();
    }

    // ================= MENU =================
    static void tampilkanMenu() {
        System.out.println("+----------------------------+");
        System.out.println("|      MENU TOKO RETAIL      |");
        System.out.println("+----------------------------+");
        System.out.println(" 1. Tampil Semua Data");
        System.out.println(" 2. Tambah Data");
        System.out.println(" 3. Cari Data");
        System.out.println(" 4. Ubah Data");
        System.out.println(" 5. Hapus Data");
        System.out.println(" 0. Keluar");
        System.out.println("+----------------------------+");
    }

    // ================= 1. TAMPIL SEMUA DATA =================
    static void tampilSemuaData() {
        String sql = "SELECT * FROM barang ORDER BY id";

        try (Connection conn = KoneksiDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n============= DAFTAR BARANG TOKO RETAIL =============");
            System.out.printf("%-3s %-6s %-20s %-10s %-6s%n", "#", "Kode", "Nama Barang", "Harga", "Stok");
            System.out.println("------------------------------------------------------");

            int no = 1;
            while (rs.next()) {
                System.out.printf("%-3d %-6s %-20s %-10.0f %-6d%n",
                        no++,
                        rs.getString("kode"),
                        rs.getString("nama_barang"),
                        rs.getDouble("harga"),
                        rs.getInt("stok"));
            }
            System.out.println("------------------------------------------------------");
            System.out.println("Total: " + (no - 1) + " barang");

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    // ================= 2. TAMBAH DATA =================
    static void tambahData() {
        System.out.println("\n===== TAMBAH DATA BARANG =====");

        System.out.print("Kode Barang   : ");
        String kode = scanner.nextLine();

        System.out.print("Nama Barang   : ");
        String nama = scanner.nextLine();

        System.out.print("Harga         : ");
        double harga = Double.parseDouble(scanner.nextLine());

        System.out.print("Stok          : ");
        int stok = Integer.parseInt(scanner.nextLine());

        String sql = "INSERT INTO barang (kode, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setDouble(3, harga);
            ps.setInt(4, stok);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Data berhasil ditambahkan!");
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    // ================= 3. CARI DATA =================
    static void cariData() {
        System.out.println("\n===== CARI DATA BARANG =====");
        System.out.print("Masukkan kode atau nama barang : ");
        String keyword = scanner.nextLine();

        String sql = "SELECT * FROM barang WHERE kode LIKE ? OR nama_barang LIKE ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();

            System.out.println("\n============= HASIL PENCARIAN =============");
            System.out.printf("%-6s %-20s %-10s %-6s%n", "Kode", "Nama Barang", "Harga", "Stok");
            System.out.println("--------------------------------------------");

            boolean ada = false;
            while (rs.next()) {
                ada = true;
                System.out.printf("%-6s %-20s %-10.0f %-6d%n",
                        rs.getString("kode"),
                        rs.getString("nama_barang"),
                        rs.getDouble("harga"),
                        rs.getInt("stok"));
            }

            if (!ada) {
                System.out.println("Data tidak ditemukan.");
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    // ================= 4. UBAH DATA =================
    static void ubahData() {
        System.out.println("\n===== UBAH DATA BARANG =====");
        System.out.print("Masukkan kode barang yang ingin diubah : ");
        String kode = scanner.nextLine();

        String cekSql = "SELECT * FROM barang WHERE kode = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement cekPs = conn.prepareStatement(cekSql)) {

            cekPs.setString(1, kode);
            ResultSet rs = cekPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Data dengan kode " + kode + " tidak ditemukan.");
                return;
            }

            System.out.println("Data ditemukan: " + rs.getString("nama_barang")
                    + " | Harga: " + rs.getDouble("harga")
                    + " | Stok: " + rs.getInt("stok"));

            System.out.print("Nama Barang baru : ");
            String nama = scanner.nextLine();

            System.out.print("Harga baru        : ");
            double harga = Double.parseDouble(scanner.nextLine());

            System.out.print("Stok baru         : ");
            int stok = Integer.parseInt(scanner.nextLine());

            String updateSql = "UPDATE barang SET nama_barang = ?, harga = ?, stok = ? WHERE kode = ?";

            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setString(1, nama);
                updatePs.setDouble(2, harga);
                updatePs.setInt(3, stok);
                updatePs.setString(4, kode);

                int rows = updatePs.executeUpdate();
                if (rows > 0) {
                    System.out.println("Data berhasil diubah!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    // ================= 5. HAPUS DATA =================
    static void hapusData() {
        System.out.println("\n===== HAPUS DATA BARANG =====");
        System.out.print("Masukkan kode barang yang ingin dihapus : ");
        String kode = scanner.nextLine();

        String cekSql = "SELECT * FROM barang WHERE kode = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement cekPs = conn.prepareStatement(cekSql)) {

            cekPs.setString(1, kode);
            ResultSet rs = cekPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Data dengan kode " + kode + " tidak ditemukan.");
                return;
            }

            System.out.print("Yakin ingin menghapus '" + rs.getString("nama_barang") + "'? (y/n) : ");
            String konfirmasi = scanner.nextLine();

            if (konfirmasi.equalsIgnoreCase("y")) {
                String deleteSql = "DELETE FROM barang WHERE kode = ?";
                try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
                    deletePs.setString(1, kode);
                    int rows = deletePs.executeUpdate();
                    if (rows > 0) {
                        System.out.println("Data berhasil dihapus!");
                    }
                }
            } else {
                System.out.println("Penghapusan dibatalkan.");
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Input harus berupa angka. Pilihan : ");
            }
        }
    }
}
