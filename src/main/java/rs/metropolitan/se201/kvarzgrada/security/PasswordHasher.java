package rs.metropolitan.se201.kvarzgrada.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Bezbedno heširanje lozinki korišćenjem PBKDF2WithHmacSHA256 i slučajne soli (NFZ-03).
 */
public final class PasswordHasher {
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {}

    public static String generisiSo() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hesiraj(String lozinka, String soBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(soBase64);
            PBEKeySpec spec = new PBEKeySpec(lozinka.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Greška pri heširanju lozinke", e);
        }
    }

    public static boolean proveri(String lozinka, String soBase64, String ocekivaniHash) {
        String izracunati = hesiraj(lozinka, soBase64);
        return izracunati.equals(ocekivaniHash);
    }
}
