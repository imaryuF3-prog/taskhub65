package task.common;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {
    private static final int SALT_BYTES = 8;
    private static final int HASH_BYTES = 16;
    private static final int ITERATIONS = 600_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    public String hash(char[] password) throws GeneralSecurityException {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt);
        byte[] packed = Arrays.copyOf(salt, SALT_BYTES + HASH_BYTES);
        System.arraycopy(derived, 0, packed, SALT_BYTES, HASH_BYTES);
        try {
            return Base64.getEncoder().encodeToString(packed);
        } finally {
            Arrays.fill(derived, (byte) 0);
            Arrays.fill(packed, (byte) 0);
        }
    }

    public boolean matches(char[] password, String stored) throws GeneralSecurityException {
        if (stored == null || stored.length() != 32) {
            return false;
        }
        byte[] packed;
        try {
            packed = Base64.getDecoder().decode(stored);
        } catch (IllegalArgumentException invalid) {
            return false;
        }
        if (packed.length != SALT_BYTES + HASH_BYTES) {
            return false;
        }
        byte[] expected = Arrays.copyOfRange(packed, SALT_BYTES, packed.length);
        byte[] actual = derive(password, Arrays.copyOf(packed, SALT_BYTES));
        try {
            return MessageDigest.isEqual(expected, actual);
        } finally {
            Arrays.fill(packed, (byte) 0);
            Arrays.fill(expected, (byte) 0);
            Arrays.fill(actual, (byte) 0);
        }
    }

    private byte[] derive(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_BYTES * Byte.SIZE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
