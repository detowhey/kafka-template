package br.dev.detowhey.kafka_template.messaging;

import br.dev.detowhey.kafka_template.dto.NumberDTO;
import br.dev.detowhey.kafka_template.validator.ObjectValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class NumberConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumberConsumer.class);
    private final ObjectValidator objectValidator;

    public NumberConsumer(ObjectValidator objectValidator) {
        this.objectValidator = objectValidator;
    }

    @Bean
    public Consumer<NumberDTO> validateNumber() {
        return numberDTO -> {
            LOGGER.info("Number dto is {}", numberDTO);
            objectValidator.validate(numberDTO);
        };
    }
}
