package dev.matswuuu.scp.guide;

import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.function.Supplier;

public class GuideScreen extends GuiScreenResize<Container> {

    public static final ButtonColor BACKGROUND = ButtonColor.createColor(
            "BACKGROUND",
            new Color(22, 24, 28, 1),
            new Color(35, 37, 43, 1),
            new Color(22, 24, 28, 1),
            new Color(22, 24, 28, 0.62)
    );

    LazyScrollView<VerticalLayout> topicsScroll;

    public GuideScreen() {
        super(new Container());

        Supplier<Boolean> loadSupplier = () -> {
            Enginex.getTimerManager().after(2, self -> {
                for (int i = 0; i < 10; i++) {
                    val topicData = TopicData.builder()
                            .title("Магические ростки текст текст текст текст текст текст текст")
                            .group("test")
                            .page("honey", "info")
                            .page("honey", "info")
                            .page("honey", "info")
                            .build();

                    val e = getPreviewTopic(topicData);
                    topicsScroll.getNewElements().add(e);
                }

                topicsScroll.reverseScrollPosition();
                topicsScroll.setScrollLocked(false);
            });
            return false;
        };

        topicsScroll = new LazyScrollView<>(VerticalLayout.class, loadSupplier);
        topicsScroll.setSize(new V3(530, 700));

        topicsScroll.getLayout()
                .setSpacing(8);

        getRootElement()
                .setSize(new V3(1920, 1080))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(topicsScroll);

        setHasImageBackground(true);
    }

    private Button getPreviewTopic(TopicData topicData) {
        val topicText = new Text(topicData.getTitle())
                .setAutoSkip(300)
                .setScale(1.24)
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);

        val button = new Button()
//                .setButtonColor(BACKGROUND)
                .setText(topicData.getTitle())
                .setSize(new V3(460, 66));
        button.getTextElement()
                .setAutoSkip(300)
                .setScale(1.16)
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);

        return button;
    }

}
