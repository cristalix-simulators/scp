package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.multiarena.configuration.multiarena.LobbyProperties;
import dev.matswuuu.sprukkit.multiarena.data.arena.ArenaProperties;
import dev.matswuuu.sprukkit.multiarena.service.queue.impl.QueueServiceImpl;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.stereotype.Component;
import ru.cristalix.core.hub.HubData;
import ru.cristalix.core.hub.HubItem;
import ru.cristalix.core.hub.HubService;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.core.karma.KarmaService;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.nbt.v1_12_R1.NbtString;
import ru.cristalix.core.realm.IRealmService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Test {

    IMultiArenaService arenaService;
    GameWorldService gameWorldService;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
    }

    @PostConstruct
    public void a() {
//        ArenaPro
//        arenaService.joinQueue()
//        arenaService.createArenaRequest()
    }

}
