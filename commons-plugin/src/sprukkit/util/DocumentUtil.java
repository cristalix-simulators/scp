package dev.matswuuu.sprukkit.util;

import lombok.experimental.UtilityClass;
import org.bson.Document;
import org.bson.types.Binary;

import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.UUID;

@UtilityClass
public class DocumentUtil {

    public static UUID toUUID(Binary binary) {
        byte[] data = binary.getData();
        byte type = binary.getType();

        if (data.length != 16) {
            throw new IllegalArgumentException("Binary data is not 16 bytes long, cannot be a UUID");
        }

        var bb = ByteBuffer.wrap(data);

        if (type == 0x04) {
            long mostSigBits = bb.getLong();
            long leastSigBits = bb.getLong();
            return new UUID(mostSigBits, leastSigBits);
        } else if (type == 0x03) {
            long leastSigBits = bb.getLong();
            long mostSigBits = bb.getLong();
            return new UUID(mostSigBits, leastSigBits);
        } else {
            throw new IllegalArgumentException("Unsupported Binary subtype: %s".formatted(type));
        }
    }

    public UUID getUUID(Document document, String key) {
        var object = document.get(key);
        return object instanceof UUID uuid ? uuid : toUUID((Binary) object);
    }

    public SequencedMap<UUID, Document> listToMap(List<Document> documents) {
        var map = new LinkedHashMap<UUID, Document>();
        for (var document : documents) {
            map.put(getUUID(document, "_id"), document);
        }
        return map;
    }

}
