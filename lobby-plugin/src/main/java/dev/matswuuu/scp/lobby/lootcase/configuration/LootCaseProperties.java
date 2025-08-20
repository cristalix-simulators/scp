package dev.matswuuu.scp.lobby.lootcase.configuration;

import dev.matswuuu.sprukkit.configuration.bukkit.ItemStackProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

@Validated
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LootCaseProperties {

    @NotBlank
    String location;
    @NotBlank
    ItemStackProperties model;
    @NotBlank
    String title;
    @NotNull
    Vector size;

}
