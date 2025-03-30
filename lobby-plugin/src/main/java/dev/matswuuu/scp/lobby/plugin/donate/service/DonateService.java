package dev.matswuuu.scp.lobby.plugin.donate.service;

import dev.matswuuu.scp.lobby.plugin.donate.configuration.DonateConfiguration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DonateService {

    DonateConfiguration donateConfiguration;

    public boolean isDonate(String key) {
        return donateConfiguration.getItems().containsKey(key);
    }

}
