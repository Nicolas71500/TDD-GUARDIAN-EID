package fr.santa.eid;

import java.util.Optional;

public final class Eid {

    private static final int LENGTH = 8;

    private Eid() {
    }

    public static Optional<Eid> parse(String candidate) {
        if (candidate.length() != LENGTH || !candidate.matches("[0-9]*")) {
            return Optional.empty();
        }
        return Optional.of(new Eid());
    }
}
