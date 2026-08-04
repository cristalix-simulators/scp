package dev.matswuuu.sprukkit.message;

import lombok.Value;

import java.util.ArrayList;
import java.util.List;

@Value
class BulkPayloadData {

    BulkProperties properties;
    List<byte[]> payloads = new ArrayList<>();
    long sendTime;

    public BulkPayloadData(BulkProperties properties) {
        this.properties = properties;
        this.sendTime = System.currentTimeMillis() + properties.getMillis();
    }

    public void addPayload(byte[] payload) {
        payloads.add(payload);
    }

}
