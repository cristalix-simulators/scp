package dev.matswuuu.scp.cosmetics.element.preview;

import dev.matswuuu.scp.SCPTexture;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.player.PlayerHead;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TagCosmeticsPreviewElement extends CosmeticsPreviewElement<TagProperties> {

    private static final List<ResourceLocation> PREVIEWS =
            Arrays.asList(SCPTexture.TAG_PREVIEW_1, SCPTexture.TAG_PREVIEW_2, SCPTexture.TAG_PREVIEW_3);

    Set<Text> chatTexts = new HashSet<>();
    Set<Text> tabTexts = new HashSet<>();

    public TagCosmeticsPreviewElement() {
        for (val preview : PREVIEWS) {
            val image = getPreview(preview);
            addChild(image);
        }

        setSpacing(14);
        setPos(new V3(0, -14));
        setOriginAndAlign(Relative.BOTTOM);
    }

    private Text getText() {
        return new Text()
                .setAutoSkip(292);
    }

    private HorizontalLayout getTabText() {
        val playerId = Enginex.getPlayer().getUniqueID();
        val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
        val playerHead = new PlayerHead(playerInfo.getGameProfile())
                .setSize(new V3(16, 16));

        val tabText = getText();
        tabTexts.add(tabText);

        return new HorizontalLayout()
                .setSpacing(8)
                .addChild(playerHead, tabText);
    }

    private Image getPreview(ResourceLocation previewLocation) {
        val chatText = getText();
        chatTexts.add(chatText);

        val tabLayout = getTabText();
        val layout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14))
                .addChild(chatText, tabLayout);

        return new Image(previewLocation)
                .setCarveSize(4)
                .setOutline(2)
                .setOutlineColor(Palette.GRAY_28)
                .setSize(new V3(320, 166))
                .addChild(layout);
    }

    @Override
    public void setItem(CosmeticsItem item, TagProperties properties) {
        val playerId = Enginex.getPlayer().getUniqueID();
        val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
        val parts = playerInfo.getDisplayName().getFormattedText().split(" ");
        val playerName = parts[0] + " " + parts[1];
        val emoji = properties.getEmoji();

        val chatMessage = I18n.of(SCPi18n.SCP_LOBBY_COSMETICS_TAG_PREVIEW_CHAT, playerName, emoji);
        for (val chatText : chatTexts) {
            chatText.setValue(chatMessage);
        }

        val tabMessage = I18n.of(SCPi18n.SCP_LOBBY_COSMETICS_TAG_PREVIEW_TAB, playerName, emoji);
        for (val tabText : tabTexts) {
            tabText.setValue(tabMessage);
        }
    }

}
