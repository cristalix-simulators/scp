package dev.matswuuu.scp.element.graph;

import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws {@link GraphLink} geometry as axis-aligned square segments plus triangle
 * arrowheads, ported from the segmented link renderer in simulator-core.
 *
 * <p>Two batched passes per call: every body first as {@code GL_QUADS}, then every
 * arrowhead as {@code GL_TRIANGLES}. Colour is written per vertex, because global
 * {@code GlStateManager} colour does not reach these primitives.
 *
 * <p>The GL state management is untested — there is no GL context in CI. The pure
 * geometry helpers below are covered by unit tests.
 */
public final class GraphLinkRenderer {

    static final double SEGMENT_BASE = 3.0;
    static final double ARROW_LENGTH = 9.0;
    static final double ARROW_HALF_WIDTH = 5.0;

    /**
     * @param links links to draw; null and empty entries are skipped
     * @param alpha global alpha multiplier, normally the owning element's absolute alpha
     */
    public void render(List<GraphLink> links, double alpha) {
        if (links == null || links.isEmpty()) {
            return;
        }

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();

        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (GraphLink link : links) {
            if (link == null) {
                continue;
            }
            int[] rgba = vertexRgba(link.getColor(), alpha);
            emitBody(buffer, link, rgba);
        }
        tessellator.draw();

        buffer.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        for (GraphLink link : links) {
            if (link == null) {
                continue;
            }
            int[] rgba = vertexRgba(link.getColor(), alpha);
            if (link.isArrowAtStart()) {
                emitArrow(buffer, link, rgba, true);
            }
            if (link.isArrowAtEnd()) {
                emitArrow(buffer, link, rgba, false);
            }
        }
        tessellator.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
    }

    private void emitBody(BufferBuilder buffer, GraphLink link, int[] rgba) {
        List<V3> points = link.getPoints();
        for (int i = 0; i + 1 < points.size(); i++) {
            V3 from = points.get(i);
            V3 to = points.get(i + 1);
            for (double[] center : squareCenters(from.getX(), from.getY(), to.getX(), to.getY())) {
                emitSquare(buffer, center[0], center[1], rgba);
            }
        }
        // A leg's squares stop on its own endpoints, so the quadrant past a joint
        // belongs to neither of the legs meeting there. Stamp every joint once to
        // fill the corner in; stamping one twice would blend its alpha twice.
        for (double[] joint : interiorVertices(points)) {
            emitSquare(buffer, joint[0], joint[1], rgba);
        }
    }

    private void emitArrow(BufferBuilder buffer, GraphLink link, int[] rgba, boolean atStart) {
        List<V3> points = link.getPoints();
        double[] direction = endDirection(points, atStart);
        if (direction[0] == 0 && direction[1] == 0) {
            return;
        }
        V3 tip = atStart ? points.get(0) : points.get(points.size() - 1);
        double[] triangle = arrowTriangle(
                tip.getX(), tip.getY(), direction[0], direction[1], ARROW_LENGTH, ARROW_HALF_WIDTH);
        for (int i = 0; i < 3; i++) {
            double x = triangle[i * 2];
            double y = triangle[i * 2 + 1];
            buffer.pos(x, y, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
        }
    }

    private static void emitSquare(BufferBuilder buffer, double centerX, double centerY, int[] rgba) {
        double half = SEGMENT_BASE / 2.0;
        buffer.pos(centerX - half, centerY + half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
        buffer.pos(centerX + half, centerY + half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
        buffer.pos(centerX + half, centerY - half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
        buffer.pos(centerX - half, centerY - half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
    }

    /**
     * Centres of the squares that make up one leg of a polyline.
     *
     * <p>The run is inset half a square at both ends, so the first square starts
     * at {@code from} and the last one finishes at {@code to} without overshooting
     * either. Squares are spaced no more than {@link #SEGMENT_BASE} apart, so the
     * leg is solid. Inset ends leave the joints between legs for
     * {@link #interiorVertices} to fill in. A leg too short to hold a square gets
     * one square centred on it, which necessarily overhangs both ends.
     *
     * @return one {@code {x, y}} per square, or an empty array for a zero-length leg
     */
    static double[][] squareCenters(double fromX, double fromY, double toX, double toY) {
        double vectorX = toX - fromX;
        double vectorY = toY - fromY;
        double length = Math.sqrt(vectorX * vectorX + vectorY * vectorY);
        if (length <= 0) {
            return new double[0][];
        }
        double half = SEGMENT_BASE / 2.0;
        double usable = length - SEGMENT_BASE;
        if (usable <= 0) {
            // Shorter than a single square, so one square centred on the leg
            // covers all of it rather than the leg being dropped.
            return new double[][]{{fromX + vectorX / 2, fromY + vectorY / 2}};
        }
        // One interval more than segmentCount reports, which keeps the spacing
        // strictly below SEGMENT_BASE and so keeps consecutive squares overlapping.
        int intervals = segmentCount(usable, SEGMENT_BASE) + 1;
        double spacing = usable / intervals;
        double unitX = vectorX / length;
        double unitY = vectorY / length;
        double[][] centers = new double[intervals + 1][2];
        for (int i = 0; i <= intervals; i++) {
            double along = half + spacing * i;
            centers[i][0] = fromX + unitX * along;
            centers[i][1] = fromY + unitY * along;
        }
        return centers;
    }

    /**
     * The joints of a polyline: every point that two legs meet at, each once. The
     * two endpoints are not joints, they are where the link starts and ends.
     */
    static List<double[]> interiorVertices(List<V3> points) {
        List<double[]> joints = new ArrayList<>();
        for (int i = 1; i < points.size() - 1; i++) {
            V3 point = points.get(i);
            joints.add(new double[]{point.getX(), point.getY()});
        }
        return joints;
    }

    /**
     * Unit vector pointing along the direction of travel at one end of a polyline.
     * At both ends this points <em>outwards</em>, away from the polyline: at the
     * start that is backwards out of the first leg, and at the end it is forwards
     * along the last leg. That is the direction an arrowhead at that end faces —
     * out of the link, into whatever the end is attached to.
     *
     * @return {@code {dirX, dirY}}, or {@code {0, 0}} if the adjacent points coincide
     */
    static double[] endDirection(List<V3> points, boolean atStart) {
        int near, far;
        if (atStart) {
            near = 1;
            far = 0;
        } else {
            near = points.size() - 2;
            far = points.size() - 1;
        }
        double dx = points.get(far).getX() - points.get(near).getX();
        double dy = points.get(far).getY() - points.get(near).getY();
        double length = Math.sqrt(dx * dx + dy * dy);
        if (length <= 0) {
            return new double[]{0, 0};
        }
        return new double[]{dx / length, dy / length};
    }

    /**
     * Three points of a filled arrowhead, tip first, base behind it along the
     * direction of travel.
     *
     * @return {@code {x0, y0, x1, y1, x2, y2}}
     */
    static double[] arrowTriangle(double tipX, double tipY, double dirX, double dirY,
                                  double length, double halfWidth) {
        double baseX = tipX - dirX * length;
        double baseY = tipY - dirY * length;
        double perpX = -dirY;
        double perpY = dirX;
        return new double[]{
                tipX, tipY,
                baseX + perpX * halfWidth, baseY + perpY * halfWidth,
                baseX - perpX * halfWidth, baseY - perpY * halfWidth
        };
    }

    static int segmentCount(double length, double segment) {
        return (int) (length / Math.max(1.0, segment));
    }

    static int[] vertexRgba(Color color, double alpha) {
        return new int[]{
                color.getIntR(),
                color.getIntG(),
                color.getIntB(),
                (int) (color.getIntAlpha() * alpha)
        };
    }

}
