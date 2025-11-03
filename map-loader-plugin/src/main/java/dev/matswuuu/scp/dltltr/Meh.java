package dev.matswuuu.scp.dltltr;

import dev.matswuuu.scp.plugin.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.plugin.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.plugin.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import org.bukkit.inventory.ItemStack;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Component
public class Meh implements SessionPlayerService, SCP207Manager, SCP268Manager, SCP428VManager, GamePlayerRepository<GamePlayer> {

    @Bean
    public Function<UUID, GamePlayer> gamePlayerCreateFunction() {
        return _ -> null;
    }

    @Override
    public void addEffect(SCPPlayer scpPlayer, ItemStack itemStack) {

    }

    @Override
    public void activate(SCPPlayer scpPlayer, ItemStack itemStack) {

    }

    @Override
    public void travel(SCPPlayer scpPlayer, ItemStack itemStack) {

    }

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        return null;
    }

    @Override
    public Optional<GamePlayer> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public <S extends GamePlayer> S save(S entity) {
        return null;
    }
}
