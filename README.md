# KvarZgrada — Sistem za prijavu kvarova u stambenoj zgradi

Integralni projekat (**PROJ-I**) iz predmeta **SE201 – Uvod u softversko inženjerstvo** (školska 2026/27. godina), tema **#24**.

## Namena projekta

**KvarZgrada** je softverski sistem za centralizovanu prijavu, praćenje, dodelu i rešavanje kvarova u stambenim zgradama, evidenciju troškova popravki iz fonda zgrade, elektronsko glasanje stanara za skuplje intervencije (iznad 20.000 RSD) i automatsko obaveštavanje korisnika o promenama statusa. Sistem je projektovan po **multi-tenant** modelu (logička izolacija podataka po `zgrada_id`), čime jedan profesionalni upravnik može bezbedno upravljati većim brojem stambenih zajednica.

## Tehnologije i arhitektura

- **Jezik**: Java 17+ (testirano na OpenJDK 25)
- **Baza podataka**: Relaciona SQL baza (H2 embedded, 7 tabela u `sql/schema.sql`, uključujući N:M tabelu `glas`)
- **Testiranje**: JUnit 5 (`junit-platform-console-standalone 1.11.4`), pokrivenost funkcionalnih zahteva **91,67% (11/12)**
- **Pouzdano programiranje (P4-EO5)**:
  - Validacija ulaza (`InputValidator`)
  - Šabloni dizajna: **Singleton** (`DatabaseConnectionManager`), **Builder** (`Kvar.Builder`), **Observer** (`KvarEventPublisher`), **Repository/DAO**
  - Napredni regularni izrazi (email, srpski telefon, jaka lozinka sa lookahead proverama, šifra zgrade)
- **Bezbednost (P5-EO4 / P5-EO5)**:
  - Parametrizovani upiti (`PreparedStatement`) za zaštitu od SQL Injection napada
  - PBKDF2WithHmacSHA256 heširanje lozinki sa slučajnom solju (`PasswordHasher`)
  - Zaštita od Brute Force napada (zaključavanje naloga nakon 5 neuspešnih pokušaja)

## Konfiguracija i instalacija

### Preduslovi
- Instaliran **JDK 17+** (npr. OpenJDK 17, 21 ili 25)
- Opciono: **Apache Maven 3.8+** ili **IntelliJ IDEA** (za otvaranje putem `pom.xml`)
- **Git** (za rad sa verzionisanjem)

### Kloniranje i priprema
```bash
git clone https://github.com/simeonkljakic7057/kvarzgrada-se201.git
cd kvarzgrada-se201
```

Potrebne biblioteke (`h2-2.3.232.jar` i `junit-platform-console-standalone-1.11.4.jar`) nalaze se u folderu `lib/`, ili ih Maven preuzima automatski preko `pom.xml`.

## Primer pokretanja

### 1. Pokretanje aplikacije (demonstracija toka rada + SQL Injection pre/posle)
**Putem Maven-a:**
```bash
mvn compile exec:java -Dexec.mainClass="rs.metropolitan.se201.kvarzgrada.Main"
```

**Direktno putem `javac` / `java` (Windows PowerShell):**
```powershell
javac -encoding UTF-8 -cp "lib\h2-2.3.232.jar" -d "out\classes" (Get-ChildItem -Recurse -Path "src\main\java" -Filter "*.java").FullName
java -cp "out\classes;lib\h2-2.3.232.jar" rs.metropolitan.se201.kvarzgrada.Main
```

### 2. Pokretanje JUnit 5 testova
**Putem Maven-a:**
```bash
mvn test
```

**Direktno putem JUnit Console Launcher-a (Windows PowerShell):**
```powershell
javac -encoding UTF-8 -cp "out\classes;lib\h2-2.3.232.jar;lib\junit-platform-console-standalone-1.11.4.jar" -d "out\test-classes" (Get-ChildItem -Recurse -Path "src\test\java" -Filter "*.java").FullName
java -jar "lib\junit-platform-console-standalone-1.11.4.jar" execute --class-path "out\classes;out\test-classes;lib\h2-2.3.232.jar" --scan-class-path
```

## Struktura projekta

```text
kvarzgrada-app/
├── pom.xml
├── README.md
├── LICENSE
├── sql/schema.sql
├── lib/
├── src/main/java/rs/metropolitan/se201/kvarzgrada/
│   ├── db/           # Singleton konekcija i inicijalizacija šeme
│   ├── model/        # Domenski entiteti i enum tipovi (Builder na Kvar)
│   ├── observer/     # Observer šablon za automatska obaveštenja
│   ├── repository/   # JDBC CRUD, optimizovani JOIN upiti, SQLi demo
│   ├── security/     # PBKDF2 heširanje lozinki sa solju
│   ├── service/      # Poslovna logika (Auth, Kvar, Glasanje)
│   └── validation/   # Validacija ulaza i napredni regularni izrazi
└── src/test/java/rs/metropolitan/se201/kvarzgrada/
    └── KvarZgradaTest.java
```

## Način davanja doprinosa (Contributing)

1. Napravite fork repozitorijuma i kreirajte novu feature granu (`git checkout -b feature/naziv-funkcionalnosti`).
2. Implementirajte izmene poštujući slojevitu strukturu i pravila validacije ulaza.
3. Dodajte odgovarajuće JUnit 5 testove i uverite se da svi testovi prolaze bez greške.
4. Pošaljite Pull Request sa jasnim opisom izmena i referencom na funkcionalni zahtev (`FZ-XX`).

## Licenca

Ovaj projekat je objavljen pod **MIT licencom** — za detalje pogledati fajl [LICENSE](LICENSE).

## Istorija izmena README fajla

- **v1.0**: Inicijalni opis projekta, tehnologija i osnovnih uputstava za pokretanje.
- **v1.1**: Dodata uputstva za pokretanje JUnit 5 testova, pregled strukture projekta, uputstvo za doprinose i referenca na MIT licencu.
