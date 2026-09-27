package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;

/**
 * Routes a link between two nodes, picking its shape from how the two centres are
 * arranged. The shapes are tested in this order:
 *
 * <ol>
 *   <li><b>Same column</b> — |dx| under 2 pixels. One vertical segment, from the
 *       source's bottom edge to the target's top edge.</li>
 *   <li><b>Same row</b> — |dy| under 2 pixels. One horizontal segment, between
 *       the two facing side edges. Peers of a single BFS layer land here, so this
 *       is an everyday case rather than a corner case.</li>
 *   <li><b>Otherwise</b> — an elbow: out of the facing side edge, across at the
 *       source's row, then down into the target's top edge. The shape for a pair
 *       that straddles two layers.</li>
 * </ol>
 *
 * <p>Centres that share both axes are coincident and take the first shape. That
 * order is deliberate: it leaves the same-column shape independent of the
 * vertical arrangement, and it avoids the horizontal run straight through the
 * node's own body that the same-row shape would otherwise draw. No shape between
 * coincident nodes is meaningful, so the choice only has to be a defined one.
 *
 * <p>Every shape attaches at node edges and never at a centre, so no line runs
 * over a node body as long as the target is below the source — the case a
 * top-to-bottom layered graph always produces. An upward target keeps the edge
 * attachment but loses the clearance: the same-column segment then runs from the
 * source's bottom edge back up to the target's top edge, through the source's own
 * box, and the elbow's last leg stops at {@code to.y - halfHeight}, inside the
 * target's. The shape descriptions above are the precise statement; this is the
 * summary.
 *
 * <p>Arrowheads are therefore not uniformly oriented. A layer-straddling pair's
 * forward arrowhead points down when the target is below the source, which is
 * what suits a top-to-bottom layered graph, and up when the target is above it.
 * A same-row pair has no vertical leg, so its arrowheads point horizontally,
 * outward along the run.
 *
 * <p>Several lanes may share one node pair, spread by {@link #LANE_PITCH} so that
 * none of them overlap. The offset goes on whichever axis keeps them apart: X for
 * a same-column pair, Y for a same-row pair, and both for an elbow, where it
 * moves the exit row and the drop column at once. A lane count of one gives a
 * zero offset, which is the plain unspread link.
 *
 * <p>This class knows nothing about the graph's domain. The caller decides how
 * many lanes a pair has, what colour each is, and which ends carry arrowheads.
 */
public final class ElbowRouter {

    /** Distance between adjacent lanes, in pixels. */
    public static final double LANE_PITCH = 8.0;

    /** How far two centres may differ and still count as sharing an axis. */
    private static final double SAME_AXIS_EPSILON = 2.0;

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
     * @param nodeSize   node edge length; X for the horizontal exit, Y for the vertical drop.
     *                    The same-row shape also needs the two centres to be more than one
     *                    node width apart in X: at that spacing its leg is zero-length, and
     *                    any closer it runs backwards across both boxes with the forward
     *                    arrowhead pointing at the source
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
        double deltaX = toCenter.getX() - fromCenter.getX();
        double deltaY = toCenter.getY() - fromCenter.getY();
        boolean sameColumn = Math.abs(deltaX) < SAME_AXIS_EPSILON;
        boolean sameRow = Math.abs(deltaY) < SAME_AXIS_EPSILON;
        // Which side of the source the target is on: +1 for a rightward pair, -1
        // for a leftward one. Only the same-row and elbow shapes read it, and
        // neither runs when the centres share a column, so deltaX is never zero
        // where it is used.
        double side = deltaX > 0 ? 1.0 : -1.0;

        for (int i = 0; i < count; i++) {
            double offset = (i - (count - 1) / 2.0) * LANE_PITCH;
            List<V3> points = new ArrayList<>(3);

            // Same column before same row, and coincident centres take the first:
            // that order keeps the same-column shape independent of the vertical
            // arrangement, and centres sharing both axes are coincident, where no
            // shape is meaningful either way, so the choice only has to be defined.
            if (sameColumn) {
                points.add(new V3(fromCenter.getX() + offset, fromCenter.getY() + halfHeight, 0));
                points.add(new V3(toCenter.getX() + offset, toCenter.getY() - halfHeight, 0));
            } else if (sameRow) {
                // One horizontal leg, so the offset has to move Y to spread the
                // lanes and is applied to both ends to keep the leg level.
                double rowY = fromCenter.getY() + offset;
                points.add(new V3(fromCenter.getX() + side * halfWidth, rowY, 0));
                points.add(new V3(toCenter.getX() - side * halfWidth, rowY, 0));
            } else {
                points.add(new V3(fromCenter.getX() + side * halfWidth, fromCenter.getY() + offset, 0));
                points.add(new V3(toCenter.getX() + offset, fromCenter.getY() + offset, 0));
                points.add(new V3(toCenter.getX() + offset, toCenter.getY() - halfHeight, 0));
            }

            Lane lane = lanes.get(i);
            links.add(new GraphLink(points, lane.getColor(), lane.isArrowAtStart(), lane.isArrowAtEnd()));
        }
        return links;
    }

}
