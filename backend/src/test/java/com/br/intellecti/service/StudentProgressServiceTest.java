package com.br.intellecti.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class StudentProgressServiceTest {

    @ParameterizedTest
    @CsvSource({
            "gone, gone",
            "Gone., gone",
            "' Gone. ', gone",
            "  GONE  , gone",
            "have  gone, have gone",
            "está, esta",
            "I have eaten!, i have eaten"
    })
    void answersMatchIgnoringCaseAccentsSpacesAndFinalPunctuation(String given, String expected) {
        assertThat(StudentProgressService.answersMatch(given, expected)).isTrue();
    }

    @Test
    void differentAnswersDoNotMatch() {
        assertThat(StudentProgressService.answersMatch("went", "gone")).isFalse();
        assertThat(StudentProgressService.answersMatch(null, "gone")).isFalse();
    }

    @Test
    void percentageIsRoundedToOneDecimalAndZeroWhenThereIsNoContent() {
        assertThat(StudentProgressService.calculatePercentage(0, 0)).isZero();
        assertThat(StudentProgressService.calculatePercentage(1, 3)).isEqualTo(33.3);
        assertThat(StudentProgressService.calculatePercentage(2, 3)).isEqualTo(66.7);
        assertThat(StudentProgressService.calculatePercentage(4, 4)).isEqualTo(100.0);
    }
}
