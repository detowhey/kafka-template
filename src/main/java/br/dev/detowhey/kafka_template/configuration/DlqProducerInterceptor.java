package br.dev.detowhey.kafka_template.configuration;

import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;

import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

public class DlqProducerInterceptor implements ProducerInterceptor<Object, Object> {

    private String applicationName;

    @Override
    public ProducerRecord<Object, Object> onSend(
            ProducerRecord<Object, Object> record
    ) {
        if ("register-person-dlq".equals(record.topic())) {
            record.headers().add("application-name",applicationName.getBytes(UTF_8));
        }

        return record;
    }

    @Override
    public void onAcknowledgement(
            RecordMetadata metadata,
            Exception exception
    ) {
    }

    @Override
    public void close() {
    }

    @Override
    public void configure(Map<String, ?> configs) {
        this.applicationName = String.valueOf(configs.get("application.name"));
    }
}
