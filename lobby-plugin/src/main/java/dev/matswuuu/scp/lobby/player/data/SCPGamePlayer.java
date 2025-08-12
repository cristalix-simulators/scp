package dev.matswuuu.scp.lobby.player.data;

import dev.matswuuu.sprukkit.multiarena.player.SessionGamePlayer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document("${MONGO_COLLECTION}")
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPGamePlayer extends SessionGamePlayer {

    List<Long> matches = new ArrayList<>();
    /**
     * Key - название роли
     */
    Map<String, RoleData> roleDataMap = new HashMap<>();
    Set<String> roles = new HashSet<>();
    Map<TopDataKey, Long> topData = new EnumMap<>(TopDataKey.class);

    /**
     * Принудительно поставленная роль, которая будет у
     * игрока в игре
     */
    @Transient
    String chosenRole;
    /**
     * Принудительно поставленная ссылка на карту, которая
     * будет в игре. Если в игре несколько игроков с установленной
     * картой, то выберется случайный
     */
    @Transient
    String chosenMap;

    public SCPGamePlayer(UUID id) {
        super(id);
    }

}
