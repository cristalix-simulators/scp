package dev.matswuuu.scp.element;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.menu.ShowMenuErrorPayload;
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
        MessageService.registerListener(
                ShowMenuErrorPayload.class, "scp:menu-error",
                payload -> {
                    AbstractGuiScreen screen = Enginex.getCurrentScreen();
                    if (screen == null) return;

                    screen.getModalList().stream()
                            .filter(modal -> modal instanceof ErrorModal)
                            .map(ErrorModal.class::cast)
                            .findFirst()
                            .ifPresent(modal -> {
                                String reason = payload.getReason();
                                String errorMessage = payload.getErrorMessage();
                                modal.setErrorText(reason, errorMessage);
                                modal.open();
                            });
                }
        );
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
