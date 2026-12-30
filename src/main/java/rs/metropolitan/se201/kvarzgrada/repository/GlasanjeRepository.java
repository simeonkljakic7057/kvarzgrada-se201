package rs.metropolitan.se201.kvarzgrada.repository;

import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.Glasanje;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class GlasanjeRepository {
    private final DatabaseConnectionManager db = DatabaseConnectionManager.getInstance();

    public Glasanje sacuvaj(Glasanje g) throws SQLException {
        String sql = "INSERT INTO glasanje (kvar_id, zgrada_id, predlog, procenjeni_iznos, status, datum_otvaranja) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, g.getKvarId());
            ps.setInt(2, g.getZgradaId());
            ps.setString(3, g.getPredlog());
            ps.setBigDecimal(4, g.getProcenjeniIznos());
            ps.setString(5, g.getStatus());
            ps.setTimestamp(6, Timestamp.valueOf(g.getDatumOtvaranja()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    g.setId(rs.getInt(1));
                }
            }
        }
        return g;
    }

    public Optional<Glasanje> pronadjiPoId(int id) throws SQLException {
        String sql = "SELECT id, kvar_id, zgrada_id, predlog, procenjeni_iznos, status, datum_otvaranja, datum_zatvaranja " +
                     "FROM glasanje WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Glasanje g = new Glasanje();
                    g.setId(rs.getInt("id"));
                    g.setKvarId(rs.getInt("kvar_id"));
                    g.setZgradaId(rs.getInt("zgrada_id"));
                    g.setPredlog(rs.getString("predlog"));
                    g.setProcenjeniIznos(rs.getBigDecimal("procenjeni_iznos"));
                    g.setStatus(rs.getString("status"));
                    g.setDatumOtvaranja(rs.getTimestamp("datum_otvaranja").toLocalDateTime());
                    Timestamp zat = rs.getTimestamp("datum_zatvaranja");
                    g.setDatumZatvaranja(zat != null ? zat.toLocalDateTime() : null);
                    return Optional.of(g);
                }
            }
        }
        return Optional.empty();
    }

    public void evidentirajGlas(int glasanjeId, int korisnikId, boolean glasZa) throws SQLException {
        String sql = "INSERT INTO glas (glasanje_id, korisnik_id, glas_za, datum_glasa) VALUES (?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, glasanjeId);
            ps.setInt(2, korisnikId);
            ps.setBoolean(3, glasZa);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    public int[] izbrojGlasove(int glasanjeId) throws SQLException {
        String sql = "SELECT " +
                     "SUM(CASE WHEN glas_za = TRUE THEN 1 ELSE 0 END) AS za_broj, " +
                     "SUM(CASE WHEN glas_za = FALSE THEN 1 ELSE 0 END) AS protiv_broj " +
                     "FROM glas WHERE glasanje_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, glasanjeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[]{rs.getInt("za_broj"), rs.getInt("protiv_broj")};
                }
            }
        }
        return new int[]{0, 0};
    }

    public void zatvoriGlasanje(int glasanjeId, String noviStatus) throws SQLException {
        String sql = "UPDATE glasanje SET status = ?, datum_zatvaranja = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noviStatus);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, glasanjeId);
            ps.executeUpdate();
        }
    }
}
