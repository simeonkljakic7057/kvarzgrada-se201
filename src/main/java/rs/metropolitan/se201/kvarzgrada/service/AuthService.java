package rs.metropolitan.se201.kvarzgrada.service;

import rs.metropolitan.se201.kvarzgrada.model.KategorijaKvara;
import rs.metropolitan.se201.kvarzgrada.model.Korisnik;
import rs.metropolitan.se201.kvarzgrada.model.Uloga;
import rs.metropolitan.se201.kvarzgrada.repository.KorisnikRepository;
import rs.metropolitan.se201.kvarzgrada.security.PasswordHasher;
import rs.metropolitan.se201.kvarzgrada.validation.InputValidator;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servis za autentikaciju, registraciju i zaštitu od Brute Force napada (FZ-01, FZ-09, NFZ-03).
 */
public class AuthService {
    public static final int MAX_NEUSPESNIH_PRIJAVA = 5;
    public static final int TRAJANJE_ZAKLJUCAVANJA_MIN = 15;

    private final KorisnikRepository korisnikRepo;

    public AuthService(KorisnikRepository korisnikRepo) {
        this.korisnikRepo = korisnikRepo;
    }

    public Korisnik registruj(String ime, String prezime, String email, String lozinka,
                              Uloga uloga, String telefon, Integer zgradaId,
                              String brojStana, KategorijaKvara specijalnost) throws SQLException {
        InputValidator.validirajTekst(ime, "ime", 2, 60);
        InputValidator.validirajTekst(prezime, "prezime", 2, 60);
        InputValidator.validirajEmail(email);
        InputValidator.validirajLozinku(lozinka);
        InputValidator.validirajTelefon(telefon);
        if (uloga == null) {
            throw new IllegalArgumentException("Uloga korisnika je obavezna.");
        }
        if (korisnikRepo.pronadjiPoEmailu(email.trim().toLowerCase()).isPresent()) {
            throw new IllegalArgumentException("Korisnik sa datom e-mail adresom već postoji.");
        }

        String so = PasswordHasher.generisiSo();
        String hash = PasswordHasher.hesiraj(lozinka, so);

        Korisnik korisnik = new Korisnik(ime.trim(), prezime.trim(), email.trim().toLowerCase(),
                uloga, telefon.trim(), zgradaId, brojStana, specijalnost);
        korisnik.setLozinkaSo(so);
        korisnik.setLozinkaHash(hash);
        return korisnikRepo.sacuvaj(korisnik);
    }

    public Korisnik prijavi(String email, String lozinka) throws SQLException {
        InputValidator.validirajEmail(email);
        Korisnik korisnik = korisnikRepo.pronadjiPoEmailu(email.trim().toLowerCase())
                .orElseThrow(() -> new SecurityException("Neispravan e-mail ili lozinka."));

        if (korisnik.getZakljucanDo() != null && korisnik.getZakljucanDo().isAfter(LocalDateTime.now())) {
            throw new SecurityException("Nalog je privremeno zaključan zbog previše neuspešnih pokušaja prijave.");
        }

        if (!PasswordHasher.proveri(lozinka, korisnik.getLozinkaSo(), korisnik.getLozinkaHash())) {
            int noviBroj = korisnik.getNeuspesnePrijave() + 1;
            LocalDateTime zakljucanDo = noviBroj >= MAX_NEUSPESNIH_PRIJAVA
                    ? LocalDateTime.now().plusMinutes(TRAJANJE_ZAKLJUCAVANJA_MIN)
                    : null;
            korisnikRepo.azurirajStatusPrijave(korisnik.getId(), noviBroj, zakljucanDo);
            if (zakljucanDo != null) {
                throw new SecurityException("Nalog je zaključan nakon " + MAX_NEUSPESNIH_PRIJAVA + " neuspešnih pokušaja.");
            }
            throw new SecurityException("Neispravan e-mail ili lozinka.");
        }

        if (korisnik.getNeuspesnePrijave() > 0 || korisnik.getZakljucanDo() != null) {
            korisnikRepo.azurirajStatusPrijave(korisnik.getId(), 0, null);
            korisnik.setNeuspesnePrijave(0);
            korisnik.setZakljucanDo(null);
        }
        return korisnik;
    }

    public List<Korisnik> pronadjiMajstoreZaKategoriju(KategorijaKvara kategorija) throws SQLException {
        if (kategorija == null) {
            throw new IllegalArgumentException("Kategorija kvara je obavezna.");
        }
        return korisnikRepo.pronadjiMajstorePoSpecijalnosti(kategorija);
    }
}
