package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class GraphLinkRendererGeometryTest {

    // Opaque red via Color(int, int, int, double): 0-255 components with a
    // 0.0-1.0 alpha. The four-int overload would read these as 0-255 alpha and
    // yield a nearly transparent, near-black colour.
    private static final Color RED = new Color(255, 0, 0, 1.0);

    @Test
    void graphLinkRejectsDegeneratePolylines() {
        assertThatThrownBy(() -> new GraphLink(null, RED, false, true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GraphLink(Arrays.asList(new V3(0, 0, 0)), RED, false, true))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void graphLinkExposesPointsUnmodifiable() {
        GraphLink link = new GraphLink(
                Arrays.asList(new V3(0, 0, 0), new V3(10, 0, 0)), RED, true, false);
        assertThat(link.getColor()).isSameAs(RED);
        assertThat(link.isArrowAtStart()).isTrue();
        assertThat(link.isArrowAtEnd()).isFalse();
        assertThatThrownBy(() -> link.getPoints().add(new V3(1, 1, 1)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void segmentCountFloorsLengthOverSegmentSize() {
        assertThat(GraphLinkRenderer.segmentCount(20, 4)).isEqualTo(5);
        assertThat(GraphLinkRenderer.segmentCount(19, 4)).isEqualTo(4);
        assertThat(GraphLinkRenderer.segmentCount(0, 4)).isEqualTo(0);
        assertThat(GraphLinkRenderer.segmentCount(20, 0)).isEqualTo(20);
    }

    @Test
    void vertexRgbaMultipliesAlpha() {
        int[] rgba = GraphLinkRenderer.vertexRgba(RED, 0.5);
        assertThat(rgba).hasSize(4);
        assertThat(rgba[0]).isEqualTo(255);
        assertThat(rgba[3]).isEqualTo(127);
    }

    @Test
    void arrowTrianglePointsBackAlongItsDirection() {
        // Direction straight down (+Y), tip at the origin.
        double[] tri = GraphLinkRenderer.arrowTriangle(0, 0, 0, 1, 9, 5);
        assertThat(tri).hasSize(6);
        assertThat(tri[0]).isCloseTo(0, within(1e-9));
        assertThat(tri[1]).isCloseTo(0, within(1e-9));
        // base sits 9px back up the Y axis
        assertThat(tri[3]).isCloseTo(-9, within(1e-9));
        assertThat(tri[5]).isCloseTo(-9, within(1e-9));
        // base is 5px either side of the axis (perpendicular of (0,1) is (-1,0))
        assertThat(tri[2]).isCloseTo(-5, within(1e-9));
        assertThat(tri[4]).isCloseTo(5, within(1e-9));
    }

    @Test
    void arrowTrianglePointsBackAlongALeftwardDirection() {
        // Direction is a unit vector; endDirection is what guarantees that.
        double[] tri = GraphLinkRenderer.arrowTriangle(0, 0, -1, 0, 10, 4);
        // base is 10px to the right of the tip
        assertThat(tri[2]).isCloseTo(10, within(1e-9));
        // perpendicular of (-1,0) is (0,-1)
        assertThat(tri[3]).isCloseTo(-4, within(1e-9));
        assertThat(tri[5]).isCloseTo(4, within(1e-9));
    }

    @Test
    void endDirectionAtEndOfVerticalPolylinePointsDown() {
        double[] dir = GraphLinkRenderer.endDirection(
                Arrays.asList(new V3(0, 0, 0), new V3(0, 20, 0)), false);
        assertThat(dir[0]).isCloseTo(0, within(1e-9));
        assertThat(dir[1]).isCloseTo(1, within(1e-9));
    }

    @Test
    void endDirectionAtStartPointsBackwardsIntoThePolyline() {
        // Elbow: exits right, corner, drops down. At the start the arrow must
        // point left, back along the horizontal run.
        double[] dir = GraphLinkRenderer.endDirection(Arrays.asList(
                new V3(10, 0, 0), new V3(50, 0, 0), new V3(50, 40, 0)), true);
        assertThat(dir[0]).isCloseTo(-1, within(1e-9));
        assertThat(dir[1]).isCloseTo(0, within(1e-9));
    }

    @Test
    void endDirectionOfDegenerateSegmentIsZero() {
        double[] dir = GraphLinkRenderer.endDirection(
                Arrays.asList(new V3(5, 5, 0), new V3(5, 5, 0)), false);
        assertThat(dir[0]).isEqualTo(0);
        assertThat(dir[1]).isEqualTo(0);
    }

    @Test
    void graphLinkRejectsNullColor() {
        assertThatThrownBy(() -> new GraphLink(
                Arrays.asList(new V3(0, 0, 0), new V3(10, 0, 0)), null, false, true))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("color");
    }

    @Test
    void legSquaresReachBothEndpointsWithoutGaps() {
        double[][] centers = GraphLinkRenderer.squareCenters(0, 0, 40, 0);
        assertThat(centers).isNotEmpty();
        double half = GraphLinkRenderer.SEGMENT_BASE / 2.0;
        // The run is inset by half a square, so the first square starts at the
        // first point and the last one finishes on the last.
        assertThat(centers[0][0] - half).isCloseTo(0, within(1e-9));
        assertThat(centers[centers.length - 1][0] + half).isCloseTo(40, within(1e-9));
        // Consecutive squares are never more than a segment apart, or the leg
        // would be drawn as a dotted line.
        for (int i = 1; i < centers.length; i++) {
            assertThat(centers[i][0] - centers[i - 1][0])
                    .as("spacing between square %d and %d", i - 1, i)
                    .isLessThanOrEqualTo(GraphLinkRenderer.SEGMENT_BASE + 1e-9);
        }
    }

    @Test
    void legShorterThanOneSegmentStillGetsASquare() {
        // A one-unit leg is shorter than a single segment; it must not be dropped.
        double[][] centers = GraphLinkRenderer.squareCenters(0, 0, 1, 0);
        assertThat(centers).hasNumberOfRows(1);
        double half = GraphLinkRenderer.SEGMENT_BASE / 2.0;
        assertThat(centers[0][0] - half).isLessThanOrEqualTo(0.0);
        assertThat(centers[0][0] + half).isGreaterThanOrEqualTo(1.0);
    }

    @Test
    void legOfExactlyOneSegmentGetsASingleSquare() {
        double[][] centers = GraphLinkRenderer.squareCenters(0, 0, GraphLinkRenderer.SEGMENT_BASE, 0);
        assertThat(centers).hasNumberOfRows(1);
        double half = GraphLinkRenderer.SEGMENT_BASE / 2.0;
        assertThat(centers[0][0]).isCloseTo(half, within(1e-9));
    }

    @Test
    void zeroLengthLegGetsNoSquares() {
        assertThat(GraphLinkRenderer.squareCenters(5, 5, 5, 5)).isEmpty();
    }

    @Test
    void elbowLegsAndItsJointTileTheCornerWithNoGap() {
        List<V3> elbow = Arrays.asList(new V3(10, 0, 0), new V3(50, 0, 0), new V3(50, 40, 0));
        List<double[]> squares = bodySquares(elbow);
        // Everything the link should paint around the corner: the horizontal run
        // carried on through the joint's square, and the vertical run carried back
        // through it. The legs stop at the joint and the joint's own square fills
        // in around them; without one of the two a hole is left.
        double half = GraphLinkRenderer.SEGMENT_BASE / 2.0;
        for (double x = 10; x <= 50.0 + half; x += 0.25) {
            for (double y = -half; y <= half; y += 0.25) {
                assertThat(covered(squares, x, y)).as("horizontal run at (%s, %s)", x, y).isTrue();
            }
        }
        for (double y = -half; y <= 40; y += 0.25) {
            for (double x = 50.0 - half; x <= 50.0 + half; x += 0.25) {
                assertThat(covered(squares, x, y)).as("vertical run at (%s, %s)", x, y).isTrue();
            }
        }
    }

    @Test
    void legsAloneLeaveTheJointCornerUncovered() {
        // Guards the test above: the joint's own square is load bearing. If the
        // legs ever grew to cover this corner themselves, the joint square would
        // be a redundant stamp blending its alpha twice.
        List<V3> elbow = Arrays.asList(new V3(10, 0, 0), new V3(50, 0, 0), new V3(50, 40, 0));
        List<double[]> squares = new ArrayList<>();
        for (int i = 0; i + 1 < elbow.size(); i++) {
            V3 from = elbow.get(i);
            V3 to = elbow.get(i + 1);
            squares.addAll(Arrays.asList(
                    GraphLinkRenderer.squareCenters(from.getX(), from.getY(), to.getX(), to.getY())));
        }
        // Past the end of the horizontal run and below the start of the vertical
        // one, so neither leg reaches it.
        assertThat(covered(squares, 51.0, -1.0)).isFalse();
    }

    @Test
    void twoPointPolylineHasNoJointsToStamp() {
        assertThat(GraphLinkRenderer.interiorVertices(
                Arrays.asList(new V3(0, 0, 0), new V3(10, 0, 0)))).isEmpty();
    }

    @Test
    void everyJointIsListedExactlyOnce() {
        List<double[]> joints = GraphLinkRenderer.interiorVertices(Arrays.asList(
                new V3(0, 0, 0), new V3(10, 0, 0), new V3(10, 10, 0), new V3(10, 20, 0)));
        assertThat(joints).hasSize(2);
        assertThat(joints.get(0)[0]).isEqualTo(10);
        assertThat(joints.get(0)[1]).isEqualTo(0);
        assertThat(joints.get(1)[0]).isEqualTo(10);
        assertThat(joints.get(1)[1]).isEqualTo(10);
    }

    /** Every square the body of a polyline is made of, joints included. */
    private static List<double[]> bodySquares(List<V3> points) {
        List<double[]> squares = new ArrayList<>();
        for (int i = 0; i + 1 < points.size(); i++) {
            V3 from = points.get(i);
            V3 to = points.get(i + 1);
            squares.addAll(Arrays.asList(
                    GraphLinkRenderer.squareCenters(from.getX(), from.getY(), to.getX(), to.getY())));
        }
        squares.addAll(GraphLinkRenderer.interiorVertices(points));
        return squares;
    }

    /** Whether an axis-aligned square of the link's segment width covers a point. */
    private static boolean covered(List<double[]> squares, double x, double y) {
        double half = GraphLinkRenderer.SEGMENT_BASE / 2.0;
        for (double[] center : squares) {
            if (Math.abs(x - center[0]) <= half && Math.abs(y - center[1]) <= half) {
                return true;
            }
        }
        return false;
    }
}
