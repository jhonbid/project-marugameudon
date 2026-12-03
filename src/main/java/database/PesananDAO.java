package main.java.database;

import main.java.model.Lauk;
import main.java.model.Menu;
import main.java.model.Minuman;
import main.java.model.PaketTempura;
import main.java.model.Kasir;
import main.java.model.Pesanan;
import main.java.model.Tempura;
import main.java.model.Udon;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PesananDAO {

    private interface SqlWork {
        void run(Connection conn) throws SQLException;
    }

    // Jalankan beberapa statement dalam satu transaksi (pesanan + pesanan_item)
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

    // Item pesanan dibuat dari salinan nama/kategori/harga yang tersimpan di pesanan_item
    // (bukan dari tabel menu), jadi pesanan lama tidak berubah kalau menu diedit atau dihapus.
    private Menu mapItem(ResultSet rs) throws SQLException {
        int menuId = rs.getInt("menu_id");   // 0 kalau menunya sudah dihapus
        String kategori = rs.getString("kategori");
        String nama = rs.getString("nama");
        int harga = rs.getInt("harga");

        if ("Udon".equalsIgnoreCase(kategori)) {
            return new Udon(menuId, nama, harga);
        } else if ("Lauk".equalsIgnoreCase(kategori)) {
            return new Lauk(menuId, nama, harga);
        } else if ("Minuman".equalsIgnoreCase(kategori)) {
            return new Minuman(menuId, nama, harga);
        } else if ("PaketTempura".equalsIgnoreCase(kategori)) {
            return new PaketTempura(menuId, nama, harga, rs.getString("bonus"), rs.getInt("jumlah_bonus"));
        }
        return new Tempura(menuId, nama, harga);
    }

    public List<Pesanan> getAllPesanan() {
        List<Pesanan> list = new ArrayList<>();
        Map<Integer, Pesanan> byId = new HashMap<>();

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // kasir_id bisa NULL (pesanan lama, atau kasirnya sudah dihapus)
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT p.id, p.tglwaktu, p.bayar, u.id AS u_id, u.nama AS u_nama, u.username AS u_username " +
                    "FROM pesanan p LEFT JOIN pengguna u ON u.id = p.kasir_id ORDER BY p.id")) {
                while (rs.next()) {
                    Pesanan p = new Pesanan(rs.getInt("id"));
                    Timestamp ts = rs.getTimestamp("tglwaktu");
                    p.setTglWaktu(ts != null ? ts.toLocalDateTime() : null);
                    p.setBayar(rs.getLong("bayar"));
                    int kasirId = rs.getInt("u_id");
                    if (!rs.wasNull()) {
                        // password tidak dibawa ke objek pesanan
                        p.setKasir(new Kasir(kasirId, rs.getString("u_nama"), rs.getString("u_username"), null));
                    }
                    list.add(p);
                    byId.put(p.getId(), p);
                }
            }

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT pesanan_id, menu_id, kategori, nama, harga, jumlah, bonus, jumlah_bonus " +
                    "FROM pesanan_item ORDER BY pesanan_id, id")) {
                while (rs.next()) {
                    Pesanan p = byId.get(rs.getInt("pesanan_id"));
                    if (p != null) {
                        p.tambah(mapItem(rs), rs.getInt("jumlah"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertPesanan(Pesanan pesanan) {
        return inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO pesanan (bayar, kasir_id) VALUES (?, ?) RETURNING id, tglwaktu")) {
                ps.setLong(1, pesanan.getBayar());
                Kasir kasir = pesanan.getKasir();
                if (kasir != null) {
                    ps.setInt(2, kasir.getId());
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    pesanan.setId(rs.getInt("id"));
                    pesanan.setTglWaktu(rs.getTimestamp("tglwaktu").toLocalDateTime());
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO pesanan_item (pesanan_id, menu_id, kategori, nama, harga, jumlah, bonus, jumlah_bonus) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                for (int i = 0; i < pesanan.size(); i++) {
                    Menu m = pesanan.getMenu(i);
                    ps.setInt(1, pesanan.getId());
                    ps.setInt(2, m.getId());
                    ps.setString(3, m.getKategori());
                    ps.setString(4, m.getNama());
                    ps.setInt(5, m.getHarga());
                    ps.setInt(6, pesanan.getJumlah(i));
                    if (m instanceof PaketTempura) {
                        ps.setString(7, ((PaketTempura) m).getBonus());
                        ps.setInt(8, ((PaketTempura) m).getJumlahBonus());
                    } else {
                        ps.setNull(7, Types.VARCHAR);
                        ps.setNull(8, Types.INTEGER);
                    }
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        });
    }

    // Hapus baris di pesanan; baris di pesanan_item ikut terhapus (ON DELETE CASCADE)
    public boolean deletePesanan(int id) {
        String query = "DELETE FROM pesanan WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
