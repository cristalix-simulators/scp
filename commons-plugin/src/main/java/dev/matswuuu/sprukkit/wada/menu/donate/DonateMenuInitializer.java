package dev.matswuuu.sprukkit.wada.menu.donate;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.DonateObjectCustomizer;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@ConditionalOnBean(name = {
        "wadaAddons",
        "donateSettings",
        "balanceProvider",
        "donateObjectCustomizer"
})
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DonateMenuInitializer {

    WadaAddons wadaAddons;
    DonateSettings donateSettings;
    @Qualifier("balanceProvider")
    Function<UUID, CompletableFuture<BalanceData>> balanceProvider;
    @Qualifier("donateObjectCustomizer")
    DonateObjectCustomizer donateObjectCustomizer;

    @PostConstruct
    public void init() {
        var donateMenu = wadaAddons.getMenuManager().getDonateMenu();
        donateMenu.setDonateSettings(donateSettings);
        donateMenu.setBalanceProvider(balanceProvider);
        donateMenu.setDonateCustomizer(donateObjectCustomizer);
    }

}
