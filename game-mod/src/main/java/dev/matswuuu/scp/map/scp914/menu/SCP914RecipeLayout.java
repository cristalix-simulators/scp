package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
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

    /**
     * Vertical gap between two stacked components, in pixels, on top of the
     * component's own height. A whole node height plus a small margin, so the next
     * component starts clear of the previous one's last row rather than beside it.
     */
    private static final double COMPONENT_GAP_PADDING = 60;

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
     *         {@link #LANE_ORDER}. Every return value is immutable, including the
     *         empty one, so a caller must not add to or sort any of them in place.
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

    /**
     * Layered breadth-first layout: roots are nodes with no in-edge inside their
     * component, each BFS hop advances one layer, and the layer index maps to Y.
     * Every node of the component ends up with a layer. A component with no root at
     * all is seeded from one arbitrary node and then re-seeded from whatever the walk
     * could not reach, because a walk only goes forwards and one seed does not cover
     * such a component. Disconnected components stack vertically.
     *
     * <p>Iteration order is BFS discovery order, not {@code HashMap} order, so the
     * layout is intentional and stable.
     *
     * <p>Positions are node <em>centres</em>, not corners, so a caller can hand
     * them straight to a link router without halving the node size. Y grows
     * downward, matching enginex screen space, so inputs sit at the top and
     * products flow below them.
     *
     * @return an unmodifiable, insertion-ordered map of item name to node centre.
     *         Both return paths are unmodifiable, so a caller may neither add,
     *         remove nor re-sort in place, here or on the empty result. The
     *         unmodifiable view is shallow: the {@code V3} values belong to
     *         enginex and are not defensively copied.
     */
    public static Map<String, V3> computePositions(
            Map<String, Map<SCP914Mode, List<String>>> graph,
            V3 nodeSize, double spacingX, double spacingY) {

        Map<String, V3> positions = new LinkedHashMap<>();
        if (graph == null || graph.isEmpty()) {
            return Collections.unmodifiableMap(positions);
        }

        double componentGap = nodeSize.getY() + COMPONENT_GAP_PADDING;
        double yOffset = 0;
        for (Set<String> component : findConnectedComponents(graph)) {
            Map<String, V3> local = layoutComponent(component, graph, spacingX, spacingY);
            double maxY = 0;
            for (V3 position : local.values()) {
                maxY = Math.max(maxY, position.getY());
            }
            for (Map.Entry<String, V3> entry : local.entrySet()) {
                positions.put(entry.getKey(), new V3(entry.getValue().getX(), entry.getValue().getY() + yOffset, 0));
            }
            yOffset += maxY + componentGap;
        }
        return Collections.unmodifiableMap(positions);
    }

    private static List<Set<String>> findConnectedComponents(
            Map<String, Map<SCP914Mode, List<String>>> graph) {

        Map<String, Set<String>> adjacency = new LinkedHashMap<>();
        for (Map.Entry<String, Map<SCP914Mode, List<String>>> input : graph.entrySet()) {
            String from = input.getKey();
            if (from == null || input.getValue() == null) {
                continue;
            }
            adjacency.computeIfAbsent(from, k -> new LinkedHashSet<>());
            for (List<String> products : input.getValue().values()) {
                if (products == null) {
                    continue;
                }
                for (String to : products) {
                    if (to == null) {
                        continue;
                    }
                    adjacency.get(from).add(to);
                    adjacency.computeIfAbsent(to, k -> new LinkedHashSet<>()).add(from);
                }
            }
        }

        Set<String> visited = new HashSet<>();
        List<Set<String>> components = new ArrayList<>();
        for (String node : adjacency.keySet()) {
            if (visited.contains(node)) {
                continue;
            }
            Set<String> component = new LinkedHashSet<>();
            Deque<String> stack = new ArrayDeque<>();
            stack.push(node);
            visited.add(node);
            while (!stack.isEmpty()) {
                String current = stack.pop();
                component.add(current);
                for (String neighbour : adjacency.get(current)) {
                    if (visited.add(neighbour)) {
                        stack.push(neighbour);
                    }
                }
            }
            components.add(component);
        }
        return components;
    }

    private static Map<String, V3> layoutComponent(Set<String> component,
                                                   Map<String, Map<SCP914Mode, List<String>>> graph,
                                                   double spacingX, double spacingY) {

        Set<String> targets = new HashSet<>();
        for (String node : component) {
            for (String product : productsOf(graph, node)) {
                if (component.contains(product)) {
                    targets.add(product);
                }
            }
        }

        List<String> roots = new ArrayList<>();
        for (String node : component) {
            if (!targets.contains(node)) {
                roots.add(node);
            }
        }
        if (roots.isEmpty() && !component.isEmpty()) {
            // No node in this component has in-degree zero, so there is nothing to
            // start from. That is weaker than "this is a cycle" — a cycle with a chain
            // hanging off it also has no root — and it is why the node picked here
            // cannot be the whole answer. A walk only goes forwards, so seeding on the
            // far end of such a chain reaches nothing before it. This is the first
            // seed; the re-seed loop below covers whatever it cannot reach.
            roots.add(component.iterator().next());
        }

        Map<String, Integer> layerMap = new LinkedHashMap<>();
        Queue<String> queue = new LinkedList<>();
        for (String root : roots) {
            queue.add(root);
            layerMap.put(root, 0);
        }
        walk(queue, layerMap, graph);

        // Re-seed from the first node still without a layer and walk again, until
        // there is none. A node is placed exactly when it enters layerMap, so
        // layerMap's keys are the "seen" set the walk needs — no second set to keep in
        // step with it.
        while (true) {
            String unplaced = firstUnplaced(component, layerMap);
            if (unplaced == null) {
                break;
            }
            queue.add(unplaced);
            layerMap.put(unplaced, 0);
            walk(queue, layerMap, graph);
        }

        // Every node of the component is in layerMap. That is the invariant, and it
        // is coverage rather than a single seed that delivers it: one walk reaches
        // only what is forwards-reachable, and the shapes that need more than one
        // walk are the ones with a cycle plus something behind it.
        //
        // Within one walk, first reach wins, so a node's layer is its shortest
        // forward distance from a seed and a cycle cannot loop. Across seeds that no
        // longer holds, and cannot: a node only reachable backwards from a later seed
        // is placed above the edge pointing at it, so a cycle spanning two seeds has a
        // backward edge by construction. That is the honest depiction of a graph which
        // does not reduce to layers, and the router copes — it attaches every link at
        // node edges, so the endpoints still land on the two nodes either way.
        Map<Integer, List<String>> layerNodes = new TreeMap<>();
        for (Map.Entry<String, Integer> entry : layerMap.entrySet()) {
            layerNodes.computeIfAbsent(entry.getValue(), k -> new ArrayList<>()).add(entry.getKey());
        }

        Map<String, V3> positions = new LinkedHashMap<>();
        for (Map.Entry<Integer, List<String>> entry : layerNodes.entrySet()) {
            int layer = entry.getKey();
            List<String> nodes = entry.getValue();
            double startX = -(nodes.size() * spacingX) / 2.0;
            for (int i = 0; i < nodes.size(); i++) {
                positions.put(nodes.get(i), new V3(
                        startX + i * spacingX + spacingX / 2.0,
                        layer * spacingY,
                        0));
            }
        }
        return positions;
    }

    /**
     * Drains {@code queue}, giving every node it reaches for the first time the layer
     * one below the node that reached it.
     *
     * <p>First reach wins, which is what makes a cycle terminate: the back edge finds
     * its target already in {@code layerMap} and is dropped. {@code layerMap} doubles
     * as the seen set, so a node is placed exactly when it gains an entry.
     */
    private static void walk(Queue<String> queue, Map<String, Integer> layerMap,
                             Map<String, Map<SCP914Mode, List<String>>> graph) {
        while (!queue.isEmpty()) {
            String current = queue.poll();
            int childLayer = layerMap.get(current) + 1;
            for (String product : productsOf(graph, current)) {
                if (!layerMap.containsKey(product)) {
                    layerMap.put(product, childLayer);
                    queue.add(product);
                }
            }
        }
    }

    /**
     * The component's first node with no layer yet, or null when it is fully covered.
     *
     * <p>Scans {@code component} itself rather than any other collection, so the
     * choice is the component's own depth-first discovery order: stable for a given
     * input, and the same order {@code layerMap} is filled in, so a re-seeded
     * component lays out the same way every time.
     */
    private static String firstUnplaced(Set<String> component, Map<String, Integer> layerMap) {
        for (String node : component) {
            if (!layerMap.containsKey(node)) {
                return node;
            }
        }
        return null;
    }

    private static List<String> productsOf(Map<String, Map<SCP914Mode, List<String>>> graph, String node) {
        Map<SCP914Mode, List<String>> byMode = graph.get(node);
        if (byMode == null) {
            return Collections.emptyList();
        }
        List<String> products = new ArrayList<>();
        for (List<String> names : byMode.values()) {
            if (names == null) {
                continue;
            }
            for (String name : names) {
                if (name != null) {
                    products.add(name);
                }
            }
        }
        return products;
    }

    private static String pairKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + PAIR_SEPARATOR + b : b + PAIR_SEPARATOR + a;
    }

}
