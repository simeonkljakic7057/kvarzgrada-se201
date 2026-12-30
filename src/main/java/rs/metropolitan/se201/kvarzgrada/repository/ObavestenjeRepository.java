package rs.metropolitan.se201.kvarzgrada.repository;

import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.Obavestenje;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObavestenjeRepository {
    private final DatabaseConnectionManager db = DatabaseConnectionManager.getInstance();

    public Obavestenje sacuvaj(Obavestenje o) throws SQLException {
        String sql = "INSERT INTO obavestenje (korisnik_id, kvar_id, poruka, procitano, datum_kreiranja) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getKorisnikId());
            if (o.getKvarId() != null) ps.setInt(2, o.getKvarId()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, o.getPoruka());
            ps.setBoolean(4, o.isProcitano());
            ps.setTimestamp(5, Timestamp.valueOf(o.getDatumKreiranja()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    o.setId(rs.getInt(1));
                }
            }
        }
        return o;
    }

    public List<Obavestenje> pronadjiNeprocitana(int korisnikId) throws SQLException {
        String sql = "SELECT id, korisnik_id, kvar_id, poruka, procitano, datum_kreiranja " +
                     "FROM obavestenje WHERE korisnik_id = ? AND procitano = FALSE ORDER BY datum_kreiranja DESC";
        List<Obavestenje> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, korisnikId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Obavestenje o = new Obavestenje();
                    o.setId(rs.getInt("id"));
                    o.setKorisnikId(rs.getInt("korisnik_id"));
                    int kid = rs.getInt("kvar_id");
                    o.setKvarId(rs.wasNull() ? null : kid);
                    o.setPoruka(rs.getString("poruka"));
                    o.setProcitano(rs.getBoolean("procitano"));
                    o.setDatumKreiranja(rs.getTimestamp("datum_kreiranja").toLocalDateTime());
                    lista.add(o);
                }
            }
        }
        return lista;
    }
}
