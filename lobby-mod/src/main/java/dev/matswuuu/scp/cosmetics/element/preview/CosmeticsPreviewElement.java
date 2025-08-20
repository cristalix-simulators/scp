package dev.matswuuu.scp.cosmetics.element.preview;

import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

public abstract class CosmeticsPreviewElement<T extends CosmeticsProperties> extends VerticalLayout {

    public static CosmeticsPreviewElement<?> of(CosmeticsType type) {
        switch (type) {
            case ITEM_SKIN:
                break;
            case ROLE_SKIN:
                break;
            case TAG:
                return new TagCosmeticsPreviewElement();
            case PARTICLE:
                return new ParticleCosmeticsPreviewElement();
            case AURA:
                return new AuraCosmeticsPreviewElement();
            case SOUND:
                return new SoundCosmeticsPreviewElement();
        }

        return new TagCosmeticsPreviewElement();
    }

    abstract protected void setItem(CosmeticsItem item, T properties);

    @SuppressWarnings("unchecked")
    public void setPreviewItem(CosmeticsItem item, CosmeticsProperties properties) {
        setItem(item, (T) properties);
    }

}
