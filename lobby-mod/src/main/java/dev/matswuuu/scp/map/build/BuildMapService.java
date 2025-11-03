package dev.matswuuu.scp.map.build;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.build.payload.BuildStructurePlacePayload;
import dev.matswuuu.scp.util.PlayerUtil;
import dev.matswuuu.scp.util.Pos;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.StructureUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.boundingbox.util.BoundingBoxUtil;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BuildMapService implements Manager {

    private static final UUID TARGET_UUID = UUID.randomUUID();
    private static final UUID PREVIEW_UUID = UUID.randomUUID();

    final Set<Structure> structures = new HashSet<>();

    @Setter
    Scheme currentScheme;
    int currentRotation;
    boolean freeze;
    boolean selectionMode;

    Pos lastTarget = new Pos();
    Structure hoveredStructure;
    boolean forceUpdate;

    private static int getKey(String description) {
        val settingsManager = Enginex.getClientApi().settingsManager();
        val keybinding = settingsManager.getBindingByName(description);
        return keybinding == null ? -1 : keybinding.getKeyCode();
    }

    private Set<Pos> getOccupiedBlocks() {
        return structures.stream()
                .flatMap(structure -> structure.getBlocks().stream())
                .collect(Collectors.toSet());
    }

    private Set<Pos> getPreviewBlocks() {
        return StructureUtil.getPreviewBlocks(currentScheme.getBlocks(), lastTarget, currentRotation);
    }

    private Structure getTargetStructure() {
        for (val structure : structures) {
            for (val block : structure.getBlocks()) {
                if (block.equals(lastTarget)) {
                    return structure;
                }
            }
        }
        return null;
    }

    private boolean checkScheme() {
        if (currentScheme == null) {
            Enginex.sendChatMessage(SCPi18n.SCP_MAP_BUILD_MESSAGE_NO_SCHEME);
            return false;
        }

        return true;
    }

    @Override
    public void initialize() {
        Enginex.registerEvent(GameTickPre.class, event -> {
            if (currentScheme == null) return;

            if (freeze && !selectionMode) return;

            val player = Enginex.getPlayer();
            val newTargetV3 = PlayerUtil.getTargetBlock(player, true);
            val newTarget = new Pos((int) newTargetV3.getX(), (int) newTargetV3.getY(), (int) newTargetV3.getZ());
            if (!forceUpdate && newTarget.equals(lastTarget)) return;
            lastTarget = newTarget;
            forceUpdate = false;

            if (selectionMode) {
                hoveredStructure = getTargetStructure();
                if (hoveredStructure == null) {
                    removeOutline(PREVIEW_UUID);
                } else {
                    sendOutline(PREVIEW_UUID, hoveredStructure.getBlocks(), Palette.YELLOW);
                }
            } else {
                sendOutline(TARGET_UUID, Collections.singleton(lastTarget), Palette.ORANGE);

                val previewBlocks = getPreviewBlocks();
                val canPlace = StructureUtil.canPlace(getOccupiedBlocks(), previewBlocks);
                var color = canPlace ? Palette.GREEN_LIGHT : Palette.RED_LIGHT;
                sendOutline(PREVIEW_UUID, previewBlocks, color);
            }
        });

        Enginex.registerEvent(KeyPress.class, event -> {
            val key = event.getKey();
            if (key == getKey(SCPi18n.SCP_MAP_BUILD_KEYBINDING_ROTATE)) {
                if (!checkScheme()) return;
                val rotation = (currentRotation + 90) % 360;
                setCurrentRotation(rotation);
            } else if (key == getKey(SCPi18n.SCP_MAP_BUILD_KEYBINDING_FREEZE)) {
                if (!checkScheme()) return;
                freeze = !freeze;
            } else if (key == getKey(SCPi18n.SCP_MAP_BUILD_KEYBINDING_PLACE)) {
                if (!checkScheme()) return;
                placeStructure();
            } else if (key == getKey(SCPi18n.SCP_MAP_BUILD_KEYBINDING_SELECTION_MODE)) {
                selectionMode = !selectionMode;
                if (selectionMode) {
                    Enginex.sendChatMessage(SCPi18n.SCP_MAP_BUILD_MESSAGE_SELECTION_ENABLED);
                    removeOutline(TARGET_UUID);
                    removeOutline(PREVIEW_UUID);
                } else {
                    Enginex.sendChatMessage(SCPi18n.SCP_MAP_BUILD_MESSAGE_SELECTION_DISABLED);
                }
            }
        });
    }

    private void sendOutline(UUID uuid, Collection<Pos> blocks, Color color) {
        val structureOutline = StructureOutline.builder()
                .uuid(uuid)
                .key(uuid.toString())
                .color(color)
                .locations(blocks)
                .build();

        val buffer = new ModTransfer()
                .writeByte(1)
                .modify(structureOutline::serialize)
                .getBuffer();
        MessageService.get().sendToMod("w4:s21r:add", buffer);
    }

    private void removeOutline(UUID id) {
        val buffer = new ModTransfer()
                .writeByte(1)
                .writeUUID(id)
                .getBuffer();
        MessageService.get().sendToMod("w4:s21r:remove", buffer);
    }

    public void setCurrentRotation(int currentRotation) {
        this.currentRotation = currentRotation;
        forceUpdate = true;
    }

    private void placeStructure() {
        val structureBlocks = getPreviewBlocks();
        val canPlace = StructureUtil.canPlace(getOccupiedBlocks(), structureBlocks);
        if (!canPlace) {
            Enginex.sendChatMessage(SCPi18n.SCP_MAP_BUILD_MESSAGE_CAN_NOT_PLACE);
            return;
        }

        val structure = new Structure();
        structure.setBlocks(structureBlocks);
        structures.add(structure);

        val payload = new BuildStructurePlacePayload(lastTarget, currentRotation);
        MessageService.get().sendJson(SCPChannel.BUILD_STRUCTURE_PLACE, payload);
    }

}
