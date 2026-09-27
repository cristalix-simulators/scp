package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ElbowRouterTest {

    // 0-255 components with a 0.0-1.0 alpha; all-int literals would bind to
    // Color(int,int,int,int), which divides all four by 255.
    private static final Color GREEN = new Color(0, 255, 0, 1.0);
    private static final Color RED = new Color(255, 0, 0, 1.0);
    private static final V3 SIZE = new V3(76, 76, 0);

    private static ElbowRouter.Lane lane(Color color, boolean start, boolean end) {
        return new ElbowRouter.Lane(color, start, end);
    }

    @Test
    void emptyLaneListProducesNoLinks() {
        assertThat(ElbowRouter.route(new V3(0, 0, 0), new V3(100, 100, 0), SIZE, null)).isEmpty();
        assertThat(ElbowRouter.route(new V3(0, 0, 0), new V3(100, 100, 0), SIZE,
                Collections.<ElbowRouter.Lane>emptyList())).isEmpty();
    }

    @Test
    void singleLaneHasNoOffsetAndThreePoints() {
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(100, 100, 0), SIZE,
                Collections.singletonList(lane(GREEN, false, true)));
        assertThat(links).hasSize(1);

        List<V3> points = links.get(0).getPoints();
        assertThat(points).hasSize(3);
        // exit the right edge, on the parent's own row
        assertThat(points.get(0).getX()).isCloseTo(38, within(1e-9));
        assertThat(points.get(0).getY()).isCloseTo(0, within(1e-9));
        // corner at the child's column, the parent's row
        assertThat(points.get(1).getX()).isCloseTo(100, within(1e-9));
        assertThat(points.get(1).getY()).isCloseTo(0, within(1e-9));
        // drop into the child's top edge
        assertThat(points.get(2).getX()).isCloseTo(100, within(1e-9));
        assertThat(points.get(2).getY()).isCloseTo(62, within(1e-9));
    }

    @Test
    void twoLanesSeparateByFourPixelsOnBothLegs() {
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(100, 100, 0), SIZE,
                Arrays.asList(lane(GREEN, false, true), lane(RED, true, false)));
        assertThat(links).hasSize(2);

        // first lane offsets by (0 - 0.5) * 8 = -4
        assertThat(links.get(0).getPoints().get(1).getX()).isCloseTo(96, within(1e-9));
        assertThat(links.get(0).getPoints().get(1).getY()).isCloseTo(-4, within(1e-9));
        // second lane offsets by (1 - 0.5) * 8 = +4
        assertThat(links.get(1).getPoints().get(1).getX()).isCloseTo(104, within(1e-9));
        assertThat(links.get(1).getPoints().get(1).getY()).isCloseTo(4, within(1e-9));
    }

    @Test
    void twoLanesShareTheExitColumnButDifferOnTheRow() {
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(100, 100, 0), SIZE,
                Arrays.asList(lane(GREEN, false, true), lane(RED, true, false)));
        // both exit the same edge, 4px apart vertically
        assertThat(links.get(0).getPoints().get(0).getX()).isEqualTo(links.get(1).getPoints().get(0).getX());
        assertThat(links.get(0).getPoints().get(0).getY()).isCloseTo(-4, within(1e-9));
        assertThat(links.get(1).getPoints().get(0).getY()).isCloseTo(4, within(1e-9));
    }

    @Test
    void routesLeftwardWhenTheChildIsToTheLeft() {
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(-100, 100, 0), SIZE,
                Collections.singletonList(lane(GREEN, false, true)));
        List<V3> points = links.get(0).getPoints();
        assertThat(points.get(0).getX()).isCloseTo(-38, within(1e-9));
        assertThat(points.get(1).getX()).isCloseTo(-100, within(1e-9));
        assertThat(points.get(2).getX()).isCloseTo(-100, within(1e-9));
    }

    @Test
    void collinearPairCollapsesToAVerticalSegment() {
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(0, 100, 0), SIZE,
                Collections.singletonList(lane(GREEN, false, true)));
        List<V3> points = links.get(0).getPoints();
        assertThat(points).hasSize(2);
        assertThat(points.get(0).getY()).isCloseTo(38, within(1e-9));
        assertThat(points.get(1).getY()).isCloseTo(62, within(1e-9));
    }

    @Test
    void collinearPairStillSeparatesTwoLanes() {
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(0, 100, 0), SIZE,
                Arrays.asList(lane(GREEN, false, true), lane(RED, true, false)));
        assertThat(links).hasSize(2);
        assertThat(links.get(0).getPoints().get(0).getX()).isCloseTo(-4, within(1e-9));
        assertThat(links.get(1).getPoints().get(0).getX()).isCloseTo(4, within(1e-9));
    }

    @Test
    void flagsAndColoursAreCarriedThroughPerLane() {
        // Opposite flags on the two lanes, so a swap, a negation or a hardcode in
        // the GraphLink construction is visible. Asserting (true, true) alone
        // would survive all three.
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(100, 100, 0), SIZE,
                Arrays.asList(lane(GREEN, false, true), lane(RED, true, false)));
        assertThat(links.get(0).isArrowAtStart()).isFalse();
        assertThat(links.get(0).isArrowAtEnd()).isTrue();
        assertThat(links.get(1).isArrowAtStart()).isTrue();
        assertThat(links.get(1).isArrowAtEnd()).isFalse();
        // Each colour must stay on the lane that declared it, not merely be
        // present somewhere in the list.
        assertThat(links.get(0).getColor()).isSameAs(GREEN);
        assertThat(links.get(1).getColor()).isSameAs(RED);
    }
}
