package dev.matswuuu.scp.element.graph;

import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import org.lwjgl.opengl.GL11;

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

    private static final double SEGMENT_BASE = 3.0;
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
            // Later legs skip their first square; the previous leg's last square
            // already covers the corner.
            emitLeg(buffer, from.getX(), from.getY(), to.getX(), to.getY(), rgba, i > 0);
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

    private static void emitLeg(BufferBuilder buffer, double fromX, double fromY,
                                double toX, double toY, int[] rgba, boolean skipStart) {
        double vectorX = toX - fromX;
        double vectorY = toY - fromY;
        double length = Math.sqrt(vectorX * vectorX + vectorY * vectorY);
        if (length <= 0) {
            return;
        }
        int count = segmentCount(length, SEGMENT_BASE);
        if (count <= 0) {
            return;
        }
        double stepX = vectorX / count;
        double stepY = vectorY / count;
        double half = SEGMENT_BASE / 2.0;
        for (int i = skipStart ? 1 : 0; i < count; i++) {
            double x = fromX + stepX * i;
            double y = fromY + stepY * i;
            buffer.pos(x - half, y + half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
            buffer.pos(x + half, y + half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
            buffer.pos(x + half, y - half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
            buffer.pos(x - half, y - half, 0).color(rgba[0], rgba[1], rgba[2], rgba[3]).endVertex();
        }
    }

    /**
     * Unit vector pointing along the direction of travel at one end of a polyline.
     * At the start this points backwards, into the first leg, which is the direction
     * an arrowhead at that end must face.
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
