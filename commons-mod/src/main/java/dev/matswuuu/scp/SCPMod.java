package dev.matswuuu.scp;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.twindetector.HardwareService;
import dev.xdark.clientapi.event.chat.ChatSend;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.concurrent.CompletableFuture;

public class SCPMod extends AbstractSprukkitMod {

    public SCPMod() {
        super();
        setModNamespace(SCPChannel.NAMESPACE);
    }

}
