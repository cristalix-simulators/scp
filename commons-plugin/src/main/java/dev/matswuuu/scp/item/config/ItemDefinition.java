package dev.matswuuu.scp.item.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.item.config.camouflage.CamouflageItemDefinition;
import dev.matswuuu.scp.item.config.card.CardItemDefinition;
import dev.matswuuu.scp.item.config.consumable.HealingItemDefinition;
import dev.matswuuu.scp.item.config.scp.SCP207ItemDefinition;
import dev.matswuuu.scp.item.config.scp.SCP268ItemDefinition;
import dev.matswuuu.scp.item.config.scp.SCP428VItemDefinition;
import dev.matswuuu.scp.item.config.tyingdevice.TyingDeviceDefinition;
import dev.matswuuu.scp.item.config.weapon.bullet.BulletDefinition;
import dev.matswuuu.scp.item.config.weapon.grenade.FlashGrenadeDefinition;
import dev.matswuuu.scp.item.config.weapon.grenade.FragGrenadeDefinition;
import dev.matswuuu.scp.item.config.weapon.gun.GunDefinition;
import dev.matswuuu.scp.item.config.weapon.gun.MGFR0Definition;
import dev.matswuuu.scp.item.config.weapon.gun.MicroHIDDefinition;
import dev.matswuuu.scp.item.config.weapon.gun.ShotgunDefinition;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CamouflageItemDefinition.class, name = "camouflage"),
        @JsonSubTypes.Type(value = CardItemDefinition.class, name = "card"),
        @JsonSubTypes.Type(value = HealingItemDefinition.class, name = "healing"),
        @JsonSubTypes.Type(value = BulletDefinition.class, name = "bullet"),
        @JsonSubTypes.Type(value = TyingDeviceDefinition.class, name = "tying-device"),
        @JsonSubTypes.Type(value = SCP207ItemDefinition.class, name = "scp-207"),
        @JsonSubTypes.Type(value = SCP268ItemDefinition.class, name = "scp-268"),
        @JsonSubTypes.Type(value = SCP428VItemDefinition.class, name = "scp-428-v"),
        @JsonSubTypes.Type(value = GunDefinition.class, name = "gun"),
        @JsonSubTypes.Type(value = ShotgunDefinition.class, name = "shotgun"),
        @JsonSubTypes.Type(value = MicroHIDDefinition.class, name = "micro-hid"),
        @JsonSubTypes.Type(value = MGFR0Definition.class, name = "mgfr0"),
        @JsonSubTypes.Type(value = FragGrenadeDefinition.class, name = "frag-grenade"),
        @JsonSubTypes.Type(value = FlashGrenadeDefinition.class, name = "flash-grenade")
})
@Data
public abstract class ItemDefinition {

    protected String name;
    protected String localizedName;
    @NotNull
    protected ItemGroup group;
    protected boolean canBeDropped = true;
    protected Class<?> itemClass;
    protected int maxAmount;

}
