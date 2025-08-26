package dev.matswuuu.scp.lobby.twink.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import dev.matswuuu.twindetector.ClientHardwareData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@JsonPayload
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ClientHardwarePayload {

    ClientHardwareData hardware;

}
