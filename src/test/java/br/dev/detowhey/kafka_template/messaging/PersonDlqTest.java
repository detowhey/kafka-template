package br.dev.detowhey.kafka_template.messaging;

import br.dev.detowhey.kafka_template.test.FakerProvider;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.integration.support.MessageBuilder;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class PersonDlqTest {

    private static final Faker FAKER = FakerProvider.getInstance();
    private final PersonDlq personDlq = new PersonDlq();

    @Test
    void should_process_message_when_headers_contain_string_values() {
        var headerName = FAKER.lorem().word();
        var headerValue = FAKER.lorem().sentence();
        var message = MessageBuilder
                .withPayload(FAKER.lorem().sentence())
                .setHeader(headerName, headerValue)
                .build();

        var consumer = personDlq.processPersonDlq();
        assertThatCode(() -> consumer.accept(message))
                .doesNotThrowAnyException();
    }

    @Test
    void should_process_message_when_headers_contain_byte_array_values() {
        var headerName = FAKER.lorem().word();
        var headerValue = FAKER.lorem().sentence();

        var message = MessageBuilder
                .withPayload(FAKER.lorem().sentence())
                .setHeader(headerName, headerValue.getBytes(UTF_8))
                .build();

        var consumer = personDlq.processPersonDlq();
        assertThatCode(() -> consumer.accept(message))
                .doesNotThrowAnyException();
    }

    @Test
    void should_process_message_when_headers_are_empty() {
        var message = MessageBuilder
                .withPayload(FAKER.lorem().sentence())
                .build();

        var consumer = personDlq.processPersonDlq();
        assertThatCode(() -> consumer.accept(message))
                .doesNotThrowAnyException();
    }
}
