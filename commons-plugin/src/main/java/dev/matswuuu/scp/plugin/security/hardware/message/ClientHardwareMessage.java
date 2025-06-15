package dev.matswuuu.scp.plugin.security.hardware.message;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import dev.matswuuu.twindetector.ClientHardwareData;
import lombok.Value;

@JsonPayload
public record ClientHardwareMessage(ClientHardwareData hardware) {

}
