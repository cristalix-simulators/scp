package dev.matswuuu.sprukkit.util.p13n;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.matswuuu.sprukkit.commons.util.JsonUtils;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@UtilityClass
public class P13nUtil {

    public final String URL = "https://webdata.c7x.dev/client/models.json";

    private JsonObject jsonObject;

    private Set<UUID> get(String... path) {
        if (jsonObject == null) loadP13n(false);

        var json = JsonUtils.getJsonElement(jsonObject, path);
        return json.getAsJsonArray().asList().stream()
                .map(j -> UUID.fromString(j.getAsJsonObject().get("id").getAsString()))
                .collect(Collectors.toSet());
    }

    @SneakyThrows
    public JsonObject loadP13n(boolean force) {
        if (jsonObject != null && !force) return jsonObject;

        var url = URI.create(URL).toURL();
        var inputStreamReader = new InputStreamReader(url.openStream());
        var reader = new BufferedReader(inputStreamReader);

        var builder = new StringBuilder();
        int c;
        while ((c = reader.read()) != -1)
            builder.append((char) c);

        jsonObject = JsonParser.parseString(builder.toString()).getAsJsonObject();
        return jsonObject;
    }

    public Set<UUID> getModels() {
        return get("list");
    }

    public Set<UUID> getEmotions() {
        return get("emotions");
    }

    public Set<UUID> getGraffiti() {
        return get("graffities", "stickers");
    }

//    public P13nData copyP13nData(P13nData source, P13nData target) {
//        var models = Sets.union(source.getAvailableModels(), target.getAvailableModels());
//        var emotions = Sets.union(source.getAvailableEmotions(), target.getAvailableEmotions());
//        var graffities = new HashSet<GraffitiData>();
//        graffities.addAll(source.getAvailableGraffities());
//        graffities.addAll(target.getAvailableGraffities());
//
//        var newData = new P13nData(models, emotions, graffities, null);
//        newData.getEnabledModels().addAll(target.getEnabledModels());
//        newData.getOptions().putAll(source.getOptions());
//        return newData;
//    }

}
