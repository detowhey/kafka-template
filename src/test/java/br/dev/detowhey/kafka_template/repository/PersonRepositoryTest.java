package br.dev.detowhey.kafka_template.repository;

import br.dev.detowhey.kafka_template.model.Person;
import br.dev.detowhey.kafka_template.repostiory.PersonRepository;
import br.dev.detowhey.kafka_template.test.FakerProvider;
import br.dev.detowhey.kafka_template.test.MongoTestConfig;
import net.datafaker.Faker;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@Import(MongoTestConfig.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class PersonRepositoryTest {

    private static final Faker FAKER = FakerProvider.getInstance();
    private static final String[] FIELDS_TO_IGNORE = {"createdAt", "id"};

    @Autowired
    private PersonRepository personRepository;

    @BeforeEach
    void setUp() {
        personRepository.deleteAll();
    }

    @Test
    void should_save_person_when_all_fields_are_provided() {
        var expected = Person.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        var actual = personRepository.save(expected);
        assertThat(actual)
                .usingRecursiveComparison()
                .ignoringFields(FIELDS_TO_IGNORE)
                .isEqualTo(expected);
    }

    @Test
    void should_find_person_by_id_when_person_exists() {
        var person = Person.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        var savedPerson = personRepository.save(person);
        var expected = Person.builder()
                .withId(savedPerson.id())
                .withAge(savedPerson.age())
                .withName(savedPerson.name())
                .withCreatedAt(savedPerson.createdAt())
                .build();

        var actual = personRepository.findById(savedPerson.id())
                .orElseThrow(() -> new RuntimeException("Not find person"));

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
    }

    @Test
    void should_return_empty_when_person_does_not_exist() {
        var person = Person.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        personRepository.save(person);

        var actual = personRepository.findById(FAKER.internet().uuid());
        assertThat(actual).isEmpty();
    }

    @Test
    void should_return_all_persons_when_persons_exist() {
        var firstPerson = Person.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        var secondPerson = Person.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        personRepository.saveAll(List.of(firstPerson, secondPerson));

        var actual = personRepository.findAll();
        assertThat(actual).usingRecursiveFieldByFieldElementComparator(
                        RecursiveComparisonConfiguration
                                .builder()
                                .withIgnoredFields(FIELDS_TO_IGNORE)
                                .build())
                .containsExactlyInAnyOrder(firstPerson, secondPerson);
    }

    @Test
    void should_delete_person_when_person_exists() {
        var person = Person.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        var savedPerson = personRepository.save(person);
        personRepository.deleteById(savedPerson.id());
        assertThat(personRepository.findAll()).isEmpty();
    }
}
