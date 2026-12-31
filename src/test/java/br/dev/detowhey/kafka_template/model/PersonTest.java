package br.dev.detowhey.kafka_template.model;

import br.dev.detowhey.kafka_template.test.FakerProvider;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class PersonTest {

    private static final Faker FAKER = FakerProvider.getInstance();

    @Test
    void should_build_person_processed_when_all_fields_are_provided() {
        var id = FAKER.internet().uuid();
        var name = FAKER.name().fullName();
        var age = FAKER.number().positive();
        var createdAt = LocalDateTime.now();
        var expected = new Person(id, name, age, createdAt);

        var actual = Person.builder()
                .withId(id)
                .withName(name)
                .withAge(age)
                .withCreatedAt(createdAt)
                .build();

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void should_preserve_values_when_converting_with_to_builder() {
        var expected = Person.builder()
                .withId(FAKER.internet().uuid())
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .withCreatedAt(LocalDateTime.now())
                .build();

        var actual = expected.toBuilder().build();
        assertThat(actual)
                .usingRecursiveComparison()
                .isNotSameAs(expected)
                .isEqualTo(expected);
    }
}
