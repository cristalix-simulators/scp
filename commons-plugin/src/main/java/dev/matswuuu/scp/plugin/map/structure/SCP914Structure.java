package dev.matswuuu.scp.plugin.map.structure;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.scp.map.scp914.SCP914Mode;
import dev.matswuuu.scp.map.scp914.SCP914State;
import dev.matswuuu.scp.plugin.map.Area;
import dev.matswuuu.scp.plugin.map.scheme.SCP914Scheme;
import dev.matswuuu.scp.plugin.util.HashUtil;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.*;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCP914Structure extends MapStructure<SCP914Scheme> {

    final Map<UUID, SCP914Mode> modeMap = new HashMap<>();
    final Multimap<UUID, ItemStack> inputItemMap = ArrayListMultimap.create();

    List<Location> inputDoor;
    List<Location> outputDoor;
    Vector minInputPos;
    Vector maxInputPos;
    Location outputLocation;

    @Setter
    @Builder.Default
    SCP914State state = SCP914State.WAITING;

    @Setter
    @NonFinal
    long nextUpdate;

    private List<Location> getArea(Area area) {
        var pivot = scheme.getPivot();
        var face = getFace();
        var pos1 = WorldUtil.rotateXZ(area.getPos1(), pivot, face);
        var pos2 = WorldUtil.rotateXZ(area.getPos2(), pivot, face);
        var loc1 = WorldUtil.getLocation(getWorld(), pos1).add(pos);
        var loc2 = WorldUtil.getLocation(getWorld(), pos2).add(pos);
        return BlockUtils.getVolume(loc1, loc2);
    }

    @Override
    protected void init() {
        super.init();

        inputDoor = getArea(scheme.getInputDoor());
        outputDoor = getArea(scheme.getOutputDoor());

        var inputArea = scheme.getInputArea();
        var inputPos1 = inputArea.getPos1(this);
        var inputPos2 = inputArea.getPos2(this);
        minInputPos = WorldUtil.getMin(inputPos1, inputPos2);
        maxInputPos = WorldUtil.getMax(inputPos1, inputPos2);

        var outputArea = scheme.getOutputArea();
        var outputPos1 = outputArea.getPos1(this);
        var outputPos2 = outputArea.getPos2(this);
        var outputMidPos = outputPos1.getMidpoint(outputPos2);
        outputLocation = WorldUtil.getLocation(getWorld(), outputMidPos).toCenterLocation();
    }

    @Override
    public IntSet getHashes() {
        var location = scheme.getControl().getLocation(this);
        var block = location.getBlock();
        return IntOpenHashSet.of(HashUtil.getHash(block));
    }

    public SCP914Mode getMode(UUID playerId) {
        return modeMap.getOrDefault(playerId, SCP914Mode.UPGRADE);
    }

    public void setMode(UUID playerId, SCP914Mode mode) {
        modeMap.put(playerId, mode);
    }

    public void addItems(UUID playerId, ItemStack... items) {
        inputItemMap.putAll(playerId, Arrays.asList(items));
    }

}
