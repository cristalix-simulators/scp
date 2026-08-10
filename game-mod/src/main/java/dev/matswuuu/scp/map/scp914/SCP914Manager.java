package dev.matswuuu.scp.map.scp914;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.map.scp914.element.SCP914StructureControlElement;
import dev.matswuuu.scp.map.scp914.payload.SCP914AddStructure;
import dev.matswuuu.scp.map.scp914.payload.SCP914UpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.enginex.math.V3;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914Manager implements Bean {

    Map<UUID, SCP914Structure> structureMap = new HashMap<>();

    public SCP914Structure getStructure(UUID id) {
        return structureMap.get(id);
    }

    public void addStructure(UUID id, SCP914Structure structure) {
        structureMap.put(id, structure);
    }

    public V3 getPos(double[] pos) {
        return new V3(pos[0], pos[1], pos[2]);
    }

    @Override
    public void init() {
        MessageService.registerListener(
                SCP914AddStructure.class, SCPChannel.SCP_914_ADD,
                payload -> {
                    val id = payload.getId();
                    val control = payload.getControl();
                    val structure = new SCP914Structure(
                            new SCP914StructureControlElement(id, getPos(control.getPos()), control.getRotation())
                    );
                    addStructure(id, structure);
                }
        );
        MessageService.registerListener(
                SCP914UpdatePayload.class, SCPChannel.SCP_914_UPDATE,
                payload -> {
                    val id = payload.getId();
                    val state = payload.getState();
                    val structure = getStructure(id);
                    if (structure == null) return;
                    structure.setState(state);
                }
        );
    }

}