package br.dev.detowhey.kafka_template.service;

import br.dev.detowhey.kafka_template.model.Person;
import br.dev.detowhey.kafka_template.repostiory.PersonRepository;
import br.dev.detowhey.kafka_template.test.FakerProvider;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class PersonServiceTest {

    private static final Faker FAKER = FakerProvider.getInstance();

    @Mock
    private PersonRepository personRepository;

    private PersonService personService;

    @BeforeEach
    void setUp() {
        personService = new PersonService(personRepository);
    }

    @Test
    void should_save_person_when_person_is_provided() {
        var person = Person.builder()
                .withId(FAKER.internet().uuid())
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .withCreatedAt(LocalDateTime.now())
                .build();

        when(personRepository.save(person)).thenReturn(person);

        var actual = personService.savePerson(person);
        assertThat(actual).usingRecursiveComparison().isEqualTo(person);
        verify(personRepository).save(person);
    }
}
