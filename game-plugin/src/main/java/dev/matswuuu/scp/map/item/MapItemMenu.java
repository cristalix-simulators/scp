package dev.matswuuu.scp.map.item;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.condition.ConditionService;
import dev.matswuuu.scp.map.item.payload.OpenMapItemMenuPayload;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;

import java.util.ArrayList;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MapItemMenu {

    ItemService itemService;
    ConditionService conditionService;
    MessageService messageService;
    IArenaController<IArena> arenaController;

    public void open(SCPSessionPlayer scpPlayer) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(scpPlayer.getId());
        assert arena != null;

        var payloadItems = new ArrayList<OpenMapItemMenuPayload.MapItem>();

        var map = arena.getGameMap();
        for (var structure : map.getStructures()) {
            var scheme = structure.getScheme();
            var zone = scheme.getZone();
            var schemeId = structure.getSchemeId();

            for (var mapItem : scheme.getItems()) {
                if (!conditionService.match(mapItem, arena)) continue;

                var item = mapItem.getItem();
                var itemStack = itemService.getItemStack(item.getItemId());
                var amount = item.getAmount();
                var probability = item.getProbability();
                payloadItems.add(new OpenMapItemMenuPayload.MapItem(
                        itemStack, amount, zone, schemeId, probability));
            }
        }

        var payload = new OpenMapItemMenuPayload(payloadItems);
        messageService.send(scpPlayer.getPlayer(), SCPChannel.MAP_ITEM_MENU_OPEN, payload);
    }

}
