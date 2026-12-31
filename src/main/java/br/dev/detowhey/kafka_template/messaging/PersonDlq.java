package br.dev.detowhey.kafka_template.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

@Component
public class PersonDlq {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersonDlq.class);

    @Bean
    public Consumer<Message<?>> processPersonDlq() {
        return message -> {
            var headers = message.getHeaders();
            headers.forEach((key, value) -> {
                var headerValue = this.getHeaderValue(value);
                LOGGER.info("DLQ Header - {}: {}", key, headerValue);
            });
        };
    }

    private String getHeaderValue(Object value) {
        return value instanceof byte[]
                ? new String((byte[]) value, StandardCharsets.UTF_8)
                : String.valueOf(value);
    }
}
