package dev.matswuuu.scp.map.door;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.map.WorldButton;
import dev.matswuuu.scp.map.door.payload.DoorUpdatePayload;
import dev.matswuuu.scp.map.door.payload.DoorsSpawnPayload;
import dev.matswuuu.scp.util.BlockUtil;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DoorService implements Bean {

    Multimap<UUID, WorldButton> buttonMap = HashMultimap.create();

    public Collection<WorldButton> getButtons(UUID doorId) {
        return buttonMap.get(doorId);
    }

    public void addDoor(UUID doorId, Collection<WorldButton> buttons) {
        buttonMap.putAll(doorId, buttons);
    }

    private WorldButton spawnButton(DoorsSpawnPayload.ButtonDTO dto, String text) {
        val button = new WorldButton();
        button.setText(text);
        button.setPos(BlockUtil.v3(dto.getPos()), dto.getRotation());
        WorldContext.add(button);
        return button;
    }

    private void spawnBanner(DoorsSpawnPayload.BannerDTO dto, int accessLevel) {
        val banner = new DoorBanner(accessLevel);
        banner.setPos(BlockUtil.v3(dto.getPos()), dto.getRotation());

        WorldContext.add(banner);
    }

    @Override
    public void init() {
        MessageService.registerListener(
                DoorUpdatePayload.class, SCPChannel.UPDATE_DOOR,
                payload -> {
                    val buttons = getButtons(payload.getId());
                    for (val button : buttons) {
                        button.setText(payload.getText());
                    }
                }
        );
        MessageService.registerListener(
                DoorsSpawnPayload.class, SCPChannel.SPAWN_DOORS,
                payload -> {
                    for (val door : payload.getDoors()) {
                        val id = door.getId();
                        val accessLevel = door.getAccessLevel();
                        val text = door.getText();

                        val buttons = new HashSet<WorldButton>();
                        for (val buttonDto : door.getButtons()) {
                            val button = spawnButton(buttonDto, text);
                            buttons.add(button);
                        }
                        addDoor(id, buttons);

                        for (val bannerDto : door.getBanners()) {
                            spawnBanner(bannerDto, accessLevel);
                        }
                    }
                }
        );
    }

}