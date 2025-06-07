package dev.matswuuu.scp.plugin.security.hardware.data;

import dev.matswuuu.twindetector.ClientHardwareData;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Document("client_hardware")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class ClientHardwareEntity {

    @Id
    UUID playerId;
    List<ClientHardwareData> hardwareList;

    public ClientHardwareEntity(UUID playerId) {
        this.playerId = playerId;
        this.hardwareList = new ArrayList<>();
    }

}