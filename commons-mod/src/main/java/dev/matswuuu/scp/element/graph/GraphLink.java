package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A routed link between two graph nodes: an ordered polyline in the viewport's
 * inner context space, a colour, and an arrowhead flag for each end.
 *
 * <p>Instances are produced by {@link ElbowRouter} and consumed by
 * {@link GraphLinkRenderer}. The polyline is never empty and never has fewer than
 * two points, so a renderer can always find a direction for an arrowhead.
 */
public final class GraphLink {

    private final List<V3> points;
    private final Color color;
    private final boolean arrowAtStart;
    private final boolean arrowAtEnd;

    public GraphLink(List<V3> points, Color color, boolean arrowAtStart, boolean arrowAtEnd) {
        if (points == null || points.size() < 2) {
            throw new IllegalArgumentException("GraphLink requires at least two points");
        }
        // Reject a null colour here rather than letting it reach the renderer,
        // where it would throw with a vertex buffer already open.
        Objects.requireNonNull(color, "color");
        this.points = Collections.unmodifiableList(new ArrayList<>(points));
        this.color = color;
        this.arrowAtStart = arrowAtStart;
        this.arrowAtEnd = arrowAtEnd;
    }

    public List<V3> getPoints() {
        return points;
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
