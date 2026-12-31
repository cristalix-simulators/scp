package dev.matswuuu.scp.map.structure.warhead;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.map.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.map.structure.MapStructure;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

@Getter
public class WarheadDetonationStructure extends MapStructure<WarheadDetonationScheme> {

    private Location screenLocation;
    @JsonIgnore
    @Setter
    private WorldText worldText;

    @Override
    protected void init() {
        super.init();
        screenLocation = scheme.getScreen().getLocation(this);
    }

}
