package rs.metropolitan.se201.kvarzgrada.validation;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Validacija ulaza i napredni regularni izrazi (P4-EO5).
 */
public final class InputValidator {
    // RFC-kompatibilan email obrazac
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    // Srpski mobilni telefon: +3816... ili 06...
    private static final Pattern TELEFON_PATTERN = Pattern.compile(
            "^(\\+381|0)6[0-9]{7,8}$");

    // Jaka lozinka sa lookahead proverama: min 8 znakova, malo slovo, veliko slovo, cifra, specijalan znak
    private static final Pattern JAKA_LOZINKA_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,64}$");

    // Šifra zgrade: npr. BG-104 ili NI-023/A
    private static final Pattern SIFRA_ZGRADE_PATTERN = Pattern.compile(
            "^[A-Z]{2,4}-\\d{3,4}(/[A-Z0-9]{1,3})?$");

    // Zabrana osnovnih SQL meta-sekvenci u pretrazi (dodatni sloj odbrane uz PreparedStatement)
    private static final Pattern OPASAN_UNOS_PATTERN = Pattern.compile(
            "(?i)(--|;|/\\*|\\*/|\\b(DROP|DELETE|UNION|SELECT|INSERT|UPDATE)\\b)");

    private InputValidator() {}

    public static void validirajEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Neispravan format e-mail adrese: " + email);
        }
    }

    public static void validirajTelefon(String telefon) {
        if (telefon == null || !TELEFON_PATTERN.matcher(telefon.trim()).matches()) {
            throw new IllegalArgumentException("Neispravan format telefona (očekivano +3816... ili 06...): " + telefon);
        }
    }

    public static void validirajLozinku(String lozinka) {
        if (lozinka == null || !JAKA_LOZINKA_PATTERN.matcher(lozinka).matches()) {
            throw new IllegalArgumentException(
                    "Lozinka mora imati 8–64 znaka, bar jedno veliko slovo, malo slovo, cifru i specijalan znak.");
        }
    }

    public static void validirajSifruZgrade(String sifra) {
        if (sifra == null || !SIFRA_ZGRADE_PATTERN.matcher(sifra.trim()).matches()) {
            throw new IllegalArgumentException("Neispravna šifra zgrade (npr. BG-104 ili NI-023/A): " + sifra);
        }
    }

    public static void validirajTekst(String vrednost, String nazivPolja, int minDuzina, int maxDuzina) {
        if (vrednost == null || vrednost.trim().length() < minDuzina || vrednost.trim().length() > maxDuzina) {
            throw new IllegalArgumentException(
                    String.format("Polje '%s' mora imati između %d i %d znakova.", nazivPolja, minDuzina, maxDuzina));
        }
    }

    public static void validirajPozitivanIznos(BigDecimal iznos, String nazivPolja) {
        if (iznos == null || iznos.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Polje '" + nazivPolja + "' ne sme biti negativno.");
        }
    }

    public static boolean sadrziOpasanSqlObrazac(String unos) {
        return unos != null && OPASAN_UNOS_PATTERN.matcher(unos).find();
    }
}
