package dev.matswuuu.scp.plugin.security.hardware.repository;

import dev.matswuuu.scp.plugin.security.hardware.data.ClientHardwareEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface ClientHardwareRepository extends MongoRepository<ClientHardwareEntity, UUID> {
}