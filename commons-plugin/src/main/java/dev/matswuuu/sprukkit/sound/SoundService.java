package dev.matswuuu.sprukkit.sound;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SoundService {

    SoundConfiguration soundConfiguration;

    public boolean isDisabled(String sound) {
        var disable = soundConfiguration.getDisable();
        return disable.contains(sound) || disable.contains(SoundConfiguration.DISABLE_ALL);
    }

}
