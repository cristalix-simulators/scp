package dev.matswuuu.scp.map.door;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.plugin.map.structure.door.AbstractDoorStructure;
import dev.matswuuu.scp.plugin.map.structure.door.DoorState;
import dev.matswuuu.scp.plugin.map.structure.door.DoorStructure;
import dev.matswuuu.scp.map.door.payload.DoorUpdatePayload;
import dev.matswuuu.scp.map.door.payload.DoorsSpawnPayload;
import dev.matswuuu.scp.map.permission.ObjectPermissionService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.util.HashUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DoorService implements GameLifecycle {

    Set<AbstractDoorStructure<?>> updatingDoors = new HashSet<>();
    LongSet doorBlocks = new LongOpenHashSet();
    GameSCPMapService gameMapService;
    MessageService messageService;
    ObjectPermissionService permissionService;

    private void setType(Iterable<Block> blocks, Material material) {
        for (var block : blocks) {
            block.setType(material);
        }
    }

    @BukkitScheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        updatingDoors.removeIf(structure -> {
            var state = structure.getState();
            var blocks = structure.getBlockPartitions();
            var width = structure.getWidth();
            var material = structure.getState().getMaterial();
            var progress = structure.getProgress();

            int maxProgress;
            if (state == DoorState.CLOSED) {
                maxProgress = width - 1;
                setType(blocks.get(progress), material);
                setType(blocks.get(maxProgress - progress), material);
            } else {
                var mid = (width - 1) / 2;
                maxProgress = mid;

                if (width % 2 == 0) {
                    setType(blocks.get(mid - progress), material);
                    setType(blocks.get((mid + 1) + progress), material);
                } else {
                    setType(blocks.get(mid), material);
                    setType(blocks.get(mid + progress), material);
                    setType(blocks.get(mid - progress), material);
                }
            }

            structure.setProgress(progress + 1);
            if (progress == maxProgress) {
                var arena = (GameSCPArena) structure.getArena();
                var players = arena.getPlayers();
                var payload = new DoorUpdatePayload(structure.getId(), state.getText());
                messageService.send(players, SCPChannel.UPDATE_DOOR, payload);
                return true;
            } else {
                return false;
            }
        });
    }

    private void spawnDoors(GameSCPArena arena, Collection<DoorStructure> structures) {
        var payloadDoors = new HashSet<DoorsSpawnPayload.DoorDTO>();

        for (var structure : structures) {
            var scheme = structure.getScheme();
            var pivot = scheme.getPivot();
            var structurePos = structure.getPos();
            var structureFace = structure.getFace();

            var accessLevel = structure.getAccessLevel();
            var bannersDTOs = scheme.getBanners().stream()
                    .map(banner -> {
                        var pos = banner.getRotatedPos(pivot, structureFace);
                        return new DoorsSpawnPayload.BannerDTO(
                                pos.add(structurePos.clone()),
                                banner.getRotation(structure)
                        );
                    })
                    .collect(Collectors.toSet());
            var buttonDTOs = scheme.getButtons().stream()
                    .map(button -> {
                        var pos = button.getRotatedPos(pivot, structureFace);
                        return new DoorsSpawnPayload.ButtonDTO(
                                pos.add(structurePos.clone()),
                                button.getRotation(structure)
                        );
                    })
                    .collect(Collectors.toSet());

            var id = structure.getId();
            var state = structure.getState();
            payloadDoors.add(new DoorsSpawnPayload.DoorDTO(id, accessLevel, bannersDTOs, buttonDTOs, state.getText()));
        }

        var players = arena.getPlayers();
        var payload = new DoorsSpawnPayload(payloadDoors);
        messageService.send(players, SCPChannel.SPAWN_DOORS, payload);
    }

    public void updateInstantly(AbstractDoorStructure<?> structure, DoorState state) {
        structure.setState(state);
        var material = state.getMaterial();
        for (var blocks : structure.getBlockPartitions()) {
            setType(blocks, material);
        }
    }

    public void handleDoor(AbstractDoorStructure<?> structure, DoorState state) {
        if (structure.getState() == state) return;

        structure.setProgress(0);
        structure.setState(state);
        updatingDoors.add(structure);
    }

    public void handleDoor(AbstractDoorStructure<?> structure) {
        var state = structure.getState() == DoorState.CLOSED ?
                DoorState.OPEN : DoorState.CLOSED;
        handleDoor(structure, state);
    }

    public void handleInteract(SCPSessionPlayer scpPlayer, Block block, BlockFace face) {
        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) return;

        var player = scpPlayer.getPlayer();
        var structure = gameMapService.<DoorStructure>getStructure(player, block, face);
        if (structure == null) return;
        if (updatingDoors.contains(structure)) return;

        if (permissionService.hasEnoughPermission(player, structure)) {
            handleDoor(structure);
        }
    }

    public boolean isDoorBlock(Block block) {
        var hash = HashUtil.getHash(block);
        return doorBlocks.contains(hash);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var map = arena.getGameMap();
        var structures = map.getStructures(DoorStructure.class);
        for (var structure : structures) {
            updateInstantly(structure, DoorState.CLOSED);

            for (var blocks : structure.getBlockPartitions()) {
                for (var block : blocks) {
                    var hash = HashUtil.getHash(block);
                    doorBlocks.add(hash);
                }
            }
        }
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var map = arena.getGameMap();
        var structures = map.getStructures(DoorStructure.class);
        spawnDoors(arena, structures);
    }

    @Override
    public void stop(GameSCPArena arena) {
        var map = arena.getGameMap();
        var structures = map.getStructures(DoorStructure.class);
        for (var structure : structures) {
            for (var blocks : structure.getBlockPartitions()) {
                for (var block : blocks) {
                    var hash = HashUtil.getHash(block);
                    doorBlocks.remove(hash);
                }
            }
        }
    }

}
