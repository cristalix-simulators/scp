package dev.matswuuu.sprukkit.twink;

import de.qaware.tools.collectioncacheableforspring.CollectionCacheable;
import dev.matswuuu.sprukkit.twink.configuration.ClientHardwareMongoConfiguration;
import dev.matswuuu.sprukkit.twink.data.ClientHardwareEntity;
import dev.matswuuu.twindetector.ClientHardwareData;
import dev.matswuuu.twindetector.ClientHardwareService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.*;

@ConditionalOnProperty("mongodb.hardware.enable")
@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientHardwareServiceImpl implements ClientHardwareService {

    ReactiveMongoTemplate mongoTemplate;

    public ClientHardwareServiceImpl(ClientHardwareMongoConfiguration configuration) {
        this.mongoTemplate = configuration.getMongoTemplate();
    }

    @Cacheable(value = "hardware", key = "#playerId")
    @Override
    public Collection<ClientHardwareData> getClientData(UUID playerId) {
        var hardware = mongoTemplate.findById(playerId, ClientHardwareEntity.class).block();
        return hardware == null ? List.of() : hardware.getHardwareList();
    }

    @CollectionCacheable(value = "hardware")
    @Override
    public Map<UUID, Collection<ClientHardwareData>> getBulkClientData(Collection<UUID> playerIds) {
        var result = new HashMap<UUID, Collection<ClientHardwareData>>();

        var query = new Query();
        query.addCriteria(Criteria.where("_id").in(playerIds));

        var entities = mongoTemplate.find(query, ClientHardwareEntity.class)
                .collectList()
                .block();
        for (var entity : entities) {
            result.put(entity.getPlayerId(), entity.getHardwareList());
        }

        return result;
    }

    @CachePut(value = "hardware", key = "#playerId")
    @Override
    public void saveClientData(UUID playerId, ClientHardwareData data) {
        // TODO: Add check logic for uniqueness
//        if (data.getResourcePacks() != null) data.getResourcePacks().clear();
//
        var entity = mongoTemplate.findById(playerId, ClientHardwareEntity.class).block();
        if (entity == null) entity = new ClientHardwareEntity(playerId);
        var hardwareDataList = entity.getHardwareList();
        if (!hardwareDataList.contains(data)) {
            hardwareDataList.add(data);
        }
//
        mongoTemplate.save(entity).block();
        log.info("Save hardware info for {}", playerId);
    }

}
