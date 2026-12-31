package br.dev.detowhey.kafka_template.messaging;

import br.dev.detowhey.kafka_template.dto.NumberDTO;
import br.dev.detowhey.kafka_template.validator.ObjectValidator;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class NumberConsumerTest {

    @Mock
    private ObjectValidator objectValidator;

    private NumberConsumer numberConsumer;

    @BeforeEach
    void setUp() {
        numberConsumer = new NumberConsumer(objectValidator);
    }

    @Test
    void should_validate_numberDTO_when_consumer_is_executed() {
        var numberDTO = new NumberDTO((short) 1);
        var consumer = numberConsumer.validateNumber();

        assertThatCode(() -> consumer.accept(numberDTO))
                .doesNotThrowAnyException();

    }

    @ParameterizedTest(name = "When number is {0}")
    @ValueSource(shorts = {-1, 0})
    void should_propagate_constraintViolationException_when_numberDTO_is_invalid(short invalidNumber) {
        var numberDTO = new NumberDTO(invalidNumber);

        doThrow(new ConstraintViolationException(Set.of()))
                .when(objectValidator).validate(numberDTO);

        var consumer = numberConsumer.validateNumber();
        assertThatExceptionOfType(ConstraintViolationException.class)
                .isThrownBy(() -> consumer.accept(numberDTO));
    }
}
