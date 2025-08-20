package dev.matswuuu.scp.cosmetics.element.item;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.*;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.payload.EquipCosmeticsPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class CosmeticsItemElement<T extends CosmeticsProperties> extends Button {

    private static final List<String> CURRENCY_LIST = Arrays.asList("coins", "donate");
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,###");

    Text stateText;
    @Getter
    AbstractButton<?> buyButton;
    AbstractButton<?> equipButton;

//    @NonFinal
//    long nextChange;
//    @NonFinal
//    int currentIndex;

    public CosmeticsItemElement(Map<String, Currency> currencyMap,
                                CosmeticsItem item,
                                CosmeticsProperties properties) {
        val localizedName = item.getLocalizedName();
        val exists = Enginex.getClientApi().languageManager().getCurrentLocale().hasKey(localizedName);
        val titleText = new Text(exists ? localizedName : "");

        stateText = new Text(SCPi18n.SCP_LOBBY_COSMETICS_STATE_EQUIPPED)
                .setScale(1.24)
                .setSize(new V3(200 - 28, 38))
                .setOriginAndAlign(Relative.CENTER);
        buyButton = new Button()
                .setSize(new V3(200 - 28, 38));
        equipButton = new Button(SCPi18n.SCP_LOBBY_COSMETICS_STATE_BOUGHT)
                .setSize(new V3(200 - 28, 38));
        equipButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val payload = new EquipCosmeticsPayload(item.getName());
            MessageService.get().sendJson(SCPChannel.COSMETICS_EQUIP, payload);
        });

        val priceMap = item.getPriceMap();
        val builder = new StringBuilder();

        for (var i = 0; i < CURRENCY_LIST.size(); i++) {
            val currencyId = CURRENCY_LIST.get(i);
            val currency = currencyMap.get(currencyId);
            val price = priceMap.get(currencyId);
            val text = DECIMAL_FORMAT.format(price) + currency.getEmoji();
            builder.append(text);
            if (i != CURRENCY_LIST.size() - 1) builder.append(" ");
        }

        buyButton.setText(builder.toString());
//        registerEvent(PreTickEvent.class, event -> {
//            val current = System.currentTimeMillis();
//            if (nextChange > current) return;
//            nextChange = current + 4_000;
//
//            currentIndex++;
//            if (currentIndex >= priceMap.size()) {
//                currentIndex = 0;
//            }
//
//            if (priceMap.size() > 1) {
//                val currencyId = CURRENCY_LIST.get(currentIndex);
//                val currency = currencyMap.get(currencyId);
//                val price = priceMap.get(currencyId);
//                val text = DECIMAL_FORMAT.format(price) + " " + currency.getEmoji();
//                Animation.play(buyButton.getTextElement(), "alpha", 0.26, (e, progress) -> e.setAlpha(1 - progress))
//                        .playAfter(0, (e, progress) -> buyButton.setText(text))
//                        .playAfter(0.26, AbstractElement::setAlpha);
//            }
//        });

        @SuppressWarnings("unchecked")
        AbstractElement<?> display = getDisplay((T) properties)
                .setOriginAndAlign(Relative.TOP);
        val layout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(titleText, stateText, buyButton, equipButton);

        val rarityColor = item.getRarity().getColor();
        if (rarityColor != null) {
            setOutlineGradientHeight(0.4);
            setOutlineGradientColor(Palette.getByName(rarityColor));
        }
        setButtonColor(ButtonColor.GRAY_62);
        setSize(new V3(200, 256));
        addChild(display, layout);
    }

    public static CosmeticsItemElement<?> of(CosmeticsType type,
                                             Map<String, Currency> currencyMap,
                                             CosmeticsItem item,
                                             CosmeticsProperties properties) {
        switch (type) {
//            case ITEM_SKIN:
//                break;
//            case ROLE_SKIN:
//                break;
            case TAG:
                return new TagCosmeticsItemElement(currencyMap, item, properties);
            case PARTICLE:
                return new ParticleCosmeticsItemElement(currencyMap, item, properties);
            case AURA:
                return new AuraCosmeticsItemElement(currencyMap, item, properties);
            case SOUND:
                return new SoundCosmeticsItemElement(currencyMap, item, properties);
            default:
                throw new UnsupportedOperationException("Unsupported cosmetics type: " + type);
        }
    }

    abstract protected AbstractElement<?> getDisplay(T properties);

    public void setState(CosmeticsItemState state) {
        switch (state) {
            case EQUIPPED:
                setActive(false);
                stateText.setEnabled(true);
                buyButton.setEnabled(false);
                equipButton.setEnabled(false);
                break;
            case BOUGHT:
                setActive(true);
                stateText.setEnabled(false);
                buyButton.setEnabled(false);
                equipButton.setEnabled(true);
                break;
            case CAN_BUY:
                setActive(true);
                stateText.setEnabled(false);
                buyButton.setEnabled(true);
                equipButton.setEnabled(false);
                break;
        }
    }

}
