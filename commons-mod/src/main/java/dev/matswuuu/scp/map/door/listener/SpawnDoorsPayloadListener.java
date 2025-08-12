package dev.matswuuu.scp.map.door.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.scp.map.WorldButton;
import dev.matswuuu.scp.map.door.DoorBanner;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashSet;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SpawnDoorsPayloadListener implements PayloadListener<JsonObject> {

    DoorService doorService;

    private V3 getPos(JsonObject jsonObject) {
        return JsonUtils.GSON.fromJson(jsonObject.get("pos"), V3.class);
    }

    private int getRotation(JsonObject jsonObject) {
        return jsonObject.get("rotation").getAsInt();
    }

    private WorldButton spawnButton(JsonObject jsonObject, String text) {
        val pos = getPos(jsonObject);
        val rotation = getRotation(jsonObject);
        val button = new WorldButton();
        button.setText(text);
        button.setPos(pos, rotation);
        WorldContext.add(button);
        return button;
    }

    private void spawnBanner(JsonObject jsonObject, int accessLevel) {
        val pos = getPos(jsonObject);
        val rotation = getRotation(jsonObject);
        val banner = new DoorBanner(accessLevel);
        banner.setPos(pos, rotation);

        WorldContext.add(banner);
    }

    @Override
    public Class<JsonObject> getObjectType() {
        return JsonObject.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.SPAWN_DOORS;
    }

    @Override
    public void onMessageReceived(JsonObject jsonObject) {
        val doors = jsonObject.get("doors").getAsJsonArray();

        for (val json : doors) {
            val door = json.getAsJsonObject();
            val id = JsonUtils.GSON.fromJson(door.get("id"), UUID.class);
            val accessLevel = door.get("accessLevel").getAsInt();
            val text = door.get("text").getAsString();

            val buttons = new HashSet<WorldButton>();
            for (val j : door.get("buttons").getAsJsonArray()) {
                val button = spawnButton(j.getAsJsonObject(), text);
                buttons.add(button);
            }
            doorService.addDoor(id, buttons);

            for (val j : door.get("banners").getAsJsonArray()) {
                spawnBanner(j.getAsJsonObject(), accessLevel);
            }
        }
    }

}
