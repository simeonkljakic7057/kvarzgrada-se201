package rs.metropolitan.se201.kvarzgrada.repository;

import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.RadniNalog;
import rs.metropolitan.se201.kvarzgrada.model.StatusKvara;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class RadniNalogRepository {
    private final DatabaseConnectionManager db = DatabaseConnectionManager.getInstance();

    public RadniNalog sacuvaj(RadniNalog nalog) throws SQLException {
        String sql = "INSERT INTO radni_nalog (kvar_id, majstor_id, upravnik_id, status, procenjeni_trosak, stvarni_trosak, datum_kreiranja, napomena) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, nalog.getKvarId());
            ps.setInt(2, nalog.getMajstorId());
            ps.setInt(3, nalog.getUpravnikId());
            ps.setString(4, nalog.getStatus().name());
            ps.setBigDecimal(5, nalog.getProcenjeniTrosak());
            ps.setBigDecimal(6, nalog.getStvarniTrosak());
            ps.setTimestamp(7, Timestamp.valueOf(nalog.getDatumKreiranja()));
            ps.setString(8, nalog.getNapomena());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    nalog.setId(rs.getInt(1));
                }
            }
        }
        return nalog;
    }

    public Optional<RadniNalog> pronadjiPoId(int id) throws SQLException {
        String sql = "SELECT id, kvar_id, majstor_id, upravnik_id, status, procenjeni_trosak, stvarni_trosak, datum_kreiranja, datum_zavrsetka, napomena " +
                     "FROM radni_nalog WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapiraj(rs));
                }
            }
        }
        return Optional.empty();
    }

    public void zavrsiNalog(int nalogId, BigDecimal stvarniTrosak, String napomena) throws SQLException {
        String sql = "UPDATE radni_nalog SET status = ?, stvarni_trosak = ?, datum_zavrsetka = ?, napomena = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, StatusKvara.ZAVRSEN.name());
            ps.setBigDecimal(2, stvarniTrosak);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(4, napomena);
            ps.setInt(5, nalogId);
            ps.executeUpdate();
        }
    }

    private RadniNalog mapiraj(ResultSet rs) throws SQLException {
        RadniNalog rn = new RadniNalog();
        rn.setId(rs.getInt("id"));
        rn.setKvarId(rs.getInt("kvar_id"));
        rn.setMajstorId(rs.getInt("majstor_id"));
        rn.setUpravnikId(rs.getInt("upravnik_id"));
        rn.setStatus(StatusKvara.valueOf(rs.getString("status")));
        rn.setProcenjeniTrosak(rs.getBigDecimal("procenjeni_trosak"));
        rn.setStvarniTrosak(rs.getBigDecimal("stvarni_trosak"));
        rn.setDatumKreiranja(rs.getTimestamp("datum_kreiranja").toLocalDateTime());
        Timestamp zav = rs.getTimestamp("datum_zavrsetka");
        rn.setDatumZavrsetka(zav != null ? zav.toLocalDateTime() : null);
        rn.setNapomena(rs.getString("napomena"));
        return rn;
    }
}
