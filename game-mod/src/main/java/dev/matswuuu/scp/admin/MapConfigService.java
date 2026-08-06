package dev.matswuuu.scp.admin;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import dev.matswuuu.scp.Bean;
import dev.xdark.clientapi.block.Blocks;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.io.ClientPath;
import dev.xdark.clientapi.math.RayTraceResult;
import dev.xdark.clientapi.math.Vec3d;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.boundingbox.util.BoundingBoxUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;

import java.util.Arrays;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MapConfigService implements Bean {

    boolean enabled;
    boolean safe;

    JsonObject output;
    String currentKey;
    JsonObject currentObject;

    private static String getType(String key) {
        if (key.contains("door")) return "door";
        if (key.contains("elevator")) return "elevator";
        if (key.contains("scp-914")) return "scp-914";
        if (key.contains("warhead-activation")) return "warhead-activation";
        if (key.contains("warhead-detonation")) return "warhead-detonation";
        return null;
    }

    @Override
    public void init() {
        Enginex.registerEvent(ChatSend.class, event -> {
            val message = event.getMessage();
            if (!message.startsWith("/scp:")) return;
            event.setCancelled(true);

            val command = message.replace("/scp:", "");
            val split = command.split(" ");
            val name = split[0];
            val args = split.length > 1 ? Arrays.copyOfRange(split, 1, split.length) : new String[0];

            switch (name) {
                case "help":
                    Enginex.sendChatMessage(">>> COMMANDS >>>");
                    Enginex.sendChatMessage("/scp:help - справка по командам");
                    Enginex.sendChatMessage("/scp:enable - включить/выключить режим заполнения конфига");
                    Enginex.sendChatMessage("/scp:safe - включить/выключить безопасный режим");
                    Enginex.sendChatMessage("/scp:new <группа карты> <название карты> - создать новый файл конфигурации");
                    Enginex.sendChatMessage("/scp:create <ID объекта> - создать новый объект");
                    Enginex.sendChatMessage("/scp:spawn <роль> - добавить в текущий объект точку появления этой роли");
                    Enginex.sendChatMessage("/scp:save - сохранить текущий файл конфигурации");
                    Enginex.sendChatMessage("/scp:load <группа карты> <название карты> - загрузить файл конфигурации");
                    Enginex.sendChatMessage(">>> BINDS >>>");
                    Enginex.sendChatMessage("G - добавить anchor с координатами наведенного блока");
                    Enginex.sendChatMessage("X - установить pivot с координатами наведенного блока");
                    Enginex.sendChatMessage("CTRL + 1 - установить первую точку");
                    Enginex.sendChatMessage("CTRL + 2 - установить вторую точку");
                    break;
                case "enable":
                    enabled = !enabled;
                    Enginex.sendChatMessage(String.format("State: %s", enabled));
                    break;
                case "safe":
                    safe = !safe;
                    Enginex.sendChatMessage(String.format("Safe state: %s", safe));
                    break;
                case "new":
                    createNewOutput(args[0], args[1]);
                    break;
                case "create":
                    createNewObject(args[0], args.length > 1 && Boolean.parseBoolean(args[1]));
                    break;
                case "spawn":
                    addSpawnPoint(args[0]);
                    break;
                case "save":
                    save();
                    break;
                case "load":
                    load(args[0], args[0]);
                    break;
            }
        });
        Enginex.registerEvent(KeyPress.class, event -> {
            if (!enabled) return;

            switch (event.getKey()) {
                case Keyboard.KEY_G:
                    addAnchor();
                    break;
                case Keyboard.KEY_X:
                    addPivot();
                    break;
                case Keyboard.KEY_1:
                    if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) addPos(1);
                    break;
                case Keyboard.KEY_2:
                    if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) addPos(2);
            }
        });
    }

    private boolean checkObject() {
        if (currentObject == null) {
            Enginex.sendChatMessage("No object");
            return true;
        }

        return false;
    }

    private JsonArray getTargetPos(int safeId) {
        val player = Enginex.getPlayer();
        val playerPos = Enginex.getGameSettings().getInterpolatedPlayerPos();
        val eyePos = Vec3d.of(playerPos.getX(), playerPos.getY() + player.getEyeHeight(), playerPos.getZ());
        val endPos = BoundingBoxUtil.getReachEnd(eyePos, player.getLookVec(), 4);
        val blockTrace = Enginex.getWorld().rayTraceBlocks(eyePos, endPos, false, false, true);

        if (blockTrace.getType() == RayTraceResult.Type.BLOCK) {
            val pos = blockTrace.getPos();
            val targetId = Enginex.getWorld().getBlockState(pos.getX(), pos.getY(), pos.getZ()).getBlock().getId();
            if (safeId != -1 && targetId != safeId) {
                Enginex.sendChatMessage(String.format("§cSafe mode protection: target id: %s, required: %s", targetId, safeId));
                return null;
            }

            val array = new JsonArray(3);
            array.add(pos.getX());
            array.add(pos.getY());
            array.add(pos.getZ());
            return array;
        } else {
            Enginex.sendChatMessage("Not looking at block");
            return null;
        }
    }

    private void createNewOutput(String group, String name) {
        output = new JsonObject();
        output.addProperty("mapGroup", group);
        output.addProperty("mapName", name);
        output.add("schemes", new JsonObject());
        Enginex.sendChatMessage(String.format("Created output %s:%s", group, name));
    }

    private void createNewObject(String key, boolean override) {
        save();

        val schemes = output.getAsJsonObject("schemes");

        currentKey = key;
        if (!schemes.has(key) || override) {
            currentObject = new JsonObject();
            val type = getType(key);
            if (type != null) currentObject.addProperty("type", type);
            Enginex.sendChatMessage(String.format("Current object: %s", key));
        } else {
            currentObject = schemes.get(key).getAsJsonObject();
            Enginex.sendChatMessage(String.format("Attached to existing object: %s", key));
        }
    }

    private void saveObject() {
        val schemes = output.getAsJsonObject("schemes");
        schemes.add(currentKey, currentObject);
        output.add("schemes", schemes);
    }

    private void save() {
        if (currentKey != null) {
            saveObject();
        }

        val group = output.get("mapGroup").getAsString();
        val name = output.get("mapName").getAsString();
        val path = ClientPath.of(String.format("scp-%s-%s.json", group, name));
        new Gson().toJson(output);
        Enginex.sendChatMessage(String.format("§7Saved to %s", path));
    }

    private void load(String group, String name) {
        val path = ClientPath.of(String.format("scp-%s-%s.json", group, name));
        output = new Gson().fromJson(new Gson().toJson(path), JsonObject.class);
        Enginex.sendChatMessage(String.format("Loaded from %s", path));
    }

    private void addAnchor() {
        if (checkObject()) return;

        val pos = getTargetPos(Blocks.DIAMOND_BLOCK.getId());
        if (pos == null) return;

        val anchorJson = new JsonObject();
        anchorJson.add("pos", pos);

        val anchors = currentObject.has("anchors") ?
                currentObject.getAsJsonArray("anchors") : new JsonArray();
        val exists = anchors.asList().stream()
                .anyMatch(v -> v.equals(anchorJson));
        if (exists) {
            Enginex.sendChatMessage(String.format("§cSkip existing anchor: %s", anchorJson));
            return;
        }

        anchors.add(anchorJson);
        currentObject.add("anchors", anchors);

        Enginex.sendChatMessage(String.format("Add anchor: %s", anchorJson));
        save();
    }

    private void addPivot() {
        if (checkObject()) return;

        val pos = getTargetPos(Blocks.EMERALD_BLOCK.getId());
        if (pos == null) return;

        currentObject.add("pivot", pos);
        Enginex.sendChatMessage(String.format("Set pivot: %s", pos));
        save();
    }

    private void addSpawnPoint(String roleName) {
        if (checkObject()) return;

        val player = Enginex.getPlayer();
        val playerPos = Enginex.getGameSettings().getInterpolatedPlayerPos();
        val p = new V3(playerPos.getX(), playerPos.getY(), playerPos.getZ());
        val pos = new JsonArray();
        pos.add(p.getX());
        pos.add(p.getY());
        pos.add(p.getZ());

        val jsonPos = new JsonObject();
        jsonPos.add("pos", pos);
        jsonPos.addProperty("face", "NORTH");


        val spawnPoints = currentObject.has("spawnPoints") ?
                currentObject.getAsJsonObject("spawnPoints") : new JsonObject();
        val points = spawnPoints.has(roleName) ?
                spawnPoints.getAsJsonArray(roleName) : new JsonArray();

        points.add(jsonPos);
        spawnPoints.add(roleName, points);
        currentObject.add("spawnPoints", spawnPoints);

        Enginex.sendChatMessage(String.format("Add spawn point: %s", pos));
        save();
    }

    private void addPos(int posId) {
        if (checkObject()) return;

        val pos = getTargetPos(-1);
        if (pos == null) return;

        val v = new JsonArray();
        v.add(pos.get(0));
        v.add(pos.get(1).getAsNumber().intValue() + (posId == 1 ? -25 : 25));
        v.add(pos.get(2));

        currentObject.add("pos" + posId, v);
        Enginex.sendChatMessage(String.format("Set pos%s: %s", posId, v));
        save();
    }

}