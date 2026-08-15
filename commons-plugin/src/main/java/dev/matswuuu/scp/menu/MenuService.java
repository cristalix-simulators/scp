package dev.matswuuu.scp.menu;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.player.SCPPlayer;
import org.apache.commons.lang.StringUtils;

public class MenuService {

    private final MessageService messageService;

    public MenuService(MessageService messageService) {
        this.messageService = messageService;
    }

    public void showError(SCPPlayer scpPlayer,
                          String reason,
                          String errorMessage) {
        if (StringUtils.isBlank(errorMessage)) return;

        var payload = new ShowMenuErrorPayload(reason, errorMessage);
        messageService.send(scpPlayer.getPlayer(), "scp:menu-error", payload);
    }

    public void showError(SCPPlayer scpPlayer, String errorMessage) {
        showError(scpPlayer, null, errorMessage);
    }

}
