package main.java.database;

import main.java.model.Admin;
import main.java.model.Kasir;
import main.java.model.Pengguna;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDAO {

    private interface SqlWork {
        void run(Connection conn) throws SQLException;
    }

    // Jalankan beberapa statement dalam satu transaksi (pengguna + tabel admin/kasir)
    private boolean inTransaction(SqlWork work) {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            try {
                conn.setAutoCommit(false);
                work.run(conn);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Kolom pengguna.peran menentukan subclass yang dibuat (Admin atau Kasir)
    public static Pengguna buat(int id, String nama, String username, String password, String peran) {
        if ("Admin".equalsIgnoreCase(peran)) {
            return new Admin(id, nama, username, password);
        }
        return new Kasir(id, nama, username, password);
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        return buat(rs.getInt("id"), rs.getString("nama"), rs.getString("username"),
                rs.getString("password"), rs.getString("peran"));
    }

    public List<Pengguna> getAllPengguna() {
        List<Pengguna> list = new ArrayList<>();
        String query = "SELECT id, nama, username, password, peran FROM pengguna ORDER BY id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertPengguna(Pengguna pengguna) {
        boolean ok = inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO pengguna (nama, username, password, peran) VALUES (?, ?, ?, ?) RETURNING id")) {
                ps.setString(1, pengguna.getNama());
                ps.setString(2, pengguna.getUsername());
                ps.setString(3, pengguna.getPassword());
                ps.setString(4, pengguna.getPeran());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    pengguna.setId(rs.getInt(1));
                }
            }
            insertChild(conn, pengguna);
        });
        if (!ok) {
            pengguna.setId(0);
        }
        return ok;
    }

    private void insertChild(Connection conn, Pengguna pengguna) throws SQLException {
        String sql = (pengguna instanceof Admin)
                ? "INSERT INTO admin (admin_id) VALUES (?)"
                : "INSERT INTO kasir (kasir_id) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pengguna.getId());
            ps.executeUpdate();
        }
    }

    // Peran boleh berubah (Admin <-> Kasir): baris di tabel subclass lama dihapus, lalu dibuat di tabel yang baru
    public boolean updatePengguna(Pengguna pengguna) {
        return inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE pengguna SET nama = ?, username = ?, password = ?, peran = ? WHERE id = ?")) {
                ps.setString(1, pengguna.getNama());
                ps.setString(2, pengguna.getUsername());
                ps.setString(3, pengguna.getPassword());
                ps.setString(4, pengguna.getPeran());
                ps.setInt(5, pengguna.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM admin WHERE admin_id = ?")) {
                ps.setInt(1, pengguna.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM kasir WHERE kasir_id = ?")) {
                ps.setInt(1, pengguna.getId());
                ps.executeUpdate();
            }
            insertChild(conn, pengguna);
        });
    }

    // Hapus baris di pengguna; baris di admin/kasir ikut terhapus (ON DELETE CASCADE),
    // dan pesanan.kasir_id menjadi NULL (ON DELETE SET NULL) sehingga riwayat pesanan tetap ada
    public boolean deletePengguna(int id) {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM pengguna WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Dipakai LoginController. Mengembalikan null kalau username/password salah.
    // SQLException dilempar supaya masalah koneksi bisa ditampilkan, bukan disamakan dengan password salah.
    public Pengguna login(String username, String password) throws SQLException {
        String query = "SELECT id, nama, username, password, peran FROM pengguna WHERE username = ? AND password = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }
}
