package rs.metropolitan.se201.kvarzgrada;

import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.*;
import rs.metropolitan.se201.kvarzgrada.repository.*;
import rs.metropolitan.se201.kvarzgrada.service.*;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Demonstracija rada sistema KvarZgrada i bezbednosnog testiranja SQL Injection (pre i posle zaštite).
 */
public class Main {
    public static void main(String[] args) throws Exception {
        DatabaseConnectionManager db = DatabaseConnectionManager.getInstance();
        db.resetDatabase(Path.of("sql", "schema.sql"));

        ZgradaRepository zgradaRepo = new ZgradaRepository();
        KorisnikRepository korisnikRepo = new KorisnikRepository();
        KvarRepository kvarRepo = new KvarRepository();
        RadniNalogRepository nalogRepo = new RadniNalogRepository();
        ObavestenjeRepository obavestenjeRepo = new ObavestenjeRepository();
        GlasanjeRepository glasanjeRepo = new GlasanjeRepository();

        AuthService authService = new AuthService(korisnikRepo);
        KvarService kvarService = new KvarService(zgradaRepo, kvarRepo, nalogRepo, obavestenjeRepo);
        GlasanjeService glasanjeService = new GlasanjeService(glasanjeRepo);

        Zgrada z1 = kvarService.dodajZgradu("BG-101", "Zgrada Dunavski Kej 12", "Dunavski kej 12", "Beograd", new BigDecimal("250000.00"));
        Zgrada z2 = kvarService.dodajZgradu("BG-202", "Zgrada Bulevar 45", "Bulevar kralja Aleksandra 45", "Beograd", new BigDecimal("180000.00"));

        Korisnik stanar1 = authService.registruj("Marko", "Petrović", "marko@zgrada.rs", "Lozinka123!", Uloga.STANAR, "+381641234567", z1.getId(), "12", null);
        Korisnik stanar2 = authService.registruj("Ivana", "Milić", "ivana@zgrada.rs", "Lozinka123!", Uloga.STANAR, "+381631112223", z2.getId(), "4", null);
        Korisnik upravnik = authService.registruj("Milan", "Đorđević", "milan@upravnik.rs", "Upravnik1!", Uloga.UPRAVNIK, "+381652223334", z1.getId(), null, null);
        Korisnik majstor = authService.registruj("Dragan", "Jovanović", "dragan@servis.rs", "Majstor12!", Uloga.MAJSTOR, "0649876543", null, null, KategorijaKvara.VODOINSTALACIJA);

        Kvar k1 = kvarService.prijaviKvar(z1.getId(), stanar1.getId(), "Curenje cevi u kupatilu", "Vertikalna cev curi kod stana 12.", KategorijaKvara.VODOINSTALACIJA, Hitnost.HITNO, "Stan 12");
        kvarService.prijaviKvar(z2.getId(), stanar2.getId(), "Kvar lifta u drugoj zgradi", "Lift stoji na trećem spratu (poverljivi podatak Zgrade 2).", KategorijaKvara.LIFT, Hitnost.VISOKA, "Ulaz B");

        RadniNalog nalog = kvarService.dodeliMajstora(k1.getId(), majstor.getId(), upravnik.getId(), new BigDecimal("8500.00"), "Hitna intervencija");
        kvarService.zavrsiPopravku(nalog.getId(), new BigDecimal("8200.00"), "Zamenjen ventil i dihtung.");

        Map<String, Object> izvestaj = kvarService.generisiMesecniIzvestaj(z1.getId());
        System.out.println("=== Mesečni izveštaj (Zgrada 1) ===");
        System.out.println(izvestaj);

        // Demonstracija SQL Injection napada (P5-EO4 i P5-EO5)
        String payload = "' OR '1'='1' -- ";
        List<Kvar> ranjivo = kvarService.pretraziKvaroveRanjivo(z1.getId(), payload);
        List<Kvar> bezbedno = kvarService.pretraziKvaroveBezbedno(z1.getId(), payload);

        System.out.println("\n=== P5-EO4: SQL Injection napad (pre zaštite) ===");
        System.out.println("Payload: " + payload + " | Vraćeno kvarova (očekivano 0, procurela i Zgrada 2!): " + ranjivo.size());
        System.out.println("=== P5-EO5: Ponovljeni napad (posle PreparedStatement zaštite) ===");
        System.out.println("Payload: " + payload + " | Vraćeno kvarova (napad blokiran): " + bezbedno.size());
    }
}
