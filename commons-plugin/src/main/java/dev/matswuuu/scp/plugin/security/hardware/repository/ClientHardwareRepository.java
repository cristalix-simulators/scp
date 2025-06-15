package dev.matswuuu.scp.plugin.security.hardware.repository;

import dev.matswuuu.scp.plugin.security.hardware.data.ClientHardwareEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ClientHardwareRepository extends MongoRepository<ClientHardwareEntity, UUID> {
}