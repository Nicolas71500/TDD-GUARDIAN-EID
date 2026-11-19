package fr.santa.eid;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EidParseTest {

    @Test
    void an_empty_identifier_is_not_an_EID() {
        assertThat(Eid.parse("")).isEmpty();
    }
}
