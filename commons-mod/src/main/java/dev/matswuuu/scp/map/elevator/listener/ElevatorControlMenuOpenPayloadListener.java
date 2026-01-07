package dev.matswuuu.scp.map.elevator.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.scp.map.elevator.payload.ElevatorControlMenuOpenPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import lombok.val;
import lombok.var;

@Component
public class ElevatorControlMenuOpenPayloadListener implements PayloadListener<ElevatorControlMenuOpenPayload> {

    @Override
    public Class<ElevatorControlMenuOpenPayload> getObjectType() {
        return ElevatorControlMenuOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.OPEN_ELEVATOR_MENU;
    }

    @Override
    public void onMessageReceived(ElevatorControlMenuOpenPayload payload) {
        val maxFloor = payload.getMaxFloor();
        val currentFloor = payload.getCurrentFloor();

        val layout = new HorizontalLayout();
        val screen = new GuiScreenResize<>(layout);

        for (var i = 0; i < maxFloor; i++) {
            val button = new Button(String.valueOf(i + 1))
                    .setButtonColor(ButtonColor.BLUE)
                    .setActive(i != currentFloor);
            val floorIndex = i;
            button.registerEvent(ButtonLeftActionEvent.class, event -> {
                screen.close();
                ModTransferManager.get().send(SCPChannel.ELEVATOR_MENU_SELECT_TARGET, floorIndex);
            });

            layout.addChild(button);
        }

        screen.open();
    }

}
