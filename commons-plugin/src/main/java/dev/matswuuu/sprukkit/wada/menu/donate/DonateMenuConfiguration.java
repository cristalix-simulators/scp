package dev.matswuuu.sprukkit.wada.menu.donate;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.core.donate.configuration.DonateConfiguration;
import dev.matswuuu.sprukkit.util.MapCleaner;
import dev.matswuuu.sprukkit.wada.menu.donate.commad.DonateMenuCommand;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.DonateObjectCustomizer;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.coupons.ICouponsService;

import java.util.Map;

@ConfigurationProperties("sprukkit.wada.menu.donate")
@Configuration
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateMenuConfiguration {

    Map<String, Object> settings;

    public void setSettings(Map<String, Object> settings) {
        this.settings = MapCleaner.convert(settings);
    }

    @ConditionalOnProperty(prefix = "sprukkit.wada.menu.donate", name = "enabled")
    @Bean
    public DonateSettings donateSettings(ObjectMapper objectMapper) {
        return objectMapper.convertValue(settings, DonateSettings.class);
    }

    @ConditionalOnBean(DonateSettings.class)
    @Bean
    public DonateMenuCommand donateMenuCommand(WadaAddons wadaAddons) {
        return new DonateMenuCommand(wadaAddons);
    }

    @ConditionalOnMissingBean(DonateObjectCustomizer.class)
    @Bean
    public DonateObjectCustomizer donateObjectCustomizer(ICouponsService couponsService,
                                                         DonateConfiguration donateConfiguration) {
        return (player, donateObject) -> {
            var discount = couponsService.getDiscount(player.getUniqueId()) +
                    (int) (donateConfiguration.getGlobalDiscount() * 100);
            if (discount == 0) return false;

            var discountPercent = discount / 100D;
            var discountTag = new TagData()
                    .setEmoji("-" + discount + "%")
                    .setText("\uE109 Скидка")
                    .setTooltip("Скидка");

            if (donateObject instanceof DonateItemData donateItemData) {
                donateItemData.setDiscount(discountPercent);
                donateItemData.getTags().add(discountTag);
                return true;
            }

            return false;
        };
    }

}
