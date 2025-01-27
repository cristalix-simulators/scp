package dev.matswuuu.scp.lobby.mod;

import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.generation.CodeGenerator;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;

import java.util.Collection;
import java.util.List;

import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;

public class LobbySCPMod extends AbstractSprukkitMod {

    @Override
    public Collection<Class<? extends CodeGenerator>> getGenerators() {
        return CollectionUtils.setOf(
                scp.reflector.Generated.class,
                dev.matswuuu.sprukkit.mod.addons.reflector.Generated.class
        );
    }

}
