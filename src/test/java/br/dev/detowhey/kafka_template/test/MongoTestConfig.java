package br.dev.detowhey.kafka_template.test;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class MongoTestConfig {

    @Bean(destroyMethod = "shutdown")
    public MongoServer mongoServer() {
        var mongoServer = new MongoServer(new MemoryBackend());
        mongoServer.bind();
        return mongoServer;
    }

    @Bean
    public MongoClient mongoClient(MongoServer mongoServer) {
        return MongoClients.create(mongoServer.getConnectionString());
    }
}
