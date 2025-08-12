package dev.matswuuu.scp.game.map.scp914.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class SCP914Product {

    String itemName;
    double probability = 1;

}
