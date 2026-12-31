package dev.matswuuu.scp.map.scp914.element;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.WorldButton;
import dev.matswuuu.scp.map.WorldObject;
import dev.matswuuu.scp.map.scp914.SCP914Mode;
import dev.matswuuu.scp.map.scp914.SCP914State;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuOpenPayload;
import dev.matswuuu.scp.map.scp914.payload.SCP914SetModePayload;
import dev.matswuuu.scp.map.scp914.payload.SCP914StartPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.MessageService;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonRightActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.Collections;
import java.util.UUID;

public class SCP914StructureControlElement extends VerticalLayout implements WorldObject {

    private final Button downgradeButton;
    private final Button upgradeButton;
    private final Button startButton;
    private final Button openRecipeMenuButton;

    private final Text modeText;

    private SCP914State state = SCP914State.WAITING;
    private SCP914Mode mode;

    public SCP914StructureControlElement(UUID id, V3 pos, int rotation) {
        this.downgradeButton = new WorldButton(SCPi18n.SCP_GAME_MAP_SCP914_DOWNGRADE)
                .setSize(new V3(20, 16));
        downgradeButton.registerEvent(ButtonRightActionEvent.class, event -> {
            setMode(SCP914Mode.DOWNGRADE);
            MessageService.get().sendJson(SCPChannel.SCP_914_SET_MODE, new SCP914SetModePayload(id, SCP914Mode.DOWNGRADE.name()));
        });
        this.upgradeButton = new WorldButton(SCPi18n.SCP_GAME_MAP_SCP914_UPGRADE)
                .setSize(new V3(20, 16));
        upgradeButton.registerEvent(ButtonRightActionEvent.class, event -> {
            setMode(SCP914Mode.UPGRADE);
            MessageService.get().sendJson(SCPChannel.SCP_914_SET_MODE, new SCP914SetModePayload(id, SCP914Mode.UPGRADE.name()));
        });
        this.modeText = new Text()
                .setLineHeight(16)
                .setScale(0.16)
                .setPosZ(-0.01)
                .setOriginAndAlign(Relative.CENTER);
        val modeContainer = new Container()
                .setColor(Palette.WORLD_GRAY)
                .setSize(new V3(8, 16))
                .addChild(modeText);
        val controlLayout = new HorizontalLayout()
                .addChild(downgradeButton, modeContainer, upgradeButton);

        startButton = new WorldButton(SCPi18n.SCP_GAME_MAP_SCP914_START)
                .setSize(new V3(48, 12));
        startButton.registerEvent(ButtonRightActionEvent.class, event ->
                MessageService.get().sendJson(SCPChannel.SCP_914_START, new SCP914StartPayload(id))
        );
        this.openRecipeMenuButton = new WorldButton("Меню улучшений")
                .setSize(new V3(48, 12));
        openRecipeMenuButton.registerEvent(ButtonRightActionEvent.class, event -> {
            MessageService.get().sendJson(SCPChannel.SCP_914_RECIPE_MENU_OPEN, new SCP914RecipeMenuOpenPayload(id));
        });

        setMode(SCP914Mode.UPGRADE);
        setPos(pos.add(0, 0.5, 0), rotation);
        setSpacing(2);
        setRenderSize(new V3(48, 32, 48));
        setOrigin(new V3(0.5, 0.5, 0.5));
        addChild(controlLayout, startButton,openRecipeMenuButton);
    }

    public void setMode(SCP914Mode mode) {
        this.mode = mode;
        modeText.setValue(Collections.nCopies(5, mode.getIndicatorText()));
        setState(state); // Update visual
    }

    public void setState(SCP914State state) {
        this.state = state;

        val active = state == SCP914State.WAITING;
        downgradeButton.setActive(active && mode == SCP914Mode.UPGRADE);
        upgradeButton.setActive(active && mode == SCP914Mode.DOWNGRADE);
        startButton.setActive(active).setText(state.getText());
    }

}