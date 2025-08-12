package dev.matswuuu.scp.lobby.role;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import dev.matswuuu.scp.lobby.player.data.RoleData;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.donate.service.DonateService;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.role.configuration.RoleConfiguration;
import dev.matswuuu.scp.plugin.role.RoleService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LobbyRoleService extends RoleService {

    DonateService donateService;

    public LobbyRoleService(RoleConfiguration roleConfiguration,
                            DonateService donateService) {
        super(roleConfiguration);
        this.donateService = donateService;
    }

    public Collection<Role> getAvailableRoles(SCPGamePlayer gamePlayer) {
        var possibleRoles = roleConfiguration.getPossibleRoles().stream()
                .flatMap(role -> role.roles().stream())
                .collect(Collectors.toSet());
        var purchasedRoles = gamePlayer.getRoles();
        return roleConfiguration.getRoles().stream()
                .filter(role -> !donateService.isDonate(role.getName()) || purchasedRoles.contains(role.getName()))
                .filter(role -> possibleRoles.contains(role.getName()))
                .toList();
    }

    /**
     * @return Сортированный список ролей, состоящий из
     * ключ - группа, значение - сортированный список субгрупп
     */
//    public Role getNextRoles(SCPGamePlayer gamePlayer) {
//        var matches = gamePlayer.getMatches();
//        var roleDataMap = gamePlayer.getRoleDataMap();
//        var availableRoles = getAvailableRoles(gamePlayer);
//
//        /*
//        В обоих случаях мы сохраняем субгруппу, чтобы
//        потом выдать по ней роль
//         */
//
//        /* #1
//        Логика такая: смотрим дату по всем ролям,
//        сохраняем разницу между числом сыгранных
//        матчей и последним матчем на роли
//        */
//        var lastRoles = HashBasedTable.<String, String, Integer>create();
//
//        /* #2
//        Логика такая: смотрим дату по всем ролям,
//        сохраняем вин рейт каждой роли. Если в 1
//        проверке количество игр не превышает число,
//        указанное в MatchConfiguration#lastMatch, то
//        выдаем роль на основе вин рейта
//         */
//        var rolesWinRate = HashBasedTable.<String, String, Double>create();
//
//        for (var role : availableRoles) {
//            var name = role.getName();
//            var group = role.getGroup();
//            var subgroup = role.getSubgroup();
//
//            roleDataMap.putIfAbsent(name, new RoleData());
//            var roleData = roleDataMap.get(name);
//            var lastIndex = matches.indexOf(roleData.getLastMatchId());
//            if (lastIndex == -1) lastIndex = 0;
//
//            // ((количество игр) - (последняя игра на роли)) = давность игры
//            var diff = matches.size() - lastIndex;
//            var winrate = roleData.getWinrate();
//
//            lastRoles.put(group, subgroup, diff);
//            rolesWinRate.put(group, subgroup, winrate);
//        }
//
//        var lastGroups = new HashMap<String, Integer>();
//        for (var e : lastRoles.rowMap().entrySet()) {
//            var key = e.getKey();
//            for (var e2 : e.getValue().entrySet()) {
//                lastGroups.merge(key, e2.getValue(), Integer::sum);
//            }
//        }
//
//        // Группа, на которой игрок играл давно
//        var chosenGroup = filterLast(lastGroups);
//        // Субгруппа, на которой игрок играл давно в этой группе
//        var subgroup = chosenGroup == null ? null : filterLast(lastRoles.row(chosenGroup));
//
//        if (subgroup == null) {
//            // Субгруппа с наименьшим вин рейтом
//            var groupsWinRate = new HashMap<String, Double>();
//            for (var e : rolesWinRate.rowMap().entrySet()) {
//                var key = e.getKey();
//                for (var e2 : e.getValue().entrySet()) {
//                    groupsWinRate.merge(key, e2.getValue(), Double::sum);
//                }
//            }
//
//            chosenGroup = filterWinRate(groupsWinRate);
//            subgroup = filterWinRate(rolesWinRate.row(chosenGroup));
//        }
//
//        var finalSubgroup = subgroup;
//        var roles = availableRoles.stream()
//                .filter(role -> role.getSubgroup().equals(finalSubgroup))
//                .toList();
//
//        System.out.println(gamePlayer.getId() + " " + roles);
//
//        return CollectionUtils.getRandomElement(roles);
//    }

    public SequencedMap<String, Double> getSortedRoles(SCPGamePlayer gamePlayer) {
        var matches = gamePlayer.getMatches();
        var roleDataMap = gamePlayer.getRoleDataMap();
        var availableRoles = getAvailableRoles(gamePlayer);

        var priorities = HashBasedTable.<String, String, Double>create();

        final double WEIGHT = 75.0;

        for (var role : availableRoles) {
            var name = role.getName();
            var group = role.getGroup();
            var subgroup = role.getSubgroup();

            var roleData = roleDataMap.computeIfAbsent(name, vv -> new RoleData());

            var lastIndex = matches.indexOf(roleData.getLastMatchId());
            if (lastIndex == -1) lastIndex = 0;

            var diff = matches.size() - lastIndex;
            var winrate = roleData.getWinrate();
            var priority = diff + (1 - winrate) * WEIGHT;

            var current = priorities.get(group, subgroup);
            priorities.put(group, subgroup, current == null ? priority : current + priority);
        }

        // Count roles per subgroup for averaging
        var subgroupCounts = HashBasedTable.<String, String, Integer>create();
        for (var role : availableRoles) {
            var group = role.getGroup();
            var subgroup = role.getSubgroup();
            var current = Optional.ofNullable(subgroupCounts.get(group, subgroup)).orElse(0);
            subgroupCounts.put(group, subgroup, current + 1);
        }

        // Average priorities
        for (var cell : priorities.cellSet()) {
            var group = cell.getRowKey();
            var subgroup = cell.getColumnKey();
            var totalPriority = cell.getValue();
            var count = subgroupCounts.get(group, subgroup);
            priorities.put(group, subgroup, totalPriority / count);
        }

        // Flatten and sort subgroups by priority descending
        return priorities.cellSet().stream()
                .sorted(Comparator.comparingDouble(Table.Cell<String, String, Double>::getValue).reversed())
                .collect(Collectors.toMap(
                        Table.Cell::getColumnKey,
                        Table.Cell::getValue,
                        (oldValue, _) -> oldValue,
                        LinkedHashMap::new));
    }

}
