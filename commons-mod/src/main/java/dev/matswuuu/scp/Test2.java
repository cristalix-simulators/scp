package dev.matswuuu.scp;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.twindetector.HardwareService;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.render.RenderTickPost;
import dev.xdark.clientapi.text.Text;
import dev.xdark.clientapi.util.ActionResult;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import ru.cristalix.enginex.utils.RandomUtils;

@Component
public class Test2 implements Manager {

    boolean rgb;

    @Override
    public void initialize() {


//        Enginex.sendChatMessage("§ato disable/enable rgb write: /rgb");
//        Enginex.registerEvent(ChatSend.class, event -> {
//
//            if (!event.getMessage().equals("/rgb")) return;
//            rgb = !rgb;
//            Enginex.sendChatMessage("§crgb state: " + rgb);
//
//            if (!rgb) {
//                for (val e : Enginex.getWorld().getLoadedEntityList()) {
//                    e.setGlowing(false);
//                }
//            }
//        });
//        Enginex.registerEvent(BlockRightClick.class, event -> {
//            val pos = event.getPosition();
//            event.setResult(ActionResult.FAIL);
//        });
//
//        Enginex.registerEvent(RenderTickPost.class, event -> {
//            if (!rgb) return;
//            for (val e : Enginex.getWorld().getLoadedEntityList()) {
//                if (!(e instanceof EntityPlayer)) continue;
//
//                val player = (EntityPlayer) e;
//                val r = RandomUtils.nextDouble(0, 1);
//                val g = RandomUtils.nextDouble(0, 1);
//                val b = RandomUtils.nextDouble(0, 1);
//
//                player.setGlowColor(new Color(r, g, b).getDecimal());
//                player.setGlowing(true);
//            }
//        });
    }

}
