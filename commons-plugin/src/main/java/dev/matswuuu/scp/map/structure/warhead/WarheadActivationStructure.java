package dev.matswuuu.scp.map.structure.warhead;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.map.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.map.structure.MapStructure;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

@Getter
public class WarheadActivationStructure extends MapStructure<WarheadActivationScheme> {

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