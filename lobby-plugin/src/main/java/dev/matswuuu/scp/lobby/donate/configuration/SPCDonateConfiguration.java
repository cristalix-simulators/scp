package dev.matswuuu.scp.lobby.donate.configuration;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@ConfigurationProperties("scp.donate")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SPCDonateConfiguration {

    Map<String, DonateItem> items;

}
