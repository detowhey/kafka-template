package br.dev.detowhey.kafka_template;

import br.dev.detowhey.kafka_template.test.MongoTestConfig;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.test.context.EmbeddedKafka;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1)
@Import(MongoTestConfig.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class KafkaTemplateApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void should_context_is_not_null() {
        assertThat(applicationContext).isNotNull();
    }
}
