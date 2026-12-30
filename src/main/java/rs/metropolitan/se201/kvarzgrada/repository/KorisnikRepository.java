package rs.metropolitan.se201.kvarzgrada.repository;

import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.KategorijaKvara;
import rs.metropolitan.se201.kvarzgrada.model.Korisnik;
import rs.metropolitan.se201.kvarzgrada.model.Uloga;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KorisnikRepository {
    private final DatabaseConnectionManager db = DatabaseConnectionManager.getInstance();

    public Korisnik sacuvaj(Korisnik k) throws SQLException {
        String sql = "INSERT INTO korisnik (ime, prezime, email, lozinka_hash, lozinka_so, uloga, telefon, " +
                     "zgrada_id, broj_stana, specijalnost, neuspesne_prijave, zakljucan_do) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getIme());
            ps.setString(2, k.getPrezime());
            ps.setString(3, k.getEmail());
            ps.setString(4, k.getLozinkaHash());
            ps.setString(5, k.getLozinkaSo());
            ps.setString(6, k.getUloga().name());
            ps.setString(7, k.getTelefon());
            if (k.getZgradaId() != null) ps.setInt(8, k.getZgradaId()); else ps.setNull(8, Types.INTEGER);
            ps.setString(9, k.getBrojStana());
            ps.setString(10, k.getSpecijalnost() != null ? k.getSpecijalnost().name() : null);
            ps.setInt(11, k.getNeuspesnePrijave());
            ps.setTimestamp(12, k.getZakljucanDo() != null ? Timestamp.valueOf(k.getZakljucanDo()) : null);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    k.setId(rs.getInt(1));
                }
            }
        }
        return k;
    }

    public Optional<Korisnik> pronadjiPoEmailu(String email) throws SQLException {
        String sql = "SELECT id, ime, prezime, email, lozinka_hash, lozinka_so, uloga, telefon, " +
                     "zgrada_id, broj_stana, specijalnost, neuspesne_prijave, zakljucan_do " +
                     "FROM korisnik WHERE email = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapiraj(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Korisnik> pronadjiPoId(int id) throws SQLException {
        String sql = "SELECT id, ime, prezime, email, lozinka_hash, lozinka_so, uloga, telefon, " +
                     "zgrada_id, broj_stana, specijalnost, neuspesne_prijave, zakljucan_do " +
                     "FROM korisnik WHERE id = ?";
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

    public List<Korisnik> pronadjiMajstorePoSpecijalnosti(KategorijaKvara specijalnost) throws SQLException {
        String sql = "SELECT id, ime, prezime, email, lozinka_hash, lozinka_so, uloga, telefon, " +
                     "zgrada_id, broj_stana, specijalnost, neuspesne_prijave, zakljucan_do " +
                     "FROM korisnik WHERE uloga = 'MAJSTOR' AND specijalnost = ?";
        List<Korisnik> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, specijalnost.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapiraj(rs));
                }
            }
        }
        return lista;
    }

    public void azurirajStatusPrijave(int korisnikId, int neuspesne, LocalDateTime zakljucanDo) throws SQLException {
        String sql = "UPDATE korisnik SET neuspesne_prijave = ?, zakljucan_do = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, neuspesne);
            ps.setTimestamp(2, zakljucanDo != null ? Timestamp.valueOf(zakljucanDo) : null);
            ps.setInt(3, korisnikId);
            ps.executeUpdate();
        }
    }

    private Korisnik mapiraj(ResultSet rs) throws SQLException {
        Korisnik k = new Korisnik();
        k.setId(rs.getInt("id"));
        k.setIme(rs.getString("ime"));
        k.setPrezime(rs.getString("prezime"));
        k.setEmail(rs.getString("email"));
        k.setLozinkaHash(rs.getString("lozinka_hash"));
        k.setLozinkaSo(rs.getString("lozinka_so"));
        k.setUloga(Uloga.valueOf(rs.getString("uloga")));
        k.setTelefon(rs.getString("telefon"));
        int zid = rs.getInt("zgrada_id");
        k.setZgradaId(rs.wasNull() ? null : zid);
        k.setBrojStana(rs.getString("broj_stana"));
        String spec = rs.getString("specijalnost");
        k.setSpecijalnost(spec != null ? KategorijaKvara.valueOf(spec) : null);
        k.setNeuspesnePrijave(rs.getInt("neuspesne_prijave"));
        Timestamp ts = rs.getTimestamp("zakljucan_do");
        k.setZakljucanDo(ts != null ? ts.toLocalDateTime() : null);
        return k;
    }
}
