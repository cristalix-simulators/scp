package dev.matswuuu.scp.game.map.configuration.structure.warhead;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.scp.game.map.door.payload.DoorsSpawnPayload;
import dev.matswuuu.sprukkit.util.WorldUtil;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.springframework.validation.annotation.Validated;

@Validated
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarheadActivationStructure extends MapStructure<WarheadActivationScheme> {

    Location screenLocation;
    @JsonIgnore
    @Setter
    WorldText worldText;

    @Override
    protected void init() {
        super.init();
        screenLocation = scheme.getScreen().getLocation(this);
    }

}