package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import gg.cristalix.enginex.math.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class SCP914RecipeLayoutPositionsTest {

    private static final V3 NODE_SIZE = new V3(76, 76);
    private static final double SPACING = 140;

    private static Map<String, Map<SCP914Mode, List<String>>> graph(Object... triples) {
        Map<String, Map<SCP914Mode, List<String>>> graph = new LinkedHashMap<>();
        for (int i = 0; i < triples.length; i += 3) {
            graph.computeIfAbsent((String) triples[i], k -> new LinkedHashMap<>())
                    .computeIfAbsent((SCP914Mode) triples[i + 1], k -> new ArrayList<>())
                    .add((String) triples[i + 2]);
        }
        return graph;
    }

    private static Map<String, V3> positions(Map<String, Map<SCP914Mode, List<String>>> graph) {
        return SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
    }

    /**
     * A weakly-connected component with no root at all: {@code a <-> b}, a chain
     * {@code a -> c -> d}, and {@code d <-> e}. Every node has an in-edge, so the
     * root list is empty and the walk has to be seeded from somewhere by hand.
     *
     * <p>{@code first} chooses which node leads the graph map, which is the node the
     * walk ends up seeded from — see
     * {@link #aComponentWithNoRootPlacesEveryNodeWhateverTheSeedIs}.
     */
    private static Map<String, Map<SCP914Mode, List<String>>> chainedMutualCycles(String first) {
        Map<String, List<String>> products = new LinkedHashMap<>();
        products.put("a", Arrays.asList("b", "c"));
        products.put("b", Collections.singletonList("a"));
        products.put("c", Collections.singletonList("d"));
        products.put("d", Collections.singletonList("e"));
        products.put("e", Collections.singletonList("d"));

        List<String> order = new ArrayList<>(products.keySet());
        order.remove(first);
        order.add(0, first);

        Map<String, Map<SCP914Mode, List<String>>> graph = new LinkedHashMap<>();
        for (String from : order) {
            graph.put(from, Collections.singletonMap(SCP914Mode.UPGRADE, products.get(from)));
        }
        return graph;
    }

    @Test
    void emptyGraphHasNoPositions() {
        assertThat(positions(Collections.<String, Map<SCP914Mode, List<String>>>emptyMap())).isEmpty();
    }

    @Test
    void singleNodeSitsAtTheOrigin() {
        Map<String, V3> pos = positions(graph("only", SCP914Mode.UPGRADE, "only"));
        assertThat(pos).hasSize(1);
        assertThat(pos.get("only").getX()).isCloseTo(0, within(1e-9));
        assertThat(pos.get("only").getY()).isCloseTo(0, within(1e-9));
    }

    @Test
    void aChainStacksOneNodePerLayer() {
        Map<String, V3> pos = positions(graph(
                "a", SCP914Mode.UPGRADE, "b",
                "b", SCP914Mode.UPGRADE, "c"));

        assertThat(pos).hasSize(3);
        assertThat(pos.get("a").getY()).isCloseTo(0, within(1e-9));
        assertThat(pos.get("b").getY()).isCloseTo(SPACING, within(1e-9));
        assertThat(pos.get("c").getY()).isCloseTo(2 * SPACING, within(1e-9));
        // one node per layer, so every layer is a single centred column
        assertThat(pos.get("a").getX()).isCloseTo(0, within(1e-9));
        assertThat(pos.get("c").getX()).isCloseTo(0, within(1e-9));
    }

    @Test
    void siblingsShareALayerAndSpreadAcrossX() {
        Map<String, V3> pos = positions(graph(
                "root", SCP914Mode.UPGRADE, "left",
                "root", SCP914Mode.UPGRADE, "right"));

        assertThat(pos.get("left").getY()).isCloseTo(SPACING, within(1e-9));
        assertThat(pos.get("right").getY()).isCloseTo(SPACING, within(1e-9));
        assertThat(pos.get("left").getX()).isCloseTo(-SPACING / 2.0, within(1e-9));
        assertThat(pos.get("right").getX()).isCloseTo(SPACING / 2.0, within(1e-9));
    }

    @Test
    void sameModeCycleTerminatesInsteadOfLooping() {
        // ak <-> mtf-e11-sr: both arcs are UPGRADE. BFS must drop the back edge.
        Map<String, V3> pos = positions(graph(
                "ak", SCP914Mode.UPGRADE, "mtf-e11-sr",
                "mtf-e11-sr", SCP914Mode.UPGRADE, "ak"));

        assertThat(pos).hasSize(2);
        assertThat(pos.get("ak").getY()).isCloseTo(0, within(1e-9));
        assertThat(pos.get("mtf-e11-sr").getY()).isCloseTo(SPACING, within(1e-9));
    }

    @Test
    void pureCycleWithNoRootStillPlacesEveryNode() {
        // Neither node has in-degree zero inside its own component.
        Map<String, V3> pos = positions(graph(
                "a", SCP914Mode.UPGRADE, "b",
                "b", SCP914Mode.UPGRADE, "a"));

        assertThat(pos).hasSize(2);
    }

    @Test
    void aComponentWithNoRootPlacesEveryNodeWhateverTheSeedIs() {
        // a <-> b, a -> c -> d, d <-> e. One weakly-connected component, and no root
        // in it: a and b each have an in-edge from the other, and so do d and e, so
        // the root list comes out empty and the walk is seeded by hand instead.
        //
        // One arbitrary seed is not enough, because a seed only walks forwards. From
        // c, d or e the walk covers c, d and e and can never reach a or b — those
        // are reachable only *from* a, and a is reachable only from b. So the walk
        // has to be re-seeded from whatever it did not reach, repeatedly, until the
        // component is covered.
        //
        // Which node it is seeded from is deterministic rather than incidental, which
        // is what makes this a reproduction and not a coin flip: the adjacency map is
        // keyed in graph order, findConnectedComponents begins its depth-first walk at
        // the first key, and the component set is filled in discovery order, so
        // component.iterator().next() is always the node `first` put first. Seeding
        // from c, d or e therefore misses nodes, and seeding from a or b happens to
        // cover the component. The test runs all five so it cannot pass by luck of
        // which order a refactor happens to leave first.
        for (String first : new String[]{"a", "b", "c", "d", "e"}) {
            Map<String, V3> pos = positions(chainedMutualCycles(first));
            assertThat(pos.keySet())
                    .as("graph map led by '%s' seeds the walk there, and that walk "
                            + "cannot reach a and b forwards", first)
                    .containsExactlyInAnyOrder("a", "b", "c", "d", "e");
        }
    }

    @Test
    void aComponentNeedingSeveralSeedsStillStacksClearOfTheNext() {
        // The component-stacking arithmetic reads the deepest node of the component it
        // just laid out, so it has to survive a component that was laid out by more
        // than one seed walk — re-seeding puts extra nodes on layer 0, and if the
        // offset were computed from the first layer rather than the deepest, the
        // component below would be drawn on top of this one's chain.
        //
        // The counterexample is the first component precisely because it is the shape
        // that needs a second seed; a1/b1 is an ordinary chain below it.
        Map<String, Map<SCP914Mode, List<String>>> graph = new LinkedHashMap<>();
        graph.putAll(chainedMutualCycles("e"));
        graph.put("a1", Collections.singletonMap(SCP914Mode.UPGRADE, Arrays.asList("a2")));
        graph.put("a2", Collections.singletonMap(SCP914Mode.UPGRADE, Arrays.asList("a3")));
        graph.put("a3", Collections.singletonMap(SCP914Mode.UPGRADE, Collections.<String>emptyList()));

        Map<String, V3> pos = positions(graph);
        assertThat(pos.keySet())
                .containsExactlyInAnyOrder("a", "b", "c", "d", "e", "a1", "a2", "a3");

        // The deepest node of the first component, which is what the offset below has
        // to clear. The re-seeding puts extra nodes on layer 0, so this is not the
        // component's first row and the difference matters.
        double deepest = Double.NEGATIVE_INFINITY;
        for (String node : new String[]{"a", "b", "c", "d", "e"}) {
            deepest = Math.max(deepest, pos.get(node).getY());
        }

        // The next component starts a whole node below this one's deepest row, plus
        // the component gap. Computed from the deepest node and not the first, which
        // is what keeps the two components from overlapping however many seeds the
        // first one needed: an offset taken from layer 0 would put a1 at 136, inside
        // this component's chain.
        assertThat(pos.get("a1").getY())
                .isGreaterThanOrEqualTo(deepest + NODE_SIZE.getY());
        // And nothing in the second component shares a row with anything in the first.
        for (String below : new String[]{"a1", "a2", "a3"}) {
            for (String above : new String[]{"a", "b", "c", "d", "e"}) {
                assertThat(pos.get(below).getY() - pos.get(above).getY())
                        .as("%s must sit clear of %s", below, above)
                        .isGreaterThanOrEqualTo(NODE_SIZE.getY());
            }
        }

        // The second component is still an ordinary chain, so the offset did not
        // squash its own layers.
        assertThat(pos.get("a2").getY()).isCloseTo(pos.get("a1").getY() + SPACING, within(1e-9));
        assertThat(pos.get("a3").getY()).isCloseTo(pos.get("a1").getY() + 2 * SPACING, within(1e-9));
    }

    @Test
    void reSeededNodesLayOutInComponentDiscoveryOrder() {
        // Which node a re-seed walk starts from is a decision, so it is pinned rather
        // than left to whatever iteration order the implementation happens to use.
        // Led by 'e', the component's discovery order is e, d, c, a, b, the first walk
        // covers e and d, the first re-seed starts at c and covers nothing new, and
        // the second starts at a and covers b. So layer 0 is {e, c, a} and layer 1 is
        // {d, b}.
        //
        // Scanning the component for the first unplaced node, rather than an unordered
        // set, is what makes that reproducible: an unordered set would make the seed,
        // and therefore every Y here, depend on hash order.
        Map<String, V3> pos = positions(chainedMutualCycles("e"));

        for (String onLayerZero : new String[]{"e", "c", "a"}) {
            assertThat(pos.get(onLayerZero).getY())
                    .as("%s is a seed, so it sits on layer 0", onLayerZero)
                    .isCloseTo(0, within(1e-9));
        }
        for (String onLayerOne : new String[]{"d", "b"}) {
            assertThat(pos.get(onLayerOne).getY())
                    .as("%s is one hop below its seed", onLayerOne)
                    .isCloseTo(SPACING, within(1e-9));
        }
    }

    @Test
    void disconnectedComponentsStackVerticallyWithoutOverlapping() {
        Map<String, V3> pos = positions(graph(
                "a1", SCP914Mode.UPGRADE, "a2",
                "b1", SCP914Mode.UPGRADE, "b2"));

        assertThat(pos).hasSize(4);
        double a1Y = pos.get("a1").getY();
        double b1Y = pos.get("b1").getY();
        assertThat(b1Y).isGreaterThan(a1Y);
        // clear of the first component's deepest node
        assertThat(b1Y).isGreaterThanOrEqualTo(a1Y + SPACING + NODE_SIZE.getY());
    }

    @Test
    void theRealElevenNodeGunComponentPlacesEveryItem() {
        // The shipped GUN recipes, in config order.
        Map<String, V3> pos = positions(graph(
                "com-15", SCP914Mode.UPGRADE, "com-18",
                "com-18", SCP914Mode.DOWNGRADE, "com-15",
                "com-18", SCP914Mode.UPGRADE, "fsp-9",
                "fsp-9", SCP914Mode.DOWNGRADE, "com-18",
                "fsp-9", SCP914Mode.UPGRADE, "cross-vector",
                "cross-vector", SCP914Mode.DOWNGRADE, "fsp-9",
                "cross-vector", SCP914Mode.UPGRADE, "mtf-e11-sr",
                "cross-vector", SCP914Mode.UPGRADE, "ak",
                "mtf-e11-sr", SCP914Mode.DOWNGRADE, "cross-vector",
                "mtf-e11-sr", SCP914Mode.UPGRADE, "ak",
                "ak", SCP914Mode.DOWNGRADE, "cross-vector",
                "ak", SCP914Mode.UPGRADE, "mtf-e11-sr",
                "revolver", SCP914Mode.UPGRADE, "shotgun",
                "shotgun", SCP914Mode.DOWNGRADE, "revolver",
                "shotgun", SCP914Mode.UPGRADE, "logicer",
                "shotgun", SCP914Mode.UPGRADE, "fr-mg-0",
                "logicer", SCP914Mode.DOWNGRADE, "shotgun",
                "logicer", SCP914Mode.UPGRADE, "fr-mg-0",
                "fr-mg-0", SCP914Mode.DOWNGRADE, "shotgun",
                "fr-mg-0", SCP914Mode.UPGRADE, "logicer",
                "micro-hid", SCP914Mode.UPGRADE, "micro-hid",
                "micro-hid", SCP914Mode.DOWNGRADE, "micro-hid"));

        assertThat(pos).hasSize(11);
        assertThat(pos.keySet()).containsExactlyInAnyOrder(
                "com-15", "com-18", "fsp-9", "cross-vector", "mtf-e11-sr", "ak",
                "revolver", "shotgun", "logicer", "fr-mg-0", "micro-hid");

        // com-15(0) -> com-18(1) -> fsp-9(2) -> cross-vector(3) -> mtf-e11-sr and ak(4).
        // ak is reached from cross-vector first, so first-reach-wins pins it to 4
        // and the mtf-e11-sr -> ak arc does not push it to 5.
        assertThat(pos.get("com-15").getY()).isCloseTo(0, within(1e-9));
        assertThat(pos.get("mtf-e11-sr").getY()).isCloseTo(4 * SPACING, within(1e-9));
        assertThat(pos.get("ak").getY()).isCloseTo(4 * SPACING, within(1e-9));

        // micro-hid is isolated, so it forms its own component below the rest.
        assertThat(pos.get("micro-hid").getY())
                .isGreaterThan(pos.get("ak").getY());
    }

    @Test
    void positionsComeBackInBfsDiscoveryOrderNotHashOrder() {
        // Insertion order is the contract; a swap back to HashMap must fail here.
        Map<String, V3> pos = positions(graph(
                "zzz", SCP914Mode.UPGRADE, "mid",
                "aaa", SCP914Mode.UPGRADE, "mid",
                "mmm", SCP914Mode.UPGRADE, "leaf"));

        assertThat(pos.keySet()).containsExactly("zzz", "aaa", "mid", "mmm", "leaf");
    }

    @Test
    void everyModeInTheEnumReachesALayer() {
        // productsOf flattens every mode into one adjacency list, so a mode that
        // stopped being read would silently delete its recipes from the layout
        // without turning the other tests red: in the eleven-node fixture every
        // node already has an UPGRADE path, so its DOWNGRADE arcs are inert. This
        // walks values(), so a mode that stops being read -- or a new constant
        // that is never read -- turns it red.
        for (SCP914Mode mode : SCP914Mode.values()) {
            // a -> b in UPGRADE, then b -> c in `mode`. Nothing but `mode` connects
            // c to the graph, so c reaches layer 2 exactly when productsOf reads
            // that mode: productsOf(b) is [c], and first reach wins.
            Map<String, V3> pos = positions(graph(
                    "a", SCP914Mode.UPGRADE, "b",
                    "b", mode, "c"));

            assertThat(pos.get("c").getY())
                    .as("mode %s must reach a layer, or its recipes vanish from the layout", mode)
                    .isCloseTo(2 * SPACING, within(1e-9));
        }
    }

    @Test
    void returnedPositionsAreUnmodifiableOnBothTheEmptyAndPopulatedPath() {
        assertThatThrownBy(() -> positions(
                Collections.<String, Map<SCP914Mode, List<String>>>emptyMap())
                .put("x", new V3(0, 0)))
                .isInstanceOf(UnsupportedOperationException.class);

        assertThatThrownBy(() -> positions(
                graph("com-15", SCP914Mode.UPGRADE, "com-18"))
                .put("x", new V3(0, 0)))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
