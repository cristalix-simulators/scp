package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Derives link lanes and node positions for the SCP-914 recipe graph.
 *
 * <p>Everything here is pure: it maps item names to numbers and back, and never
 * touches an enginex element, so it is unit-testable. Node positions stay in
 * {@code V3} rather than being turned into buttons here.
 *
 * <p>The input graph uses the same shape as the server config: input item name to
 * mode to product names.
 */
public final class SCP914RecipeLayout {

    private static final char PAIR_SEPARATOR = '\u0000';

    /**
     * Lane emission order, chosen so UPGRADE is always the first lane. The enum's
     * own declaration order is DOWNGRADE, UPGRADE, so this cannot rely on values().
     */
    private static final SCP914Mode[] LANE_ORDER = {SCP914Mode.UPGRADE, SCP914Mode.DOWNGRADE};

    private SCP914RecipeLayout() {
    }

    /**
     * One lane of an item pair: the pair, the mode the lane stands for, and which
     * ends carry an arrowhead.
     *
     * <p>A lane is emitted per distinct mode, so a pair that transforms in both
     * modes yields two lanes, and a pair that transforms both ways in one mode
     * yields a single lane with arrowheads at both ends.
     */
    public static final class Lane {

        private final String a;
        private final String b;
        private final SCP914Mode mode;
        private final boolean arrowToA;
        private final boolean arrowToB;

        Lane(String a, String b, SCP914Mode mode, boolean arrowToA, boolean arrowToB) {
            this.a = a;
            this.b = b;
            this.mode = mode;
            this.arrowToA = arrowToA;
            this.arrowToB = arrowToB;
        }

        /** The endpoint that sorts first, so {@code a} and {@code b} are canonical. */
        public String getA() {
            return a;
        }

        public String getB() {
            return b;
        }

        public SCP914Mode getMode() {
            return mode;
        }

        public boolean isArrowToA() {
            return arrowToA;
        }

        public boolean isArrowToB() {
            return arrowToB;
        }

    }

    /** One arc inside a pair bucket: both endpoints plus the mode it transforms in. */
    private static final class Arc {

        private final String from;
        private final String to;
        private final SCP914Mode mode;

        Arc(String from, String to, SCP914Mode mode) {
            this.from = from;
            this.to = to;
            this.mode = mode;
        }

    }

    /**
     * Groups the graph's arcs into one lane per distinct {@link SCP914Mode} per
     * unordered item pair. Self-loops are skipped, so a node that is its own
     * product produces no lane.
     *
     * @param graph input name to mode to product names; null values are tolerated
     * @return an immutable list of lanes ordered by canonical pair key, then by
     *         {@link #LANE_ORDER}. Both return paths are immutable, so a caller may
     *         add or sort in place neither here nor on the empty result.
     */
    public static List<Lane> computeLanes(Map<String, Map<SCP914Mode, List<String>>> graph) {
        if (graph == null || graph.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<Arc>> arcsByPair = new TreeMap<>();
        for (Map.Entry<String, Map<SCP914Mode, List<String>>> input : graph.entrySet()) {
            String from = input.getKey();
            if (from == null || input.getValue() == null) {
                continue;
            }
            for (Map.Entry<SCP914Mode, List<String>> byMode : input.getValue().entrySet()) {
                SCP914Mode mode = byMode.getKey();
                List<String> products = byMode.getValue();
                if (mode == null || products == null) {
                    continue;
                }
                for (String to : products) {
                    // Skip self-loops: they would need a loop-out-and-back route.
                    if (to == null || to.equals(from)) {
                        continue;
                    }
                    arcsByPair.computeIfAbsent(pairKey(from, to), k -> new ArrayList<>())
                            .add(new Arc(from, to, mode));
                }
            }
        }

        List<Lane> lanes = new ArrayList<>();
        for (Map.Entry<String, List<Arc>> entry : arcsByPair.entrySet()) {
            int separator = entry.getKey().indexOf(PAIR_SEPARATOR);
            String a = entry.getKey().substring(0, separator);
            String b = entry.getKey().substring(separator + 1);

            for (SCP914Mode mode : LANE_ORDER) {
                boolean arrowToA = false;
                boolean arrowToB = false;
                for (Arc arc : entry.getValue()) {
                    if (arc.mode != mode) {
                        continue;
                    }
                    // Test each endpoint explicitly instead of assuming the origin
                    // is the other one. A loop arc would satisfy both, and get an
                    // arrowhead at each end, rather than being mislabelled.
                    if (arc.to.equals(a)) {
                        arrowToA = true;
                    }
                    if (arc.from.equals(a)) {
                        arrowToB = true;
                    }
                }
                // A mode only reaches here if some arc used it, so a lane is never arrowless.
                if (arrowToA || arrowToB) {
                    lanes.add(new Lane(a, b, mode, arrowToA, arrowToB));
                }
            }
        }
        return Collections.unmodifiableList(lanes);
    }

    private static String pairKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + PAIR_SEPARATOR + b : b + PAIR_SEPARATOR + a;
    }

}
