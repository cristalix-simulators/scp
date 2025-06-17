package dev.matswuuu.scp.lobby.role;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.HashBasedTable;
import dev.matswuuu.scp.lobby.player.data.RoleData;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.donate.service.DonateService;
import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.scp.plugin.configuration.role.RoleConfiguration;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.plugin.utils.collection.CollectionUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LobbyRoleService extends RoleService {

    /**
     * Роли, которые будут выданы игрокам при старте игры
     */
    Cache<UUID, String> chosenRoles = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build();
    DonateService donateService;

    public LobbyRoleService(RoleConfiguration roleConfiguration,
                            DonateService donateService) {
        super(roleConfiguration);
        this.donateService = donateService;
    }

    @Nullable
    private String filterLast(Map<String, Integer> lastRoles) {
        return lastRoles.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .filter(e -> e.getValue() >= roleConfiguration.getLastMatch())
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    @NotNull
    private String filterWinRate(Map<String, Double> rolesWinRate) {
        return rolesWinRate.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow();
    }

    public Collection<Role> getAvailableRoles(SCPGamePlayer gamePlayer) {
        var purchasedRoles = gamePlayer.getRoles();
        var availableRoles = new ArrayList<Role>();

        for (var role : roleConfiguration.getRoles()) {
            var name = role.getName();
            if (!donateService.isDonate(name) || purchasedRoles.contains(name)) {
                availableRoles.add(role);
            }
        }

        return availableRoles;
    }

    public Role getChosenRole(SCPGamePlayer gamePlayer) {
        var playerId = gamePlayer.getId();
        var roleName = chosenRoles.getIfPresent(playerId);
        if (roleName == null) {
            var randomRole = randomizeRole(gamePlayer);
            chosenRoles.put(playerId, randomRole.getName());
            return randomRole;
        } else {
            return getRole(roleName);
        }
    }

    public void setChosenRole(SCPGamePlayer gamePlayer, String roleName) {
        if (roleName == null) {
            chosenRoles.invalidate(gamePlayer.getId());
        } else {
            chosenRoles.put(gamePlayer.getId(), roleName);
        }
    }

    public Role randomizeRole(SCPGamePlayer gamePlayer) {
        var matches = gamePlayer.getMatches();
        var roleDataMap = gamePlayer.getRoleDataMap();
        var availableRoles = getAvailableRoles(gamePlayer);

        /*
        В обоих случаях мы сохраняем субгруппу, чтобы
        потом выдать по ней роль
         */

        /* #1
        Логика такая: смотрим дату по всем ролям,
        сохраняем разницу между числом сыгранных
        матчей и последним матчем на роли
        */
        var lastRoles = HashBasedTable.<String, String, Integer>create();

        /* #2
        Логика такая: смотрим дату по всем ролям,
        сохраняем вин рейт каждой роли. Если в 1
        проверке количество игр не превышает число,
        указанное в MatchConfiguration#lastMatch, то
        выдаем роль на основе вин рейта
         */
        var rolesWinRate = HashBasedTable.<String, String, Double>create();

        for (var role : availableRoles) {
            var name = role.getName();
            var group = role.getGroup();
            var subgroup = role.getSubgroup();

            roleDataMap.putIfAbsent(name, new RoleData());
            var roleData = roleDataMap.get(name);
            var lastIndex = matches.indexOf(roleData.getLastMatchId());

            // ((количество игр) - (последняя игра на роли)) * (шанс роли)
            var amount = (int) ((matches.size() - lastIndex) * role.getProbability());
            lastRoles.put(group, subgroup, amount);
            rolesWinRate.put(group, subgroup, roleData.getWinRate());
        }

        var lastGroups = new HashMap<String, Integer>();
        for (var e : lastRoles.rowMap().entrySet()) {
            var key = e.getKey();
            for (var e2 : e.getValue().entrySet()) {
                lastGroups.merge(key, e2.getValue(), Integer::sum);
            }
        }

        // Субгруппа, на которой игрок играл давно
        var chosenGroup = filterLast(lastGroups);
        var subgroup = chosenGroup == null ? null : filterLast(lastRoles.row(chosenGroup));

        if (subgroup == null) {
            // Субгруппа с наименьшим вин рейтом
            var groupsWinRate = new HashMap<String, Double>();
            for (var e : rolesWinRate.rowMap().entrySet()) {
                var key = e.getKey();
                for (var e2 : e.getValue().entrySet()) {
                    groupsWinRate.merge(key, e2.getValue(), Double::sum);
                }
            }

            chosenGroup = filterWinRate(groupsWinRate);
            subgroup = filterWinRate(rolesWinRate.row(chosenGroup));
        }

        var finalSubgroup = subgroup;
        var roles = availableRoles.stream()
                .filter(role -> role.getSubgroup().equals(finalSubgroup))
                .toList();

        System.out.println(gamePlayer.getId() + " " + roles);

        return CollectionUtils.getRandomElement(roles);
    }

}
