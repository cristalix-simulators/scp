package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;

/**
 * Routes graph links as elbows: leave the source node on the side facing the
 * target, run across at the source's row, then drop into the target's top edge.
 * Arrowheads therefore point down, which suits top-to-bottom layered graphs.
 *
 * <p>Several lanes may share one node pair. They are spread by {@link #LANE_PITCH}
 * on both the exit row and the drop column, so neither leg overlaps. A lane count
 * of one produces a zero offset, which is the plain single elbow.
 *
 * <p>This class knows nothing about the graph's domain. The caller decides how
 * many lanes a pair has, what colour each is, and which ends carry arrowheads.
 */
public final class ElbowRouter {

    /** Distance between adjacent lanes, in pixels. */
    public static final double LANE_PITCH = 8.0;

    private static final double COLLINEAR_EPSILON = 2.0;

    private ElbowRouter() {
    }

    /**
     * One lane of a node pair: its colour and whether each end carries an arrowhead.
     */
    public static final class Lane {

        private final Color color;
        private final boolean arrowAtStart;
        private final boolean arrowAtEnd;

        public Lane(Color color, boolean arrowAtStart, boolean arrowAtEnd) {
            this.color = color;
            this.arrowAtStart = arrowAtStart;
            this.arrowAtEnd = arrowAtEnd;
        }

        public Color getColor() {
            return color;
        }

        public boolean isArrowAtStart() {
            return arrowAtStart;
        }

        public boolean isArrowAtEnd() {
            return arrowAtEnd;
        }

    }

    /**
     * @param fromCenter centre of the source node, in the viewport's inner context space
     * @param toCenter   centre of the target node, in the same space
     * @param nodeSize   node edge length; X for the horizontal exit, Y for the vertical drop
     * @param lanes      lanes in stable order; index decides the offset
     * @return one {@link GraphLink} per lane, in the same order
     */
    public static List<GraphLink> route(V3 fromCenter, V3 toCenter, V3 nodeSize, List<Lane> lanes) {
        List<GraphLink> links = new ArrayList<>();
        if (lanes == null || lanes.isEmpty()) {
            return links;
        }
        int count = lanes.size();
        double halfWidth = nodeSize.getX() / 2.0;
        double halfHeight = nodeSize.getY() / 2.0;
        boolean collinear = Math.abs(toCenter.getX() - fromCenter.getX()) < COLLINEAR_EPSILON;

        for (int i = 0; i < count; i++) {
            double offset = (i - (count - 1) / 2.0) * LANE_PITCH;
            List<V3> points = new ArrayList<>(3);

            if (collinear) {
                points.add(new V3(fromCenter.getX() + offset, fromCenter.getY() + halfHeight, 0));
                points.add(new V3(toCenter.getX() + offset, toCenter.getY() - halfHeight, 0));
            } else {
                double exitX = toCenter.getX() > fromCenter.getX()
                        ? fromCenter.getX() + halfWidth
                        : fromCenter.getX() - halfWidth;
                points.add(new V3(exitX, fromCenter.getY() + offset, 0));
                points.add(new V3(toCenter.getX() + offset, fromCenter.getY() + offset, 0));
                points.add(new V3(toCenter.getX() + offset, toCenter.getY() - halfHeight, 0));
            }

            Lane lane = lanes.get(i);
            links.add(new GraphLink(points, lane.getColor(), lane.isArrowAtStart(), lane.isArrowAtEnd()));
        }
        return links;
    }

}
