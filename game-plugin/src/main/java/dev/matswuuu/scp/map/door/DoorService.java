package dev.matswuuu.scp.map.door;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.map.structure.door.AbstractDoorStructure;
import dev.matswuuu.scp.map.structure.door.DoorState;
import dev.matswuuu.scp.map.structure.door.DoorStructure;
import dev.matswuuu.scp.map.door.payload.DoorUpdatePayload;
import dev.matswuuu.scp.map.door.payload.DoorsSpawnPayload;
import dev.matswuuu.scp.map.permission.ObjectPermissionService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.util.HashUtil;
import dev.matswuuu.scp.util.SCPChannel;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;
import ru.cristalix.core.event.EventContext;

import java.util.*;
import java.util.stream.Collectors;

public class DoorService implements GameLifecycle {

    private static final int DOOR_UPDATE_PERIOD = 3;

    private final Set<AbstractDoorStructure<?>> updatingDoors = new HashSet<>();
    private final Set<AbstractDoorStructure<?>> pendingDoors = new HashSet<>();
    private final Set<AbstractDoorStructure<?>> cooldownDoors = new HashSet<>();
    private final LongSet doorBlocks = new LongOpenHashSet();
    private final GameSCPMapService gameMapService;
    private final MessageService messageService;
    private final ObjectPermissionService permissionService;
    private final ConfigSupplier<MapConfig> mapConfig;

    public DoorService(GameSCPMapService gameMapService,
                       MessageService messageService,
                       ObjectPermissionService permissionService,
                       ConfigSupplier<MapConfig> mapConfig) {
        this.gameMapService = gameMapService;
        this.messageService = messageService;
        this.permissionService = permissionService;
        this.mapConfig = mapConfig;
    }

    private long openDelayMillis() {
        return mapConfig.get().getDoor().getOpenDelay().toMillis();
    }

    private long cooldownMillis() {
        return mapConfig.get().getDoor().getCooldown().toMillis();
    }

    private String stateText(DoorState state) {
        return switch (state) {
            case CLOSED -> SCPi18n.SCP_GAME_MAP_DOOR_CLOSING;
            case OPEN -> SCPi18n.SCP_GAME_MAP_DOOR_OPENING;
        };
    }

    private void sendDoorUpdate(AbstractDoorStructure<?> structure, String text) {
        var arena = (GameSCPArena) structure.getArena();
        var players = arena.getPlayers();
        var payload = new DoorUpdatePayload(structure.getId(), text);
        messageService.send(players, SCPChannel.UPDATE_DOOR, payload);
    }

    private void setType(Iterable<Block> blocks, Material material) {
        for (var block : blocks) {
            block.setType(material);
        }
    }

    public void update() {
        var current = System.currentTimeMillis();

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
                structure.setLockedUntil(current + cooldownMillis());
                sendDoorUpdate(structure, SCPi18n.SCP_GAME_MAP_DOOR_COOLDOWN);
                cooldownDoors.add(structure);
                if (state == DoorState.OPEN) {
                    scheduleAutoClose(structure, current);
                }
                return true;
            } else {
                return false;
            }
        });

        pendingDoors.removeIf(structure -> {
            if (structure.getPendingUntil() > current) return false;

            structure.setPendingUntil(0);
            handleDoor(structure, structure.getPendingState());
            return true;
        });

        cooldownDoors.removeIf(structure -> {
            if (structure.getLockedUntil() > current) return false;

            sendDoorUpdate(structure, structure.getState().getText());
            return true;
        });
    }

    private double[] pos(Vector vector) {
        return new double[]{vector.getX(), vector.getY(), vector.getZ()};
    }

    private DoorsSpawnPayload buildDoors(GameSCPArena arena) {
        var structures = arena.getGameMap().getStructures(DoorStructure.class);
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
                                pos(pos.add(structurePos.clone())),
                                banner.getRotation(structure)
                        );
                    })
                    .collect(Collectors.toSet());
            var buttonDTOs = scheme.getButtons().stream()
                    .map(button -> {
                        var pos = button.getRotatedPos(pivot, structureFace);
                        return new DoorsSpawnPayload.ButtonDTO(
                                pos(pos.add(structurePos.clone())),
                                button.getRotation(structure)
                        );
                    })
                    .collect(Collectors.toSet());

            var id = structure.getId();
            var state = structure.getState();
            payloadDoors.add(new DoorsSpawnPayload.DoorDTO(id, accessLevel, bannersDTOs, buttonDTOs, state.getText()));
        }

        return new DoorsSpawnPayload(payloadDoors);
    }

    public void sendDoors(GameSCPArena arena, Player player) {
        messageService.send(player, SCPChannel.SPAWN_DOORS, buildDoors(arena));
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
        sendDoorUpdate(structure, stateText(state));
    }

    private void scheduleAutoClose(AbstractDoorStructure<?> structure, long current) {
        if (!(structure instanceof DoorStructure door)) return;

        var delay = door.getAutoCloseDelay();
        if (delay == null || delay.isZero() || delay.isNegative()) return;

        structure.setPendingState(DoorState.CLOSED);
        structure.setPendingUntil(current + delay.toMillis());
        pendingDoors.add(structure);
    }

    public void handleDoorDelayed(AbstractDoorStructure<?> structure) {
        if (!toggle(structure)) return;

        if (!(structure instanceof DoorStructure door)) return;
        var linkId = door.getLinkId();
        if (linkId == null || linkId.isBlank()) return;

        var arena = (GameSCPArena) structure.getArena();
        for (var other : arena.getGameMap().getStructures(DoorStructure.class)) {
            if (other != door && linkId.equals(other.getLinkId())) {
                toggle(other);
            }
        }
    }

    private boolean toggle(AbstractDoorStructure<?> structure) {
        if (structure.isLocked() || updatingDoors.contains(structure)) return false;

        var current = System.currentTimeMillis();
        var pendingState = structure.getState() == DoorState.CLOSED ?
                DoorState.OPEN : DoorState.CLOSED;
        structure.setPendingState(pendingState);
        structure.setPendingUntil(current + openDelayMillis());
        pendingDoors.add(structure);
        sendDoorUpdate(structure, stateText(pendingState));
        return true;
    }

    public void handleInteract(SCPSessionPlayer scpPlayer, Block block, BlockFace face) {
        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) return;

        var player = scpPlayer.getPlayer();
        var structure = gameMapService.getStructure(player, block, face);
        if (!(structure instanceof DoorStructure door)) return;
        if (door.isLocked() || updatingDoors.contains(door)) return;

        if (door.isAvailableForSCP() && isScpBypass(scpPlayer)) {
            handleDoorDelayed(door);
        } else if (permissionService.hasEnoughPermission(player, door)) {
            handleDoorDelayed(door);
        }
    }

    private boolean isScpBypass(SCPSessionPlayer scpPlayer) {
        var role = scpPlayer.getRole();
        if (role == null || !GameClass.SCP.equals(role.getGroup())) return false;
        return !GameClass.SCP_035.equals(role.getName())
                && !GameClass.SCP_035.equals(role.getSubgroup());
    }

    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        var block = event.getClickedBlock();
        if (block == null) return;

        var player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        var face = event.getBlockFace();
        handleInteract(scpPlayer, block, face);
    }

    public boolean isDoorBlock(Block block) {
        var hash = HashUtil.getHash(block);
        return doorBlocks.contains(hash);
    }

    private Set<AbstractDoorStructure<?>> getZoneDoors(GameSCPArena arena, String zone) {
        var doors = new HashSet<AbstractDoorStructure<?>>();
        for (var structure : arena.getGameMap().getStructures()) {
            if (structure instanceof DoorStructure door &&
                    door.getScheme().getZone().equals(zone)) {
                doors.add(door);
            }
        }
        return doors;
    }

    public void openAndBan(GameSCPArena arena, String zone) {
        for (var door : getZoneDoors(arena, zone)) {
            pendingDoors.remove(door);
            updatingDoors.remove(door);
            cooldownDoors.remove(door);
            door.setProgress(0);
            updateInstantly(door, DoorState.OPEN);
            door.setLockedUntil(Long.MAX_VALUE);
            sendDoorUpdate(door, door.getState().getText());
        }
    }

    public void ban(GameSCPArena arena, String zone) {
        for (var door : getZoneDoors(arena, zone)) {
            door.setLockedUntil(Long.MAX_VALUE);
        }
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.every(DOOR_UPDATE_PERIOD, _ -> update());
        context.subscribe(PlayerInteractEvent.class, this::onPlayerInteract);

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
    public void stop(GameSCPArena arena) {
        var map = arena.getGameMap();
        var structures = map.getStructures(DoorStructure.class);
        for (var structure : structures) {
            pendingDoors.remove(structure);
            updatingDoors.remove(structure);
            cooldownDoors.remove(structure);
            for (var blocks : structure.getBlockPartitions()) {
                for (var block : blocks) {
                    var hash = HashUtil.getHash(block);
                    doorBlocks.remove(hash);
                }
            }
        }
    }

}
