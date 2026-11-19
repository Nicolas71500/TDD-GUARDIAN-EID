package fr.santa.eid;

import java.util.Optional;
import java.util.regex.Pattern;

public final class Eid {

    private static final Pattern EIGHT_DIGITS = Pattern.compile("[0-9]{8}");

    private Eid() {
    }

    public static Optional<Eid> parse(String candidate) {
        if (!EIGHT_DIGITS.matcher(candidate).matches()
                || !hasKnownSex(candidate)
                || !hasSerialNumber(candidate)
                || Integer.parseInt(candidate.substring(6, 8)) != 97 - Integer.parseInt(candidate.substring(0, 6)) % 97) {
            return Optional.empty();
        }
        return Optional.of(new Eid());
    }

    private static boolean hasKnownSex(String candidate) {
        char sex = candidate.charAt(0);
        return sex >= '1' && sex <= '3';
    }

    private static boolean hasSerialNumber(String candidate) {
        return !candidate.substring(3, 6).equals("000");
    }
}
