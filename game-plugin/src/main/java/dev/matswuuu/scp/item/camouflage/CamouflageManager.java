package dev.matswuuu.scp.item.camouflage;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.item.ItemCooldownService;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionChoosePayload;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionMenuOpenPayload;
import dev.matswuuu.scp.item.event.item.weapon.PlayerShootEvent;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.util.ItemUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.event.EventContext;

import java.util.Arrays;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CamouflageManager implements GameLifecycle {

    private static final String CAMOUFLAGE_ENABLED = "camouflage-enabled";

    private final GameRoleService roleService;
    private final SessionPlayerService playerService;
    private final ItemCooldownService itemCooldownService;
    private final MessageService messageService;

    public void open(SCPPlayer player, ItemStack itemStack) {
        var roles = getAllowedRoles(itemStack).stream()
                .map(roleService::getRole)
                .toList();
        var data = roles.stream()
                .map(role -> new CamouflageSelectionMenuOpenPayload.RoleData(role.getName(), role.getModel().path()))
                .toList();

        messageService.send(player.getPlayer(), SCPChannel.CAMOUFLAGE_SELECTION_OPEN, 
                new CamouflageSelectionMenuOpenPayload(data));
    }

    public void enable(SCPPlayer scpPlayer, Role role) {
        var player = scpPlayer.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (!itemCooldownService.handle(scpPlayer, itemStack)) return;

        scpPlayer.putMetadata(CAMOUFLAGE_ENABLED, true);
        scpPlayer.putMetadata(SCPNBT.CAMOUFLAGE_ROLE, role);
        roleService.setModel(player, role.getModel());
        playerService.updateTagsOf(scpPlayer);

        itemStack = ItemUtil.setNbt(player, itemStack, SCPNBT.CAMOUFLAGE_STATE, true);
        itemStack = ItemUtil.setNbt(player, itemStack, SCPNBT.TEXTURE_KEY, SCPNBT.CAMOUFLAGE_DISABLED);

        var actionDuration = NBTUtils.getLong(itemStack, SCPNBT.ACTION_DURATION);
        ((SCPSessionPlayer) scpPlayer).getArena().getContext()
                .after(actionDuration / 50, _ -> disable(scpPlayer));
    }

    public void disable(SCPPlayer scpPlayer) {
        if (!scpPlayer.getBoolean(CAMOUFLAGE_ENABLED)) return;

        scpPlayer.removeMetadata(CAMOUFLAGE_ENABLED);
        scpPlayer.removeMetadata(SCPNBT.CAMOUFLAGE_ROLE);

        var role = scpPlayer.getRole();
        var player = scpPlayer.getPlayer();
        roleService.setModel(player, role.getModel());
        playerService.updateTagsOf(scpPlayer);

        Arrays.stream(player.getInventory().getContents())
                .filter(itemStack -> NBTUtils.hasKey(itemStack, SCPNBT.CAMOUFLAGE_STATE))
                .findFirst()
                .ifPresent(itemStack -> {
                    itemStack = ItemUtil.setNbt(player, itemStack, SCPNBT.CAMOUFLAGE_STATE, false);
                    ItemUtil.setNbt(player, itemStack, SCPNBT.TEXTURE_KEY, SCPNBT.CAMOUFLAGE_ENABLED);
                });
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.subscribe(EntityDamageEvent.class, EventPriority.MONITOR, event -> {
            if (event.isCancelled()) return;
            onPlayerDamage(event);
        });
        context.subscribe(PlayerInteractEvent.class, this::onPlayerInteract);
        context.subscribe(PlayerShootEvent.class, this::onPlayerShoot);
    }

    private void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        var scpPlayer = playerService.getSessionPlayer(player);
        disable(scpPlayer);
    }

    private void onPlayerInteract(PlayerInteractEvent event) {
        System.out.println(event);
        if (event.getHand() != EquipmentSlot.HAND) return;
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        var scpPlayer = playerService.getSessionPlayer(player);

        var itemStack = player.getInventory().getItemInMainHand();
        if (!ItemUtil.getItemType(itemStack).equals(SCPNBT.CAMOUFLAGE_TYPE)) return;

        var enabled = NBTUtils.getBoolean(itemStack, SCPNBT.CAMOUFLAGE_STATE);
        if (!enabled) {
            open(scpPlayer, itemStack);
        } else {
            disable(scpPlayer);
        }
    }

    private void onPlayerShoot(PlayerShootEvent event) {
        disable(event.getGamePlayer());
    }

    public void onCamouflageSelectionChoose(Player player, CamouflageSelectionChoosePayload message) {
        var scpPlayer = playerService.getSessionPlayer(player);
        var roleName = message.getRoleName();

        var itemStack = player.getInventory().getItemInMainHand();
        if (!ItemUtil.getItemType(itemStack).equals(SCPNBT.CAMOUFLAGE_TYPE)) return;

        var allowedRoles = getAllowedRoles(itemStack);
        if (!allowedRoles.contains(roleName)) return;

        var role = roleService.getRole(roleName);
        if (role == null) return;

        enable(scpPlayer, role);
    }

    private List<String> getAllowedRoles(ItemStack itemStack) {
        return NBTUtils.getNbtTag(itemStack).getList(SCPNBT.CAMOUFLAGE_ROLES, 8).list.stream()
                .map(v -> ((NBTTagString) v).data)
                .toList();
    }

}
