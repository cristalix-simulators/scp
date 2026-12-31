package dev.matswuuu.scp.mapgen;

import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MapGeneratorConfigServiceTest {

    @Test
    @DisplayName("binds scp.mapGenerator via ConfigService from classpath resources")
    void bindsViaConfigService() {
        var service = new ConfigurationService(JsonMapper.builder().build(), ConfigFormatRegistry.defaultRegistry());
        service.registerProvider(new ClasspathConfigProvider("config"));
        var supplier = service.registerConfig(MapGeneratorConfig.class, MapGeneratorConfig.CONFIG_KEY);
        service.setProfiles("test");
        service.reload();

        var config = supplier.get();
        assertThat(config.getTargetDir()).isEqualTo("/server/maps");
        assertThat(config.getMaps())
                .containsEntry("jungled", List.of("classpath:/config/rooms/jungled/map.json"));
    }
}
