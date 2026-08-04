package dev.matswuuu.sprukkit.message.validator;

import jakarta.validation.Validator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class JakartaPayloadValidator implements PayloadValidator {

    Validator validator;

    @Override
    public boolean isValid(Player player, String channel, Object message) {
        var violations = validator.validate(message);
        if (violations.isEmpty()) return true;

        log.error("Message validation from {} failed. Channel: {}, violations {}",
                player.getUniqueId(), channel, violations);
        return false;
    }

}
