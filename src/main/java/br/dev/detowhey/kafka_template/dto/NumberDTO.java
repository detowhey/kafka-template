package br.dev.detowhey.kafka_template.dto;

import jakarta.validation.constraints.Positive;

public record NumberDTO(
        @Positive
        Short number
) {
}
