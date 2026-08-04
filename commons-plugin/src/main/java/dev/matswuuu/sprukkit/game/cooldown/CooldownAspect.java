package dev.matswuuu.sprukkit.game.cooldown;

import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.bukkit.command.CommandSender;
import org.springframework.core.convert.ConversionService;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

@Aspect
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CooldownAspect {

    private static final Collection<Class<?>> SUPPORTED_TYPES = Set.of(
            UUID.class,
            CommandSender.class,
            GamePlayer.class
    );

    ConversionService conversionService;
    CooldownService cooldownService;

    public CommandSender getSender(Object[] args) {
        CommandSender sender = null;
        for (var arg : args) {
            if (arg == null) continue;

            var supported = SUPPORTED_TYPES.stream()
                    .anyMatch(type -> type.isAssignableFrom(arg.getClass()));
            if (supported) sender = conversionService.convert(arg, CommandSender.class);
        }

        return sender;
    }

    @SneakyThrows
    @Around("@annotation(cooldown)")
    public Object onCooldownMethodInvoke(ProceedingJoinPoint proceedingJoinPoint, Cooldown cooldown) {
        var sender = getSender(proceedingJoinPoint.getArgs());
        if (sender == null) {
            log.warn("Method annotated with @Cooldown does not have a sender-convertable arg {}", proceedingJoinPoint.getSignature());
            return proceedingJoinPoint.proceed();
        }

        var name = sender.getName();
        var id = cooldown.id();
        if (cooldownService.hasCooldown(name, id)) {

            var message = cooldown.message();
            if (!message.isBlank()) {
                I18n.sendTranslatableMessage(sender, cooldown.message());
            }

            return null;
        } else {
            cooldownService.setCachedCooldown(name, id, cooldown.value(), cooldown.timeUnit());
            return proceedingJoinPoint.proceed();
        }
    }

}
