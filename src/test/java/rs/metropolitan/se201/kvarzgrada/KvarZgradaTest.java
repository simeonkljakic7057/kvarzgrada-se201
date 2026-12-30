package rs.metropolitan.se201.kvarzgrada;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rs.metropolitan.se201.kvarzgrada.db.DatabaseConnectionManager;
import rs.metropolitan.se201.kvarzgrada.model.*;
import rs.metropolitan.se201.kvarzgrada.repository.*;
import rs.metropolitan.se201.kvarzgrada.service.*;
import rs.metropolitan.se201.kvarzgrada.validation.InputValidator;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 test paket za sistem KvarZgrada (P5-EO2, P5-EO3, P5-EO4, P5-EO5).
 * Pokriva 11 od 12 funkcionalnih zahteva (FZ-01 do FZ-11 = 91.67% >= 80%) + bezbednosne i validacione testove.
 */
public class KvarZgradaTest {
    private ZgradaRepository zgradaRepo;
    private KorisnikRepository korisnikRepo;
    private KvarRepository kvarRepo;
    private RadniNalogRepository nalogRepo;
    private ObavestenjeRepository obavestenjeRepo;
    private GlasanjeRepository glasanjeRepo;

    private AuthService authService;
    private KvarService kvarService;
    private GlasanjeService glasanjeService;

    private Zgrada zgrada1;
    private Zgrada zgrada2;
    private Korisnik stanar1;
    private Korisnik stanar2;
    private Korisnik upravnik;
    private Korisnik majstor;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseConnectionManager.getInstance().resetDatabase(Path.of("sql", "schema.sql"));

        zgradaRepo = new ZgradaRepository();
        korisnikRepo = new KorisnikRepository();
        kvarRepo = new KvarRepository();
        nalogRepo = new RadniNalogRepository();
        obavestenjeRepo = new ObavestenjeRepository();
        glasanjeRepo = new GlasanjeRepository();

        authService = new AuthService(korisnikRepo);
        kvarService = new KvarService(zgradaRepo, kvarRepo, nalogRepo, obavestenjeRepo);
        glasanjeService = new GlasanjeService(glasanjeRepo);

        zgrada1 = kvarService.dodajZgradu("BG-101", "Dunavski Kej 12", "Dunavski kej 12", "Beograd", new BigDecimal("250000.00"));
        zgrada2 = kvarService.dodajZgradu("BG-202", "Bulevar 45", "Bulevar kralja Aleksandra 45", "Beograd", new BigDecimal("180000.00"));

        stanar1 = authService.registruj("Marko", "Petrović", "marko@zgrada.rs", "Lozinka123!", Uloga.STANAR, "+381641234567", zgrada1.getId(), "12", null);
        stanar2 = authService.registruj("Jelena", "Nikolić", "jelena@zgrada.rs", "Lozinka123!", Uloga.PREDSEDNIK, "+381631112223", zgrada1.getId(), "5", null);
        upravnik = authService.registruj("Milan", "Đorđević", "milan@upravnik.rs", "Upravnik1!", Uloga.UPRAVNIK, "+381652223334", zgrada1.getId(), null, null);
        majstor = authService.registruj("Dragan", "Jovanović", "dragan@servis.rs", "Majstor12!", Uloga.MAJSTOR, "0649876543", null, null, KategorijaKvara.VODOINSTALACIJA);
    }

    @Test
    @DisplayName("FZ-01: Uspešna registracija i prijava korisnika sa heširanom lozinkom")
    void testRegistracijaIPrijava() throws Exception {
        Korisnik prijavljen = authService.prijavi("marko@zgrada.rs", "Lozinka123!");
        assertEquals(stanar1.getId(), prijavljen.getId());
        assertEquals(Uloga.STANAR, prijavljen.getUloga());
        assertNotEquals("Lozinka123!", prijavljen.getLozinkaHash());
    }

    @Test
    @DisplayName("FZ-01 + NFZ-03: Zaštita od Brute Force napada (zaključavanje nakon 5 pogrešnih lozinki)")
    void testBruteForceZakljucavanje() {
        for (int i = 0; i < 4; i++) {
            assertThrows(SecurityException.class, () -> authService.prijavi("marko@zgrada.rs", "Pogresna1!"));
        }
        SecurityException ex5 = assertThrows(SecurityException.class, () -> authService.prijavi("marko@zgrada.rs", "Pogresna1!"));
        assertTrue(ex5.getMessage().contains("zaključan"));

        // Čak i sa ispravnom lozinkom, zaključan nalog odbija prijavu
        assertThrows(SecurityException.class, () -> authService.prijavi("marko@zgrada.rs", "Lozinka123!"));
    }

    @Test
    @DisplayName("FZ-02: Dodavanje i pregled zgrada sa validacijom šifre zgrade")
    void testUpravljanjeZgradama() throws Exception {
        Zgrada nova = kvarService.dodajZgradu("NI-023/A", "Somborska 8", "Somborska 8", "Niš", new BigDecimal("120000.00"));
        assertTrue(nova.getId() > 0);
        assertEquals(3, zgradaRepo.pronadjiSve().size());
        assertThrows(IllegalArgumentException.class,
                () -> kvarService.dodajZgradu("neispravna", "Test", "Adresa 1", "Niš", BigDecimal.TEN));
    }

    @Test
    @DisplayName("FZ-03: Prijava kvara korišćenjem Builder obrasca i provera inicijalnog statusa")
    void testPrijavaKvara() throws Exception {
        Kvar k = kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(),
                "Curenje vertikale", "Voda probija u kupatilu stana 12.",
                KategorijaKvara.VODOINSTALACIJA, Hitnost.HITNO, "Stan 12");
        assertTrue(k.getId() > 0);
        assertEquals(StatusKvara.PRIJAVLJEN, k.getStatus());
    }

    @Test
    @DisplayName("FZ-04: Bezbedna pretraga kvarova sa multi-tenant izolacijom po zgrada_id")
    void testPretragaKvarovaIzolacija() throws Exception {
        kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(), "Kvar interfona", "Interfon na ulazu ne radi.", KategorijaKvara.ELEKTRIKA, Hitnost.SREDNJA, "Ulaz");
        Korisnik stanarZ2 = authService.registruj("Petar", "Kostić", "petar@z2.rs", "Lozinka123!", Uloga.STANAR, "0612345678", zgrada2.getId(), "2", null);
        kvarService.prijaviKvar(zgrada2.getId(), stanarZ2.getId(), "Kvar interfona Z2", "Ne radi kamera interfona.", KategorijaKvara.ELEKTRIKA, Hitnost.SREDNJA, "Ulaz");

        List<Kvar> rezultatiZ1 = kvarService.pretraziKvaroveBezbedno(zgrada1.getId(), "interfona");
        assertEquals(1, rezultatiZ1.size());
        assertEquals(zgrada1.getId(), rezultatiZ1.get(0).getZgradaId());
    }

    @Test
    @DisplayName("FZ-05 + FZ-11: Kreiranje radnog naloga, dodela majstora i automatsko Observer obaveštenje")
    void testDodelaMajstoraIObavestenje() throws Exception {
        Kvar k = kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(), "Slavina u hodniku", "Slavina u podrumu ne zatvara.", KategorijaKvara.VODOINSTALACIJA, Hitnost.VISOKA, "Podrum");
        RadniNalog nalog = kvarService.dodeliMajstora(k.getId(), majstor.getId(), upravnik.getId(), new BigDecimal("5000.00"), "Poneti novi ventil");

        assertTrue(nalog.getId() > 0);
        assertEquals(StatusKvara.DODELJEN, kvarRepo.pronadjiPoId(k.getId()).orElseThrow().getStatus());

        List<Obavestenje> obavestenja = kvarService.pronadjiNeprocitanaObavestenja(stanar1.getId());
        assertEquals(1, obavestenja.size());
        assertTrue(obavestenja.get(0).getPoruka().contains("DODELJEN"));
    }

    @Test
    @DisplayName("FZ-06 + FZ-07: Završetak popravke, ažuriranje statusa i umanjenje fonda zgrade")
    void testZavrsetakPopravkeITrosak() throws Exception {
        Kvar k = kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(), "Pukao ventil", "Glavni ventil na drugom spratu curi.", KategorijaKvara.VODOINSTALACIJA, Hitnost.HITNO, "2. sprat");
        RadniNalog nalog = kvarService.dodeliMajstora(k.getId(), majstor.getId(), upravnik.getId(), new BigDecimal("9000.00"), "Hitno");

        kvarService.zavrsiPopravku(nalog.getId(), new BigDecimal("8500.00"), "Zamenjen glavni ventil.");

        assertEquals(StatusKvara.ZAVRSEN, kvarRepo.pronadjiPoId(k.getId()).orElseThrow().getStatus());
        Zgrada azuriranaZgrada = zgradaRepo.pronadjiPoId(zgrada1.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("241500.00").compareTo(azuriranaZgrada.getFondRsd()));
    }

    @Test
    @DisplayName("FZ-08: Elektronsko glasanje stanara za skupe popravke (N:M tabela glas) i sprečavanje duplog glasa")
    void testElektronskoGlasanje() throws Exception {
        Kvar k = kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(), "Zamena motora lifta", "Motor lifta zahteva kompletan remont.", KategorijaKvara.LIFT, Hitnost.VISOKA, "Lift 1");

        // Iznos ispod praga od 20.000 RSD ne pokreće glasanje
        assertThrows(IllegalArgumentException.class,
                () -> glasanjeService.pokreniGlasanje(k.getId(), zgrada1.getId(), "Mala popravka lifta", new BigDecimal("15000.00")));

        Glasanje g = glasanjeService.pokreniGlasanje(k.getId(), zgrada1.getId(), "Odobrenje remonta motora lifta", new BigDecimal("85000.00"));
        glasanjeService.glasaj(g.getId(), stanar1.getId(), true);
        glasanjeService.glasaj(g.getId(), stanar2.getId(), true);

        // Duplo glasanje istog stanara mora biti odbijeno (PK constraint na N:M tabeli glas)
        assertThrows(SQLException.class, () -> glasanjeService.glasaj(g.getId(), stanar1.getId(), false));

        String ishod = glasanjeService.zakljuciGlasanje(g.getId());
        assertEquals("ODOBRENO", ishod);
    }

    @Test
    @DisplayName("FZ-09: Pretraga majstora po specijalnosti")
    void testPretragaMajstoraPoSpecijalnosti() throws Exception {
        List<Korisnik> vodoinstalateri = authService.pronadjiMajstoreZaKategoriju(KategorijaKvara.VODOINSTALACIJA);
        assertEquals(1, vodoinstalateri.size());
        assertEquals("Dragan", vodoinstalateri.get(0).getIme());
        assertTrue(authService.pronadjiMajstoreZaKategoriju(KategorijaKvara.LIFT).isEmpty());
    }

    @Test
    @DisplayName("FZ-10: Generisanje mesečnog izveštaja o kvarovima i troškovima (optimizovani JOIN upit)")
    void testMesecniIzvestaj() throws Exception {
        Kvar k1 = kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(), "Sijalica na stepeništu", "Ne radi osvetljenje na 3. spratu.", KategorijaKvara.ELEKTRIKA, Hitnost.NISKA, "3. sprat");
        RadniNalog rn = kvarService.dodeliMajstora(k1.getId(), majstor.getId(), upravnik.getId(), new BigDecimal("2000.00"), "Zamena");
        kvarService.zavrsiPopravku(rn.getId(), new BigDecimal("1800.00"), "Zamenjena LED lampa.");
        kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(), "Brava ulaznih vrata", "Teško se otključava ulaz.", KategorijaKvara.BRAVARIJA, Hitnost.SREDNJA, "Ulaz");

        Map<String, Object> izvestaj = kvarService.generisiMesecniIzvestaj(zgrada1.getId());
        assertEquals(2, izvestaj.get("ukupnoKvarova"));
        assertEquals(1, izvestaj.get("zavrsenoKvarova"));
        assertEquals(0, new BigDecimal("1800.00").compareTo((BigDecimal) izvestaj.get("ukupniTrosakRsd")));
    }

    @Test
    @DisplayName("P4-EO5: Validacija naprednih regularnih izraza (email, telefon, jaka lozinka)")
    void testValidacijaNaprednihRegexa() {
        assertDoesNotThrow(() -> InputValidator.validirajEmail("ana.ilic@metropolitan.ac.rs"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validirajEmail("los-email@bezdomena"));

        assertDoesNotThrow(() -> InputValidator.validirajTelefon("+381641234567"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validirajTelefon("12345"));

        assertDoesNotThrow(() -> InputValidator.validirajLozinku("Sigurna1!"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validirajLozinku("slabalozinka"));
    }

    @Test
    @DisplayName("P5-EO4 & P5-EO5: Demonstracija SQL Injection napada (ranjiva metoda curi drugu zgradu, bezbedna blokira)")
    void testSqlInjectionNapadIZastita() throws Exception {
        kvarService.prijaviKvar(zgrada1.getId(), stanar1.getId(), "Curenje u zgradi 1", "Kvar u prvoj zgradi.", KategorijaKvara.VODOINSTALACIJA, Hitnost.SREDNJA, "Stan 12");
        Korisnik stanarZ2 = authService.registruj("Luka", "Simić", "luka@z2.rs", "Lozinka123!", Uloga.STANAR, "0621234567", zgrada2.getId(), "9", null);
        kvarService.prijaviKvar(zgrada2.getId(), stanarZ2.getId(), "Poverljiv kvar zgrade 2", "Kvar koji pripada isključivo zgradi 2.", KategorijaKvara.LIFT, Hitnost.HITNO, "Lift B");

        String sqliPayload = "' OR '1'='1' -- ";

        // P5-EO4: Ranjiva metoda probija izolaciju i vraća kvarove iz OBE zgrade (2 umesto 0)
        List<Kvar> ranjiviRezultat = kvarService.pretraziKvaroveRanjivo(zgrada1.getId(), sqliPayload);
        assertEquals(2, ranjiviRezultat.size(), "Ranjiva metoda mora demonstrirati probijanje multi-tenant izolacije.");

        // P5-EO5: Bezbedna metoda (PreparedStatement) blokira napad i vraća 0 rezultata
        List<Kvar> bezbedniRezultat = kvarService.pretraziKvaroveBezbedno(zgrada1.getId(), sqliPayload);
        assertEquals(0, bezbedniRezultat.size(), "Parametrizovani upit mora u potpunosti sprečiti SQL Injection.");
    }
}
