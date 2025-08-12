package dev.matswuuu.scp.map.door.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DoorUpdatePayloadListener implements PayloadListener<JsonObject> {

    DoorService doorService;

    @Override
    public Class<JsonObject> getObjectType() {
        return JsonObject.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.UPDATE_DOOR;
    }

    @Override
    public void onMessageReceived(JsonObject payload) {
        val doorId = JsonUtils.GSON.fromJson(payload.get("id"), UUID.class);
        val text = payload.get("text").getAsString();
        val buttons = doorService.getButtons(doorId);
        for (val button : buttons) {
            button.setText(text);
        }
    }

}
