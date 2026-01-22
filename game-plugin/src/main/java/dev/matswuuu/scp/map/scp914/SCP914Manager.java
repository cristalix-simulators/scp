package dev.matswuuu.scp.map.scp914;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.scp914.payload.SCP914UpdatePayload;
import dev.matswuuu.scp.plugin.map.structure.SCP914Structure;
import dev.matswuuu.scp.plugin.map.structure.door.DoorState;
import dev.matswuuu.scp.map.scp914.configuration.SCP914Configuration;
import dev.matswuuu.scp.map.scp914.configuration.SCP914Product;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.map.scp914.payload.SCP914AddStructure;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.plugin.util.ProbabilityMap;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914Manager implements GameLifecycle {

    Map<UUID, SCP914Structure> structureMap = new HashMap<>();
    Set<SCP914Structure> workingStructures = new HashSet<>();
    ItemService itemService;
    MessageService messageService;
    Wada wada;
    SCP914Configuration scp914Configuration;

    private static void setType(Iterable<Location> blocks, Material material) {
        for (var location : blocks) {
            location.getBlock().setType(material);
        }
    }

    private static double[] toArray(Location location) {
        return new double[]{location.getX(), location.getY(), location.getZ()};
    }

    @BukkitScheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        var current = System.currentTimeMillis();
        workingStructures.removeIf(structure -> {
            if (structure.getNextUpdate() > current) return false;
            if (structure.getState() == SCP914State.PREPARING) {
                startMachine(structure);
                return false;
            } else if (structure.getState() == SCP914State.WORKING) {
                stopMachine(structure);
                return true;
            } else {
                return false;
            }
        });
    }

    public SCP914Structure getStructure(UUID id) {
        return structureMap.get(id);
    }

    public Collection<SCP914Structure> getStructures() {
        return structureMap.values();
    }

    public Map<String, Map<SCP914Mode, List<SCP914Product>>> getRecipes() {
        return scp914Configuration.getRecipes();
    }

    public Map<SCP914Mode, List<SCP914Product>> getRecipes(ItemStack itemStack) {
        var itemName = NBTUtils.getString(itemStack, SCPNBT.NAME);
        return itemName == null ? null : getRecipes().get(itemName);
    }

    public boolean hasRecipe(ItemStack itemStack, SCP914Mode mode) {
        var recipes = getRecipes(itemStack);
        return recipes != null && recipes.containsKey(mode);
    }

    private void addStructure(SCP914Structure structure) {
        updateDoors(structure, DoorState.OPEN);

        var scheme = structure.getScheme();
        var control = scheme.getControl();
        var controlObject = new SCP914AddStructure.Object(
                toArray(control.getLocation(structure)),
                control.getRotation(structure)
        );

        var inputLabel = scheme.getInputLabel();
        var inputWorldText = WorldText.builder()
                .location(inputLabel.getLocation(structure))
                .text("Вход") // TODO: i18n
                .lookAtPlayer(false, false)
                .scale(3)
                .build();

        var outputLabel = scheme.getOutputLabel();
        var outputWorldText = WorldText.builder()
                .location(outputLabel.getLocation(structure))
                .text("Выход") // TODO: i18n
                .lookAtPlayer(false, false)
                .scale(3)
                .build();
        var worldTextManager = wada.getWorldTextManager();
        worldTextManager.add(inputWorldText);
        worldTextManager.add(outputWorldText);

        var id = structure.getId();
        structureMap.put(id, structure);

        var arena = (GameSCPArena) structure.getArena();
        var players = arena.getPlayers();
        var payload = new SCP914AddStructure(id, controlObject);
        messageService.send(players, SCPChannel.SCP_914_ADD, payload, JsonMessageSerializer.class);
    }

    public void updateDoors(SCP914Structure structure, DoorState state) {
        var material = state.getMaterial();
        setType(structure.getInputDoor(), material);
        setType(structure.getOutputDoor(), material);
    }

    public void setMode(SCP914Structure structure, Player player, SCP914Mode mode) {
        structure.setMode(player.getUniqueId(), mode);
    }

    public void setState(SCP914Structure structure, SCP914State state, long duration) {
        structure.setState(state);
        structure.setNextUpdate(System.currentTimeMillis() + duration);

        var arena = (GameSCPArena) structure.getArena();
        var players = arena.getPlayers();
        var id = structure.getId();
        var payload = new SCP914UpdatePayload(id, state);
        messageService.send(players, SCPChannel.SCP_914_UPDATE, payload, JsonMessageSerializer.class);
    }

    private void addInputItemsFromDropped(SCP914Structure structure) {
        var world = structure.getWorld();
        var minInputPos = structure.getMinInputPos();
        var maxInputPos = structure.getMaxInputPos();
        var inputItems = WorldUtil.<Item>getEntitiesInArea(world, minInputPos, maxInputPos, e -> e instanceof Item);

        for (var item : inputItems) {
            var itemStack = item.getItemStack();
            var ownerId = NBTUtils.getUUID(itemStack, SCPNBT.DROPPED_OWNER);
            if (ownerId == null) continue;
            var mode = structure.getMode(ownerId);
            if (!hasRecipe(itemStack, mode)) continue;

            log.info("Adding item {} for processing in SCP-914. Arena ID: {}",
                    itemStack, structure.getArena().getId());

            item.remove();
            structure.addItems(ownerId, itemStack);
        }
    }

    private void addInputItemsFromPlayers(SCP914Structure structure) {
        var world = structure.getWorld();
        var minInputPos = structure.getMinInputPos();
        var maxInputPos = structure.getMaxInputPos();
        var inputPlayers = WorldUtil.<Player>getEntitiesInArea(world, minInputPos, maxInputPos, e -> e instanceof Player);
        for (var player : inputPlayers) {
            var inventory = player.getInventory();
            var mode = structure.getMode(player.getUniqueId());
            var processingItems = Arrays.stream(inventory.getContents())
                    .filter(Objects::nonNull)
                    .filter(itemStack -> hasRecipe(itemStack, mode))
                    .toArray(ItemStack[]::new);
            structure.addItems(player.getUniqueId(), processingItems);
            inventory.removeItem(processingItems);
        }
    }

    public void prepareMachine(SCP914Structure structure) {
        if (workingStructures.contains(structure)) return;

        var scheme = structure.getScheme();
        var preparingDuration = scheme.getPreparingDuration();
        setState(structure, SCP914State.PREPARING, preparingDuration.toMillis());
        workingStructures.add(structure);

        log.info("Preparing SCP-914. Arena ID: {}", structure.getArena().getId());
    }

    private void startMachine(SCP914Structure structure) {
        var scheme = structure.getScheme();
        var workingDuration = scheme.getWorkingDuration();
        setState(structure, SCP914State.WORKING, workingDuration.toMillis());
        updateDoors(structure, DoorState.CLOSED);

        addInputItemsFromDropped(structure);
        addInputItemsFromPlayers(structure);

        log.info("Starting SCP-914. Arena ID: {}", structure.getArena().getId());
    }

    private void stopMachine(SCP914Structure structure) {
        setState(structure, SCP914State.WAITING, 0);
        updateDoors(structure, DoorState.OPEN);

        var itemMap = structure.getInputItemMap();
        var outputLocation = structure.getOutputLocation();
        var world = outputLocation.getWorld();
        for (var e : itemMap.entries()) {
            var playerId = e.getKey();
            var player = Bukkit.getPlayer(playerId);
            if (player == null) continue; // If player left during processing

            var mode = structure.getMode(playerId);
            var inputItem = e.getValue();
            var recipes = getRecipes(inputItem).get(mode);

            ItemStack outputItem;
            if (recipes == null) { // In case if player changed mode and item was dropped
                outputItem = inputItem;
            } else {
                var map = recipes.stream()
                        .collect(Collectors.toMap(v -> v, SCP914Product::getProbability));
                var product = new ProbabilityMap<>(map).get();
                outputItem = itemService.getItemStack(product.getItemName());
                outputItem.setAmount(inputItem.getAmount());
            }

            var wasDropped = NBTUtils.hasKey(inputItem, SCPNBT.DROPPED_OWNER);
            if (wasDropped) {
                var droppedItem = world.dropItem(outputLocation, outputItem);
                droppedItem.setVelocity(new Vector());
                NBTUtils.setUUID(droppedItem, SCPNBT.SCP_914_PLAYER, playerId);
            } else {
                player.teleport(outputLocation);
                player.getInventory().addItem(outputItem);
            }
        }
        itemMap.clear();
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var map = arena.getGameMap();
        var structures = map.getStructures(SCP914Structure.class);
        for (var structure : structures) {
            addStructure(structure);
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        structureMap.entrySet().removeIf(e ->
                e.getValue().getArena().equals(arena));
    }

}
