package inventaris;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class BarangDAO {

    public List<Barang> getAll() throws SQLException {
        String sql = "SELECT kode, nama, kategori, jumlah, harga FROM barang ORDER BY kode";
        List<Barang> data = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) data.add(map(r));
        }
        return data;
    }

    public boolean insert(Barang b) throws SQLException {
        String sql = "INSERT INTO barang(kode,nama,kategori,jumlah,harga) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, b.getKode());
            p.setString(2, b.getNama());
            p.setString(3, b.getKategori());
            p.setInt(4, b.getJumlah());
            p.setBigDecimal(5, BigDecimal.valueOf(b.getHarga()));
            return p.executeUpdate() == 1;
        }
    }

    public boolean update(Barang b) throws SQLException {
        String sql = "UPDATE barang SET nama=?, kategori=?, jumlah=?, harga=? WHERE kode=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, b.getNama());
            p.setString(2, b.getKategori());
            p.setInt(3, b.getJumlah());
            p.setBigDecimal(4, BigDecimal.valueOf(b.getHarga()));
            p.setString(5, b.getKode());
            return p.executeUpdate() == 1;
        }
    }

    public boolean delete(String kode) throws SQLException {
        String sql = "DELETE FROM barang WHERE kode=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, kode);
            return p.executeUpdate() == 1;
        }
    }

    public List<Barang> search(String keyword) throws SQLException {
        String sql = "SELECT kode,nama,kategori,jumlah,harga FROM barang WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode";
        List<Barang> data = new ArrayList<>();
        String key = "%" + keyword + "%";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, key);
            p.setString(2, key);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) data.add(map(r));
            }
        }
        return data;
    }

    private Barang map(ResultSet r) throws SQLException {
        return new Barang(r.getString("kode"), r.getString("nama"),
            r.getString("kategori"), r.getInt("jumlah"),
            r.getBigDecimal("harga").doubleValue());
    }
}
