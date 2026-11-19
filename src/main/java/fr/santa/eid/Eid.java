package fr.santa.eid;

import java.util.Optional;
import java.util.regex.Pattern;

public final class Eid {

    private static final Pattern EIGHT_DIGITS = Pattern.compile("[0-9]{8}");

    private Eid() {
    }

    public static Optional<Eid> parse(String candidate) {
        if (!EIGHT_DIGITS.matcher(candidate).matches() || !hasKnownSex(candidate)) {
            return Optional.empty();
        }
        return Optional.of(new Eid());
    }

    private static boolean hasKnownSex(String candidate) {
        return candidate.charAt(0) >= '1' && candidate.charAt(0) <= '3';
    }
}
