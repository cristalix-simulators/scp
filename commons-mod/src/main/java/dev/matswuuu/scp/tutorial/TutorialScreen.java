package dev.matswuuu.scp.tutorial;

import com.google.gson.Gson;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.event.chat.ChatReceive;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.event.network.PluginMessage;
import io.netty.buffer.ByteBuf;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.manager.ComponentManager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.InputTextUpdateEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.input.data.TabComplete;
import gg.cristalix.enginex.math.V3;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Supplier;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.Container;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class TutorialScreen extends GuiScreenResize<Container> {

    public static final ButtonColor BACKGROUND = new ButtonColor(
            Palette.BACKGROUND_COLOR,
            Palette.getHoverColor(Palette.BACKGROUND_COLOR),
            Palette.BACKGROUND_COLOR,
            Palette.BACKGROUND_COLOR
    );

    List<TopicData> topics = new ArrayList<>();

    LazyScrollView<VerticalLayout> topicsScroll;
    Image image;
    Text titleText;
    Text text;

    @NonFinal
    int topicIndex = -1;
    @NonFinal
    int pageIndex;

    public TutorialScreen() {
        super(new Container());

        getRootElement()
                .setSize(new V3(460 + 192 + 680, 600 / 1.1));

        setupCategories();
        setupPreviewTopics();
        setupInfo();
        setHasImageBackground(true);
    }

    private void setupCategories() {
        val layout = new HorizontalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP);

        val top = new CarvedRectangle()
                .setCarveSize(0)
                .setColor(Palette.BACKGROUND_COLOR)
                .setCarveOutlines(false, false, true, false)
                .setSize(new V3(1920, 32))
                .addChild(layout);
        addChild(top);
    }

    private void setupPreviewTopics() {
        Supplier<Boolean> loadSupplier = () -> {
            Enginex.getTimerManager().after(2, self -> {
                val topicData = TopicData.builder()
                        .title("Магические ростки текст текст текст текст текст текст текст")
                        .group("test")
                        .page("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png", "К 2030 году роботы заменят 20% профессий, но появятся новые: дизайнер виртуальных миров, инженер-генетик, специалист по кибербезопасности. Нейросети уже пишут музыку и рисуют картины - в 2023 году цифровое искусство продали за 69 млн долларов! Главный навык будущего - умение учиться: 85% профессий 2035 года ещё не существуют. Учёные прогнозируют, что первый человек доживёт до 150 лет благодаря биотехнологиям.")
                        .page("", "К 2030 году роботы заменят 20% профессий, но появятся новые: дизайнер виртуальных миров, инженер-генетик, специалист по кибербезопасности. Нейросети уже пишут музыку и рисуют картины - в 2023 году цифровое искусство продали за 69 млн долларов! Главный навык будущего - умение учиться: 85% профессий 2035 года ещё не существуют. Учёные прогнозируют, что первый человек доживёт до 150 лет благодаря биотехнологиям.")
                        .page("test", "К 2030 году роботы заменят 20% профессий, но появятся новые: дизайнер виртуальных миров, инженер-генетик, специалист по кибербезопасности. Нейросети уже пишут музыку и рисуют картины - в 2023 году цифровое искусство продали за 69 млн долларов! Главный навык будущего - умение учиться: 85% профессий 2035 года ещё не существуют. Учёные прогнозируют, что первый человек доживёт до 150 лет благодаря биотехнологиям.")
                        .build();
                addTopics(Collections.nCopies(10, topicData));

            });
            return false;
        };

        topicsScroll = new LazyScrollView<>(VerticalLayout.class, loadSupplier);
        topicsScroll.setSize(new V3(460, 600));
        topicsScroll.getLayout()
                .setSpacing(8);

        val search = new Input(){
            @Override
            protected void requestTabComplete() {
//                new ModTransfer()
//                        .send("")

                val tabComplete = new TabComplete("tutorial-search", CollectionUtils.listOf("test", "test2", "test3"));
                Enginex.getComponentManager().updateInputWithTabComplete(this, tabComplete);
            }
        };

        search.setPlaceHolder("\uE0CD Поиск")
                .setColor(Palette.BACKGROUND_COLOR)
                .setActiveTabId("tutorial-search")
                .setSize(new V3(460 + 14, 38));
        search.registerEvent(InputTextUpdateEvent.class, event -> {
            val input = event.getText();
        });

        val topicsLayout = new VerticalLayout()
                .setSpacing(14)
                .addChild(search, topicsScroll);

        getRootElement().addChild(topicsLayout);
    }

    private void setupInfo() {
        image = new Image()
                .setCarveSize(4)
                .setOutlineColor(Palette.getOutlineColor(Palette.BACKGROUND_COLOR))
                .setSize(new V3(680, 326));
        titleText = new Text()
                .setAutoSkip(300)
                .setScale(1.36)
                .setOriginAndAlign(Relative.CENTER);
        val titleTextContainer = new Container()
                .setSize(new V3(680, 32))
                .addChild(titleText);

        text = new Text()
                .setAutoSkip(680);

        val infoLayout = new VerticalLayout()
                .setSpacing(24)
                .addChild(image, titleTextContainer, text);

        val previousButton = new Button("Назад")
                .setOriginAndAlign(Relative.TOP_LEFT);
        val nextButton = new Button("Вперед")
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val buttonContainer = new Container()
                .setSize(new V3(680, 38))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(previousButton, nextButton);

        val infoContainer = new Container()
                .setSize(new V3(680, 600 + 14 + 38))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(infoLayout, buttonContainer);

        getRootElement().addChild(infoContainer);
    }

    private Button getPreviewTopic(TopicData topicData) {
        val index = topics.size();
        val button = new Button()
                .setId("preview-topic-" + index)
                .setButtonColor(BACKGROUND)
                .setText(topicData.getTitle())
                .setSize(new V3(460, 66));
        button.getTextElement()
                .setAutoSkip(400)
                .setScale(1.16)
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);
        button.registerEvent(ButtonLeftActionEvent.class, event -> selectTopic(index));

        return button;
    }

    public void addTopic(TopicData topicData) {
        val element = getPreviewTopic(topicData);
        topics.add(topicData);
        topicsScroll.getNewElements().add(element);
    }

    public void addTopics(List<TopicData> topics) {
        for (val topicData : topics) {
            addTopic(topicData);
        }

        topicsScroll.reverseScrollPosition();
        topicsScroll.setScrollLocked(false);
    }

    public void selectTopic(int index) {
        if (topicIndex != -1) {
            getElementById("preview-topic-" + topicIndex, Button.class).setActive(true);
        }
        getElementById("preview-topic-" + index, Button.class).setActive(false);

        topicIndex = index;

        val topicData = topics.get(topicIndex);
        titleText.setValue(topicData.getTitle());

        selectPage(pageIndex);
    }

    private void selectPage(int pageIndex) {
        this.pageIndex = pageIndex;
        val topicData = topics.get(topicIndex);
        val page = topicData.getPages().get(pageIndex);

        val pageImage = page.getImage();
        if (pageImage.startsWith("http")) {
            Enginex.getTextureManager().loadStaticTextureFromUrl(pageImage, UUID.randomUUID().toString())
                    .thenAccept(resource -> image.setTexture(resource));
        } else {
            image.setTexture(pageImage);
        }
        text.setValue(page.getText());
    }

}
