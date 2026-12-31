package dev.matswuuu.scp.role;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.donate.DonateService;
import dev.matswuuu.scp.player.data.RoleData;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.role.configuration.RoleConfig;

import java.util.*;
import java.util.stream.Collectors;

public class LobbyRoleService extends RoleService {

    private final DonateService donateService;

    public LobbyRoleService(ConfigSupplier<RoleConfig> roleConfig,
                            DonateService donateService) {
        super(roleConfig);
        this.donateService = donateService;
    }

    public Collection<Role> getAvailableRoles(SCPGamePlayer gamePlayer) {
        RoleConfig config = roleConfig.get();
        var possibleRoles = config.getPossibleRoles().stream()
                .flatMap(role -> role.getRoles().stream())
                .collect(Collectors.toSet());
        var purchasedRoles = gamePlayer.getRoles();
        return config.getRoles().stream()
                .filter(role -> !donateService.isDonate(role.getName()) || purchasedRoles.contains(role.getName()))
                .filter(role -> possibleRoles.contains(role.getName()))
                .toList();
    }

    public SequencedMap<String, Double> getSortedRoles(SCPGamePlayer gamePlayer) {
        var matches = gamePlayer.getMatches();
        var roleDataMap = gamePlayer.getRoleDataMap();
        var availableRoles = getAvailableRoles(gamePlayer);

        var priorities = HashBasedTable.<String, String, Double>create();

        var config = roleConfig.get();
        final double weight = config.getWeight();
        final int lastMatch = config.getLastMatch();
        final int minMatch = config.getMinMatch();

        for (var role : availableRoles) {
            var name = role.getName();
            var group = role.getGroup();
            var subgroup = role.getSubgroup();

            var roleData = roleDataMap.computeIfAbsent(name, _ -> new RoleData());

            var lastIndex = matches.indexOf(roleData.getLastMatchId());
            if (lastIndex == -1) lastIndex = 0;

            var diff = Math.max(matches.size() - lastIndex, 0);
            if (lastMatch > 0) diff = Math.min(diff, lastMatch);

            var winrate = roleData.getWinrate();
            if (roleData.getTotalGames() == 0 || (minMatch > 0 && roleData.getTotalGames() < minMatch)) {
                winrate = 0.5;
            }
            var priority = diff + (1 - winrate) * weight;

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
                .sorted(Comparator.comparingDouble(Table.Cell<String, String, Double>::getValue).reversed()
                        .thenComparing(Table.Cell::getColumnKey))
                .collect(Collectors.toMap(
                        Table.Cell::getColumnKey,
                        Table.Cell::getValue,
                        (oldValue, _) -> oldValue,
                        LinkedHashMap::new));
    }

}
