package dev.matswuuu.scp.core.realm;

import ru.cristalix.core.realm.RealmId;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class RealmIdDeserializer extends ValueDeserializer<RealmId> {

    @Override
    public RealmId deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        JsonToken token = p.currentToken();

        if (token == JsonToken.VALUE_STRING) {
            String text = p.getString();
            return RealmId.of(text);
        } else if (token == JsonToken.START_OBJECT) {
            JsonNode node = p.readValueAsTree();
            String type = node.get("type").asString();
            int id = node.get("id").asInt();
            return RealmId.of(type, id);
        }

        ctxt.reportInputMismatch(RealmId.class, "Expected string or object, got %s", token);
        return null;
    }

}
