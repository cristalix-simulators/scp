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
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Component
public class Meh implements SessionPlayerService, SCP207Manager, SCP268Manager, SCP428VManager, GamePlayerRepository<GamePlayer> {

    @Bean
    public Function<UUID, GamePlayer> gamePlayerCreateFunction() {
        return G::new;
    }

    @Override
    public void addEffect(SCPPlayer scpPlayer, ItemStack itemStack) {

    }

    @Override
    public void removeEffect(SCPPlayer scpPlayer) {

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
    public void updateTagsFor(SCPPlayer viewer) {

    }

    @Override
    public void updateTagsOf(SCPPlayer target) {

    }

    @Override
    public void setNameTags(SCPPlayer scpPlayer, List<String> tags) {

    }

    @Override
    public <S extends GamePlayer> Mono<S> save(S gamePlayer) {
        return Mono.just(gamePlayer);
    }

    @Override
    public Mono<GamePlayer> findById(UUID playerId) {
        return Mono.just(new G(playerId));
    }


    public static class G extends GamePlayer {

        public G(UUID id) {
            super(id);
        }
    }

}
