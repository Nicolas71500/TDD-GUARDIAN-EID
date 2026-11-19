package fr.santa.eid;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class EidParseTest {

    static Stream<Arguments> validEids() {
        return Stream.of(
                arguments("19800173", "a Sloubi elf born in 98, serial 001"),
                arguments("29800180", "a Gagna elf"),
                arguments("39800187", "a Catact elf"),
                arguments("10000106", "an elf born in year 00"),
                arguments("19900143", "an elf born in year 99"),
                arguments("19899945", "the 999th elf born in a year"),
                arguments("19807301", "the smallest control key, 01"),
                arguments("19797797", "first 6 digits multiple of 97, control key 97")
        );
    }

    static Stream<Arguments> invalidEids() {
        return Stream.of(
                arguments("", "empty identifier"),
                arguments(null, "missing identifier"),
                arguments("1980017", "shorter than 8 characters"),
                arguments("198001730", "longer than 8 characters"),
                arguments("1980017A", "contains a letter"),
                arguments("09800166", "sex 0"),
                arguments("49800194", "sex above 3"),
                arguments("19800074", "serial number 000"),
                arguments("19800172", "wrong control key"),
                arguments("19797700", "control key 00")
        );
    }

    @ParameterizedTest(name = "{0} is an EID: {1}")
    @MethodSource("validEids")
    void is_an_EID(String candidate, String reason) {
        assertThat(Eid.parse(candidate)).isPresent();
    }

    @ParameterizedTest(name = "{0} is not an EID: {1}")
    @MethodSource("invalidEids")
    void is_not_an_EID(String candidate, String reason) {
        assertThat(Eid.parse(candidate)).isEmpty();
    }
}
