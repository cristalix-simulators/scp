package dev.matswuuu.scp.lobby.mod;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.utils.JsonUtils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Component
public class TestLocalizationRegistrar implements Manager {

    @Override
    public void initialize() {
        val json = JsonUtils.loadFromResources("/localization/ru_RU.json").getAsJsonObject();

        val flatMap = new HashMap<String, String>();
        flattenJSON(json, "", flatMap);

        val locale = Enginex.getClientApi().languageManager().getCurrentLocale();
        for (val e : flatMap.entrySet()) {
            locale.register(e.getKey(), e.getValue());
        }
    }

    private void flattenJSON(JsonObject json, String prefix, Map<String, String> outMap) {
        for (val e : json.entrySet()) {
            val key = e.getKey();
            val value = e.getValue();
            val newKey = prefix.isEmpty() ? key : prefix + "." + key;

            if (value instanceof JsonObject) {
                flattenJSON(value.getAsJsonObject(), newKey, outMap);
            } else {
                outMap.put(newKey, value.getAsString());
            }
        }
    }

}
