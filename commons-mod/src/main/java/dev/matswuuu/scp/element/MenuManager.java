package dev.matswuuu.scp.element;

import dev.matswuuu.message.MessageService;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import lombok.Getter;

import java.util.ArrayDeque;
import java.util.Deque;

public class MenuManager {

    private static final MenuManager INSTANCE = new MenuManager();
    @Getter
    private final Deque<AbstractMenu> menuStack = new ArrayDeque<>();

    public static MenuManager get() {
        return INSTANCE;
    }

    private MenuManager() {
    }

    public void addMenu(AbstractMenu menu) {
        if (menuStack.peek() == menu) return;
        menuStack.push(menu);
    }

    public void popAndOpen() {
        Deque<AbstractMenu> menuStack = MenuManager.get().getMenuStack();
        if (!menuStack.isEmpty()) {
            menuStack.pop();
            if (!menuStack.isEmpty()) {
                menuStack.peek().open();
            }
        }
    }

    public void clearMenuStack() {
        this.menuStack.clear();
    }

    public int count() {
        return menuStack.size();
    }

}
