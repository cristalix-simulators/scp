package dev.matswuuu.scp.wada;

import dev.matswuuu.scp.AppModule;
import dev.matswuuu.wada.WadaAddons;
import gg.cristalix.wada.Wada;
import org.bukkit.plugin.Plugin;

public class WadaModule implements AppModule {

    private final Plugin plugin;

    public WadaModule(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void init() {
        Wada wada = Wada.initialize(plugin);
        wada.getModLoader().loadModsFromFolder(true);
        WadaAddons.initialize(wada);

        wada.getHealthDisplayManager().enableEntityDamageDisplay();
    }

}
