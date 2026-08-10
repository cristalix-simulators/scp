package dev.matswuuu.scp;

import dev.xdark.clientapi.resource.ResourceLocation;
import dev.xdark.clientapi.texture.RenderEngine;
import dev.xdark.clientapi.texture.Texture;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Image;
import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public class SCPTexture {

    private final Set<ResourceLocation> TEXTURES = new HashSet<>();

    public final String BASE = "scp:textures/";
    public final ResourceLocation TAG_PREVIEW_1 = register(BASE + "cosmetics/tag-preview-1.png");
    public final ResourceLocation TAG_PREVIEW_2 = register(BASE + "cosmetics/tag-preview-2.png");
    public final ResourceLocation TAG_PREVIEW_3 = register(BASE + "cosmetics/tag-preview-3.png");

    static {
        Enginex.getClientApi().resourceManager().registerReloadListener(resourceManager -> reload());
    }

    public ResourceLocation register(String texture) {
        ResourceLocation location = ResourceLocation.of(texture);
        TEXTURES.add(location);
        return location;
    }

    private void reload(ResourceLocation location) {
        RenderEngine renderEngine = Enginex.getClientApi().renderEngine();
        Texture texture = renderEngine.getTexture(location);

        Enginex.getMinecraft().execute(() -> {
            if (texture != null) {
                renderEngine.deleteTexture(location);
            }

            Texture newTexture = renderEngine.newSimpleTexture(location);
            renderEngine.loadTexture(location, newTexture);
        });
    }

    public void reload() {
        TEXTURES.forEach(SCPTexture::reload);
    }

    public Image image(ResourceLocation location) {
        reload(location);
        return new Image(location);
    }

}
