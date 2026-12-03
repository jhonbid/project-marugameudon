package main.java.database;

import main.java.model.Lauk;
import main.java.model.Menu;
import main.java.model.Minuman;
import main.java.model.PaketTempura;
import main.java.model.Tempura;
import main.java.model.Udon;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    private interface SqlWork {
        void run(Connection conn) throws SQLException;
    }

    // Jalankan beberapa statement dalam satu transaksi (menu + tabel subclass)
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

    private static final String SELECT_MENU =
            "SELECT m.id, m.kategori, m.nama, m.harga, pt.bonus, pt.jumlah_bonus " +
            "FROM menu m " +
            "LEFT JOIN paket_tempura pt ON m.id = pt.paket_tempura_id ";

    private Menu mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String kategori = rs.getString("kategori");
        String nama = rs.getString("nama");
        int harga = rs.getInt("harga");

        if ("Udon".equalsIgnoreCase(kategori)) {
            return new Udon(id, nama, harga);
        } else if ("Lauk".equalsIgnoreCase(kategori)) {
            return new Lauk(id, nama, harga);
        } else if ("Minuman".equalsIgnoreCase(kategori)) {
            return new Minuman(id, nama, harga);
        } else if ("PaketTempura".equalsIgnoreCase(kategori)) {
            return new PaketTempura(id, nama, harga, rs.getString("bonus"), rs.getInt("jumlah_bonus"));
        }
        return new Tempura(id, nama, harga);
    }

    public List<Menu> getAllMenu() {
        List<Menu> list = new ArrayList<>();
        String query = SELECT_MENU + "ORDER BY m.id";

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

    public boolean insertMenu(Menu menu) {
        boolean ok = inTransaction(conn -> {
            int newId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO menu (kategori, nama, harga) VALUES (?, ?, ?) RETURNING id")) {
                ps.setString(1, menu.getKategori());
                ps.setString(2, menu.getNama());
                ps.setInt(3, menu.getHarga());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    newId = rs.getInt(1);
                }
            }
            menu.setId(newId);

            // PaketTempura harus dicek lebih dulu karena PaketTempura juga turunan Tempura
            if (menu instanceof PaketTempura) {
                PaketTempura paket = (PaketTempura) menu;
                insertChild(conn, "INSERT INTO tempura (tempura_id) VALUES (?)", newId);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO paket_tempura (paket_tempura_id, bonus, jumlah_bonus) VALUES (?, ?, ?)")) {
                    ps.setInt(1, newId);
                    ps.setString(2, paket.getBonus());
                    ps.setInt(3, paket.getJumlahBonus());
                    ps.executeUpdate();
                }
            } else if (menu instanceof Tempura) {
                insertChild(conn, "INSERT INTO tempura (tempura_id) VALUES (?)", newId);
            } else if (menu instanceof Udon) {
                insertChild(conn, "INSERT INTO udon (udon_id) VALUES (?)", newId);
            } else if (menu instanceof Lauk) {
                insertChild(conn, "INSERT INTO lauk (lauk_id) VALUES (?)", newId);
            } else if (menu instanceof Minuman) {
                insertChild(conn, "INSERT INTO minuman (minuman_id) VALUES (?)", newId);
            }
        });
        if (!ok) {
            menu.setId(0);
        }
        return ok;
    }

    private void insertChild(Connection conn, String sql, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean updateMenu(Menu menu) {
        return inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE menu SET nama = ?, harga = ? WHERE id = ?")) {
                ps.setString(1, menu.getNama());
                ps.setInt(2, menu.getHarga());
                ps.setInt(3, menu.getId());
                ps.executeUpdate();
            }
            if (menu instanceof PaketTempura) {
                PaketTempura paket = (PaketTempura) menu;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE paket_tempura SET bonus = ?, jumlah_bonus = ? WHERE paket_tempura_id = ?")) {
                    ps.setString(1, paket.getBonus());
                    ps.setInt(2, paket.getJumlahBonus());
                    ps.setInt(3, paket.getId());
                    ps.executeUpdate();
                }
            }
        });
    }

    // Hapus baris di menu; baris di udon/lauk/tempura/minuman/paket_tempura ikut terhapus (ON DELETE CASCADE)
    public boolean deleteMenu(int id) {
        return inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM menu WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        });
    }
}
