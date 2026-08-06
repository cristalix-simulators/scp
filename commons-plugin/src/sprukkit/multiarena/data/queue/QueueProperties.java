package dev.matswuuu.sprukkit.multiarena.data.queue;

import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;

public record QueueProperties(String arenaName,
                              String arenaType,
                              @Min(1) int minPlayers,
                              @Min(1) int maxPlayers,
                              @Min(1) int initPlayers) {

}
