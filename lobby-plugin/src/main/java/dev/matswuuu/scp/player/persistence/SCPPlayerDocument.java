package dev.matswuuu.scp.player.persistence;

import dev.matswuuu.scp.player.data.RoleDataDocument;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.cosmetics.persistence.CosmeticsDocument;
import dev.matswuuu.scp.player.StatisticsKey;
import lombok.Data;

import java.util.*;
import java.util.stream.Collectors;

@Data
public class SCPPlayerDocument {

    private UUID id;
    private Map<String, Integer> purchasedDonate = new HashMap<>();
    private List<Long> matches = new ArrayList<>();
    private Map<String, RoleDataDocument> roleDataMap = new HashMap<>();
    private Set<String> roles = new HashSet<>();
    private Map<StatisticsKey, Long> topData = new EnumMap<>(StatisticsKey.class);
    private CosmeticsDocument cosmetics = new CosmeticsDocument();
    private int coins;
    private int xp;

    protected SCPGamePlayer createPlayer(UUID playerId) {
        SCPGamePlayer gamePlayer = new SCPGamePlayer();
        gamePlayer.setId(playerId);
        return gamePlayer;
    }

    public void write(SCPGamePlayer scpPlayer) {
        setId(scpPlayer.getId());
        setPurchasedDonate(scpPlayer.getPurchasedDonate());
        setMatches(scpPlayer.getMatches());
        setRoleDataMap(scpPlayer.getRoleDataMap().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> RoleDataDocument.from(e.getValue()))));
        setRoles(scpPlayer.getRoles());
        setTopData(scpPlayer.getTopData());
        setCosmetics(CosmeticsDocument.from(scpPlayer.getCosmetics()));
        setCoins(scpPlayer.getCoins());
        setXp(scpPlayer.getXp());
    }

    public SCPGamePlayer read() {
        SCPGamePlayer scpPlayer = createPlayer(id);
        scpPlayer.setPurchasedDonate(new HashMap<>(purchasedDonate));
        scpPlayer.setMatches(new ArrayList<>(matches));
        scpPlayer.setRoleDataMap(roleDataMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> RoleDataDocument.to(e.getValue()))));
        scpPlayer.setRoles(new HashSet<>(roles));
        scpPlayer.setTopData(new HashMap<>(topData));
        scpPlayer.setCosmetics(CosmeticsDocument.to(cosmetics));
        scpPlayer.setCoins(coins);
        scpPlayer.setXp(xp);
        return scpPlayer;
    }

}
