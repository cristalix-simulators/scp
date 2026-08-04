package dev.matswuuu.sprukkit.game.whitelist;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.diamondden.api.AsyncPreLoginEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.apache.commons.lang3.ArrayUtils;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WhitelistPlayerListener {

    private static final String TEST_PROFILE = "test";
    private static final String PROD_PROFILE = "prod";

    Environment environment;
    WhitelistManager whiteListManager;

    private String getProperty(GameProfile profile, String key) {
        return profile.getProperties().get(key).toArray(Property[]::new)[0].getValue();
    }

    /**
     * Проверяет находится ли игрок в вайтлисте или блэклисте.
     * <p>
     * Если текущий профиль "prod", игрок зайдет на сервер
     * не смотря ни на что.
     */
    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPreLoginEvent(AsyncPreLoginEvent event) {
        var playerId = event.getPlayerId();

        var isProdServer = ArrayUtils.contains(environment.getActiveProfiles(), PROD_PROFILE);
        if (isProdServer || whiteListManager.isWhitelisted(playerId)) {
            event.allow();
            return;
        }

        var gameProfile = event.getGameProfile();
        var staffGroup = getProperty(gameProfile, "group.staff");
        var donateGroup = getProperty(gameProfile, "group.donate");
        log.info("{}({}) with staff group '{}', donate group '{}' tries to join",
                gameProfile.getName(), playerId, staffGroup, donateGroup);

        if (whiteListManager.isBlacklisted(playerId) ||
                whiteListManager.isBlacklisted(staffGroup) ||
                !whiteListManager.isWhitelisted(staffGroup))
            event.disconnect(whiteListManager.getBlacklistedMessage());
        else
            event.allow();
    }

    /**
     * Если профиль "test" и стафф група не добавлена в
     * {@link WhitelistConfiguration#suppressTestWarningGroups},
     * то игроку отправится сообщение, указанное в конгфиге
     * (sprukkit.whitelist.testWarning)
     */
    @SuppressWarnings("deprecation")
    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!ArrayUtils.contains(environment.getActiveProfiles(), TEST_PROFILE)) return;

        var player = event.getPlayer();
        var stringStaffGroup = getProperty(player.getPlayerProfile().getGameProfile(), "group.staff");

        if (!whiteListManager.isTestWarningSuppressed(stringStaffGroup)) {
            var components = Collections.nCopies(10,
                    new TranslatableComponent(whiteListManager.getTestWarning()));
            player.sendMessage(components.toArray(TranslatableComponent[]::new));
        }
    }

}
