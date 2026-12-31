package br.dev.detowhey.kafka_template.messaging;

import br.dev.detowhey.kafka_template.dto.PersonDTO;
import br.dev.detowhey.kafka_template.dto.PersonProcessedDTO;
import br.dev.detowhey.kafka_template.model.Person;
import br.dev.detowhey.kafka_template.service.PersonService;
import br.dev.detowhey.kafka_template.test.FakerProvider;
import br.dev.detowhey.kafka_template.validator.ObjectValidator;
import jakarta.validation.ConstraintViolationException;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class PersonProcessorTest {

    private static final Faker FAKER = FakerProvider.getInstance();

    @Mock
    private PersonService personService;

    @Mock
    private ObjectValidator objectValidator;

    private PersonProcessor personProcessor;

    @BeforeEach
    void setUp() {
        personProcessor = new PersonProcessor(personService, objectValidator);
    }

    @Test
    void should_process_personDTO_when_all_fields_are_valid() {
        var name = FAKER.name().fullName();
        var age = FAKER.number().positive();
        var id = FAKER.internet().uuid();
        var createdAt = LocalDateTime.now();

        var personDTO = PersonDTO.builder()
                .withName(name)
                .withAge(age)
                .build();

        var person = Person.builder()
                .withId(id)
                .withName(name)
                .withAge(age)
                .withCreatedAt(createdAt)
                .build();

        var expected = PersonProcessedDTO.builder()
                .withId(id)
                .withName(name)
                .withAge(age)
                .withCreatedAt(createdAt)
                .build();

        when(personService.savePerson(org.mockito.ArgumentMatchers.any(Person.class)))
                .thenReturn(person);

        var actual = personProcessor.processPerson().apply(personDTO);

        assertThat(actual)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void should_throw_constraintViolationException_when_personDTO_is_invalid() {
        var personDTO = PersonDTO.builder()
                .withName("")
                .withAge(0)
                .build();

        doThrow(new ConstraintViolationException(Set.of()))
                .when(objectValidator).validate(personDTO);

        assertThatExceptionOfType(ConstraintViolationException.class)
                .isThrownBy(() -> personProcessor.processPerson().apply(personDTO));
    }

    @Test
    void should_propagate_exception_when_person_cannot_be_saved() {
        var personDTO = PersonDTO.builder()
                .withName(FAKER.name().fullName())
                .withAge(FAKER.number().positive())
                .build();

        var exception = new RuntimeException("Error saving person");

        when(personService.savePerson(org.mockito.ArgumentMatchers.any(Person.class)))
                .thenThrow(exception);

        assertThatExceptionOfType(RuntimeException.class)
                .isThrownBy(() -> personProcessor.processPerson().apply(personDTO))
                .isSameAs(exception);

    }
}
