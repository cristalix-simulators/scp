package dev.matswuuu.scp.tutorial;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.enginex.element.input.data.TabComplete;

import java.util.UUID;

@Component
public class DDDDDD implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            System.out.println(event.getMessage());

            val topicData = TopicData.builder()
                    .title("Магические ростки")
                    .group("test")
                    .page("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png", "К 2030 году роботы заменят 20% профессий, но появятся новые: дизайнер виртуальных миров, инженер-генетик, специалист по кибербезопасности. Нейросети уже пишут музыку и рисуют картины - в 2023 году цифровое искусство продали за 69 млн долларов! Главный навык будущего - умение учиться: 85% профессий 2035 года ещё не существуют. Учёные прогнозируют, что первый человек доживёт до 150 лет благодаря биотехнологиям.")
                    .page("", "К 2030 году роботы заменят 20% профессий, но появятся новые: дизайнер виртуальных миров, инженер-генетик, специалист по кибербезопасности. Нейросети уже пишут музыку и рисуют картины - в 2023 году цифровое искусство продали за 69 млн долларов! Главный навык будущего - умение учиться: 85% профессий 2035 года ещё не существуют. Учёные прогнозируют, что первый человек доживёт до 150 лет благодаря биотехнологиям.")
                    .page("test", "К 2030 году роботы заменят 20% профессий, но появятся новые: дизайнер виртуальных миров, инженер-генетик, специалист по кибербезопасности. Нейросети уже пишут музыку и рисуют картины - в 2023 году цифровое искусство продали за 69 млн долларов! Главный навык будущего - умение учиться: 85% профессий 2035 года ещё не существуют. Учёные прогнозируют, что первый человек доживёт до 150 лет благодаря биотехнологиям.")
                    .build();

            if (event.getMessage().equals("1")) {
                event.setCancelled(true);

                val tutorialScreen = new TutorialScreen();
                tutorialScreen.addTopics(CollectionUtils.listOf(topicData));
                tutorialScreen.selectTopic(0);
                tutorialScreen.open();
            }

            if (event.getMessage().toLowerCase().contains("пывп")) {
                event.setMessage("Обожаю SCP! <3");
            }

            if (event.getMessage().toLowerCase().contains("оперо")) {
                event.setMessage("Обожаю SCP! <3");
            }
            if (event.getMessage().toLowerCase().contains("оперол")) {
                event.setMessage("Я очень сильно обожаю SCP! <3");
            }
        });

        ModTransfer.registerChannel("tb|response", 100, data -> {
            if (data == null) return;

            val jsonString = data.readJson();
            System.out.println(jsonString);
        });
    }

}
