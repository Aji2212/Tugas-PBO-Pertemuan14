package minimarket;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {
    private static final String URL =
            "jdbc:mysql://localhost:3306/db_minimarket";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {
        try {
            // Untuk MySQL Connector/J versi lama yang umum dipakai
            // bersama NetBeans 7.3. Jika memakai Connector/J 8,
            // com.mysql.cj.jdbc.Driver juga dapat digunakan.
            Class.forName("com.mysql.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("Driver MySQL tidak ditemukan: " + e.getMessage());
            return null;
        } catch (SQLException e) {
            System.out.println("Koneksi database gagal: " + e.getMessage());
            return null;
        }
    }
}
