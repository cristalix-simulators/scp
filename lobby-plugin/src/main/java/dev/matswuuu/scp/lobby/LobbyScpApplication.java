package dev.matswuuu.scp.lobby;

import dev.matswuuu.scp.lobby.player.repository.SCPGamePlayerMongoRepository;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "dev.matswuuu")
@ConfigurationPropertiesScan("dev.matswuuu")
@EnableReactiveMongoRepositories(basePackages = "dev.matswuuu")
@EnableAsync(proxyTargetClass = true)
@EnableScheduling
public class LobbyScpApplication {

}
