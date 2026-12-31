package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SCP914RecipeLayoutLanesTest {

    private static Map<String, Map<SCP914Mode, List<String>>> graph(Object... pairs) {
        Map<String, Map<SCP914Mode, List<String>>> graph = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 3) {
            String from = (String) pairs[i];
            SCP914Mode mode = (SCP914Mode) pairs[i + 1];
            String to = (String) pairs[i + 2];
            graph.computeIfAbsent(from, k -> new LinkedHashMap<>())
                    .computeIfAbsent(mode, k -> new ArrayList<>())
                    .add(to);
        }
        return graph;
    }

    private static List<SCP914RecipeLayout.Lane> lanesOf(
            Map<String, Map<SCP914Mode, List<String>>> graph) {
        return SCP914RecipeLayout.computeLanes(graph);
    }

    @Test
    void oneDirectionOneModeProducesOneLaneWithOneArrow() {
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(
                graph("com-15", SCP914Mode.UPGRADE, "com-18"));

        assertThat(lanes).hasSize(1);
        SCP914RecipeLayout.Lane lane = lanes.get(0);
        assertThat(lane.getA()).isEqualTo("com-15");
        assertThat(lane.getB()).isEqualTo("com-18");
        assertThat(lane.getMode()).isEqualTo(SCP914Mode.UPGRADE);
        assertThat(lane.isArrowToB()).isTrue();
        assertThat(lane.isArrowToA()).isFalse();
    }

    @Test
    void oneDirectionBothModesProducesTwoLanes() {
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "com-15", SCP914Mode.UPGRADE, "com-18",
                "com-15", SCP914Mode.DOWNGRADE, "com-18"));

        assertThat(lanes).hasSize(2);
        assertThat(lanes.get(0).getMode()).isEqualTo(SCP914Mode.UPGRADE);
        assertThat(lanes.get(1).getMode()).isEqualTo(SCP914Mode.DOWNGRADE);
    }

    @Test
    void mixedModeBidirectionalPairProducesTwoColouredLanes() {
        // The common shape: 21 of the 23 bidirectional pairs look like this.
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "com-15", SCP914Mode.UPGRADE, "com-18",
                "com-18", SCP914Mode.DOWNGRADE, "com-15"));

        assertThat(lanes).hasSize(2);

        SCP914RecipeLayout.Lane up = lanes.get(0);
        assertThat(up.getMode()).isEqualTo(SCP914Mode.UPGRADE);
        assertThat(up.getA()).isEqualTo("com-15");
        assertThat(up.getB()).isEqualTo("com-18");
        assertThat(up.isArrowToB()).isTrue();
        assertThat(up.isArrowToA()).isFalse();

        SCP914RecipeLayout.Lane down = lanes.get(1);
        assertThat(down.getMode()).isEqualTo(SCP914Mode.DOWNGRADE);
        assertThat(down.isArrowToB()).isFalse();
        assertThat(down.isArrowToA()).isTrue();
    }

    @Test
    void sameModeCycleCollapsesToOneLaneWithArrowsAtBothEnds() {
        // ak <-> mtf-e11-sr is UPGRADE in both directions.
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "ak", SCP914Mode.UPGRADE, "mtf-e11-sr",
                "mtf-e11-sr", SCP914Mode.UPGRADE, "ak"));

        assertThat(lanes).hasSize(1);
        assertThat(lanes.get(0).isArrowToA()).isTrue();
        assertThat(lanes.get(0).isArrowToB()).isTrue();
    }

    @Test
    void fourArcPairProducesTwoLanesEachWithBothArrows() {
        // 9x19mm <-> 556x45mm has every arc.
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "9x19mm", SCP914Mode.UPGRADE, "556x45mm",
                "9x19mm", SCP914Mode.DOWNGRADE, "556x45mm",
                "556x45mm", SCP914Mode.UPGRADE, "9x19mm",
                "556x45mm", SCP914Mode.DOWNGRADE, "9x19mm"));

        assertThat(lanes).hasSize(2);
        for (SCP914RecipeLayout.Lane lane : lanes) {
            assertThat(lane.isArrowToA()).isTrue();
            assertThat(lane.isArrowToB()).isTrue();
        }
    }

    @Test
    void noLaneEverHasZeroArrowheads() {
        Map<String, Map<SCP914Mode, List<String>>> g = graph(
                "com-15", SCP914Mode.UPGRADE, "com-18",
                "com-18", SCP914Mode.UPGRADE, "fsp-9",
                "fsp-9", SCP914Mode.DOWNGRADE, "com-15");

        // com-15/com-18, com-18/fsp-9 and com-15/fsp-9 are three distinct pairs, so
        // the invariant below is checked over real lanes rather than an empty result.
        assertThat(lanesOf(g)).hasSize(3);

        for (SCP914RecipeLayout.Lane lane : lanesOf(g)) {
            assertThat(lane.isArrowToA() || lane.isArrowToB())
                    .as("lane %s -> %s in %s must carry an arrowhead",
                            lane.getA(), lane.getB(), lane.getMode())
                    .isTrue();
        }
    }

    @Test
    void selfLoopsAreSkipped() {
        // micro-hid is its own product in both modes.
        Map<String, Map<SCP914Mode, List<String>>> g = graph(
                "micro-hid", SCP914Mode.UPGRADE, "micro-hid",
                "micro-hid", SCP914Mode.DOWNGRADE, "micro-hid");

        assertThat(lanesOf(g)).isEmpty();
    }

    @Test
    void pairOrderIsCanonicalRegardlessOfArcDirection() {
        List<SCP914RecipeLayout.Lane> forward = lanesOf(
                graph("aaa", SCP914Mode.UPGRADE, "zzz"));
        List<SCP914RecipeLayout.Lane> backward = lanesOf(
                graph("zzz", SCP914Mode.UPGRADE, "aaa"));

        assertThat(forward.get(0).getA()).isEqualTo("aaa");
        assertThat(backward.get(0).getA()).isEqualTo("aaa");
        assertThat(backward.get(0).isArrowToA()).isTrue();
    }

    @Test
    void pairsAreOrderedDeterministically() {
        Map<String, Map<SCP914Mode, List<String>>> g = graph(
                "zzz", SCP914Mode.UPGRADE, "mmm",
                "aaa", SCP914Mode.UPGRADE, "bbb",
                "mmm", SCP914Mode.UPGRADE, "yyy");

        List<SCP914RecipeLayout.Lane> lanes = lanesOf(g);
        assertThat(lanes).hasSize(3);
        // TreeMap order on the pair key: "aaa\0bbb" < "mmm\0yyy" < "mmm\0zzz"
        assertThat(lanes.get(0).getA() + "/" + lanes.get(0).getB()).isEqualTo("aaa/bbb");
        assertThat(lanes.get(1).getA() + "/" + lanes.get(1).getB()).isEqualTo("mmm/yyy");
        assertThat(lanes.get(2).getA() + "/" + lanes.get(2).getB()).isEqualTo("mmm/zzz");
    }

    @Test
    void emptyAndNullInputsAreHandled() {
        assertThat(lanesOf(Collections.<String, Map<SCP914Mode, List<String>>>emptyMap())).isEmpty();

        Map<String, Map<SCP914Mode, List<String>>> withNulls = new LinkedHashMap<>();
        withNulls.put("a", null);
        Map<SCP914Mode, List<String>> modes = new LinkedHashMap<>();
        modes.put(SCP914Mode.UPGRADE, Arrays.asList("b", null));
        withNulls.put("c", modes);
        assertThat(lanesOf(withNulls)).hasSize(1);
    }

    @Test
    void everyModeInTheEnumReachesALane() {
        // LANE_ORDER deliberately hardcodes [UPGRADE, DOWNGRADE] so emission order
        // does not follow the enum's declaration order. The cost of that choice is
        // that a third constant would match no lane, dropping every pair that uses
        // it from the graph while the rest of this suite stayed green. This test is
        // the guard: it walks values(), so adding a constant turns it red.
        for (SCP914Mode mode : SCP914Mode.values()) {
            List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph("alpha", mode, "beta"));

            assertThat(lanes)
                    .as("mode %s must reach a lane, or its pairs vanish from the graph", mode)
                    .anyMatch(lane -> lane.getMode() == mode);
        }
    }

    @Test
    void returnedLanesAreImmutableOnBothTheEmptyAndPopulatedPath() {
        assertThatThrownBy(() -> addProbe(lanesOf(
                Collections.<String, Map<SCP914Mode, List<String>>>emptyMap())))
                .isInstanceOf(UnsupportedOperationException.class);

        assertThatThrownBy(() -> addProbe(
                lanesOf(graph("com-15", SCP914Mode.UPGRADE, "com-18"))))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private static void addProbe(List<SCP914RecipeLayout.Lane> lanes) {
        lanes.add(new SCP914RecipeLayout.Lane("x", "y", SCP914Mode.UPGRADE, true, false));
    }
}
