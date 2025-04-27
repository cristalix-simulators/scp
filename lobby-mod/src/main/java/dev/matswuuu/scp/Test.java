package dev.matswuuu.scp.lobby.mod;

//import dev.matswuuu.sprukkit.mod.module.Manager;
//import dev.xdark.clientapi.event.chat.ChatSend;
//import lombok.val;
//import ru.cristalix.enginex.Enginex;
//import ru.cristalix.enginex.element.*;
//import ru.cristalix.enginex.util.Relative;
//import ru.cristalix.enginex.util.color.Palette;
//import ru.cristalix.enginex.util.math.V3;

public class Test
//        implements Manager
{

//    HorizontalLayout columnsLayout;
//
//    AbstractGuiScreen screen;
//
//    private CarvedRectangle progressBar() {
//        val root = new CarvedRectangle()
//                .setSize(new V3(columnsLayout.getSize().getX(), 66))
//                .setColor(Palette.GREY_DARK_62);
//
//        val levelText = new Text("Уровень &l123")
//                .setScale(1.32)
//                .setOriginAndAlign(Relative.CENTER);
//        val levelCarved = new CarvedRectangle()
//                .setCarveCorners(true, false, false, true)
//                .setSize(new V3(224, 66))
//                .setColor(Palette.GREY_DARK_62)
//                .addChild(levelText);
//
//        val skipLevelButton = new MaterialButton("Пропустить уровень")
//                .setPos(new V3(-14, 0))
//                .setOriginAndAlign(Relative.RIGHT);
//
//        val progressBar = new ProgressBar()
//                .setProgress(0.5)
//                .setSize(new V3(1136 - skipLevelButton.getSize().getX(), 10))
//                .setPos(new V3(levelCarved.getSize().getX() + 14, -14))
//                .setOriginAndAlign(Relative.BOTTOM_LEFT);
//        progressBar.setText("123 / 123123");
//        progressBar.getBar()
//                .setSizeY(16)
//                .setColor(Palette.BLUE);
//        progressBar.getTextElement()
//                .setScale(1.16)
//                .setPos(new V3(0, -28))
//                .setOriginAndAlign(Relative.TOP_LEFT);
//
//        root.addChild(levelCarved, progressBar, skipLevelButton);
//
//        return root;
//    }
//
//    private CarvedRectangle item() {
//        val root = new CarvedRectangle()
//                .setColor(Palette.GREY_62)
//                .setSize(new V3(128, 128));
//
//        val amountText = new Text("123")
//                .setOriginAndAlign(Relative.CENTER);
//        val amountCarved = new CarvedRectangle()
//                .setCarveCorners(false, false, true, true)
//                .setSize(new V3(root.getSize().getX(), 32))
//                .setColor(Palette.GREY_DARK_62)
//                .setOriginAndAlign(Relative.BOTTOM)
//                .addChild(amountText);
//
//        root.addChild(amountCarved);
//
//        return root;
//    }
//
//    private VerticalLayout column(int level, CarvedRectangle freeItem, CarvedRectangle bpItem) {
//        val root = new VerticalLayout(16)
//                .setColor(Palette.GREY_DARK_62);
//
//        val levelText = new Text(String.valueOf(level))
//                .setScale(1.24)
//                .setOriginAndAlign(Relative.CENTER);
//        val levelCarved = new CarvedRectangle()
//                .setCarveCorners(true, true, false, false)
//                .setSize(new V3(128 + 28, 48))
//                .setColor(Palette.GREY_62)
//                .addChild(levelText);
//
//        val layout = new VerticalLayout(32)
//                .setInset(14)
//                .addChild(freeItem, bpItem);
//
//        root.addChild(levelCarved, layout);
//
//        return root;
//    }
//
//    @Override
//    public void initialize() {
//        Enginex.getMinecraft().execute(() -> {
//            Enginex.getTextureManager().loadTextureFromJar("minecraft", "bg", "/bg.png");
//        });
//
////        TestUI.get().loadTestUI("battle-pass", e -> {
////            screen = (AbstractGuiScreen) e;
////        });
//
//
//        columnsLayout = new HorizontalLayout(16);
//
//        for (int i = 0; i < 8; i++) {
//            columnsLayout.addChild(column(i, item(), item()));
//        }
//
//        val rootLayout = new VerticalLayout(32)
//                .setOriginAndAlign(Relative.CENTER)
//                .addChild(progressBar(), columnsLayout);
//
//        screen = new GuiScreen();
//
//        val image = new Image(
////                "bg"
//        )
//                .setSize(screen.getSize())
//                .addChild(rootLayout);
//        screen.addChild(image);
//
//        Enginex.registerEvent(ChatSend.class, event -> {
//            screen.open();
//        });
//    }

}
