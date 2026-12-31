package dev.matswuuu.scp.core.realm;

import dev.matswuuu.config.ConfigSupplier;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.IServerPlatform;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.realm.RealmInfo;

public class RealmInitializer {

    private static final String ID_PLACEHOLDER = "%REALM_ID%";

    private final IRealmService realmService;

    public RealmInitializer(IRealmService realmService,
                            ConfigSupplier<RealmConfig> realmConfig) {
        this.realmService = realmService;
        updateCurrentRealm(realmConfig.get());
        realmConfig.onReload(this::updateCurrentRealm);
    }

    private void updateCurrentRealm(RealmConfig realmConfig) {
        RealmInfo realmInfo = realmService.getCurrentRealmInfo();
        RealmId id = realmInfo.getRealmId();

        String readableName = realmConfig.getReadableName();
        if (readableName != null && readableName.contains(ID_PLACEHOLDER)) {
            String idString = id.getId() < 0 ? "TEST-" + id.getId() : String.valueOf(id.getId());
            readableName = readableName.replace(ID_PLACEHOLDER, idString);
        }
        realmInfo.setReadableName(readableName);

        int maxPlayers = CoreApi.get().getPlatform() instanceof IServerPlatform
                ? realmConfig.getMaxPlayers() : 0;
        realmInfo.setMaxPlayers(maxPlayers);

        if (realmConfig.getGroupName() != null) {
            realmInfo.setGroupName(realmConfig.getGroupName());
        }
        if (realmConfig.getLobbyServer() != null) {
            realmInfo.setLobbyServer(realmConfig.getLobbyServer());
        }
        if (realmConfig.getExtraSlots() != null) {
            realmInfo.setExtraSlots(realmConfig.getExtraSlots());
        }
        if (realmConfig.getCanReconnect() != null) {
            realmInfo.setCanReconnect(realmConfig.getCanReconnect());
        }
        if (realmConfig.getRealmScoreboard() != null) {
            realmInfo.setRealmScoreboard(realmConfig.getRealmScoreboard());
        }
        if (realmConfig.getServicedServers() != null) {
            realmInfo.setServicedServers(realmConfig.getServicedServers());
        }
        if (realmConfig.getOverflowMultiplier() != null) {
            realmInfo.setOverflowMultiplier(realmConfig.getOverflowMultiplier());
        }
        if (realmConfig.getOptimisticOnline() != null) {
            realmInfo.setOptimisticOnline(realmConfig.getOptimisticOnline());
        }
        if (realmConfig.getSave() != null) {
            realmInfo.setSaveRealm(realmConfig.getSave());
        }
        if (realmConfig.getLobbyFallback() != null) {
            realmInfo.setLobbyFallback(realmConfig.getLobbyFallback());
        }
    }

}