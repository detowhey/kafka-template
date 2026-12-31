package br.dev.detowhey.kafka_template.configuration;

import br.dev.detowhey.kafka_template.test.FakerProvider;
import net.datafaker.Faker;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
public class DlqProducerInterceptorTest {

    private static final Faker FAKER = FakerProvider.getInstance();
    private static final String APPLICATION_NAME_VALUE = FAKER.app().name();
    private static final String APPLICATION_NAME = "application.name";
    public static final String REGISTER_PERSON_DLQ = "register-person-dlq";

    private final DlqProducerInterceptor interceptor = new DlqProducerInterceptor();

    @Test
    void should_add_application_name_header_when_topic_is_dlq() {
        interceptor.configure(Map.of(APPLICATION_NAME, APPLICATION_NAME_VALUE));
        var record = new ProducerRecord<Object, Object>(REGISTER_PERSON_DLQ, FAKER.lorem().sentence());

        var actual = interceptor.onSend(record);
        assertThat(actual.headers().lastHeader("application-name"))
                .isNotNull()
                .extracting(header -> new String(header.value(), UTF_8))
                .isEqualTo(APPLICATION_NAME_VALUE);
    }

    @Test
    void should_not_add_application_name_header_when_topic_is_not_dlq() {
        interceptor.configure(Map.of(APPLICATION_NAME, APPLICATION_NAME_VALUE));
        var record = new ProducerRecord<Object, Object>(FAKER.lorem().word(), FAKER.lorem().sentence());
        var actual = interceptor.onSend(record);
        assertThat(actual.headers().lastHeader("application-name")).isNull();
    }

    @Test
    void should_return_same_record_when_topic_is_dlq() {
        interceptor.configure(Map.of(APPLICATION_NAME, APPLICATION_NAME_VALUE));
        var record = new ProducerRecord<Object, Object>(REGISTER_PERSON_DLQ, FAKER.lorem().sentence());
        var actual = interceptor.onSend(record);
        assertThat(actual).isSameAs(record);
    }

    @Test
    void should_return_same_record_when_topic_is_not_dlq() {
        interceptor.configure(Map.of(APPLICATION_NAME, APPLICATION_NAME_VALUE));
        var record = new ProducerRecord<Object, Object>(FAKER.lorem().word(), FAKER.lorem().sentence());
        var actual = interceptor.onSend(record);
        assertThat(actual).isSameAs(record);
    }

    @Test
    void should_execute_onAcknowledgement_without_exception() {
        assertThatCode(() -> interceptor.onAcknowledgement(null, null))
                .doesNotThrowAnyException();
    }
}
