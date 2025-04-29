package dev.matswuuu.scp.lobby.plugin;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "dev.matswuuu")
@ConfigurationPropertiesScan("dev.matswuuu")
@EnableReactiveMongoRepositories
@EnableAsync(proxyTargetClass = true)
@EnableScheduling
public class LobbyScpApplication {
}
