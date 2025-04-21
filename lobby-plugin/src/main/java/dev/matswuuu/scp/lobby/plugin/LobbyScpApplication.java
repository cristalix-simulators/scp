package dev.matswuuu.scp.lobby.plugin;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
        scanBasePackages = "dev.matswuuu",
        exclude = MongoAutoConfiguration.class
)
@ConfigurationPropertiesScan("dev.matswuuu")
//@EnableReactiveMongoRepositories
@EnableAsync(proxyTargetClass = true)
@EnableScheduling
public class LobbyScpApplication {
}
