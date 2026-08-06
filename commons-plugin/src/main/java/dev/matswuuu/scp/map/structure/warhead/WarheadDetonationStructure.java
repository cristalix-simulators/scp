package dev.matswuuu.scp.map.structure.warhead;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.map.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.map.structure.MapStructure;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarheadDetonationStructure extends MapStructure<WarheadDetonationScheme> {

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
