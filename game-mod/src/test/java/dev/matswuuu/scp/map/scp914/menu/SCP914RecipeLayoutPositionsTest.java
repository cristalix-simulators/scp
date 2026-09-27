package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import gg.cristalix.enginex.math.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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
