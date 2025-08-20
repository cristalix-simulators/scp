package dev.matswuuu.scp.cosmetics.element.preview;

import dev.matswuuu.scp.cosmetics.configuration.AuraProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.player.PlayerModel;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.EntityUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AuraCosmeticsPreviewElement extends CosmeticsPreviewElement<AuraProperties> {

    PlayerModel playerModel;
    Image image;

    public AuraCosmeticsPreviewElement() {
        val entityPlayer = EntityUtil.createFakePlayer();
        this.playerModel = new PlayerModel()
                .setScaleModel(166)
                .setEntityPlayer(entityPlayer)
                .setYaw(-35)
                .setRenderLayer(Long.MAX_VALUE);
        this.image = new Image()
                .setSize(new V3(256, 256))
                .setOriginAndAlign(Relative.CENTER)
                .setRotation(new V3(75, 0));

        val container = new Container()
                .addChild(playerModel, image);

        setPos(new V3(0, -56));
        setOriginAndAlign(Relative.BOTTOM);
        addChild(container);
    }

    @Override
    protected void setItem(CosmeticsItem item, AuraProperties properties) {
        ImageUtil.setTexture(image, properties.getImagePath());
    }

}
