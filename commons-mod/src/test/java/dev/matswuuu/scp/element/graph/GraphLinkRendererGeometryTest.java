package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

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
}
