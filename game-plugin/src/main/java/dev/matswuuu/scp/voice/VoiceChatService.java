package dev.matswuuu.scp.voice;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.chat.ChatType;
import dev.matswuuu.scp.chat.config.ChatConfig;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.CooldownUtils;
import dev.matswuuu.scp.util.HudUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.keybinding.data.KeyBinding;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.voice.IVoiceService;
import ru.cristalix.core.voice.VoiceChatSettings;
import ru.cristalix.core.voice.VoicePlayer;
import ru.cristalix.core.voice.room.VoiceRoom;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class VoiceChatService implements PlayerGameLifecycle {

    private final Plugin plugin;
    private final ConfigSupplier<ChatConfig> chatConfig;
    private final IArenaController<IArena> arenaController;
    private final KeyBinding toggleKeyBinding;
    private final Map<UUID, Map<ChatType, VoiceRoom>> arenaRooms = new HashMap<>();
    private final Map<UUID, ChatType> selectedChats = new HashMap<>();
    private final Set<UUID> toggleBindingPlayers = new HashSet<>();

    public VoiceChatService(Plugin plugin,
                            ConfigSupplier<ChatConfig> chatConfig,
                            IArenaController<IArena> arenaController) {
        this.plugin = plugin;
        this.chatConfig = chatConfig;
        this.arenaController = arenaController;
        this.toggleKeyBinding = KeyBinding.builder()
                .defaultKey(47) // V
                .category("SCP")
                .description(SCPi18n.SCP_GAME_BIND_VOICE_CHAT)
                .onPlayerPressed((player, _) -> toggleChat(player))
                .build();
    }

    public void init() {
        IVoiceService.register(plugin);
        IVoiceService.get().updateSettings(VoiceChatSettings.builder()
                .maxDinstanceInBlocks(chatConfig.get().getMaxVoiceDistance())
                .spatial(true)
                .build());
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var voiceService = IVoiceService.get();

        var rooms = new EnumMap<ChatType, VoiceRoom>(ChatType.class);
        for (var chatType : ChatType.values()) {
            rooms.put(chatType, voiceService.createRoom());
        }
        arenaRooms.put(arena.getId(), rooms);

        arena.getContext().every(20, _ -> update(arena));
    }

    @Override
    public void initialize(GameSCPArena arena) {
        syncBindings(arena);
    }

    @Override
    public void stop(GameSCPArena arena) {
        var rooms = arenaRooms.remove(arena.getId());
        if (rooms != null) {
            for (var room : rooms.values()) {
                for (var playerId : room.getPlayerMap()) {
                    var player = Bukkit.getPlayer(playerId);
                    if (player != null) {
                        room.removePlayer(player);
                    }
                }
            }
        }
        for (var player : arena.getPlayers()) {
            toggleBindingPlayers.remove(player.getUniqueId());
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        selectedChats.remove(player.getId());
        toggleBindingPlayers.remove(player.getId());
        var voicePlayer = VoicePlayer.getOrNull(player.getPlayer());
        if (voicePlayer != null) {
            voicePlayer.removeFromAllRooms();
        }
    }

    private void syncBindings(GameSCPArena arena) {
        var keyBindingManager = Wada.get().getKeyBindingManager();
        for (var player : arena.getPlayers()) {
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            var role = scpPlayer.getRole();
            var shouldHaveBinding = role != null && role.getChats().size() > 1;

            var playerId = player.getUniqueId();
            if (shouldHaveBinding) {
                if (toggleBindingPlayers.add(playerId)) {
                    keyBindingManager.add(player, toggleKeyBinding);
                }
            } else if (toggleBindingPlayers.remove(playerId)) {
                keyBindingManager.remove(player, List.of(toggleKeyBinding));
            }
        }
    }

    public void toggleChat(Player player) {
        CooldownUtils.execute(player, "toggle-voice", () -> {
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            var role = scpPlayer.getRole();
            if (role == null) return;

            var chats = role.getChats();
            if (chats.isEmpty()) return;

            var current = selectedChats.get(player.getUniqueId());
            if (current == null || !chats.contains(current)) {
                current = chats.getFirst();
            }

            var next = chats.get((chats.indexOf(current) + 1) % chats.size());
            if (next == current) return;

            selectedChats.put(player.getUniqueId(), next);
            HudUtil.sendMessage(SCPi18n.SCP_GAME_VOICE_SWITCHED, player, next.getDisplayName());
            syncPlayer(player);
        }, 2, TimeUnit.SECONDS);
    }

    private void update(GameSCPArena arena) {
        if (arena.getStatus() != ArenaStatus.STARTED) return;

        var rooms = arenaRooms.get(arena.getId());
        if (rooms == null) return;

        for (var player : arena.getPlayers()) {
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            var targetRoom = scpPlayer.isAlive() ? getTargetRoom(scpPlayer, rooms) : null;
            movePlayer(player, targetRoom);
        }

        syncBindings(arena);
    }

    private void syncPlayer(Player player) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
        if (arena == null) return;

        var rooms = arenaRooms.get(arena.getId());
        if (rooms == null) return;

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        var targetRoom = scpPlayer.isAlive() ? getTargetRoom(scpPlayer, rooms) : null;
        movePlayer(player, targetRoom);
    }

    private void movePlayer(Player player, VoiceRoom targetRoom) {
        var voicePlayer = VoicePlayer.getOrNull(player);
        if (voicePlayer == null) return;

        var currentRooms = Set.copyOf(voicePlayer.getRooms());
        if (targetRoom != null) {
            for (var room : currentRooms) {
                if (room != targetRoom) {
                    room.removePlayer(player);
                }
            }
            if (!voicePlayer.getRooms().contains(targetRoom)) {
                targetRoom.addPlayer(player);
            }
        } else {
            for (var room : currentRooms) {
                room.removePlayer(player);
            }
        }
    }

    private VoiceRoom getTargetRoom(SCPSessionPlayer scpPlayer, Map<ChatType, VoiceRoom> rooms) {
        var role = scpPlayer.getRole();
        if (role == null) return null;

        var chats = role.getChats();
        if (chats.isEmpty()) return rooms.get(ChatType.HUMAN);

        var selected = selectedChats.get(scpPlayer.getId());
        if (selected == null || !chats.contains(selected)) {
            selected = chats.getFirst();
            selectedChats.put(scpPlayer.getId(), selected);
        }
        return rooms.get(selected);
    }

}
