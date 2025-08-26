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

            var roleData = roleDataMap.computeIfAbsent(name, _ -> new RoleData());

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
