package dev.matswuuu.scp.player.listener;

import dev.matswuuu.message.event.ModLoadedEvent;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.map.item.holder.ItemHolderService;
import dev.matswuuu.scp.map.scp914.SCP914Manager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.multiarena.event.PlayerJoinArenaEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class GameModLoadedEventListener implements Listener, GameLifecycle {

    private final IArenaController<IArena> arenaController;
    private final DoorService doorService;
    private final ElevatorService elevatorService;
    private final ItemHolderService itemHolderService;
    private final SCP914Manager scp914Manager;
    private final Set<UUID> pendingPlayers = new HashSet<>();

    public GameModLoadedEventListener(IArenaController<IArena> arenaController,
                                      DoorService doorService,
                                      ElevatorService elevatorService,
                                      ItemHolderService itemHolderService,
                                      SCP914Manager scp914Manager) {
        this.arenaController = arenaController;
        this.doorService = doorService;
        this.elevatorService = elevatorService;
        this.itemHolderService = itemHolderService;
        this.scp914Manager = scp914Manager;
    }

    @EventHandler
    public void onModLoaded(ModLoadedEvent event) {
        var player = event.getPlayer();
        var arena = getArena(player);
        if (arena == null) {
            pendingPlayers.add(player.getUniqueId());
            return;
        }

        if (arena.getLoadingState() != null) {
            pendingPlayers.add(player.getUniqueId());
            return;
        }

        sendVisuals(arena, player);
    }

    @EventHandler
    public void onPlayerJoinArena(PlayerJoinArenaEvent event) {
        if (!(event.getArena() instanceof GameSCPArena arena)) return;

        var playerId = event.getPlayer().getUniqueId();
        if (!pendingPlayers.contains(playerId)) return;
        if (arena.getLoadingState() != null) return;

        pendingPlayers.remove(playerId);
        sendVisuals(arena, event.getPlayer());
    }

    private GameSCPArena getArena(Player player) {
        var arena = arenaController.getArenaByPlayer(player.getUniqueId());
        return arena instanceof GameSCPArena scpArena ? scpArena : null;
    }

    private void sendVisuals(GameSCPArena arena, Player player) {
        doorService.sendDoors(arena, player);
        elevatorService.sendElevators(arena, player);
        itemHolderService.sendHolders(arena, player);
        scp914Manager.sendStructures(arena, player);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        if (pendingPlayers.isEmpty()) return;

        var players = new HashSet<UUID>();
        for (var player : arena.getPlayers()) {
            players.add(player.getUniqueId());
        }
        players.retainAll(pendingPlayers);

        for (var playerId : players) {
            pendingPlayers.remove(playerId);
            var player = Bukkit.getPlayer(playerId);
            if (player != null) {
                sendVisuals(arena, player);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pendingPlayers.remove(event.getPlayer().getUniqueId());
    }

}