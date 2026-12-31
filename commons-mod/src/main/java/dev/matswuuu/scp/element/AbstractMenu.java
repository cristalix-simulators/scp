package dev.matswuuu.scp.element;

import dev.matswuuu.scp.util.KeyBind;
import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.manager.InteractionManager;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;
import org.lwjgl.input.Keyboard;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class AbstractMenu extends GuiScreenResize<VerticalLayout> {

    public static final Color BACKGROUND_COLOR = Palette.GRAY_DARK_62;

    protected final ErrorModal errorModal = new ErrorModal();
    protected final Set<KeyBind> keyBinds = new HashSet<>();
    protected Header header;
//    protected Footer footer;
    protected boolean enableStack = true;

    public AbstractMenu() {
        super(new VerticalLayout());

        getRootElement()
                .setSpacing(14);
        addModals(errorModal);
    }

    public static AbstractElement<?> getTitleElement(String title, double sizeX) {
        Text text = new Text(title.toUpperCase())
                .setId("title_text")
                .setFont(Font.MINECRAFT_FIVE);
        Rectangle line = new Rectangle()
                .setColor(Palette.GRAY_28)
                .setSize(new V3(sizeX / 2, 2));
        HorizontalLayout layout = new HorizontalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(line.clone(), text, line.clone());
        return new Mask()
                .setSize(new V3(sizeX, 16))
                .addChild(layout);
    }

    public static VerticalLayout getBlock(AbstractElement<?> title,
                                          AbstractElement<?> content) {
        return new VerticalLayout()
                .setSpacing(8)
                .addChild(title, content);
    }

    protected void addModals(GuiModal... modals) {
        for (GuiModal modal : modals) {
            addModal(modal);
        }
    }

    public void setHeader(String title) {
        VerticalLayout root = getRootElement();
        root.removeChild(header);
        this.header = new Header(title, this);

        header.setSizeX(root.getSizeX() - root.getInset().getX() * 2);
        root.addChild(0, header);
    }

//    public void setFooter(List<String> text) {
//        VerticalLayout root = getRootElement();
//        root.removeChild(footer);
//        this.footer = new Footer();
//
//        footer.setSizeX(root.getSizeX() - root.getInset().getX() * 2);
//        footer.setText(text);
//        root.addChild(footer);
//    }

    protected void setCloseKeys(KeyBind... keyBinds) {
        this.keyBinds.addAll(Arrays.asList(keyBinds));
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == Keyboard.KEY_ESCAPE) {
            MenuManager.get().clearMenuStack();
        }
        if (!isPlayerCloseDisabled()) {
            for (KeyBind keyBind : keyBinds) {
                if (keyBind.getKeyBinding().getKeyCode() == code) {
                    close();
                    return;
                }
            }
        }
        super.keyTyped(screen, c, code);
    }

    @Override
    public void open() {
        super.open();

        errorModal.closeInstant();

        if (header != null && enableStack) {
            MenuManager menuManager = MenuManager.get();
            if (menuManager.count() == 0) {
                animationOpen();
            }

            menuManager.addMenu(this);
//            header.setBackEnabled(menuManager.count() > 1);
        } else {
            animationOpen();
        }
    }

    @Override
    public void close() {
        if (enableStack) {
            MenuManager.get().getMenuStack().remove(this);
        }
        close(false);
    }

    public void close(boolean fromQueue) {
        if (fromQueue) {
            super.close();
        } else if (!Animation.hasAnimation(getRootElement(), "close_animation")) {
            animationClose();
        }
    }

}
