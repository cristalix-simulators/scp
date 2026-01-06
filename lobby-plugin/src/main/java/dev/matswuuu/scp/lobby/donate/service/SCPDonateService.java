package dev.matswuuu.scp.lobby.donate.service;

import dev.matswuuu.scp.lobby.donate.configuration.SPCDonateConfiguration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCPDonateService {

    SPCDonateConfiguration donateConfiguration;

    public boolean isDonate(String key) {
        return donateConfiguration.getItems().containsKey(key);
    }

}
