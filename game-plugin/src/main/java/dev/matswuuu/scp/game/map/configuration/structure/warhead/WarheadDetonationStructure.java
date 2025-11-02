package dev.matswuuu.scp.game.map.configuration.structure.warhead;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.game.map.annotation.MetadataValue;
import dev.matswuuu.scp.game.map.configuration.scheme.ItemHolderScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadDetonationScheme;
import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import gg.cristalix.wada.component.structure.data.Structure;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
