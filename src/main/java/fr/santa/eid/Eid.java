package fr.santa.eid;

import java.util.Optional;

public final class Eid {

    private Eid() {
    }

    public static Optional<Eid> parse(String candidate) {
        if (candidate.length() != 8) {
            return Optional.empty();
        }
        return Optional.of(new Eid());
    }
}
