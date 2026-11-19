package fr.santa.eid;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EidParseTest {

    @Test
    void an_empty_identifier_is_not_an_EID() {
        assertThat(Eid.parse("")).isEmpty();
    }

    @Test
    void a_well_formed_identifier_with_the_right_control_key_is_an_EID() {
        assertThat(Eid.parse("19800173")).isPresent();
    }

    @Test
    void an_identifier_shorter_than_8_characters_is_not_an_EID() {
        assertThat(Eid.parse("1980017")).isEmpty();
    }

    @Test
    void an_identifier_containing_a_letter_is_not_an_EID() {
        assertThat(Eid.parse("1980017A")).isEmpty();
    }

    @Test
    void an_identifier_with_a_sex_above_3_is_not_an_EID() {
        assertThat(Eid.parse("49800194")).isEmpty();
    }

    @Test
    void a_Gagna_elf_identifier_is_an_EID() {
        assertThat(Eid.parse("29800180")).isPresent();
    }

    @Test
    void an_identifier_with_a_sex_0_is_not_an_EID() {
        assertThat(Eid.parse("09800166")).isEmpty();
    }

    @Test
    void an_identifier_with_serial_number_000_is_not_an_EID() {
        assertThat(Eid.parse("19800074")).isEmpty();
    }

    @Test
    void an_identifier_with_a_wrong_control_key_is_not_an_EID() {
        assertThat(Eid.parse("19800172")).isEmpty();
    }
}
