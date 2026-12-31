package br.dev.detowhey.kafka_template.validator;

import br.dev.detowhey.kafka_template.dto.PersonDTO;
import br.dev.detowhey.kafka_template.test.FakerProvider;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class ObjectValidatorTest {

    private static final Faker FAKER = FakerProvider.getInstance();
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private final ObjectValidator objectValidator = new ObjectValidator(VALIDATOR);

    @Test
    void should_validate_object_when_all_fields_are_valid() {
        var personDTO = PersonDTO.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        assertThatCode(() -> objectValidator.validate(personDTO))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "When name is \"{0}\" and age is {1}")
    @CsvSource({
            "'', 0",
            "' ', 0",
            "'', -1",
            "' ', -1"
    })
    void should_throw_constraintViolationException_when_object_has_invalid_fields(String invalidName, int invalidAge) {
        var personDTO = PersonDTO.builder()
                .withName(invalidName)
                .withAge(invalidAge)
                .build();

        assertThatExceptionOfType(ConstraintViolationException.class)
                .isThrownBy(() -> objectValidator.validate(personDTO));
    }
}
