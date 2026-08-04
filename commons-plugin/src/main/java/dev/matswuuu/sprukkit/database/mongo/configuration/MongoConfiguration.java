package dev.matswuuu.sprukkit.database.mongo.configuration;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.mongo.*;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.convert.CustomConversions;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.core.mapping.MongoSimpleTypes;

import java.util.HashSet;

@ConditionalOnProperty("spring.data.mongodb.host")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MongoConfiguration {

    @Bean
    public CustomConversions customConversions(ApplicationContext context) {
        var converters = new HashSet<>() {{
            addAll(context.getBeansWithAnnotation(ReadingConverter.class).values());
            addAll(context.getBeansWithAnnotation(WritingConverter.class).values());
        }};
        var storeConversions = CustomConversions.StoreConversions.of(MongoSimpleTypes.HOLDER, converters);
        return new CustomConversions(storeConversions, converters);
    }

    @Bean
    public MappingMongoConverter mappingMongoConverter(ReactiveMongoDatabaseFactory databaseFactory,
                                                       CustomConversions customConversions,
                                                       MongoMappingContext mappingContext) {
        var converter = new MappingMongoConverter(NoOpDbRefResolver.INSTANCE, mappingContext);
        converter.setCustomConversions(customConversions);
        converter.setCodecRegistryProvider(databaseFactory);
        return converter;
    }

}
