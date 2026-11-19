package fr.santa.eid;

import java.util.Optional;
import java.util.regex.Pattern;

public final class Eid {

    private static final Pattern EIGHT_DIGITS = Pattern.compile("[0-9]{8}");
    private static final int KEY_START = 6;
    private static final int CONTROL_MODULUS = 97;

    private Eid() {
    }

    public static Optional<Eid> parse(String candidate) {
        if (candidate == null
                || !EIGHT_DIGITS.matcher(candidate).matches()
                || !hasKnownSex(candidate)
                || !hasSerialNumber(candidate)
                || !hasValidControlKey(candidate)) {
            return Optional.empty();
        }
        return Optional.of(new Eid());
    }

    private static boolean hasKnownSex(String candidate) {
        char sex = candidate.charAt(0);
        return sex >= '1' && sex <= '3';
    }

    private static boolean hasSerialNumber(String candidate) {
        return !candidate.substring(3, KEY_START).equals("000");
    }

    private static boolean hasValidControlKey(String candidate) {
        int body = Integer.parseInt(candidate.substring(0, KEY_START));
        int key = Integer.parseInt(candidate.substring(KEY_START));
        return key == CONTROL_MODULUS - body % CONTROL_MODULUS;
    }
}
