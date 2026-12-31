package br.dev.detowhey.kafka_template.converter;

import br.dev.detowhey.kafka_template.dto.PersonDTO;
import br.dev.detowhey.kafka_template.dto.PersonProcessedDTO;
import br.dev.detowhey.kafka_template.model.Person;
import br.dev.detowhey.kafka_template.test.FakerProvider;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class PersonConverterTest {

    private static final Faker FAKER = FakerProvider.getInstance();

    @Test
    void should_convert_personDTO_to_person_when_all_fields_are_provided() {
        var name = FAKER.name().fullName();
        var age = FAKER.number().positive();
        var expected = Person.builder()
                .withAge(age)
                .withName(name)
                .build();

        var dto = PersonDTO.builder()
                .withName(name)
                .withAge(age)
                .build();

        var actual = PersonConverter.toPerson(dto);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void should_convert_person_to_personProcessedDTO_when_all_fields_are_provided() {
        var id = UUID.randomUUID().toString();
        var name = FAKER.name().fullName();
        var age = FAKER.number().positive();
        var createdAt = LocalDateTime.now();
        var expected = PersonProcessedDTO.builder()
                .withId(id)
                .withName(name)
                .withAge(age)
                .withCreatedAt(createdAt)
                .build();

        var person = Person.builder()
                .withId(id)
                .withName(name)
                .withAge(age)
                .withCreatedAt(createdAt)
                .build();

        var actual = PersonConverter.toPersonProcessedDTO(person);
        assertThat(actual)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }
}
