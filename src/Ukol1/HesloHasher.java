package Ukol1;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class HesloHasher {
    private static final int ITERACE = 600_000;
    private static final int DELKA_KLICE_BITU = 256;
    private static final int DELKA_SOLI_BAJTU = 16;

    private final SecureRandom nahodnyGenerator = new SecureRandom();

    public ZaznamHesla zahashuj(char[] heslo) {
        byte[] sul = new byte[DELKA_SOLI_BAJTU];
        nahodnyGenerator.nextBytes(sul);
        byte[] hash = odvodKlic(heslo, sul);
        return new ZaznamHesla(Base64.getEncoder().encodeToString(sul),
                Base64.getEncoder().encodeToString(hash));
    }

    public boolean over(char[] heslo, String kodovanaSul, String kodovanyHash) {
        try {
            byte[] sul = Base64.getDecoder().decode(kodovanaSul);
            byte[] ocekavanyHash = Base64.getDecoder().decode(kodovanyHash);
            if (sul.length != DELKA_SOLI_BAJTU
                    || ocekavanyHash.length != DELKA_KLICE_BITU / 8) {
                return false;
            }
            return MessageDigest.isEqual(ocekavanyHash, odvodKlic(heslo, sul));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public boolean jePlatnyZaznam(String kodovanaSul, String kodovanyHash) {
        try {
            return Base64.getDecoder().decode(kodovanaSul).length == DELKA_SOLI_BAJTU
                    && Base64.getDecoder().decode(kodovanyHash).length == DELKA_KLICE_BITU / 8;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] odvodKlic(char[] heslo, byte[] sul) {
        PBEKeySpec specifikace = new PBEKeySpec(heslo, sul, ITERACE, DELKA_KLICE_BITU);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(specifikace)
                    .getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 není v tomto prostředí dostupné.", e);
        } finally {
            specifikace.clearPassword();
        }
    }

    public record ZaznamHesla(String sul, String hash) {
    }
}
