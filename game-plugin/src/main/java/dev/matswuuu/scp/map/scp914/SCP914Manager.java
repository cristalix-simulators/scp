package dev.matswuuu.scp.map.scp914;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.map.config.SCP914ProductProperties;
import dev.matswuuu.scp.map.scp914.payload.SCP914UpdatePayload;
import dev.matswuuu.scp.map.structure.SCP914Structure;
import dev.matswuuu.scp.map.structure.door.DoorState;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.limit.ItemLimitService;
import dev.matswuuu.scp.map.scp914.payload.SCP914AddStructure;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.*;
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
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import ru.cristalix.core.event.EventContext;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914Manager implements GameLifecycle {

    Map<UUID, SCP914Structure> structureMap = new HashMap<>();
    Set<SCP914Structure> workingStructures = new HashSet<>();
    ItemService itemService;
    MessageService messageService;
    ConfigSupplier<MapConfig> mapConfig;
    ItemLimitService itemLimitService;

    private static final double INTERACTION_RADIUS = 6.0;

    private static void setType(Iterable<Location> blocks, Material material) {
        for (var location : blocks) {
            location.getBlock().setType(material);
        }
    }

    private static double[] toArray(Location location) {
        return new double[]{location.getX(), location.getY(), location.getZ()};
    }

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

    public SCP914Structure getInteractableStructure(Player player, UUID id) {
        var structure = structureMap.get(id);
        if (structure == null) return null;
        if (!structure.getWorld().equals(player.getWorld())) return null;

        var controlLocation = structure.getScheme().getControl().getLocation(structure);
        return player.getLocation().distanceSquared(controlLocation) <= INTERACTION_RADIUS * INTERACTION_RADIUS
                ? structure : null;
    }

    public Collection<SCP914Structure> getStructures() {
        return structureMap.values();
    }

    public Map<String, Map<SCP914Mode, List<SCP914ProductProperties>>> getRecipes() {
        return mapConfig.get().getScp914().getRecipes();
    }

    public Map<SCP914Mode, List<SCP914ProductProperties>> getRecipes(ItemStack itemStack) {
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
        var worldTextManager = Wada.get().getWorldTextManager();
        worldTextManager.add(inputWorldText);
        worldTextManager.add(outputWorldText);

        var id = structure.getId();
        structureMap.put(id, structure);
    }

    public void sendStructures(GameSCPArena arena, Player player) {
        var structures = arena.getGameMap().getStructures(SCP914Structure.class);
        for (var structure : structures) {
            var scheme = structure.getScheme();
            var control = scheme.getControl();
            var controlObject = new SCP914AddStructure.Object(
                    toArray(control.getLocation(structure)),
                    control.getRotation(structure)
            );

            var id = structure.getId();
            messageService.send(player, SCPChannel.SCP_914_ADD, new SCP914AddStructure(id, controlObject));

            if (structure.getState() != SCP914State.WAITING) {
                messageService.send(player, SCPChannel.SCP_914_UPDATE, new SCP914UpdatePayload(id, structure.getState()));
            }
        }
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
        messageService.send(players, SCPChannel.SCP_914_UPDATE, payload);
    }

    private void addInputItemsFromDropped(SCP914Structure structure) {
        var world = structure.getWorld();
        var minInputPos = structure.getMinInputPos();
        var maxInputPos = structure.getMaxInputPos();
        var inputItems = WorldUtil.<Item>getEntitiesInArea(world, minInputPos, maxInputPos, e -> e instanceof Item);

        for (var item : inputItems) {
            var itemStack = item.getItemStack();
            var ownerId = NBTUtils.getUUID(itemStack, SCPNBT.DROPPED_OWNER);
            if (ownerId == null) {
                ownerId = NBTUtils.getUUID(item, SCPNBT.SCP_914_PLAYER);
            }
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
        var playersInInput = structure.getPlayersInInput();
        for (var player : inputPlayers) {
            playersInInput.add(player.getUniqueId());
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

            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            var tied = scpPlayer.getStateMap().containsKey(PlayerState.TIED);

            var mode = structure.getMode(playerId);
            var inputItem = e.getValue();
            var recipes = getRecipes(inputItem).get(mode);

            ItemStack outputItem;
            String productName = null;
            if (recipes == null) { // In case if player changed mode and item was dropped
                outputItem = inputItem;
            } else {
                var map = recipes.stream()
                        .collect(Collectors.toMap(v -> v, SCP914ProductProperties::getProbability));
                var product = new ProbabilityMap<>(map).get();
                productName = product.getItemName();
                outputItem = itemService.getItemStack(productName);
                outputItem.setAmount(inputItem.getAmount());
            }

            var wasDropped = NBTUtils.hasKey(inputItem, SCPNBT.DROPPED_OWNER);
            if (structure.getPlayersInInput().contains(playerId)) {
                player.teleport(outputLocation);
            }

            var outputsToGive = new ArrayList<ItemStack>();
            if (NBTUtils.hasKey(outputItem, SCPNBT.ANTI_STACK) && outputItem.getAmount() > 1) {
                // Unstackable items (guns) must never share one stack / one anti-stack tag.
                // Split into singles, each with its own unique tag; drop leftovers.
                var count = outputItem.getAmount();
                for (var i = 0; i < count; i++) {
                    ItemStack single;
                    if (productName != null) {
                        single = itemService.getItemStack(productName);
                    } else {
                        single = outputItem.clone();
                        single = NBTUtils.setString(single, SCPNBT.ANTI_STACK, UUID.randomUUID().toString());
                    }
                    single.setAmount(1);
                    outputsToGive.add(single);
                }
            } else {
                outputsToGive.add(outputItem);
            }

            var forceDrop = wasDropped || tied || !scpPlayer.getRole().isCanPickupItems();
            for (var singleOutput : outputsToGive) {
                if (forceDrop) {
                    var droppedItem = world.dropItem(outputLocation, singleOutput);
                    droppedItem.setVelocity(new Vector());
                    NBTUtils.setUUID(droppedItem, SCPNBT.SCP_914_PLAYER, playerId);
                } else {
                    var leftover = itemLimitService.addItem(player, singleOutput, true);
                    if (leftover.getAmount() > 0) {
                        var droppedItem = world.dropItem(outputLocation, leftover);
                        droppedItem.setVelocity(new Vector());
                        NBTUtils.setUUID(droppedItem, SCPNBT.SCP_914_PLAYER, playerId);
                    }
                }
            }
        }
        itemMap.clear();
        structure.getPlayersInInput().clear();
    }

    private void onItemMerge(ItemMergeEvent event) {
        var item = event.getEntity();
        if (NBTUtils.hasKey(item, SCPNBT.SCP_914_PLAYER)) {
            event.setCancelled(true);
        }
    }

    private void onPlayerPickupItem(PlayerPickupItemEvent event) {
        if (event.isCancelled()) return;

        var item = event.getItem();
        var ownerId = NBTUtils.getUUID(item, SCPNBT.SCP_914_PLAYER);
        if (ownerId == null) return;

        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var owner = Bukkit.getPlayer(ownerId);
        if (GameUtil.isAlive(owner) && !ownerId.equals(playerId)) {
            event.setCancelled(true);
            return;
        }

        NBTUtils.removeKey(item, SCPNBT.SCP_914_PLAYER);
        for (var structure : getStructures()) {
            structure.getInputItemMap().remove(playerId, item.getItemStack());
        }
    }

    private void onPlayerDropItem(PlayerDropItemEvent event) {
        var item = event.getItemDrop();
        var playerId = event.getPlayer().getUniqueId();

        item.setPickupDelay(Short.MAX_VALUE);

        // Wait until item lands
        var arena = event.getPlayer().<SCPSessionPlayer>getBungeePlayer().getArena();
        arena.getContext().after(20, _ -> {
            item.setPickupDelay(10);

            var itemStack = item.getItemStack();
            var location = item.getLocation();
            var world = location.getWorld();
            var vector = location.toVector();

            var structures = getStructures();
            for (var structure : structures) {
                if (!structure.getWorld().equals(world)) continue;

                var min = structure.getMinInputPos();
                var max = structure.getMaxInputPos();
                if (!vector.isInAABB(min, max)) continue;

                var mode = structure.getMode(playerId);
                if (!hasRecipe(itemStack, mode)) return;

                NBTUtils.setUUID(item, SCPNBT.SCP_914_PLAYER, playerId);
                break;
            }
        });
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(10, _ -> update());
        context.subscribe(ItemMergeEvent.class, this::onItemMerge);
        context.subscribe(PlayerPickupItemEvent.class, EventPriority.MONITOR, this::onPlayerPickupItem);
        context.subscribe(PlayerDropItemEvent.class, this::onPlayerDropItem);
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
