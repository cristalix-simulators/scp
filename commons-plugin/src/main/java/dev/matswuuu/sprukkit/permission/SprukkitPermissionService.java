package dev.matswuuu.sprukkit.permission;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.mojang.authlib.properties.Property;
import dev.matswuuu.sprukkit.permission.configuration.PermissionProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.SmartLifecycle;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.CollectionUtils;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.event.AccountEvent;
import ru.cristalix.core.event.PermissionsLoadEvent;
import ru.cristalix.core.event.TowerEvent;
import ru.cristalix.core.lib.Futures;
import ru.cristalix.core.lib.MoreCollections;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.network.packages.role.GetAllRoles2Package;

import java.nio.channels.NotYetConnectedException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

//@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprukkitPermissionService implements SmartLifecycle, IPermissionService {

    private static final Set<String> TEXTURE_KEYS = Set.of("skinURL", "skinDigest", "cloakURL", "clockDigest");

    Map<String, IGroup> groupMap = new ConcurrentHashMap<>();
    Set<String> defaultPermissions = new HashSet<>();

    ISocketClient socketClient;
    PermissionProperties permissionProperties;

    @NonFinal
    Map<UUID, IPermissionContext> permissionMap;
    @NonFinal
    Cache<UUID, IPermissionContext> cache;
    @NonFinal
    Function<UUID, Iterable<String>> playerPermissions;
    @NonFinal
    Map<String, Set<String>> previousPermissionTable;

    @NonFinal
    long lastSyncUnix;
    @NonFinal
    boolean isLoading;

    @Override
    public boolean areGroupsLoaded() {
        return isLoading && lastSyncUnix > 0L;
    }

    @Override
    public Collection<IGroup> getRegisteredGroups() {
        return groupMap.values();
    }

    @Override
    public void enable() {
        var api = CoreApi.get();
        var concurrencyLevel = api.getThreadPoolSize(Runtime.getRuntime().availableProcessors());
        this.cache = CacheBuilder.newBuilder()
                .concurrencyLevel(concurrencyLevel)
                .expireAfterAccess(15L, TimeUnit.SECONDS)
                .build();
        this.permissionMap = new ConcurrentHashMap<>(32, 0.75F, concurrencyLevel);

        var bus = api.bus();
        bus.register(this, AccountEvent.Load.class, (e) -> {
            if (!e.isCancelled()) {
                loadPermissions(e.getUuid(), e.getPlayerName(), e.getPropertiesMap());
            }
        }, 100);
        bus.register(this, AccountEvent.Unload.class, (e) -> {
            unloadPermissions(e.getUuid());
        }, 100);
        bus.register(this, TowerEvent.Connected.class, (_) -> {
            if (!areGroupsLoaded()) {
                updateRoles();
            }
        }, 100);

        registerDefaultGroups();
        registerDonateGroups();

        permissionProperties.getGroups().forEach(this::registerGroup);
    }

    private void registerDefaultGroups() {
        registerGroup(StaffGroups.PLAYER);
        registerGroup(StaffGroups.YOUTUBE);
        registerGroup(StaffGroups.TESTER);
        registerGroup(StaffGroups.BUILDER);
        registerGroup(StaffGroups.SR_BUILDER);
        registerGroup(StaffGroups.CUR_BUILDER);
        registerGroup(StaffGroups.HELPER);
        registerGroup(StaffGroups.MODERATOR);
        registerGroup(StaffGroups.GRAND_MODERATOR);
        registerGroup(StaffGroups.CURATOR);
        registerGroup(StaffGroups.ADMIN);
        registerGroup(StaffGroups.DEVELOPER);
        registerGroup(StaffGroups.OWNER);
        registerGroup(StaffGroups.LOCAL_STAFF);
    }

    private void registerDonateGroups() {
        registerGroup(DonateGroups.NO);
        registerGroup(DonateGroups.IRON);
        registerGroup(DonateGroups.VIP);
        registerGroup(DonateGroups.VIP_PLUS);
        registerGroup(DonateGroups.GOLD);
        registerGroup(DonateGroups.PREMIUM);
        registerGroup(DonateGroups.PREMIUM_PLUS);
        registerGroup(DonateGroups.DIAMOND);
        registerGroup(DonateGroups.MVP);
        registerGroup(DonateGroups.MVP_PLUS);
        registerGroup(DonateGroups.EMERALD);
        registerGroup(DonateGroups.SPONSOR);
        registerGroup(DonateGroups.HE_TOPT);
        registerGroup(DonateGroups.GOD);
    }

    @Override
    public void disable() {
        CoreApi.get().bus().unregisterAll(this);
    }

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void updateRoles() {
        getAllRolesPacket().whenComplete((packet, throwable) -> {
            if (throwable == null) {
                makeRolesMapFromPacket(packet);
            } else {
                log.error("An error occurred when loading the map of possible roles. Error - {}", throwable.getMessage());
            }
        });
    }

    @Override
    public String toDisplayName(GroupData groupData, String delimiter) {
        var username = groupData.getUsername();
        var donateGroup = getGroup(groupData.getDonateGroup());
        var staffGroup = getGroup(groupData.getPlayerGroup());
        var group = staffGroup == StaffGroups.PLAYER ? donateGroup : staffGroup;

        var prefix = group.getPrefix().isEmpty() ?
                "" : group.getPrefixColor() + group.getPrefix() + " " + delimiter + " ";
        var color = groupData.getColor();
        color = StringUtils.isEmpty(color) ? group.getNameColor() : color;

        return prefix + color + username;
    }

    @Override
    public void invalidateContextCache(UUID uuid) {
        cache.invalidate(uuid);
    }

    private void recGetRolePermission(Set<String> permissionSet, IGroup group) {
        permissionSet.addAll(group.getPermissions());
        if (!(group instanceof TowerRole towerRole)) return;
        if (CollectionUtils.isEmpty(towerRole.getPrevious())) return;

        for (var previous : towerRole.getPrevious()) {
            var preGroup = groupMap.get(previous);
            if (preGroup != null) {
                recGetRolePermission(permissionSet, preGroup);
            }
        }
    }

    private void initPreviousRolePermissions(TowerRole[] roles) {
        var permissionMap = new HashMap<TowerRole, Set<String>>();
        for (var role : roles) {
            var previous = role.getPrevious();
            if (CollectionUtils.isEmpty(previous)) {
                var permissionSet = new HashSet<String>();
                recGetRolePermission(permissionSet, role);
                permissionMap.put(role, permissionSet);
            }
        }

        for (var entry : permissionMap.entrySet()) {
            var role = entry.getKey();
            role.getPermissions().addAll(entry.getValue());
        }
    }

    private void makeRolesMapFromPacket(GetAllRoles2Package packet) {
        if (packet == null) return;

        var rolesArray = packet.getRoles();
        if (rolesArray != null) {
            groupMap.values().removeIf(group -> group instanceof TowerRole);
            for (var role : rolesArray) {
                if (role != null) {
                    groupMap.put(role.getName(), role);
                }
            }

            var permissionTable = previousPermissionTable;
            if (permissionTable != null) {
                applyPermissionsTable(permissionTable);
            }

            initPreviousRolePermissions(rolesArray);
            lastSyncUnix = System.currentTimeMillis();
            isLoading = true;
        }
    }

    @Override
    public Set<IGroup> getGroupsByBranch(String branch) {
        return groupMap.values().stream()
                .filter(group -> group instanceof TowerRole towerRole && towerRole.getBranch().equals(branch))
                .collect(Collectors.toSet());
    }

    @Override
    public void registerGroup(IGroup group) {
        Objects.requireNonNull(group);
        groupMap.put(group.getName(), group);
    }

    @Override
    public void removeGroup(String groupName) {
        groupMap.remove(groupName);
    }

    @Override
    public IGroup getGroup(String groupName) {
        return groupMap.getOrDefault(groupName, DonateGroups.NO);
    }

    public void loadPermissions(UUID playerId, String username, Map<String, String> propertiesMap) {
        var staffRole = propertiesMap.getOrDefault("group.staff", "PLAYER");
        var donateRole = propertiesMap.getOrDefault("group.donate", "NO");
        var color = propertiesMap.get("player.namecolor");
        var customProfileStr = propertiesMap.get("__profile");
        var rolesRaw = propertiesMap.get("__roles");

        var textureMap = new HashMap<String, String>();
        for (var entry : propertiesMap.entrySet()) {
            if (TEXTURE_KEYS.contains(entry.getKey())) {
                textureMap.put(entry.getKey(), entry.getValue());
            }
        }

        var context = new PermissionContext(
                playerId,
                username,
                CustomProfile.parse(customProfileStr),
                getGroup(staffRole),
                getGroup(donateRole),
                color,
                textureMap,
                new HashSet<>(defaultPermissions),
                null
        );

        if (rolesRaw != null) {
            for (var role : rolesRaw.split(",")) {
                var roleGroup = getGroup(role);
                if (roleGroup != null) {
                    context.registerGroup(roleGroup);
                }
            }
        }

        applyGroup(context);

        permissionMap.put(playerId, context);
        getGroupsPacket(playerId)
                .thenApply(this::makeContext)
                .thenAccept(actualContext ->
                    permissionMap.computeIfPresent(playerId, (_, oldContext) -> {
                        actualContext.getPermissions().addAll(oldContext.getPermissions());
                        return actualContext;
                    })
                );
    }


    @Override
    public CompletableFuture<IPermissionContext> loadPermissions(UUID uuid) {
        return Futures.success(getPermissionContext(uuid), context ->
                permissionMap.put(uuid, context));
    }

    @Override
    public void unloadPermissions(UUID uuid) {
        var context = permissionMap.remove(uuid);
        if (context != null) {
            cache.put(uuid, context);
        }
    }

    @Override
    public boolean arePermissionsLoaded(UUID uuid) {
        return uuid != null && (permissionMap.containsKey(uuid) || cache.getIfPresent(uuid) != null);
    }

    @Override
    public CompletableFuture<List<IPermissionContext>> getPermissionContextList(List<UUID> uuids) {
        if (uuids.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }

        var positionMap = new HashMap<UUID, Integer>();
        var cachedContextUUIDList = Lists.newArrayList();
        var contextList = Stream.generate(() -> (IPermissionContext) null)
                .limit(uuids.size())
                .collect(Collectors.toList());

        for (var i = 0; i < uuids.size(); i++) {
            var uuid = uuids.get(i);
            positionMap.put(uuid, i);
            var context = getPermissionContextDirectImpl(uuid, false);
            if (context != null) {
                applyGroup(context);
                contextList.set(i, context);
                cachedContextUUIDList.add(uuid);
            }
        }

        if (!socketClient.isConnected()) {
            return cachedContextUUIDList.isEmpty() ?
                    Futures.failed(new NotYetConnectedException()) :
                    CompletableFuture.completedFuture(contextList);
        }

        var uncachedUuids = uuids.stream()
                .filter(uuid -> !cachedContextUUIDList.contains(uuid))
                .collect(Collectors.toList());

        if (uncachedUuids.isEmpty()) {
            return CompletableFuture.completedFuture(contextList);
        }

        return getBulkGroupsPacket(uncachedUuids)
                .thenApply(bulkPackage -> {
                    bulkPackage.getGroups().forEach(group ->
                            contextList.set(positionMap.get(group.getUuid()), makeContext(group)));
                    return contextList;
                });
    }

    @Override
    public CompletableFuture<IPermissionContext> getPermissionContext(UUID uuid) {
        var context = getPermissionContextDirectImpl(uuid, false);
        return context != null ?
                CompletableFuture.completedFuture(context) :
                getGroupsPacket(uuid).thenApply(this::makeContext);
    }

    @Override
    public IPermissionContext getPermissionContextDirect(UUID uuid) {
        return getPermissionContextDirectImpl(uuid, true);
    }

    @Override
    public void setDefaultPermissions(Iterable<String> permissions, boolean add) {
        Objects.requireNonNull(permissions, "permissions");
        if (add) {
            MoreCollections.addAll(defaultPermissions, permissions);
        } else {
            MoreCollections.removeAll(defaultPermissions, permissions);
        }
    }

    @Override
    public CompletableFuture<IGroup> getStaffGroup(UUID uuid) {
        return getPermissionContext(uuid).thenApply(IPermissionContext::getStaffGroup);
    }

    @Override
    public CompletableFuture<IGroup> getDonateGroup(UUID uuid) {
        return getPermissionContext(uuid).thenApply(IPermissionContext::getDonateGroup);
    }

    @Override
    public CompletableFuture<IGroup> getPlayerGroup(UUID uuid, GroupType groupType) {
        return getPermissionContext(uuid).thenApply(ctx ->
                groupType == GroupType.STAFF ? ctx.getStaffGroup() : ctx.getDonateGroup());
    }

    @Override
    public CompletableFuture<IGroup> getBestGroup(UUID uuid) {
        return getPermissionContext(uuid).thenApply(IPermissionContext::getBestGroup);
    }

    @Override
    public CompletableFuture<IGroup> getDisplayGroup(UUID uuid) {
        return getPermissionContext(uuid).thenApply(IPermissionContext::getDisplayGroup);
    }

    @Override
    public CompletableFuture<String> getPlayerPrefix(UUID uuid) {
        return getDisplayGroup(uuid).thenApply(IGroup::getPrefix);
    }

    @Override
    public CompletableFuture<String> getNameColor(UUID uuid) {
        return getPermissionContext(uuid).thenApply(IPermissionContext::getColor);
    }

    @Override
    public boolean isStaffMember(UUID uuid) {
        var context = getPermissionContextDirect(uuid);
        if (context == null) return false;

        var group = context.getStaffGroup();
        if (group == null) return false;

        return group.isStaffGroup() && !group.isDefault();
    }

    @Override
    public boolean isDonator(UUID uuid) {
        var context = getPermissionContextDirect(uuid);
        var group = context == null ? null : context.getDonateGroup();
        return group != null && !group.isDefault();
    }

    @Override
    public boolean hasPermission(UUID uuid, String permission) {
        if (permission == null || permission.isEmpty()) {
            return true;
        }

        var context = getPermissionContextDirect(uuid);
        if (context == null) {
            return false;
        }

        var permissions = context.getPermissions();
        var antiPermission = '-' + permission;
        if (permissions.contains(antiPermission)) {
            return false;
        }
        if (permissions.contains(permission)) {
            return true;
        }

        if (playerPermissions != null) {
            var iterable = playerPermissions.apply(uuid);
            if (iterable != null) {
                permissions = new HashSet<>(permissions);
                MoreCollections.addAll(permissions, iterable);
            }
        }

        return permissions.stream().anyMatch(perm -> checkPermission(perm, permission));
    }

    @Override
    public CompletableFuture<Map<String, Set<String>>> getPermissionsTable() {
        return socketClient.writeAndAwaitResponse(new PermissionsTablePackage())
                .thenApply(corePackage -> ((PermissionsTablePackage) corePackage).getPermissionMap());
    }

    @Override
    public void subscribeForPermissionsTable() {
        var permissionTableUpdate = Capability.builder()
                .className(PermissionsTableUpdatePackage.class.getName())
                .notification(true)
                .multi(true)
                .build();
        socketClient.registerCapability(permissionTableUpdate);
        socketClient.addListener(PermissionsTableUpdatePackage.class, (_, packet) ->
                applyPermissionsTable(packet.getPermissionMap()));
    }

    @SneakyThrows
    @Override
    public void enableTablePermissions() {
        applyPermissionsTable(getPermissionsTable().get(5L, TimeUnit.SECONDS));
        subscribeForPermissionsTable();
    }

    @Override
    public void unsubscribeFromPermissionsTable() {
    }

    @Override
    public void subscribeForRolesMap() {
    }

    @Override
    public void unsubscribeFromRolesMap() {
    }

    @Override
    public void applyPermissionsTable(Map<String, Set<String>> table) {
        try {
            var previousTable = previousPermissionTable;
            previousPermissionTable = null;

            for (var entry : table.entrySet()) {
                var groupName = entry.getKey();
                var group = getGroup(groupName);
                if (group != null) {

                    var perms = group.getPermissions();
                    if (previousTable != null) {
                        var previousPermissions = previousTable.get(groupName);
                        if (previousPermissions != null) {
                            perms.removeAll(previousPermissions);
                        }
                    }
                    perms.addAll(entry.getValue());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Set<String> getGroupNames() {
        return groupMap.keySet();
    }

    private CompletableFuture<BulkGroupsPackage> getBulkGroupsPacket(List<UUID> uuids) {
        return !socketClient.isConnected() ?
                Futures.failed(new NotYetConnectedException()) :
                socketClient.writeAndAwaitResponse(new BulkGroupsPackage(uuids));
    }

    private CompletableFuture<GroupsPackage> getGroupsPacket(UUID uuid) {
        return !socketClient.isConnected() ?
                Futures.failed(new NotYetConnectedException()) :
                socketClient.writeAndAwaitResponse(new GroupsPackage(uuid));
    }

    private CompletableFuture<GetAllRoles2Package> getAllRolesPacket() {
        return !socketClient.isConnected() ?
                Futures.failed(new NotYetConnectedException()) :
                socketClient.writeAndAwaitResponse(new GetAllRoles2Package());
    }

    @SneakyThrows
    private IPermissionContext getPermissionContextDirectImpl(UUID uuid, boolean doLoad) {
        var context = permissionMap.get(uuid);
        if (context == null) {
            if (CoreApi.get().isOffline()) {
                var offlineContext = new PermissionContext(
                        uuid,
                        "offline",
                        CustomProfile.EMPTY,
                        StaffGroups.OWNER,
                        DonateGroups.GOD,
                        null,
                        new HashMap<>(0),
                        new HashSet<>(0),
                        null
                );
                cache.put(uuid, offlineContext);
                return offlineContext;
            }

            context = cache.getIfPresent(uuid);
            if (context == null && doLoad) {
                context = makeContext(getGroupsPacket(uuid).get(5L, TimeUnit.SECONDS));
                cache.put(uuid, context);
            }
        }
        return context;
    }

    private IPermissionContext makeContext(GroupsPackage packet) {
        return makeContext(new GroupData(
                packet.getPlayerName(),
                packet.getUsername(),
                packet.getPlayerGroup(),
                packet.getDonateGroup(),
                packet.getColor(),
                packet.getTextures(),
                packet.getOriginal(),
                packet.getCustomProfile(),
                packet.getRoles()
        ));
    }

    private IPermissionContext makeContext(GroupData data) {
        var playerId = data.getUuid();
        var result = recurseContextGroupData(data);
        CoreApi.get().bus().post(new PermissionsLoadEvent(playerId, result));
        return result;
    }

    private IPermissionContext recurseContextGroupData(GroupData data) {
        if (data == null) return null;

        var original = data.getOriginal();
        var staffGroup = getGroup(data.getPlayerGroup());
        var donateGroup = getGroup(data.getDonateGroup());
        var permissions = new HashSet<>(defaultPermissions);
        permissions.addAll(staffGroup.getPermissions());
        permissions.addAll(donateGroup.getPermissions());

        var context = new PermissionContext(
                data.getUuid(),
                data.getUsername(),
                data.getCustomProfile(),
                staffGroup,
                donateGroup,
                data.getColor(),
                data.getTextures(),
                permissions,
                original == null ? null : recurseContextGroupData(original)
        );
        applyGroup(context);

        var roles = data.getRoles();
        if (roles != null) {
            for (var role : roles) {
                var group = getGroup(role);
                if (group != null) context.registerGroup(group);
            }
        }

        return context;
    }

    private boolean checkPermission(String has, String required) {
        if (required.equals(has)) return true;

        var splitHas = has.split("\\.");
        var splitRequired = required.split("\\.");
        var lower = Math.min(splitHas.length, splitRequired.length);

        for (var i = 0; i < lower; i++) {
            var hasPart = splitHas[i];
            if (!hasPart.equals(splitRequired[i])) {
                return hasPart.equals("*");
            }
        }

        return splitRequired.length == splitHas.length;
    }

    @Override
    public Set<String> getDefaultPermissions() {
        return defaultPermissions;
    }

    @Override
    public void setPlayerPermissions(Function<UUID, Iterable<String>> playerPermissions) {
        this.playerPermissions = playerPermissions;
    }

    @SuppressWarnings("deprecation")
    public Collection<String> getPlayerRoles(UUID playerId, PlayerProfile profile) {
        var properties = profile.getGameProfile().getProperties();
        var roles = properties.get("__roles");
        if (roles == null) return Set.of();

        var roleNames = roles.stream()
                .map(Property::getValue)
                .collect(Collectors.toList());
        var role = permissionProperties.getGroupMembers().get(playerId);
        if (role != null) roleNames.add(role);
        return roleNames;
    }

    private void applyGroup(IPermissionContext context) {
        var members = permissionProperties.getGroupMembers();
        var groupName = members.get(context.getId());
        if (groupName != null) {
            var group = getGroup(groupName);
            context.registerGroup(group);

            var bestGroup = context.getBestGroup();
            context.setCustomProfile(new CustomProfile(bestGroup));
        }
    }

    @Override
    public void start() {
        enableTablePermissions();
    }

    @Override
    public void stop() {

    }

    @Override
    public boolean isRunning() {
        return MinecraftServer.SERVER.isRunning;
    }

}
