package dev.matswuuu.scp.lobby.twink.configuration;

import com.mongodb.MongoClientSettings;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.mongo.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;

import java.util.List;

@ConfigurationProperties(prefix = "mongodb")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClientHardwareMongoConfiguration {

    MongoProperties hardware;

    MongoTemplate mongoTemplate;

    public MongoTemplate getMongoTemplate() {
        if (mongoTemplate != null) return mongoTemplate;

        var connectionDetails = new PropertiesMongoConnectionDetails(hardware, null);
        var settings = MongoClientSettings.builder().build();
        var customizer = new StandardMongoClientSettingsBuilderCustomizer(connectionDetails, hardware.getUuidRepresentation());
        var client = new MongoClientFactory(List.of(customizer)).createMongoClient(settings);
        var factory = new SimpleMongoClientDatabaseFactory(client, hardware.getDatabase());
        mongoTemplate = new MongoTemplate(factory);
        return mongoTemplate;
    }

}
