package dev.matswuuu.sprukkit.core.configuration;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import ru.cristalix.core.network.ISocketClient;

@ConfigurationProperties("sprukkit.core.socket")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SocketClientConfiguration {

    String towerIp = System.getenv("TOWER_IP");
    int towerPort = Integer.parseInt(System.getenv().getOrDefault("TOWER_PORT", "0"));
    CoreCredentials coreCredentials = CoreCredentials.fromEnvironment();

    @DependsOn("coreTaskScheduler")
    @ConditionalOnMissingBean
    @Bean
    public ISocketClient socketClient(AbstractSpringPlugin plugin) {
//        PacketNameHelper.defaultInit();
//
//        var socketClient = new SocketClient(plugin.getLogger());
//        socketClient.setAutoReconnect(true);
//        socketClient.connect(towerIp, towerPort, coreCredentials);
//        socketClient.waitForHandshake();
//        return socketClient;
        return ISocketClient.get();
    }


}
