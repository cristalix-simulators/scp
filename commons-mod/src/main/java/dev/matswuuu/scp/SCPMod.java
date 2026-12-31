package dev.matswuuu.scp;

import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.glow.GlowService;
import dev.matswuuu.scp.hide.HideService;
import dev.matswuuu.scp.hud.GunHudService;
import dev.matswuuu.scp.item.camouflage.CamouflageRoleSelectionMenu;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionMenuPayload;
import dev.matswuuu.scp.item.menu.ItemSelectMenu;
import dev.matswuuu.scp.item.weapon.gun.GunService;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.player.PlayerManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.matswuuu.scp.tooltip.ItemTooltip;
import dev.matswuuu.scp.util.KeyBind;
import dev.matswuuu.scp.util.SCPChannel;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.settings.KeyBinding;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.JavaMod;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class SCPMod extends JavaMod {

    private static SCPMod INSTANCE;
    public static final String BIND_CATEGORY = "SCP";
    private final Map<Class<?>, Bean> beans = new HashMap<>();

    public static KeyBind RELOAD_GUN_BINDING;
    public static KeyBind MICRO_HID_STOP_BINDING;

    @SuppressWarnings("unchecked")
    public static <T extends SCPMod> T get() {
        return (T) INSTANCE;
    }

    protected <T extends Bean> T registerBean(T bean) {
        beans.put(bean.getClass(), bean);
        return bean;
    }

    @SuppressWarnings("unchecked")
    public <T extends Bean> T getBean(Class<T> beanClass) {
        return (T) beans.get(beanClass);
    }

    private void initBeans() {
        for (Bean bean : beans.values()) {
            bean.init();
        }
    }

    private void destroyBeans() {
        for (Bean bean : beans.values()) {
            bean.destroy();
        }
    }

    protected void registerBeans() {
        registerBean(new GlowService());
        registerBean(new PlayerManager());
        registerBean(new GunService());
        registerBean(new GunHudService());
        registerBean(new DoorService());
        registerBean(new ElevatorService());
        registerBean(new HideService());
        registerBean(new CosmeticsParticleService());
    }

    protected void registerBinds() {
        RELOAD_GUN_BINDING = KeyBind.of(
                SCPi18n.SCP_BIND_RELOAD_GUN,
                Keyboard.KEY_R,
                () -> {}
        );
        MICRO_HID_STOP_BINDING = KeyBind.of(
                SCPi18n.SCP_BIND_MICRO_HID_STOP,
                Keyboard.KEY_G,
                () -> {}
        );
    }

    public void init() {
        ItemTooltip.init();
        ItemSelectMenu.init();
        CamouflageRoleSelectionMenu.init();
    }

    @Override
    public void onLoad() {
        INSTANCE = this;
        onDisable.add(this::destroyBeans);
        registerBinds();
    }

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize(this);
        registerBeans();
        initBeans();
        init();

        SCPTexture.reload();
        new ModTransfer()
                .writeString("scp-mod")
                .send("scp:mod-loaded");
    }

}