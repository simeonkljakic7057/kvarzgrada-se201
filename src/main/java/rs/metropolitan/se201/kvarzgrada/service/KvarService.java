package rs.metropolitan.se201.kvarzgrada.service;

import rs.metropolitan.se201.kvarzgrada.model.*;
import rs.metropolitan.se201.kvarzgrada.observer.KvarEventPublisher;
import rs.metropolitan.se201.kvarzgrada.repository.*;
import rs.metropolitan.se201.kvarzgrada.validation.InputValidator;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Glavni poslovni servis za zgrade, kvarove, radne naloge, troškove i izveštaje (FZ-02..FZ-07, FZ-10, FZ-11).
 */
public class KvarService {
    private final ZgradaRepository zgradaRepo;
    private final KvarRepository kvarRepo;
    private final RadniNalogRepository nalogRepo;
    private final ObavestenjeRepository obavestenjeRepo;
    private final KvarEventPublisher eventPublisher;

    public KvarService(ZgradaRepository zgradaRepo, KvarRepository kvarRepo,
                       RadniNalogRepository nalogRepo, ObavestenjeRepository obavestenjeRepo) {
        this.zgradaRepo = zgradaRepo;
        this.kvarRepo = kvarRepo;
        this.nalogRepo = nalogRepo;
        this.obavestenjeRepo = obavestenjeRepo;
        this.eventPublisher = new KvarEventPublisher();

        // Observer koji automatski kreira obaveštenje stanaru prilikom promene statusa kvara (FZ-11)
        this.eventPublisher.pretplati((kvar, stari, novi) -> {
            try {
                String poruka = String.format("Status kvara #%d ('%s') promenjen: %s -> %s.",
                        kvar.getId(), kvar.getNaslov(), stari, novi);
                obavestenjeRepo.sacuvaj(new Obavestenje(kvar.getPrijavioKorisnikId(), kvar.getId(), poruka));
            } catch (SQLException e) {
                throw new RuntimeException("Greška pri čuvanju obaveštenja", e);
            }
        });
    }

    public Zgrada dodajZgradu(String sifraZgrade, String naziv, String adresa, String grad, BigDecimal fondRsd) throws SQLException {
        InputValidator.validirajSifruZgrade(sifraZgrade);
        InputValidator.validirajTekst(naziv, "naziv", 3, 120);
        InputValidator.validirajTekst(adresa, "adresa", 5, 200);
        InputValidator.validirajTekst(grad, "grad", 2, 80);
        InputValidator.validirajPozitivanIznos(fondRsd, "fondRsd");
        return zgradaRepo.sacuvaj(new Zgrada(sifraZgrade.trim(), naziv.trim(), adresa.trim(), grad.trim(), fondRsd));
    }

    public Kvar prijaviKvar(int zgradaId, int korisnikId, String naslov, String opis,
                            KategorijaKvara kategorija, Hitnost hitnost, String lokacija) throws SQLException {
        InputValidator.validirajTekst(naslov, "naslov", 5, 150);
        InputValidator.validirajTekst(opis, "opis", 10, 1000);
        InputValidator.validirajTekst(lokacija, "lokacija", 2, 100);
        if (kategorija == null || hitnost == null) {
            throw new IllegalArgumentException("Kategorija i hitnost kvara su obavezni.");
        }

        Kvar kvar = Kvar.builder()
                .zgradaId(zgradaId)
                .prijavioKorisnikId(korisnikId)
                .naslov(naslov.trim())
                .opis(opis.trim())
                .kategorija(kategorija)
                .hitnost(hitnost)
                .status(StatusKvara.PRIJAVLJEN)
                .lokacija(lokacija.trim())
                .build();
        return kvarRepo.sacuvaj(kvar);
    }

    public List<Kvar> pretraziKvaroveBezbedno(int zgradaId, String kljucnaRec) throws SQLException {
        return kvarRepo.pretraziKvaroveBezbedno(zgradaId, kljucnaRec);
    }

    public List<Kvar> pretraziKvaroveRanjivo(int zgradaId, String kljucnaRec) throws SQLException {
        return kvarRepo.pretraziKvaroveRanjivo(zgradaId, kljucnaRec);
    }

    public RadniNalog dodeliMajstora(int kvarId, int majstorId, int upravnikId,
                                     BigDecimal procenjeniTrosak, String napomena) throws SQLException {
        InputValidator.validirajPozitivanIznos(procenjeniTrosak, "procenjeniTrosak");
        Kvar kvar = kvarRepo.pronadjiPoId(kvarId)
                .orElseThrow(() -> new IllegalArgumentException("Kvar ne postoji: " + kvarId));

        StatusKvara stariStatus = kvar.getStatus();
        RadniNalog nalog = new RadniNalog();
        nalog.setKvarId(kvarId);
        nalog.setMajstorId(majstorId);
        nalog.setUpravnikId(upravnikId);
        nalog.setStatus(StatusKvara.DODELJEN);
        nalog.setProcenjeniTrosak(procenjeniTrosak);
        nalog.setNapomena(napomena);
        nalogRepo.sacuvaj(nalog);

        kvarRepo.azurirajStatus(kvarId, StatusKvara.DODELJEN);
        kvar.setStatus(StatusKvara.DODELJEN);
        eventPublisher.obavestiPromenuStatusa(kvar, stariStatus, StatusKvara.DODELJEN);
        return nalog;
    }

    public void zavrsiPopravku(int nalogId, BigDecimal stvarniTrosak, String napomena) throws SQLException {
        InputValidator.validirajPozitivanIznos(stvarniTrosak, "stvarniTrosak");
        RadniNalog nalog = nalogRepo.pronadjiPoId(nalogId)
                .orElseThrow(() -> new IllegalArgumentException("Radni nalog ne postoji: " + nalogId));
        Kvar kvar = kvarRepo.pronadjiPoId(nalog.getKvarId())
                .orElseThrow(() -> new IllegalArgumentException("Kvar ne postoji: " + nalog.getKvarId()));
        Zgrada zgrada = zgradaRepo.pronadjiPoId(kvar.getZgradaId())
                .orElseThrow(() -> new IllegalArgumentException("Zgrada ne postoji: " + kvar.getZgradaId()));

        nalogRepo.zavrsiNalog(nalogId, stvarniTrosak, napomena);
        StatusKvara stariStatus = kvar.getStatus();
        kvarRepo.azurirajStatus(kvar.getId(), StatusKvara.ZAVRSEN);
        kvar.setStatus(StatusKvara.ZAVRSEN);

        // Oduzimanje stvarnog troška od fonda zgrade (FZ-07)
        BigDecimal noviFond = zgrada.getFondRsd().subtract(stvarniTrosak);
        zgradaRepo.azurirajFond(zgrada.getId(), noviFond);

        eventPublisher.obavestiPromenuStatusa(kvar, stariStatus, StatusKvara.ZAVRSEN);
    }

    public Map<String, Object> generisiMesecniIzvestaj(int zgradaId) throws SQLException {
        return kvarRepo.generisiIzvestajPoZgradi(zgradaId);
    }

    public List<Obavestenje> pronadjiNeprocitanaObavestenja(int korisnikId) throws SQLException {
        return obavestenjeRepo.pronadjiNeprocitana(korisnikId);
    }
}
