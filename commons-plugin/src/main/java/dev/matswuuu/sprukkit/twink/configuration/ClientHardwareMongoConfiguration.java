package dev.matswuuu.sprukkit.twink.configuration;

import com.mongodb.MongoClientSettings;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.mongo.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.SimpleReactiveMongoDatabaseFactory;

import java.util.List;

@ConditionalOnProperty("mongodb.hardware.enable")
@ConfigurationProperties(prefix = "mongodb")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClientHardwareMongoConfiguration {

    MongoProperties hardware;

    ReactiveMongoTemplate mongoTemplate;

    public ReactiveMongoTemplate getMongoTemplate() {
        if (mongoTemplate != null) return mongoTemplate;

        var connectionDetails = new PropertiesMongoConnectionDetails(hardware, null);
        var settings = MongoClientSettings.builder().build();
        var customizer = new StandardMongoClientSettingsBuilderCustomizer(connectionDetails, hardware.getUuidRepresentation());
        var client = new ReactiveMongoClientFactory(List.of(customizer)).createMongoClient(settings);
        var factory = new SimpleReactiveMongoDatabaseFactory(client, hardware.getDatabase());
        mongoTemplate = new ReactiveMongoTemplate(factory);
        return mongoTemplate;
    }

}
