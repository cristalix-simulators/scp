package dev.matswuuu.sprukkit.game.whitelist;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.permission.configuration.NullGroup;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.permissions.IGroup;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WhitelistManager {

    WhitelistConfiguration whitelistConfiguration;
    JsonObject whitelistJson;
    /**
     * @param stringStaffGroup Название стафф группы
     * @return Возвращает IGroup или NullGroup.INSTANCE,
     * если группа не была найдена
     */
    private IGroup getGroup(String stringStaffGroup) {
        return stringStaffGroup.equals(NullGroup.NAME) ?
            NullGroup.INSTANCE : IPermissionService.get().getGroup(stringStaffGroup);
    }

    /**
     * Проверяет может ли зайти игрок
     * @param groups Список групп
     * @param stringStaffGroup Название стафф группы
     * @return true - если список содержит NullGroup.INSTANCE
     * или группу игрока
     */
    private boolean isAllowed(Collection<IGroup> groups, String stringStaffGroup) {
        if (groups.contains(NullGroup.INSTANCE)) return true;
        else return groups.contains(getGroup(stringStaffGroup));
    }

    /**
     * Добавляет игрока в вайтлист
     * @param playerId UUID игрока
     */
    public void addToWhitelist(UUID playerId) {
        log.info("Player {} was added to the whitelist", playerId);
        whitelistJson.addProperty(playerId.toString(), true);
    }

    /**
     * Добавляет игрока в блэклист
     * @param playerId UUID игрока
     */
    public void addToBlacklist(UUID playerId) {
        log.info("Player {} was added to the blacklist", playerId);
        whitelistJson.addProperty(playerId.toString(), false);
    }

    /**
     * Убирает игрока из белого/черного списка
     * @param playerId UUID игрока
     */
    public void removeFromList(UUID playerId) {
        log.info("Player {} was removed from the list", playerId);
        whitelistJson.remove(playerId.toString());
    }

    /**
     * Проверяет находится ли игрок в вайтлисте
     * @param playerId UUID игрока
     * @return true - если игрок есть вайтлисте,
     * false - если нет
     */
    public boolean isWhitelisted(UUID playerId) {
        var element = whitelistJson.get(playerId.toString());
        return element != null && element.getAsBoolean();
    }

    /**
     * Проверяет находится ли группа игрока в вайтлисте
     * @param stringStaffGroup Название стафф группы
     * @return true - если да, false - если нет
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean isWhitelisted(String stringStaffGroup) {
        var whitelistedGroups = whitelistConfiguration.getWhitelistedGroups();
        if (whitelistConfiguration.isApplyHigherGroups()) {
            var sortedGroups = whitelistedGroups.stream()
                    .sorted(Comparator.comparingInt(IGroup::getPriority))
                    .toList();
            if (!sortedGroups.isEmpty())
                return sortedGroups.getFirst().getPriority() <= getGroup(stringStaffGroup).getPriority();
        }

        return isAllowed(whitelistConfiguration.getWhitelistedGroups(), stringStaffGroup);
    }

    /**
     * Проверяет находится ли игрок в блэклисте
     * @param playerId UUID игрока
     * @return true - если игрок есть блэклисте,
     * false - если нет
     */
    public boolean isBlacklisted(UUID playerId) {
        var element = whitelistJson.get(playerId.toString());
        return element != null && !element.getAsBoolean();
    }

    /**
     * Проверяет находится ли группа игрока в блэклисте
     * @param stringStaffGroup Название стафф группы
     * @return true - если да, false - если нет
     */
    public boolean isBlacklisted(String stringStaffGroup) {
        return isAllowed(whitelistConfiguration.getBlacklistedGroups(), stringStaffGroup);
    }

    /**
     * Проверяет отключено ли сообщение при заходе у
     * стафф группы
     * @param stringStaffGroup Название стафф группы
     * @return true - если да, false - если нет
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean isTestWarningSuppressed(String stringStaffGroup) {
        return isAllowed(whitelistConfiguration.getSuppressTestWarningGroups(), stringStaffGroup);
    }

    /**
     * @return Сообщение, которое будет отправлено игроку, если
     * активный профиль - "test", и если оно не отключено для
     * стафф группы игрока
     */
    public String getTestWarning() {
        return whitelistConfiguration.getTestWarning();
    }

    public String getBlacklistedMessage() {
        return whitelistConfiguration.getBlacklistedMessage();
    }

    /**
     * @return Все имена игроков в вайтлисте
     */
    public CompletableFuture<List<String>> getWhitelistedPlayers() {
        var ids = whitelistJson.asMap().entrySet().stream()
                .filter(e -> e.getValue().getAsBoolean())
                .map(e -> UUID.fromString(e.getKey()))
                .toList();
        return IAccountService.get().convertUuids(ids);
    }

    /**
     * @return Все имена игроков в блэклисте
     */
    public CompletableFuture<List<String>> getBlacklistedPlayers() {
        var ids = whitelistJson.asMap().entrySet().stream()
                .filter(e -> !e.getValue().getAsBoolean())
                .map(e -> UUID.fromString(e.getKey()))
                .toList();
        return IAccountService.get().convertUuids(ids);
    }

}
