package br.dev.detowhey.kafka_template.dto;

import br.dev.detowhey.kafka_template.test.FakerProvider;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.apache.commons.lang3.StringUtils.SPACE;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class PersonDTOTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();
    private static final Faker FAKER = FakerProvider.getInstance();

    @Test
    void should_build_personDTO_when_all_fields_are_provided() {
        var name = FAKER.name().fullName();
        var age = FAKER.number().positive();
        var expected = new PersonDTO(name, age);

        var actual = PersonDTO.builder()
                .withName(name)
                .withAge(age)
                .build();

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void should_preserve_values_when_converting_with_to_builder() {
        var expected = PersonDTO.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        var actual = expected.toBuilder().build();
        assertThat(actual)
                .usingRecursiveComparison()
                .isNotSameAs(expected)
                .isEqualTo(expected);
    }

    @Test
    void should_build_valid_personDTO_when_all_fields_are_valid() {
        var personDTO = PersonDTO.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        var violations = VALIDATOR.validate(personDTO);
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest(name = "When name is \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = SPACE)
    void should_fail_validation_when_name_is_blank(String invalidName) {
        var personDTO = PersonDTO.builder()
                .withName(invalidName)
                .build();

        var violations = VALIDATOR.validate(personDTO);
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .anyMatch(path -> path.toString().equals("name"));
    }

    @ParameterizedTest(name = "When age is {0}")
    @ValueSource(ints = {-1, 0})
    void should_fail_validation_when_age_is_not_positive(int invalidAge) {
        var personDTO = PersonDTO.builder()
                .withName(FAKER.name().fullName())
                .withAge(invalidAge)
                .build();

        var violations = VALIDATOR.validate(personDTO);
        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .anyMatch(path -> path.toString().equals("age"));
    }
}
