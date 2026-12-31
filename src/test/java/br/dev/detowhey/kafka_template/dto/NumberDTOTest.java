package br.dev.detowhey.kafka_template.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class NumberDTOTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest(name = "When age is {0}")
    @ValueSource(shorts = {-1, 0})
    void should_fail_validation_when_number_is_not_positive(short invalid) {
        var numberDTO = new NumberDTO(invalid);
        var violations = VALIDATOR.validate(numberDTO);
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .anyMatch(path -> path.toString().equals("number"));
    }

    @Test
    void should_validation_when_number_is_positive() {
        var numberDTO = new NumberDTO((short) 1);
        var violations = VALIDATOR.validate(numberDTO);
        assertThat(violations).isEmpty();
    }
}
