package rs.metropolitan.se201.kvarzgrada.repository;

import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.Hitnost;
import rs.metropolitan.se201.kvarzgrada.model.KategorijaKvara;
import rs.metropolitan.se201.kvarzgrada.model.Kvar;
import rs.metropolitan.se201.kvarzgrada.model.StatusKvara;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/**
 * Repozitorijum za entitet Kvar: CRUD operacije, optimizovani upiti i demonstracija SQL Injection (P4-EO2, P5-EO4, P5-EO5).
 */
public class KvarRepository {
    private final DatabaseConnectionManager db = DatabaseConnectionManager.getInstance();

    public Kvar sacuvaj(Kvar kvar) throws SQLException {
        String sql = "INSERT INTO kvar (zgrada_id, prijavio_korisnik_id, naslov, opis, kategorija, hitnost, status, lokacija, datum_prijave) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, kvar.getZgradaId());
            ps.setInt(2, kvar.getPrijavioKorisnikId());
            ps.setString(3, kvar.getNaslov());
            ps.setString(4, kvar.getOpis());
            ps.setString(5, kvar.getKategorija().name());
            ps.setString(6, kvar.getHitnost().name());
            ps.setString(7, kvar.getStatus().name());
            ps.setString(8, kvar.getLokacija());
            ps.setTimestamp(9, Timestamp.valueOf(kvar.getDatumPrijave()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    kvar.setId(rs.getInt(1));
                }
            }
        }
        return kvar;
    }

    public Optional<Kvar> pronadjiPoId(int id) throws SQLException {
        String sql = "SELECT id, zgrada_id, prijavio_korisnik_id, naslov, opis, kategorija, hitnost, status, lokacija, datum_prijave " +
                     "FROM kvar WHERE id = ?";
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

    public List<Kvar> pronadjiPoZgradiIStatusu(int zgradaId, StatusKvara status) throws SQLException {
        // Koristi kompozitni indeks idx_kvar_zgrada_status (zgrada_id, status)
        String sql = "SELECT id, zgrada_id, prijavio_korisnik_id, naslov, opis, kategorija, hitnost, status, lokacija, datum_prijave " +
                     "FROM kvar WHERE zgrada_id = ? AND status = ? ORDER BY datum_prijave DESC";
        List<Kvar> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, zgradaId);
            ps.setString(2, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapiraj(rs));
                }
            }
        }
        return lista;
    }

    public void azurirajStatus(int kvarId, StatusKvara noviStatus) throws SQLException {
        String sql = "UPDATE kvar SET status = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noviStatus.name());
            ps.setInt(2, kvarId);
            ps.executeUpdate();
        }
    }

    public boolean obrisi(int kvarId) throws SQLException {
        String sql = "DELETE FROM kvar WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kvarId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * P5-EO4: NAMERNO RANJIVA METODA ZA DEMONSTRACIJU SQL INJECTION NAPADA.
     * Konkatenacija korisničkog unosa omogućava probijanje multi-tenant izolacije (zgrada_id).
     * NE KORISTITI U PRODUKCIJI!
     */
    public List<Kvar> pretraziKvaroveRanjivo(int zgradaId, String kljucnaRec) throws SQLException {
        String sql = "SELECT id, zgrada_id, prijavio_korisnik_id, naslov, opis, kategorija, hitnost, status, lokacija, datum_prijave " +
                     "FROM kvar WHERE zgrada_id = " + zgradaId + " AND naslov LIKE '%" + kljucnaRec + "%'";
        List<Kvar> lista = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapiraj(rs));
            }
        }
        return lista;
    }

    /**
     * P5-EO5: BEZBEDNA METODA SA PARAMETRIZOVANIM UPITOM (PreparedStatement).
     * Sprečava SQL Injection i garantuje multi-tenant izolaciju po zgrada_id.
     */
    public List<Kvar> pretraziKvaroveBezbedno(int zgradaId, String kljucnaRec) throws SQLException {
        String sql = "SELECT id, zgrada_id, prijavio_korisnik_id, naslov, opis, kategorija, hitnost, status, lokacija, datum_prijave " +
                     "FROM kvar WHERE zgrada_id = ? AND LOWER(naslov) LIKE LOWER(?) ORDER BY datum_prijave DESC";
        List<Kvar> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, zgradaId);
            ps.setString(2, "%" + (kljucnaRec == null ? "" : kljucnaRec.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapiraj(rs));
                }
            }
        }
        return lista;
    }

    /**
     * P4-EO2 & FZ-10: Optimizovani agregacioni JOIN upit za mesečni izveštaj po zgradi
     * (izbegava N+1 problem učitavanjem broja kvarova i ukupnih troškova u jednom upitu).
     */
    public Map<String, Object> generisiIzvestajPoZgradi(int zgradaId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT k.id) AS ukupno_kvarova, " +
                     "SUM(CASE WHEN k.status = 'ZAVRSEN' THEN 1 ELSE 0 END) AS zavrseno_kvarova, " +
                     "COALESCE(SUM(rn.stvarni_trosak), 0) AS ukupni_trosak " +
                     "FROM kvar k " +
                     "LEFT JOIN radni_nalog rn ON rn.kvar_id = k.id " +
                     "WHERE k.zgrada_id = ?";
        Map<String, Object> izvestaj = new LinkedHashMap<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, zgradaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    izvestaj.put("zgradaId", zgradaId);
                    izvestaj.put("ukupnoKvarova", rs.getInt("ukupno_kvarova"));
                    izvestaj.put("zavrsenoKvarova", rs.getInt("zavrseno_kvarova"));
                    izvestaj.put("ukupniTrosakRsd", rs.getBigDecimal("ukupni_trosak"));
                }
            }
        }
        return izvestaj;
    }

    private Kvar mapiraj(ResultSet rs) throws SQLException {
        return Kvar.builder()
                .id(rs.getInt("id"))
                .zgradaId(rs.getInt("zgrada_id"))
                .prijavioKorisnikId(rs.getInt("prijavio_korisnik_id"))
                .naslov(rs.getString("naslov"))
                .opis(rs.getString("opis"))
                .kategorija(KategorijaKvara.valueOf(rs.getString("kategorija")))
                .hitnost(Hitnost.valueOf(rs.getString("hitnost")))
                .status(StatusKvara.valueOf(rs.getString("status")))
                .lokacija(rs.getString("lokacija"))
                .datumPrijave(rs.getTimestamp("datum_prijave").toLocalDateTime())
                .build();
    }
}
