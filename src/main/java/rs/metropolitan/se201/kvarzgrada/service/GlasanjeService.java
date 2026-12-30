package rs.metropolitan.se201.kvarzgrada.service;

import rs.metropolitan.se201.kvarzgrada.model.Glasanje;
import rs.metropolitan.se201.kvarzgrada.repository.GlasanjeRepository;
import rs.metropolitan.se201.kvarzgrada.validation.InputValidator;

import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Servis za elektronsko glasanje stanara za skupe popravke (FZ-08, N:M tabela glas).
 */
public class GlasanjeService {
    public static final BigDecimal PRAG_ZA_GLASANJE_RSD = new BigDecimal("20000.00");

    private final GlasanjeRepository glasanjeRepo;

    public GlasanjeService(GlasanjeRepository glasanjeRepo) {
        this.glasanjeRepo = glasanjeRepo;
    }

    public Glasanje pokreniGlasanje(int kvarId, int zgradaId, String predlog, BigDecimal procenjeniIznos) throws SQLException {
        InputValidator.validirajTekst(predlog, "predlog", 10, 300);
        InputValidator.validirajPozitivanIznos(procenjeniIznos, "procenjeniIznos");
        if (procenjeniIznos.compareTo(PRAG_ZA_GLASANJE_RSD) < 0) {
            throw new IllegalArgumentException("Glasanje se pokreće samo za popravke vrednosti >= 20.000 RSD.");
        }
        Glasanje g = new Glasanje();
        g.setKvarId(kvarId);
        g.setZgradaId(zgradaId);
        g.setPredlog(predlog.trim());
        g.setProcenjeniIznos(procenjeniIznos);
        return glasanjeRepo.sacuvaj(g);
    }

    public void glasaj(int glasanjeId, int korisnikId, boolean glasZa) throws SQLException {
        Glasanje g = glasanjeRepo.pronadjiPoId(glasanjeId)
                .orElseThrow(() -> new IllegalArgumentException("Glasanje ne postoji: " + glasanjeId));
        if (!"OTVORENO".equals(g.getStatus())) {
            throw new IllegalStateException("Glasanje je već zatvoreno.");
        }
        glasanjeRepo.evidentirajGlas(glasanjeId, korisnikId, glasZa);
    }

    public String zakljuciGlasanje(int glasanjeId) throws SQLException {
        int[] rezultat = glasanjeRepo.izbrojGlasove(glasanjeId);
        int za = rezultat[0];
        int protiv = rezultat[1];
        String konacniStatus = za > protiv ? "ODOBRENO" : "ODBIJENO";
        glasanjeRepo.zatvoriGlasanje(glasanjeId, konacniStatus);
        return konacniStatus;
    }
}
