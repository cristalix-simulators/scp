package dev.matswuuu.scp.hardware;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.matswuuu.scp.hardware.payload.ClientHardwarePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.twindetector.HardwareService;
import dev.xdark.clientapi.ClientApi;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class SCPHardwareService extends HardwareService implements Manager {

    public SCPHardwareService() {
        super(Enginex.getClientApi());
    }

    @Override
    public void initialize() {
        Enginex.getTimerManager().after(60, self -> sendClientData());
    }

    private void sendClientData() {
        val hardware = getHardware();
        val payload = new ClientHardwarePayload(hardware);
        MessageService.get().sendJson(SCPChannel.CLIENT_INFO, payload);
    }

}
