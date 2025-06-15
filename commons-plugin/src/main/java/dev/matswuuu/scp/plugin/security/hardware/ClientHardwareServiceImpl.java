package dev.matswuuu.scp.plugin.security.hardware;

import dev.matswuuu.scp.plugin.security.hardware.data.ClientHardwareEntity;
import dev.matswuuu.scp.plugin.security.hardware.repository.ClientHardwareRepository;
import dev.matswuuu.twindetector.ClientHardwareData;
import dev.matswuuu.twindetector.ClientHardwareService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.Block;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

//@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ClientHardwareServiceImpl implements ClientHardwareService {

    ClientHardwareRepository hardwareRepository;

    @Cacheable(value = "clientData", key = "#playerId")
    @Override
    public Collection<ClientHardwareData> getClientData(UUID playerId) {
        return hardwareRepository.findById(playerId)
                .map(ClientHardwareEntity::getHardwareList)
                .orElse(List.of());
    }

    @Override
    public Map<UUID, Collection<ClientHardwareData>> getBulkClientData(Collection<UUID> playerIds) {
        var result = new HashMap<UUID, Collection<ClientHardwareData>>();
        var entities = hardwareRepository.findAllById(playerIds);
        for (var entity : entities) {
            result.put(entity.getPlayerId(), entity.getHardwareList());
        }
        return result;
    }

    @CachePut(value = "clientData", key = "#playerId")
    @Override
    public void saveClientData(UUID playerId, ClientHardwareData data) {
        var entity = hardwareRepository.findById(playerId).orElse(new ClientHardwareEntity(playerId));
        entity.getHardwareList().add(data);
        hardwareRepository.save(entity);
    }

}
