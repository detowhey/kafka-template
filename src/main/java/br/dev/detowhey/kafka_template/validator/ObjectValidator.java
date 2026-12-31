package br.dev.detowhey.kafka_template.validator;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ObjectValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(ObjectValidator.class);
    private static final String LOG_ERROR_MESSAGE = "Validation error - property: {}, value: {}, message: {}";
    private final Validator validator;

    public ObjectValidator(Validator validator) {
        this.validator = validator;
    }

    public <T> void validate(T object) {
        var violations = validator.validate(object);

        if (!violations.isEmpty()) {
            violations.forEach(violation ->
                    LOGGER.error(LOG_ERROR_MESSAGE, violation.getPropertyPath(), violation.getInvalidValue(), violation.getMessage()));
            throw new ConstraintViolationException(violations);
        }
    }
}
