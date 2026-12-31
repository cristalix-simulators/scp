package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.element.graph.ElbowRouter;
import dev.matswuuu.scp.element.graph.GraphLink;
import dev.matswuuu.scp.map.scp914.SCP914Mode;
import gg.cristalix.enginex.math.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Covers the link direction {@code SCP914RecipeMenu.buildLinks} derives for a node
 * pair.
 *
 * <p>That method is the whole composition — group the lanes by pair, decide the
 * source, map the arrow flags onto the link's ends, route — and it is pure, so the
 * tests drive the shipped one rather than a copy. Only {@code createLinks} still
 * needs an element tree, and all it adds is reading the node centres, which the
 * layout already hands over.
 *
 * <p>Every case goes through the real {@link SCP914RecipeLayout#computeLanes} and
 * {@link SCP914RecipeLayout#computePositions} and the real {@link ElbowRouter#route}.
 * Positions are never hand-fed, so the Ys a pair is compared on are the layout's own.
 */
class SCP914RecipeMenuLinkDirectionTest {

    private static final V3 NODE_SIZE = new V3(76, 76, 0);
    private static final double SPACING = 140;
    private static final double HALF_NODE = 38;

    private static Map<String, Map<SCP914Mode, List<String>>> graph(Object... pairs) {
        Map<String, Map<SCP914Mode, List<String>>> graph = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 3) {
            graph.computeIfAbsent((String) pairs[i], k -> new LinkedHashMap<>())
                    .computeIfAbsent((SCP914Mode) pairs[i + 1], k -> new ArrayList<>())
                    .add((String) pairs[i + 2]);
        }
        return graph;
    }

    private static List<SCP914RecipeLayout.Lane> lanesOf(
            Map<String, Map<SCP914Mode, List<String>>> graph, String a, String b) {
        List<SCP914RecipeLayout.Lane> lanes = new ArrayList<>();
        for (SCP914RecipeLayout.Lane lane : SCP914RecipeLayout.computeLanes(graph)) {
            if (lane.getA().equals(a) && lane.getB().equals(b)) {
                lanes.add(lane);
            }
        }
        return lanes;
    }

    /** The shipped composition, for one pair or for every pair in a graph. */
    private static List<GraphLink> buildLinks(Map<String, V3> positions,
                                              List<SCP914RecipeLayout.Lane> lanes) {
        return SCP914RecipeMenu.buildLinks(positions, lanes, NODE_SIZE);
    }

    @Test
    void sourceIsBFollowsLayerOrderNotTheAlphabet() {
        // B is the earlier layer, so B is the source and the pair is swapped. This
        // is the case the alphabetical source got backwards.
        assertThat(SCP914RecipeMenu.sourceIsB(280, 140)).isTrue();
        // A is the earlier layer, so the pair keeps the name order.
        assertThat(SCP914RecipeMenu.sourceIsB(140, 280)).isFalse();
        // A same-row pair has equal Ys and keeps the name order, which is what
        // leaves that shape's shared geometry as it was. The comparison is a strict
        // <, so a tie never swaps.
        assertThat(SCP914RecipeMenu.sourceIsB(140, 140)).isFalse();
    }

    @Test
    void linkArrowFlagsSwapBothEndsWhenTheSourceIsB() {
        // A is the source: the link starts at A and ends at B, so the names pair up.
        assertThat(SCP914RecipeMenu.linkArrowFlags(false, true, false)).containsExactly(true, false);
        assertThat(SCP914RecipeMenu.linkArrowFlags(false, false, true)).containsExactly(false, true);
        // B is the source: the link starts at B and ends at A, so B's flag is the
        // start flag and A's the end flag. The two one-directional cases below are
        // what pin this as a swap rather than a reordering that happens to look
        // right — an arrow aimed at A has to end up on the link's end.
        assertThat(SCP914RecipeMenu.linkArrowFlags(true, true, false)).containsExactly(false, true);
        assertThat(SCP914RecipeMenu.linkArrowFlags(true, false, true)).containsExactly(true, false);
        // Both ends arrowed, which is what a pair transforming both ways in one mode
        // gives and the case a wrongly negated mapping would also break.
        assertThat(SCP914RecipeMenu.linkArrowFlags(true, true, true)).containsExactly(true, true);
        assertThat(SCP914RecipeMenu.linkArrowFlags(false, true, true)).containsExactly(true, true);
    }

    @Test
    void deeperAlphabeticalEndpointRoutesFromTheEarlierLayerWithItsArrow() {
        // The pair that was broken. '556x45mm' sorts before 'bp9mm', so A is the
        // alphabetically first endpoint, and it sits a layer *deeper* than B. A
        // two-node middle layer keeps the pair off the same column, so the route is
        // the elbow rather than the degenerate vertical segment.
        Map<String, Map<SCP914Mode, List<String>>> graph = graph(
                "staple", SCP914Mode.UPGRADE, "bp9mm",
                "staple", SCP914Mode.UPGRADE, "45x17mm",
                "bp9mm", SCP914Mode.UPGRADE, "556x45mm");
        Map<String, V3> positions =
                SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph, "556x45mm", "bp9mm");

        // The premise, pinned first so the test fails loudly rather than silently
        // asserting something else if the layout ever moves these nodes.
        assertThat(lanes).hasSize(1);
        assertThat(lanes.get(0).getA()).isEqualTo("556x45mm");
        assertThat(positions.get("556x45mm").getY()).isGreaterThan(positions.get("bp9mm").getY());
        assertThat(lanes.get(0).isArrowToA()).isTrue();
        assertThat(lanes.get(0).isArrowToB()).isFalse();

        List<GraphLink> links = buildLinks(positions, lanes);
        assertThat(links).hasSize(1);
        GraphLink link = links.get(0);
        assertThat(link.getPoints()).hasSize(3);

        // The source is the smaller-Y node, not the alphabetically first one. The
        // elbow leaves bp9mm, at (-70, 140), through its right edge on its own row.
        // Routing from A instead would exit at (-38, 280) — A's left edge on A's row
        // — and climb from there, so this one point carries the whole direction.
        assertThat(link.getPoints().get(0).getX())
                .isCloseTo(-70 + HALF_NODE, within(1e-9));
        assertThat(link.getPoints().get(0).getY()).isCloseTo(140, within(1e-9));

        // The drop descends: the corner leaves the source's row and the last point
        // lands on 556x45mm's top edge at its column. Y grows downward, so a last
        // point below the corner is a leg that goes down.
        assertThat(link.getPoints().get(1).getX())
                .isCloseTo(link.getPoints().get(2).getX(), within(1e-9));
        assertThat(link.getPoints().get(1).getY())
                .isLessThan(link.getPoints().get(2).getY());
        assertThat(link.getPoints().get(2).getX()).isCloseTo(0, within(1e-9));
        assertThat(link.getPoints().get(2).getY()).isCloseTo(280 - HALF_NODE, within(1e-9));

        // The arc points at 556x45mm, which is now the far end of the link, so the
        // single arrowhead is on the end. Keeping the flag names paired up instead
        // would put it on the start, facing back at bp9mm, which has no arc into it:
        // right geometry, wrong arrows, and nothing else in the render to show it.
        assertThat(link.isArrowAtStart()).isFalse();
        assertThat(link.isArrowAtEnd()).isTrue();
    }

    @Test
    void oneWayPairWithTheDeeperNodeSortingSecondKeepsTheUnswappedRoute() {
        // The ordinary case: the alphabetically first endpoint is also the earlier
        // layer, so nothing is swapped and this pins the path that was already right.
        Map<String, Map<SCP914Mode, List<String>>> graph = graph(
                "staple", SCP914Mode.UPGRADE, "556x45mm",
                "556x45mm", SCP914Mode.UPGRADE, "9x19mm",
                "556x45mm", SCP914Mode.UPGRADE, "45x17mm");
        Map<String, V3> positions =
                SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph, "556x45mm", "9x19mm");

        assertThat(lanes).hasSize(1);
        assertThat(lanes.get(0).getA()).isEqualTo("556x45mm");
        assertThat(positions.get("556x45mm").getY()).isLessThan(positions.get("9x19mm").getY());
        assertThat(lanes.get(0).isArrowToA()).isFalse();
        assertThat(lanes.get(0).isArrowToB()).isTrue();

        List<GraphLink> links = buildLinks(positions, lanes);
        assertThat(links).hasSize(1);
        GraphLink link = links.get(0);
        assertThat(link.getPoints()).hasSize(3);

        // The elbow leaves 556x45mm, at (0, 140), through the edge facing 9x19mm,
        // which is to its left.
        assertThat(link.getPoints().get(0).getX())
                .isCloseTo(0 - HALF_NODE, within(1e-9));
        assertThat(link.getPoints().get(0).getY()).isCloseTo(140, within(1e-9));
        assertThat(link.getPoints().get(1).getY())
                .isLessThan(link.getPoints().get(2).getY());
        assertThat(link.getPoints().get(2).getX()).isCloseTo(-70, within(1e-9));
        assertThat(link.getPoints().get(2).getY()).isCloseTo(280 - HALF_NODE, within(1e-9));

        // The arc points at 9x19mm, the far end, so the arrowhead is on the end.
        assertThat(link.isArrowAtStart()).isFalse();
        assertThat(link.isArrowAtEnd()).isTrue();
    }

    @Test
    void twoLanesAgreeOnTheSourceAndStayOnePitchApart() {
        // One pair, both modes, so two lanes. The alphabetically first endpoint is
        // the earlier layer here, which is the direction where a flag bug would show
        // up as the two lanes leaving by opposite edges.
        //
        // This also covers the grouping, which used to be the test's own doing
        // rather than the shipped code's: buildLinks now receives the two lanes as
        // one flat list and has to put them in a single routing call itself. If it
        // routed them separately, each call would see a lane count of one, so each
        // would take a zero offset and the two links would land on the same column.
        Map<String, Map<SCP914Mode, List<String>>> graph = graph(
                "staple", SCP914Mode.UPGRADE, "556x45mm",
                "556x45mm", SCP914Mode.UPGRADE, "9x19mm",
                "556x45mm", SCP914Mode.UPGRADE, "45x17mm",
                "556x45mm", SCP914Mode.DOWNGRADE, "9x19mm");
        Map<String, V3> positions =
                SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph, "556x45mm", "9x19mm");
        assertThat(lanes).hasSize(2);

        List<GraphLink> links = buildLinks(positions, lanes);
        assertThat(links).hasSize(2);
        V3 firstExit = links.get(0).getPoints().get(0);
        V3 secondExit = links.get(1).getPoints().get(0);

        // Both lanes leave through the same edge of the same node. Deciding the
        // source per lane would put one of them on the other side, and the pair
        // would stop being parallel.
        assertThat(firstExit.getX()).isEqualTo(secondExit.getX());
        assertThat(firstExit.getX()).isCloseTo(0 - HALF_NODE, within(1e-9));

        // Both drops land on 9x19mm's column, one either side of it, a full
        // LANE_PITCH apart, so the remapping did not collapse them onto one line.
        double firstDrop = links.get(0).getPoints().get(2).getX();
        double secondDrop = links.get(1).getPoints().get(2).getX();
        assertThat(firstDrop).isLessThan(-70);
        assertThat(secondDrop).isGreaterThan(-70);
        assertThat(secondDrop - firstDrop).isCloseTo(ElbowRouter.LANE_PITCH, within(1e-9));

        for (int i = 0; i < 2; i++) {
            List<V3> points = links.get(i).getPoints();
            assertThat(points.get(1).getY()).isLessThan(points.get(2).getY());
            assertThat(points.get(2).getY()).isCloseTo(280 - HALF_NODE, within(1e-9));
            // One arc per mode here, so each lane is arrowed at the far end only.
            assertThat(links.get(i).isArrowAtStart()).isFalse();
            assertThat(links.get(i).isArrowAtEnd()).isTrue();
        }
    }

    @Test
    void sameRowPairKeepsTheAlphabeticalSourceAndItsLeg() {
        // A same-row pair needs an arc inside one layer, so the target has to be
        // reachable twice: first reach wins and pins it beside its peer.
        Map<String, Map<SCP914Mode, List<String>>> graph = graph(
                "staple", SCP914Mode.UPGRADE, "9x19mm",
                "staple", SCP914Mode.UPGRADE, "556x45mm",
                "9x19mm", SCP914Mode.UPGRADE, "556x45mm");
        Map<String, V3> positions =
                SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph, "556x45mm", "9x19mm");

        assertThat(lanes).hasSize(1);
        assertThat(positions.get("556x45mm").getY())
                .isEqualTo(positions.get("9x19mm").getY());

        List<GraphLink> links = buildLinks(positions, lanes);
        assertThat(links).hasSize(1);
        GraphLink link = links.get(0);

        // The tie keeps A, the alphabetically first endpoint, as the source, and the
        // leg is the one horizontal run between the two facing edges: 556x45mm at
        // (70, 140) to 9x19mm at (-70, 140). Both numbers are what this produced
        // before the source was chosen by layer, so the tie is pinned as unchanged.
        assertThat(link.getPoints()).hasSize(2);
        assertThat(link.getPoints().get(0).getX())
                .isCloseTo(70 - HALF_NODE, within(1e-9));
        assertThat(link.getPoints().get(1).getX())
                .isCloseTo(-70 + HALF_NODE, within(1e-9));
        assertThat(link.getPoints().get(0).getY()).isCloseTo(140, within(1e-9));
        assertThat(link.getPoints().get(1).getY()).isCloseTo(140, within(1e-9));

        // The arc points at A, and A is the link's first point, so its flag is the
        // start's — the unswapped mapping.
        assertThat(link.isArrowAtStart()).isTrue();
        assertThat(link.isArrowAtEnd()).isFalse();
    }

    @Test
    void fourArcPairArrowheadsBothEndsOfBothLanes() {
        // The design's four-arc case: the pair transforms both ways in both modes, so
        // two lanes with an arrowhead at each end. It is also a swapped pair, since
        // '556x45mm' sorts first and sits a layer deeper than '9x19mm'.
        Map<String, Map<SCP914Mode, List<String>>> graph = graph(
                "staple", SCP914Mode.UPGRADE, "9x19mm",
                "staple", SCP914Mode.UPGRADE, "45x17mm",
                "9x19mm", SCP914Mode.UPGRADE, "556x45mm",
                "9x19mm", SCP914Mode.DOWNGRADE, "556x45mm",
                "556x45mm", SCP914Mode.UPGRADE, "9x19mm",
                "556x45mm", SCP914Mode.DOWNGRADE, "9x19mm");
        Map<String, V3> positions =
                SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph, "556x45mm", "9x19mm");

        assertThat(lanes).hasSize(2);
        assertThat(positions.get("556x45mm").getY()).isGreaterThan(positions.get("9x19mm").getY());
        for (SCP914RecipeLayout.Lane lane : lanes) {
            assertThat(lane.isArrowToA()).isTrue();
            assertThat(lane.isArrowToB()).isTrue();
        }

        List<GraphLink> links = buildLinks(positions, lanes);
        assertThat(links).hasSize(2);
        for (GraphLink link : links) {
            // Four arcs across the two lanes, so every lane is arrowed at both
            // ends, and the ends are the two nodes rather than both faces of one.
            assertThat(link.isArrowAtStart()).isTrue();
            assertThat(link.isArrowAtEnd()).isTrue();

            List<V3> points = link.getPoints();
            assertThat(points).hasSize(3);
            // The elbow leaves 9x19mm, the earlier-layer node, through the edge
            // facing 556x45mm. The exit row is the source's own row moved by this
            // lane's offset, so it is checked across the pair below rather than
            // against one exact Y.
            assertThat(points.get(0).getX()).isCloseTo(-70 + HALF_NODE, within(1e-9));
            assertThat(points.get(1).getY()).isLessThan(points.get(2).getY());
            assertThat(points.get(2).getY()).isCloseTo(280 - HALF_NODE, within(1e-9));
        }
        // Both lanes came off the same edge, so they agree on the source, and their
        // exit rows straddle 9x19mm's row, so they leave it spread rather than
        // stacked on one line.
        assertThat(links.get(0).getPoints().get(0).getX())
                .isEqualTo(links.get(1).getPoints().get(0).getX());
        double firstExitY = links.get(0).getPoints().get(0).getY();
        double secondExitY = links.get(1).getPoints().get(0).getY();
        assertThat(Math.min(firstExitY, secondExitY)).isLessThan(140);
        assertThat(Math.max(firstExitY, secondExitY)).isGreaterThan(140);
        // And their drops straddle 556x45mm's column, so they stay spread.
        assertThat(links.get(0).getPoints().get(2).getX()).isLessThan(0);
        assertThat(links.get(1).getPoints().get(2).getX()).isGreaterThan(0);
    }

    @Test
    void groupsLanesByPairSoOnlyTheSharedPairIsSpread() {
        // Three pairs, one of them two-mode, from one flat lane list — the shape
        // buildLinks actually receives. Grouping on anything coarser than the pair
        // (the shared endpoint here, or the mode) would fold the other pairs in, and
        // then this pair's two lanes would be a subset of one longer lane list whose
        // offsets are spread over three slots instead of two.
        Map<String, Map<SCP914Mode, List<String>>> graph = graph(
                "staple", SCP914Mode.UPGRADE, "556x45mm",
                "556x45mm", SCP914Mode.UPGRADE, "9x19mm",
                "556x45mm", SCP914Mode.UPGRADE, "45x17mm",
                "556x45mm", SCP914Mode.DOWNGRADE, "9x19mm");
        Map<String, V3> positions =
                SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
        // The whole lane list, unfiltered, so the grouping is the code's job.
        List<SCP914RecipeLayout.Lane> lanes = SCP914RecipeLayout.computeLanes(graph);
        assertThat(lanes).hasSize(4);

        List<GraphLink> links = buildLinks(positions, lanes);
        // One link per lane: 1 for {45x17mm, 556x45mm}, 2 for {556x45mm, 9x19mm},
        // 1 for {556x45mm, staple}. A group keyed wrongly would not add or drop
        // links, so the count alone does not catch it — the pitch below does.
        assertThat(links).hasSize(4);

        // The two links of the shared pair are the ones leaving 556x45mm's left
        // edge, so they are found by that rather than by an index into the list.
        // The exit X is exact — it is 0 plus -1 times half of 76, with no offset on
        // that axis for an elbow — so this compares without a tolerance.
        List<GraphLink> shared = new ArrayList<>();
        for (GraphLink link : links) {
            if (link.getPoints().size() == 3
                    && link.getPoints().get(0).getX() == 0 - HALF_NODE) {
                shared.add(link);
            }
        }
        assertThat(shared).hasSize(2);

        // Same source, so both leave the same edge on rows either side of 556x45mm's
        // own row, and both drop into 9x19mm's column one LANE_PITCH apart.
        //
        // Folding the other pairs in is caught by the straddle rather than by the
        // pitch: a merged three-lane list would draw its offsets from {-8, 0, +8}
        // instead of {-4, +4}, so this pair's two drops would still be 8 apart in
        // some seatings but would sit 4px off 9x19mm's column in all of them.
        assertThat(shared.get(0).getPoints().get(0).getX())
                .isEqualTo(shared.get(1).getPoints().get(0).getX());
        assertThat(shared.get(0).getPoints().get(0).getY())
                .isCloseTo(140 - ElbowRouter.LANE_PITCH / 2.0, within(1e-9));
        assertThat(shared.get(1).getPoints().get(0).getY())
                .isCloseTo(140 + ElbowRouter.LANE_PITCH / 2.0, within(1e-9));

        double firstDrop = shared.get(0).getPoints().get(2).getX();
        double secondDrop = shared.get(1).getPoints().get(2).getX();
        assertThat(secondDrop - firstDrop).isCloseTo(ElbowRouter.LANE_PITCH, within(1e-9));
        assertThat((firstDrop + secondDrop) / 2.0).isCloseTo(-70, within(1e-9));

        // Both arcs of this pair run the same way — one UPGRADE, one DOWNGRADE, each
        // 556x45mm -> 9x19mm — so both lanes are arrowed at the far end only, and the
        // two arrowheads land on 9x19mm. That is the one-direction-both-modes row of
        // the link model, which the shipped config does not contain.
        //
        // It is the case a mapping done once per *group* rather than per lane would
        // get wrong in a way a per-lane mapping cannot: a group-level map would have
        // to invent the flag for the second mode, and the two lanes would come out
        // with opposite flags, drawing one arc backwards.
        for (GraphLink link : shared) {
            assertThat(link.isArrowAtStart()).isFalse();
            assertThat(link.isArrowAtEnd()).isTrue();
        }

        // And the two single-lane pairs kept their own shapes rather than borrowing
        // the shared pair's: the same-column pair collapses to a vertical segment,
        // the other is a three-point elbow.
        int verticals = 0;
        int elbows = 0;
        for (GraphLink link : links) {
            if (link.getPoints().size() == 2) {
                verticals++;
            } else if (link.getPoints().size() == 3) {
                elbows++;
            }
        }
        assertThat(verticals).isEqualTo(1);
        assertThat(elbows).isEqualTo(3);
    }

    @Test
    void aLaneWhoseEndpointHasNoNodeIsDroppedAndTheRestSurvive() {
        // The null filter: a lane needs a centre for both of its endpoints, and a
        // pair missing one has nothing to attach to. This is the one branch the
        // pre-extraction composition could not reach, because the test built the
        // centres itself from the lanes it was given.
        //
        // {556x45mm, staple} and {45x17mm, 556x45mm} both name a node this map
        // leaves out, so both must vanish without taking the third pair with them.
        Map<String, Map<SCP914Mode, List<String>>> graph = graph(
                "staple", SCP914Mode.UPGRADE, "556x45mm",
                "556x45mm", SCP914Mode.UPGRADE, "9x19mm",
                "556x45mm", SCP914Mode.UPGRADE, "45x17mm");
        Map<String, V3> positions =
                SCP914RecipeLayout.computePositions(graph, NODE_SIZE, SPACING, SPACING);
        List<SCP914RecipeLayout.Lane> lanes = SCP914RecipeLayout.computeLanes(graph);
        assertThat(lanes).hasSize(3);

        Map<String, V3> centers = new LinkedHashMap<>();
        centers.put("556x45mm", positions.get("556x45mm"));
        centers.put("9x19mm", positions.get("9x19mm"));

        List<GraphLink> links = buildLinks(centers, lanes);
        // Two lanes dropped, one routed — so the filter skips a pair rather than
        // bailing out of the whole list.
        assertThat(links).hasSize(1);

        // The survivor is the only complete pair, still routed from the earlier
        // layer through 556x45mm's left edge into 9x19mm's top, with the single
        // arc's arrowhead on the far end.
        GraphLink link = links.get(0);
        assertThat(link.getPoints()).hasSize(3);
        assertThat(link.getPoints().get(0).getX()).isCloseTo(0 - HALF_NODE, within(1e-9));
        assertThat(link.getPoints().get(0).getY()).isCloseTo(140, within(1e-9));
        assertThat(link.getPoints().get(2).getX()).isCloseTo(-70, within(1e-9));
        assertThat(link.getPoints().get(2).getY()).isCloseTo(280 - HALF_NODE, within(1e-9));
        assertThat(link.isArrowAtStart()).isFalse();
        assertThat(link.isArrowAtEnd()).isTrue();
    }
}
