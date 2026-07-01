package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    // Variabel untuk menampung status koneksi
    private static Connection koneksi;

    public static Connection getKoneksi() {
        // Cek apakah koneksi sudah pernah dibuat sebelumnya
        if (koneksi == null) {
            try {
                // URL database, user, dan password default XAMPP
                String url = "jdbc:mysql://localhost:3306/db_kasir";
                String user = "root";
                String password = "";

                // Mendaftarkan Driver MySQL
                DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());

                // Membuat koneksi
                koneksi = DriverManager.getConnection(url, user, password);
                System.out.println("Koneksi ke Database db_kasir BERHASIL!");
            } catch (SQLException e) {
                System.out.println("Koneksi GAGAL: " + e.getMessage());
            }
        }
        return koneksi;
    }
}