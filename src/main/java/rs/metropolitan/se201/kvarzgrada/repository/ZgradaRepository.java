package rs.metropolitan.se201.kvarzgrada.repository;

import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.Zgrada;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ZgradaRepository {
    private final DatabaseConnectionManager db = DatabaseConnectionManager.getInstance();

    public Zgrada sacuvaj(Zgrada zgrada) throws SQLException {
        String sql = "INSERT INTO zgrada (sifra_zgrade, naziv, adresa, grad, fond_rsd) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, zgrada.getSifraZgrade());
            ps.setString(2, zgrada.getNaziv());
            ps.setString(3, zgrada.getAdresa());
            ps.setString(4, zgrada.getGrad());
            ps.setBigDecimal(5, zgrada.getFondRsd());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    zgrada.setId(rs.getInt(1));
                }
            }
        }
        return zgrada;
    }

    public Optional<Zgrada> pronadjiPoId(int id) throws SQLException {
        String sql = "SELECT id, sifra_zgrade, naziv, adresa, grad, fond_rsd FROM zgrada WHERE id = ?";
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

    public List<Zgrada> pronadjiSve() throws SQLException {
        String sql = "SELECT id, sifra_zgrade, naziv, adresa, grad, fond_rsd FROM zgrada ORDER BY id";
        List<Zgrada> lista = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapiraj(rs));
            }
        }
        return lista;
    }

    public void azurirajFond(int zgradaId, BigDecimal noviFond) throws SQLException {
        String sql = "UPDATE zgrada SET fond_rsd = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, noviFond);
            ps.setInt(2, zgradaId);
            ps.executeUpdate();
        }
    }

    private Zgrada mapiraj(ResultSet rs) throws SQLException {
        Zgrada z = new Zgrada();
        z.setId(rs.getInt("id"));
        z.setSifraZgrade(rs.getString("sifra_zgrade"));
        z.setNaziv(rs.getString("naziv"));
        z.setAdresa(rs.getString("adresa"));
        z.setGrad(rs.getString("grad"));
        z.setFondRsd(rs.getBigDecimal("fond_rsd"));
        return z;
    }
}
