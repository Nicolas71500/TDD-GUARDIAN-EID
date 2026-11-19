package fr.santa.eid;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EidParseTest {

    @Test
    void an_empty_identifier_is_not_an_EID() {
        assertThat(Eid.parse("")).isEmpty();
    }

    @Test
    void a_missing_identifier_is_not_an_EID() {
        assertThat(Eid.parse(null)).isEmpty();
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

    @Test
    void an_identifier_with_the_smallest_control_key_01_is_an_EID() {
        assertThat(Eid.parse("19807301")).isPresent();
    }

    @Test
    void an_identifier_longer_than_8_characters_is_not_an_EID() {
        assertThat(Eid.parse("198001730")).isEmpty();
    }

    @Test
    void a_Catact_elf_identifier_is_an_EID() {
        assertThat(Eid.parse("39800187")).isPresent();
    }

    @Test
    void an_elf_born_in_year_00_has_an_EID() {
        assertThat(Eid.parse("10000106")).isPresent();
    }

    @Test
    void an_elf_born_in_year_99_has_an_EID() {
        assertThat(Eid.parse("19900143")).isPresent();
    }

    @Test
    void the_999th_elf_born_in_a_year_has_an_EID() {
        assertThat(Eid.parse("19899945")).isPresent();
    }

    @Test
    void an_identifier_whose_first_6_digits_are_a_multiple_of_97_has_control_key_97() {
        assertThat(Eid.parse("19797797")).isPresent();
    }

    @Test
    void an_identifier_with_control_key_00_is_not_an_EID() {
        assertThat(Eid.parse("19797700")).isEmpty();
    }
}
