# SCP-914 Draggable Graph Viewport Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Port `DraggableContainer` and the reusable graph link machinery from `simulator-core` into `commons-mod`, and rewire `SCP914RecipeMenu` onto it so links are elbow routes with arrowheads — one lane per `SCP914Mode` per item pair.

**Architecture:** Five new classes. `commons-mod` gets a generic, SCP-agnostic graph widget (`DraggableContainer`, `GraphNode`, `GraphLink`, `ElbowRouter`) plus a GL renderer (`GraphLinkRenderer`). `game-mod` gets the SCP-914-specific half (`SCP914RecipeLayout`), which derives lanes from `SCP914Mode` and computes node positions. The menu converts `RecipeEntry` lists to a plain name→mode→names map, asks `SCP914RecipeLayout` for lanes and positions, converts lanes to `ElbowRouter.Lane` with colours, and hands geometry to the container.

**Tech Stack:** Java 8, Gradle Kotlin DSL, Cristalix EngineX 5.16.5 retained-mode element tree, `dev.xdark.clientapi` LWJGL 2 OpenGL, Lombok 1.18.46, JUnit Jupiter 5.11.4 + AssertJ 3.26.3.

**Spec:** `docs/superpowers/specs/2026-09-27-scp914-draggable-graph-viewport-design.md` — read it before starting; this plan argues from it.

## Global Constraints

- `commons-mod` and `game-mod` compile at **Java 8** (`JavaVersion.VERSION_1_8`, toolchain 8). No `var`, no records, no `List.of`, no text blocks, no `switch` expressions, no `instanceof` patterns.
- EngineX version is **5.16.5** in this repo (the port source uses 5.17.6). Do not bump it.
- `commons-mod` declares `commons-game` as `implementation`, not `api`. The new `commons-mod` graph package **must not reference `dev.matswuuu.scp.**` types at all** — it is generic UI infrastructure. All SCP-914 knowledge lives in `game-mod`.
- `gg.cristalix.enginex.color.Color` and `gg.cristalix.enginex.math.V3` are GL-free and safe in unit tests. `Enginex`, `Tessellator`, `BufferBuilder`, `GlStateManager`, `AbstractElement`, `Mouse` are not.
- `game-mod/build.gradle.kts` has `compileJava { dependsOn("clean") }`, so **every** `game-mod` compile is a full clean rebuild. Batch edits before compiling.
- Per-vertex colour via `buffer.color(...)` is mandatory for link geometry. The port records that global `GlStateManager` colour does not reach these quads.
- `Tessellator` is obtained via `Enginex.getTessellator()`, not `Tessellator.getInstance()`.
- Do not touch the already-staged `Подключение_режима_в_кубер_...md` file, or the pre-existing modifications in `game-plugin/…/GameSCPModule.java`, `map-loader-plugin/…/RootSCPMapService.java`, `map-loader-plugin/…/MapGeneratorConfig.java`. Stage paths explicitly; never `git add -A`.
- New UI code in `game-mod` is ProGuard-bundled with `optimizationPasses = 0` and synthetic-method keeping, so lambdas are safe. Reflection is not.

---

## File Structure

| File | Responsibility |
|---|---|
| `commons-mod/…/element/graph/GraphNode.java` | Data holder: id, parents, payload, pos, size, rotation. No logic. |
| `commons-mod/…/element/graph/GraphLink.java` | Immutable routed link: polyline points, colour, arrowhead flag per end. |
| `commons-mod/…/element/graph/ElbowRouter.java` | Generic routing-B geometry. Takes node geometry + a lane list, returns `GraphLink`s. No GL, no SCP types. |
| `commons-mod/…/element/graph/GraphLinkRenderer.java` | GL emit only. `GL_QUADS` for bodies, `GL_TRIANGLES` for arrowheads, two batched passes. |
| `commons-mod/…/element/graph/DraggableContainer.java` | Ported viewport. Owns link rendering, pan, zoom, focus. |
| `game-mod/…/scp914/menu/SCP914RecipeLayout.java` | SCP-specific. Derives lanes from `SCP914Mode`; computes node positions. Pure. |
| `game-mod/…/scp914/menu/SCP914RecipeMenu.java` | Modified. Converts payload → plain graph, wires container, keeps tab bar + details panel. |

---

### Task 1: Test harness for `commons-mod` + `GraphLink` + `GraphLinkRenderer`

**Files:**
- Modify: `commons-mod/build.gradle.kts`
- Create: `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphLink.java`
- Create: `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphLinkRenderer.java`
- Test: `commons-mod/src/test/java/dev/matswuuu/scp/element/graph/GraphLinkRendererGeometryTest.java`

**Interfaces:**
- Consumes: nothing from other tasks.
- Produces:
  - `public final class GraphLink` with `GraphLink(List<V3> points, Color color, boolean arrowAtStart, boolean arrowAtEnd)`, throwing `IllegalArgumentException` when `points == null || points.size() < 2`; getters `getPoints()`, `getColor()`, `isArrowAtStart()`, `isArrowAtEnd()`. `getPoints()` returns an unmodifiable copy.
  - `public final class GraphLinkRenderer` with `public void render(List<GraphLink> links, double alpha)`.
  - Package-private statics for testing: `static int segmentCount(double length, double segment)`, `static int[] vertexRgba(Color color, double alpha)`, `static double[] arrowTriangle(double tipX, double tipY, double dirX, double dirY, double length, double halfWidth)`, `static double[] endDirection(List<V3> points, boolean atStart)`.

- [ ] **Step 1: Add the test configuration to `commons-mod/build.gradle.kts`**

Replace the file with:

```kotlin
plugins {
    `java-library`
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

dependencies {
    api(project(":commons"))
    implementation(project(":commons-game"))
    api(project(":cosmetics-data"))
    api("gg.cristalix:enginex:5.16.5")
    api("gg.cristalix:particle-system:2.2.1")
    api(rootProject.libs.message.mod)
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}


tasks {
    withType<Test> {
        useJUnitPlatform()
    }
    jar {
        dependsOn(":commons:jar")
        dependsOn(":commons-game:jar")
        dependsOn(":cosmetics-data:jar")
    }
}
```

- [ ] **Step 2: Write the failing test**

Create `commons-mod/src/test/java/dev/matswuuu/scp/element/graph/GraphLinkRendererGeometryTest.java`:

```java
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
    // 0.0-1.0 alpha. All-int literals would bind to Color(int,int,int,int),
    // which divides all four components by 255 and yield a near-transparent black.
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
        int[] rgba = GraphLinkRenderer.vertexRgba(new Color(1, 0, 0, 1), 0.5);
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
        // Interleaved {x0,y0,x1,y1,x2,y2}, so the base's two points are
        // tri[2..3] and tri[4..5], not tri[2] and tri[4].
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
```

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :commons-mod:test --tests '*GraphLinkRendererGeometryTest'`
Expected: compilation failure — `cannot find symbol: class GraphLink` and `cannot find symbol: class GraphLinkRenderer`.

- [ ] **Step 4: Create `GraphLink`**

Create `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphLink.java`:

```java
package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
```

- [ ] **Step 5: Create `GraphLinkRenderer`**

Create `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphLinkRenderer.java`:

```java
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
```

- [ ] **Step 6: Run the test to verify it passes**

Run: `./gradlew :commons-mod:test --tests '*GraphLinkRendererGeometryTest'`
Expected: `BUILD SUCCESSFUL`, 9 tests pass.

- [ ] **Step 7: Commit**

```bash
git add commons-mod/build.gradle.kts \
        commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphLink.java \
        commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphLinkRenderer.java \
        commons-mod/src/test/java/dev/matswuuu/scp/element/graph/GraphLinkRendererGeometryTest.java
git commit -m "feat(commons-mod): add GraphLink and batched elbow link renderer"
```

---

### Task 2: `ElbowRouter`

**Files:**
- Create: `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/ElbowRouter.java`
- Test: `commons-mod/src/test/java/dev/matswuuu/scp/element/graph/ElbowRouterTest.java`

**Interfaces:**
- Consumes: `GraphLink` from Task 1.
- Produces:
  - `public final class ElbowRouter` with a private constructor, `public static final double LANE_PITCH = 8.0`, and
    `public static List<GraphLink> route(V3 fromCenter, V3 toCenter, V3 nodeSize, List<Lane> lanes)`.
  - `public static final class ElbowRouter.Lane` with `public Lane(Color color, boolean arrowAtStart, boolean arrowAtEnd)` and getters `getColor()`, `isArrowAtStart()`, `isArrowAtEnd()`.
  - Route B: exit the `from` node on the side facing `to`, run across at the `from` row, drop into the `to` node's top edge. Collinear pairs (`|to.x - from.x| < 2`) collapse to a single vertical segment.

- [ ] **Step 1: Write the failing test**

Create `commons-mod/src/test/java/dev/matswuuu/scp/element/graph/ElbowRouterTest.java`:

```java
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
    void arrowheadFlagsAreCarriedThroughUnchanged() {
        List<GraphLink> links = ElbowRouter.route(
                new V3(0, 0, 0), new V3(100, 100, 0), SIZE,
                Collections.singletonList(lane(GREEN, true, true)));
        assertThat(links.get(0).isArrowAtStart()).isTrue();
        assertThat(links.get(0).isArrowAtEnd()).isTrue();
        assertThat(links.get(0).getColor()).isSameAs(GREEN);
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :commons-mod:test --tests '*ElbowRouterTest'`
Expected: compilation failure — `cannot find symbol: class ElbowRouter`.

> **Superseded in part by commit `9452dba`.** The code block below is the original
> two-branch router. Implementation added a third `sameRow` branch for pairs that share
> a BFS layer, which the spec had assumed away; the class javadoc was rewritten and
> `COLLINEAR_EPSILON` renamed `SAME_AXIS_EPSILON`. Read `ElbowRouter.java` as the
> authority, not this block. The spec's "Routing" section describes all three shapes.

- [ ] **Step 3: Create `ElbowRouter`**

Create `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/ElbowRouter.java`:

```java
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
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :commons-mod:test --tests '*ElbowRouterTest'`
Expected: `BUILD SUCCESSFUL`, 8 tests pass.

- [ ] **Step 5: Run all `commons-mod` tests**

Run: `./gradlew :commons-mod:test`
Expected: `BUILD SUCCESSFUL`, 17 tests pass across both classes.

- [ ] **Step 6: Commit**

```bash
git add commons-mod/src/main/java/dev/matswuuu/scp/element/graph/ElbowRouter.java \
        commons-mod/src/test/java/dev/matswuuu/scp/element/graph/ElbowRouterTest.java
git commit -m "feat(commons-mod): add generic elbow link router"
```

---

### Task 3: Lane derivation (`SCP914RecipeLayout`, lanes half)

**Files:**
- Modify: `game-mod/build.gradle.kts`
- Create: `game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayout.java`
- Test: `game-mod/src/test/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayoutLanesTest.java`

**Interfaces:**
- Consumes: nothing from Tasks 1–2. `SCP914Mode` from `commons-game`.
- Produces:
  - `public final class SCP914RecipeLayout` with a private constructor.
  - `public static final class SCP914RecipeLayout.Lane` with `Lane(String a, String b, SCP914Mode mode, boolean arrowToA, boolean arrowToB)` and getters `getA()`, `getB()`, `getMode()`, `isArrowToA()`, `isArrowToB()`.
  - `public static List<Lane> computeLanes(Map<String, Map<SCP914Mode, List<String>>> graph)`.
  - Graph shape is the config shape: input item name → mode → product names. Self-loops and null entries are skipped. Pair order is canonical by `String.compareTo`, lanes are emitted in `[UPGRADE, DOWNGRADE]` order, pairs in `TreeMap` key order.

- [ ] **Step 1: Add the test configuration to `game-mod/build.gradle.kts`**

Add these lines to the existing `dependencies` block, and add a `withType<Test>` block inside the existing `tasks` block:

```kotlin
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
```

```kotlin
    withType<Test> {
        useJUnitPlatform()
    }
```

- [ ] **Step 2: Write the failing test**

Create `game-mod/src/test/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayoutLanesTest.java`:

```java
package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SCP914RecipeLayoutLanesTest {

    private static Map<String, Map<SCP914Mode, List<String>>> graph(Object... pairs) {
        Map<String, Map<SCP914Mode, List<String>>> graph = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 3) {
            String from = (String) pairs[i];
            SCP914Mode mode = (SCP914Mode) pairs[i + 1];
            String to = (String) pairs[i + 2];
            graph.computeIfAbsent(from, k -> new LinkedHashMap<>())
                    .computeIfAbsent(mode, k -> new ArrayList<>())
                    .add(to);
        }
        return graph;
    }

    private static List<SCP914RecipeLayout.Lane> lanesOf(
            Map<String, Map<SCP914Mode, List<String>>> graph) {
        return SCP914RecipeLayout.computeLanes(graph);
    }

    @Test
    void oneDirectionOneModeProducesOneLaneWithOneArrow() {
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(
                graph("com-15", SCP914Mode.UPGRADE, "com-18"));

        assertThat(lanes).hasSize(1);
        SCP914RecipeLayout.Lane lane = lanes.get(0);
        assertThat(lane.getA()).isEqualTo("com-15");
        assertThat(lane.getB()).isEqualTo("com-18");
        assertThat(lane.getMode()).isEqualTo(SCP914Mode.UPGRADE);
        assertThat(lane.isArrowToB()).isTrue();
        assertThat(lane.isArrowToA()).isFalse();
    }

    @Test
    void oneDirectionBothModesProducesTwoLanes() {
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "com-15", SCP914Mode.UPGRADE, "com-18",
                "com-15", SCP914Mode.DOWNGRADE, "com-18"));

        assertThat(lanes).hasSize(2);
        assertThat(lanes.get(0).getMode()).isEqualTo(SCP914Mode.UPGRADE);
        assertThat(lanes.get(1).getMode()).isEqualTo(SCP914Mode.DOWNGRADE);
    }

    @Test
    void mixedModeBidirectionalPairProducesTwoColouredLanes() {
        // The common shape: 21 of the 23 bidirectional pairs look like this.
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "com-15", SCP914Mode.UPGRADE, "com-18",
                "com-18", SCP914Mode.DOWNGRADE, "com-15"));

        assertThat(lanes).hasSize(2);

        SCP914RecipeLayout.Lane up = lanes.get(0);
        assertThat(up.getMode()).isEqualTo(SCP914Mode.UPGRADE);
        assertThat(up.getA()).isEqualTo("com-15");
        assertThat(up.getB()).isEqualTo("com-18");
        assertThat(up.isArrowToB()).isTrue();
        assertThat(up.isArrowToA()).isFalse();

        SCP914RecipeLayout.Lane down = lanes.get(1);
        assertThat(down.getMode()).isEqualTo(SCP914Mode.DOWNGRADE);
        assertThat(down.isArrowToB()).isFalse();
        assertThat(down.isArrowToA()).isTrue();
    }

    @Test
    void sameModeCycleCollapsesToOneLaneWithArrowsAtBothEnds() {
        // ak <-> mtf-e11-sr is UPGRADE in both directions.
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "ak", SCP914Mode.UPGRADE, "mtf-e11-sr",
                "mtf-e11-sr", SCP914Mode.UPGRADE, "ak"));

        assertThat(lanes).hasSize(1);
        assertThat(lanes.get(0).isArrowToA()).isTrue();
        assertThat(lanes.get(0).isArrowToB()).isTrue();
    }

    @Test
    void fourArcPairProducesTwoLanesEachWithBothArrows() {
        // 9x19mm <-> 556x45mm has every arc.
        List<SCP914RecipeLayout.Lane> lanes = lanesOf(graph(
                "9x19mm", SCP914Mode.UPGRADE, "556x45mm",
                "9x19mm", SCP914Mode.DOWNGRADE, "556x45mm",
                "556x45mm", SCP914Mode.UPGRADE, "9x19mm",
                "556x45mm", SCP914Mode.DOWNGRADE, "9x19mm"));

        assertThat(lanes).hasSize(2);
        for (SCP914RecipeLayout.Lane lane : lanes) {
            assertThat(lane.isArrowToA()).isTrue();
            assertThat(lane.isArrowToB()).isTrue();
        }
    }

    @Test
    void noLaneEverHasZeroArrowheads() {
        Map<String, Map<SCP914Mode, List<String>>> g = graph(
                "com-15", SCP914Mode.UPGRADE, "com-18",
                "com-18", SCP914Mode.UPGRADE, "fsp-9",
                "fsp-9", SCP914Mode.DOWNGRADE, "com-15");

        for (SCP914RecipeLayout.Lane lane : lanesOf(g)) {
            assertThat(lane.isArrowToA() || lane.isArrowToB())
                    .as("lane %s -> %s in %s must carry an arrowhead",
                            lane.getA(), lane.getB(), lane.getMode())
                    .isTrue();
        }
    }

    @Test
    void selfLoopsAreSkipped() {
        // micro-hid is its own product in both modes.
        Map<String, Map<SCP914Mode, List<String>>> g = graph(
                "micro-hid", SCP914Mode.UPGRADE, "micro-hid",
                "micro-hid", SCP914Mode.DOWNGRADE, "micro-hid");

        assertThat(lanesOf(g)).isEmpty();
    }

    @Test
    void pairOrderIsCanonicalRegardlessOfArcDirection() {
        List<SCP914RecipeLayout.Lane> forward = lanesOf(
                graph("aaa", SCP914Mode.UPGRADE, "zzz"));
        List<SCP914RecipeLayout.Lane> backward = lanesOf(
                graph("zzz", SCP914Mode.UPGRADE, "aaa"));

        assertThat(forward.get(0).getA()).isEqualTo("aaa");
        assertThat(backward.get(0).getA()).isEqualTo("aaa");
        assertThat(backward.get(0).isArrowToA()).isTrue();
    }

    @Test
    void pairsAreOrderedDeterministically() {
        Map<String, Map<SCP914Mode, List<String>>> g = graph(
                "zzz", SCP914Mode.UPGRADE, "mmm",
                "aaa", SCP914Mode.UPGRADE, "bbb",
                "mmm", SCP914Mode.UPGRADE, "yyy");

        List<SCP914RecipeLayout.Lane> lanes = lanesOf(g);
        assertThat(lanes).hasSize(3);
        // TreeMap order on the pair key: "aaa\0bbb" < "mmm\0yyy" < "mmm\0zzz"
        assertThat(lanes.get(0).getA() + "/" + lanes.get(0).getB()).isEqualTo("aaa/bbb");
        assertThat(lanes.get(1).getA() + "/" + lanes.get(1).getB()).isEqualTo("mmm/yyy");
        assertThat(lanes.get(2).getA() + "/" + lanes.get(2).getB()).isEqualTo("mmm/zzz");
    }

    @Test
    void emptyAndNullInputsAreHandled() {
        assertThat(lanesOf(Collections.<String, Map<SCP914Mode, List<String>>>emptyMap())).isEmpty();

        Map<String, Map<SCP914Mode, List<String>>> withNulls = new LinkedHashMap<>();
        withNulls.put("a", null);
        Map<SCP914Mode, List<String>> modes = new LinkedHashMap<>();
        modes.put(SCP914Mode.UPGRADE, Arrays.asList("b", null));
        withNulls.put("c", modes);
        assertThat(lanesOf(withNulls)).hasSize(1);
    }
}
```

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :game-mod:test --tests '*SCP914RecipeLayoutLanesTest'`
Expected: compilation failure — `cannot find symbol: class SCP914RecipeLayout`.

- [ ] **Step 4: Create `SCP914RecipeLayout` with the lane half**

Create `game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayout.java`:

```java
package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Derives link lanes and node positions for the SCP-914 recipe graph.
 *
 * <p>Everything here is pure: it maps item names to numbers and back, and never
 * touches an enginex element, so it is unit-testable. Node positions stay in
 * {@code V3} rather than being turned into buttons here.
 *
 * <p>The input graph uses the same shape as the server config: input item name to
 * mode to product names.
 */
public final class SCP914RecipeLayout {

    private static final char PAIR_SEPARATOR = '\u0000';

    /**
     * Lane emission order, chosen so UPGRADE is always the first lane. The enum's
     * own declaration order is DOWNGRADE, UPGRADE, so this cannot rely on values().
     */
    private static final SCP914Mode[] LANE_ORDER = {SCP914Mode.UPGRADE, SCP914Mode.DOWNGRADE};

    private SCP914RecipeLayout() {
    }

    /**
     * One lane of an item pair: the pair, the mode the lane stands for, and which
     * ends carry an arrowhead.
     *
     * <p>A lane is emitted per distinct mode, so a pair that transforms in both
     * modes yields two lanes, and a pair that transforms both ways in one mode
     * yields a single lane with arrowheads at both ends.
     */
    public static final class Lane {

        private final String a;
        private final String b;
        private final SCP914Mode mode;
        private final boolean arrowToA;
        private final boolean arrowToB;

        Lane(String a, String b, SCP914Mode mode, boolean arrowToA, boolean arrowToB) {
            this.a = a;
            this.b = b;
            this.mode = mode;
            this.arrowToA = arrowToA;
            this.arrowToB = arrowToB;
        }

        /** The endpoint that sorts first, so {@code a} and {@code b} are canonical. */
        public String getA() {
            return a;
        }

        public String getB() {
            return b;
        }

        public SCP914Mode getMode() {
            return mode;
        }

        public boolean isArrowToA() {
            return arrowToA;
        }

        public boolean isArrowToB() {
            return arrowToB;
        }

    }

    private static final class Arc {

        private final String from;
        private final String to;
        private final SCP914Mode mode;

        Arc(String from, String to, SCP914Mode mode) {
            this.from = from;
            this.to = to;
            this.mode = mode;
        }

    }

    /**
     * Groups the graph's arcs into one lane per distinct {@link SCP914Mode} per
     * unordered item pair. Self-loops are skipped, so a node that is its own
     * product produces no lane.
     *
     * @param graph input name to mode to product names; null values are tolerated
     * @return lanes ordered by canonical pair key, then by {@link #LANE_ORDER}
     */
    public static List<Lane> computeLanes(Map<String, Map<SCP914Mode, List<String>>> graph) {
        if (graph == null || graph.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<Arc>> arcsByPair = new TreeMap<>();
        for (Map.Entry<String, Map<SCP914Mode, List<String>>> input : graph.entrySet()) {
            String from = input.getKey();
            if (from == null || input.getValue() == null) {
                continue;
            }
            for (Map.Entry<SCP914Mode, List<String>> byMode : input.getValue().entrySet()) {
                SCP914Mode mode = byMode.getKey();
                List<String> products = byMode.getValue();
                if (mode == null || products == null) {
                    continue;
                }
                for (String to : products) {
                    // Skip self-loops: they would need a loop-out-and-back route.
                    if (to == null || to.equals(from)) {
                        continue;
                    }
                    arcsByPair.computeIfAbsent(pairKey(from, to), k -> new ArrayList<>())
                            .add(new Arc(from, to, mode));
                }
            }
        }

        List<Lane> lanes = new ArrayList<>();
        for (Map.Entry<String, List<Arc>> entry : arcsByPair.entrySet()) {
            int separator = entry.getKey().indexOf(PAIR_SEPARATOR);
            String a = entry.getKey().substring(0, separator);
            String b = entry.getKey().substring(separator + 1);

            for (SCP914Mode mode : LANE_ORDER) {
                boolean arrowToA = false;
                boolean arrowToB = false;
                for (Arc arc : entry.getValue()) {
                    if (arc.mode != mode) {
                        continue;
                    }
                    if (arc.from.equals(a)) {
                        arrowToB = true;
                    } else {
                        arrowToA = true;
                    }
                }
                // A mode only reaches here if some arc used it, so a lane is never arrowless.
                if (arrowToA || arrowToB) {
                    lanes.add(new Lane(a, b, mode, arrowToA, arrowToB));
                }
            }
        }
        return lanes;
    }

    private static String pairKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + PAIR_SEPARATOR + b : b + PAIR_SEPARATOR + a;
    }

}
```

- [ ] **Step 5: Run the test to verify it passes**

Run: `./gradlew :game-mod:test --tests '*SCP914RecipeLayoutLanesTest'`
Expected: `BUILD SUCCESSFUL`, 10 tests pass. Note this is a clean rebuild of `game-mod`; allow extra time.

- [ ] **Step 6: Commit**

```bash
git add game-mod/build.gradle.kts \
        game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayout.java \
        game-mod/src/test/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayoutLanesTest.java
git commit -m "feat(game-mod): derive one link lane per SCP914Mode per item pair"
```

---

### Task 4: Node positions (`SCP914RecipeLayout`, positions half)

**Files:**
- Modify: `game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayout.java`
- Test: `game-mod/src/test/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayoutPositionsTest.java`

**Interfaces:**
- Consumes: `SCP914RecipeLayout` and its `graph` shape from Task 3.
- Produces: `public static Map<String, V3> computePositions(Map<String, Map<SCP914Mode, List<String>>> graph, V3 nodeSize, double spacingX, double spacingY)` — an unmodifiable, insertion-ordered map of item name to node **centre** position, using the layered BFS layout: layer index maps to Y (enginex screen space, +Y downward), intra-layer index to X, and disconnected components stack vertically. Positions are centres, not corners, so a caller hands them straight to `ElbowRouter.route(fromCenter, toCenter, nodeSize, lanes)` without halving the node size.

- [ ] **Step 1: Write the failing test**

Create `game-mod/src/test/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayoutPositionsTest.java`:

```java
package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import gg.cristalix.enginex.math.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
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
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :game-mod:test --tests '*SCP914RecipeLayoutPositionsTest'`
Expected: compilation failure — `cannot find symbol: method computePositions`.

- [ ] **Step 3: Add the positions half to `SCP914RecipeLayout`**

Add these imports to `SCP914RecipeLayout.java`:

```java
import gg.cristalix.enginex.math.V3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;
```

(`ArrayList`, `Collections`, `List`, `Map`, and `TreeMap` are already imported by
Task 3 — do not add them again.)

Add this method inside the class, after `computeLanes`:

```java
    /**
     * Layered breadth-first layout: roots are nodes with no in-edge inside their
     * component, each BFS hop advances one layer, and the layer index maps to Y.
     * Components with no root at all (a pure cycle) fall back to one arbitrary
     * node. Disconnected components stack vertically.
     *
     * <p>Iteration order is BFS discovery order, not {@code HashMap} order, so the
     * layout is intentional and stable.
     *
     * @return insertion-ordered item name to node centre position
     */
    public static Map<String, V3> computePositions(
            Map<String, Map<SCP914Mode, List<String>>> graph,
            V3 nodeSize, double spacingX, double spacingY) {

        Map<String, V3> positions = new LinkedHashMap<>();
        if (graph == null || graph.isEmpty()) {
            return positions;
        }

        double componentGap = nodeSize.getY() + 60;
        double yOffset = 0;
        for (Set<String> component : findConnectedComponents(graph)) {
            Map<String, V3> local = layoutComponent(component, graph, spacingX, spacingY);
            double maxY = 0;
            for (V3 position : local.values()) {
                maxY = Math.max(maxY, position.getY());
            }
            for (Map.Entry<String, V3> entry : local.entrySet()) {
                positions.put(entry.getKey(), new V3(entry.getValue().getX(), entry.getValue().getY() + yOffset, 0));
            }
            yOffset += maxY + componentGap;
        }
        return positions;
    }

    private static List<Set<String>> findConnectedComponents(
            Map<String, Map<SCP914Mode, List<String>>> graph) {

        Map<String, Set<String>> adjacency = new LinkedHashMap<>();
        for (Map.Entry<String, Map<SCP914Mode, List<String>>> input : graph.entrySet()) {
            String from = input.getKey();
            if (from == null || input.getValue() == null) {
                continue;
            }
            adjacency.computeIfAbsent(from, k -> new LinkedHashSet<>());
            for (List<String> products : input.getValue().values()) {
                if (products == null) {
                    continue;
                }
                for (String to : products) {
                    if (to == null) {
                        continue;
                    }
                    adjacency.get(from).add(to);
                    adjacency.computeIfAbsent(to, k -> new LinkedHashSet<>()).add(from);
                }
            }
        }

        Set<String> visited = new HashSet<>();
        List<Set<String>> components = new ArrayList<>();
        for (String node : adjacency.keySet()) {
            if (visited.contains(node)) {
                continue;
            }
            Set<String> component = new LinkedHashSet<>();
            Deque<String> stack = new ArrayDeque<>();
            stack.push(node);
            visited.add(node);
            while (!stack.isEmpty()) {
                String current = stack.pop();
                component.add(current);
                for (String neighbour : adjacency.get(current)) {
                    if (visited.add(neighbour)) {
                        stack.push(neighbour);
                    }
                }
            }
            components.add(component);
        }
        return components;
    }

    private static Map<String, V3> layoutComponent(Set<String> component,
                                                   Map<String, Map<SCP914Mode, List<String>>> graph,
                                                   double spacingX, double spacingY) {

        Set<String> targets = new HashSet<>();
        for (String node : component) {
            for (String product : productsOf(graph, node)) {
                if (component.contains(product)) {
                    targets.add(product);
                }
            }
        }

        List<String> roots = new ArrayList<>();
        for (String node : component) {
            if (!targets.contains(node)) {
                roots.add(node);
            }
        }
        if (roots.isEmpty() && !component.isEmpty()) {
            // A pure cycle: every node has an in-edge. Any of them works as a seed.
            roots.add(component.iterator().next());
        }

        Map<String, Integer> layerMap = new LinkedHashMap<>();
        Queue<String> queue = new LinkedList<>();
        for (String root : roots) {
            queue.add(root);
            layerMap.put(root, 0);
        }

        Set<String> seen = new HashSet<>(roots);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            int childLayer = layerMap.get(current) + 1;
            for (String product : productsOf(graph, current)) {
                // First reach wins, which is what makes cycles terminate.
                if (seen.add(product)) {
                    layerMap.put(product, childLayer);
                    queue.add(product);
                }
            }
        }

        for (String node : component) {
            if (!layerMap.containsKey(node)) {
                layerMap.put(node, 0);
            }
        }

        Map<Integer, List<String>> layerNodes = new TreeMap<>();
        for (Map.Entry<String, Integer> entry : layerMap.entrySet()) {
            layerNodes.computeIfAbsent(entry.getValue(), k -> new ArrayList<>()).add(entry.getKey());
        }

        Map<String, V3> positions = new LinkedHashMap<>();
        for (Map.Entry<Integer, List<String>> entry : layerNodes.entrySet()) {
            int layer = entry.getKey();
            List<String> nodes = entry.getValue();
            double startX = -(nodes.size() * spacingX) / 2.0;
            for (int i = 0; i < nodes.size(); i++) {
                positions.put(nodes.get(i), new V3(
                        startX + i * spacingX + spacingX / 2.0,
                        layer * spacingY,
                        0));
            }
        }
        return positions;
    }

    private static List<String> productsOf(Map<String, Map<SCP914Mode, List<String>>> graph, String node) {
        Map<SCP914Mode, List<String>> byMode = graph.get(node);
        if (byMode == null) {
            return Collections.emptyList();
        }
        List<String> products = new ArrayList<>();
        for (List<String> names : byMode.values()) {
            if (names == null) {
                continue;
            }
            for (String name : names) {
                if (name != null) {
                    products.add(name);
                }
            }
        }
        return products;
    }
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :game-mod:test --tests '*SCP914RecipeLayoutPositionsTest'`
Expected: `BUILD SUCCESSFUL`, 9 tests pass.

- [ ] **Step 5: Run all `game-mod` tests**

Run: `./gradlew :game-mod:test`
Expected: `BUILD SUCCESSFUL`, 19 tests pass across both layout test classes (10 lanes + 9 positions).

- [ ] **Step 6: Commit**

```bash
git add game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayout.java \
        game-mod/src/test/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeLayoutPositionsTest.java
git commit -m "feat(game-mod): add deterministic layered layout for recipe nodes"
```

---

### Task 5: `GraphNode` + `DraggableContainer` port

**Files:**
- Create: `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphNode.java`
- Create: `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/DraggableContainer.java`

**Interfaces:**
- Consumes: `GraphLink`, `GraphLinkRenderer` from Task 1.
- Produces:
  - `public class GraphNode<T>` — Lombok `@Getter @Setter`, fields `String id`, `List<String> parents`, `T data`, `V3 pos`, `V3 size`, `V3 rotation`. Defaults `parents = new ArrayList<>()`, `pos/size/rotation = new V3()`.
  - `public class DraggableContainer<T> extends Mask` with:
    - `public DraggableContainer()`
    - `public void setNodeFactory(Function<T, AbstractElement<?>> factory)`
    - `public void setLinkProvider(Function<List<Connection>, List<GraphLink>> provider)`
    - `public void setMinScale(double)` / `public void setMaxScale(double)`
    - `public void setContextScale(double scale)` / `public void setContextPos(V3 pos)`
    - `public V3 getContextPos()` / `public V3 getContextScale()`
    - `public List<AbstractElement<?>> getNodeElements()`
    - `public List<Connection> getConnections()` (unmodifiable)
    - `public V3 getNodeCenter(AbstractElement<?> element)`
    - `public void focusOn(AbstractElement<?> node, double targetScale)`
    - `public void setNodes(List<GraphNode<T>> nodes)`
    - `public static final class Connection` with `getParent()` / `getChild()`.
  - This is a GL class with no unit tests; verification is compilation plus a
    review read against the port source.

- [ ] **Step 1: Create `GraphNode`**

Create `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphNode.java`:

```java
package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.math.V3;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * A node in a draggable graph: an identity, its placement, and the ids it connects
 * from. Pure data — the element behind it is built by the container's node factory.
 */
@Getter
@Setter
public class GraphNode<T> {

    private String id;
    private List<String> parents = new ArrayList<>();

    private T data;
    private V3 pos = new V3();
    private V3 size = new V3();
    private V3 rotation = new V3();

}
```

- [ ] **Step 2: Create `DraggableContainer`**

Create `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/DraggableContainer.java`:

```java
package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.input.MouseWheelEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.Setter;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A pan-and-zoom viewport for a node graph, ported from simulator-core.
 *
 * <p>Extends {@link Mask}, so children are clipped to the viewport and the node
 * layer sits above the links. Call {@link #setClipsHover(boolean)} with {@code true}
 * or nodes scrolled out of view will still take clicks.
 *
 * <p>The caller supplies elements through {@link #setNodeFactory} and link geometry
 * through {@link #setLinkProvider}; this class owns link rendering, panning, and
 * zooming, and never lays nodes out.
 *
 * <p><strong>Do not set a size on the inner context.</strong> {@link #getNodeCenter}
 * is correct only because the context size stays {@code (0, 0, 0)}; propagating a
 * size there would shift every node position and every link endpoint.
 */
public class DraggableContainer<T> extends Mask {

    private static final double FOCUS_DURATION = 0.25;

    private final Container context;
    private final List<Connection> connections = new ArrayList<>();
    private final GraphLinkRenderer linkRenderer = new GraphLinkRenderer();

    @Setter
    private Function<T, AbstractElement<?>> nodeFactory = o -> new Container();

    /**
     * Turns the current connections into link geometry. Called once per frame with
     * the whole list, so every link renders in a single batched pass.
     */
    @Setter
    private Function<List<Connection>, List<GraphLink>> linkProvider =
            connections -> Collections.<GraphLink>emptyList();

    @Setter
    private double minScale = 0.1;
    @Setter
    private double maxScale = 1.4;

    private V3 minPos = new V3();
    private V3 maxPos = new V3();
    private V3 pressOffset = new V3();
    private V3 pressMousePos = new V3();
    private boolean pressed;

    public DraggableContainer() {
        this.context = new Container().setOriginAndAlign(Relative.CENTER);
        super.addChild(context);

        // Links are emitted from the context's PreRenderEvent, which runs before the
        // node children render, so nodes stay on top of the links.
        context.registerEvent(PreRenderEvent.class, event -> renderConnections());

        registerEvent(MouseWheelEvent.class, event -> {
            if (pressed) {
                return;
            }
            double scale = context.getScale().getX() + event.getDWheel() / 1200d;
            scale = Math.min(Math.max(scale, minScale), maxScale);
            context.setScale(new V3(scale, scale, scale));
        });
    }

    public void setContextScale(double scale) {
        context.setScale(new V3(scale, scale, scale));
    }

    public void setContextPos(V3 pos) {
        context.setPos(pos);
    }

    public V3 getContextPos() {
        return context.getPos();
    }

    public V3 getContextScale() {
        return context.getScale();
    }

    public List<AbstractElement<?>> getNodeElements() {
        return new ArrayList<>(context.getChildren());
    }

    public List<Connection> getConnections() {
        return Collections.unmodifiableList(connections);
    }

    /**
     * Moves the camera so {@code node} sits in the middle of the viewport, zooming to
     * {@code targetScale} on the way. Retained as part of this widget's public API;
     * SCP-914 does not currently call it.
     */
    public void focusOn(AbstractElement<?> node, double targetScale) {
        double scale = Math.min(Math.max(targetScale, minScale), maxScale);
        V3 anchor = getNodeCenter(node);

        V3 from = copyOf(context.getPos());
        V3 fromScale = copyOf(context.getScale());

        updateBounds(scale);

        double targetX = (anchor.getX()) * -scale;
        double targetY = (anchor.getY()) * -scale;
        V3 target = new V3(
                Math.min(Math.max(targetX, minPos.getX()), maxPos.getX()),
                Math.min(Math.max(targetY, minPos.getY()), maxPos.getY()),
                0);

        Animation.play(context, "camera", FOCUS_DURATION, EasingFunc.EASE_OUT_CIRC, (element, progress) -> {
            element.setPos(new V3(
                    from.getX() + (target.getX() - from.getX()) * progress,
                    from.getY() + (target.getY() - from.getY()) * progress,
                    0));
            element.setScale(new V3(
                    fromScale.getX() + (scale - fromScale.getX()) * progress,
                    fromScale.getY() + (scale - fromScale.getY()) * progress,
                    fromScale.getZ() + (scale - fromScale.getZ()) * progress));
        });
    }

    public void setNodes(List<GraphNode<T>> nodes) {
        context.clearChildren();
        connections.clear();

        Map<String, AbstractElement<?>> elements = new LinkedHashMap<>();
        for (GraphNode<T> node : nodes) {
            AbstractElement<?> element = nodeFactory.apply(node.getData())
                    .setId(node.getId())
                    .setPos(node.getPos())
                    .setSize(node.getSize())
                    .setRotation(node.getRotation())
                    .setOriginAndAlign(Relative.CENTER);
            elements.put(node.getId(), element);
        }
        context.addChild(elements.values().toArray(new AbstractElement<?>[0]));

        for (GraphNode<T> node : nodes) {
            AbstractElement<?> child = elements.get(node.getId());
            if (node.getParents() == null) {
                continue;
            }
            for (String parentId : node.getParents()) {
                AbstractElement<?> parent = elements.get(parentId);
                if (parent != null) {
                    connections.add(new Connection(parent, child));
                }
            }
        }

        updateBounds();
    }

    /**
     * Centre of {@code element} in the context's local space.
     *
     * <p>Relies on the context size being {@code (0, 0, 0)}; see the class comment.
     */
    public V3 getNodeCenter(AbstractElement<?> element) {
        return element.getPos()
                .add(context.getSize().multiply(element.getAlign()))
                .add(element.getOffset())
                .subtract(element.getSize().multiply(element.getOrigin()))
                .add(element.getSize().multiply(Relative.CENTER));
    }

    private void renderConnections() {
        // getConnections() wraps the live list rather than copying it, so this is
        // allocation-cheap, and a provider cannot mutate the container's state.
        linkRenderer.render(linkProvider.apply(getConnections()), getAbsoluteAlpha());
    }

    @Override
    public Mask addChild(AbstractElement<?>... elements) {
        context.addChild(elements);
        updateBounds();
        return this;
    }

    /**
     * Pan limits.
     *
     * <p>Ported as-is. The arithmetic uses {@code 1 / scale} where the transform
     * wants {@code scale}, and clamps to a fixed 50 rather than the viewport half
     * size, so the limits widen as the player zooms out. Correcting it needs a
     * decision about context sizing, which {@link #getNodeCenter} makes moot, so it
     * is left alone deliberately rather than half-fixed here.
     */
    private void updateBounds() {
        updateBounds(getContextScale().getX());
    }

    private void updateBounds(double scale) {
        double minX = -150;
        double minY = -150;
        double maxX = 150;
        double maxY = 150;
        for (AbstractElement<?> element : context.getChildren()) {
            V3 pos = element.getPos();
            minX = Math.min(pos.getX(), minX);
            minY = Math.min(pos.getY(), minY);
            maxX = Math.max(pos.getX(), maxX);
            maxY = Math.max(pos.getY(), maxY);
        }
        double scaleFactor = 1 / scale;
        this.maxPos = new V3(minX, minY, 0).multiply(scaleFactor).add(-50, -50, 0).multiply(-1);
        this.minPos = new V3(maxX, maxY, 0).multiply(scaleFactor).add(50, 50, 0).multiply(-1);
    }

    /**
     * Follows the mouse while the left button is held.
     *
     * <p>Gated on hover: the port polled the button unconditionally, which panned the
     * graph even with the cursor outside the mask. The delta is divided by the
     * accumulated scale, since {@code getMousePos()} is in screen space while
     * {@code setPos} is in the parent's scaled space.
     */
    private void updateMove(double mouseX, double mouseY) {
        V3 mouse = GLUtils.getMousePos();

        // Two terms, both needed.
        //
        // isHoveredOrHasHoveredChild, not isHover: hovered elements are keyed by
        // hoverLayer (default 0, one winner per layer, deepest first) and every
        // loser is forced to setHoverState(false). This container's own
        // updateHoverState runs before postRender recurses into children, so a
        // node under the cursor displaces it and bare isHover would stop panning
        // dead over interactive nodes.
        //
        // getHover2d, because the first term is not containment: Mask.clipsHover
        // defaults to false, so a node outside the mask rect is still hoverable.
        // This tests the cursor against the container's own box, fresh, in the
        // same matrix and frame that updateHoverState used.
        if (!isHoveredOrHasHoveredChild() || !getHover2d(mouseX, mouseY)) {
            pressed = false;
            return;
        }

        if (Mouse.isButtonDown(0) && !pressed) {
            pressed = true;
            pressMousePos = mouse;
            pressOffset = context.getPos();
        } else if (!Mouse.isButtonDown(0)) {
            pressed = false;
        }

        if (pressed) {
            // Ported as-is. Chain rule: a context-local point maps to screen
            // t + P*pos + S*p, so d(pos) = d(screen)/P. getAbsoluteScale() is S*P,
            // so the multiply by S cancels S out of it and leaves the parent
            // divisor that setPos needs. Dividing by getAbsoluteScale() alone
            // would be short by a factor of S - a 30% cursor lag at S=1.4,
            // invisible at the S=1 default.
            V3 scale = new V3(1, 1, 1).divide(context.getAbsoluteScale())
                    .multiply(context.getScale());
            V3 offset = mouse.subtract(pressMousePos)
                    .multiply(scale)
                    .add(pressOffset);
            offset = offset.setX(Math.max(Math.min(offset.getX(), maxPos.getX()), minPos.getX()));
            offset = offset.setY(Math.max(Math.min(offset.getY(), maxPos.getY()), minPos.getY()));
            context.setPos(offset);
        }
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        updateMove(mouseX, mouseY);
        super.render(partialTicks, mouseX, mouseY);
    }

    private static V3 copyOf(V3 vector) {
        return new V3(vector.getX(), vector.getY(), vector.getZ());
    }

    /**
     * A parent-child node pair. Exposed so a link provider can build geometry for
     * every connection in one pass.
     */
    public static final class Connection {

        private final AbstractElement<?> parent;
        private final AbstractElement<?> child;

        private Connection(AbstractElement<?> parent, AbstractElement<?> child) {
            this.parent = parent;
            this.child = child;
        }

        public AbstractElement<?> getParent() {
            return parent;
        }

        public AbstractElement<?> getChild() {
            return child;
        }

    }

}
```

- [ ] **Step 3: Compile to verify**

Run: `./gradlew :commons-mod:compileJava`
Expected: `BUILD SUCCESSFUL`. If `Enginex.getTessellator`, `Relative.CENTER`, or
`setOriginAndAlign` fail to resolve, compare the imports against
`gg.cristalix:enginex:5.16.5` — do not upgrade the dependency.

- [ ] **Step 4: Commit**

```bash
git add commons-mod/src/main/java/dev/matswuuu/scp/element/graph/GraphNode.java \
        commons-mod/src/main/java/dev/matswuuu/scp/element/graph/DraggableContainer.java
git commit -m "feat(commons-mod): port DraggableContainer graph viewport"
```

---

### Task 6: Rewire `SCP914RecipeMenu`

**Files:**
- Modify: `game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeMenu.java`

**Interfaces:**
- Consumes: everything from Tasks 1–5.
- Produces: no new public API. `SCP914RecipeMenu.init()`, the constructor, and the
  tab bar / details panel behaviour are unchanged.

- [ ] **Step 1: Replace the tree-panel setup and add the imports**

In `SCP914RecipeMenu.java`, add imports:

```java
import dev.matswuuu.scp.element.graph.DraggableContainer;
import dev.matswuuu.scp.element.graph.ElbowRouter;
import dev.matswuuu.scp.element.graph.GraphLink;
import dev.matswuuu.scp.element.graph.GraphNode;
import dev.matswuuu.scp.map.scp914.SCP914Mode;
```

and delete the now-unused imports `gg.cristalix.enginex.element.Image`,
`gg.cristalix.enginex.element.Rectangle` (if `setupDetailsPanel` no longer needs
it — it does, for the separator, so keep `Rectangle`), `gg.cristalix.enginex.Texture`,
`gg.cristalix.enginex.render.LayeredFrameBuffer`,
`gg.cristalix.enginex.event.input.MouseLeftClickEvent`,
`gg.cristalix.enginex.event.input.MouseWheelEvent`,
`gg.cristalix.enginex.render.util.GLUtils`, and
`gg.cristalix.enginex.color.palette.C7xColor` (already unused).

Change the field declarations to:

```java
    private static final V3 NODE_SIZE = new V3(76, 76);
    private static final double NODE_IMAGE_SIZE = 48;
    private static final double NODE_SPACING_X = 140;
    private static final double NODE_SPACING_Y = 140;
    private static final double MIN_ZOOM = 0.3;
    private static final double MAX_ZOOM = 3.0;
    private static final int TREE_PANEL_WIDTH = 892;
    private static final int TREE_PANEL_HEIGHT = 526;
    private static final int DETAILS_PANEL_WIDTH = 340;
    private static final int DETAILS_PANEL_HEIGHT = 592;

    private static final Color LINE_COLOR_UPGRADE = new Color(0xFF49DF74);
    private static final Color LINE_COLOR_DOWNGRADE = new Color(0xFFE73D4B);

    final SCP914RecipeMenuPayload payload;

    private HorizontalLayout tabBar;
    private DraggableContainer<RecipeEntry> treeContainer;
    private CarvedRectangle detailsPanel;
    private Text itemNameText;
    private VerticalLayout statsLayout;
    private ItemRender previewRender;

    private int selectedTabIndex = 0;
    private Button selectedTab;
```

`LINE_THICKNESS` and the `dragStart` / `dragOffset` / `dragging` fields are gone:
the container owns panning, and the renderer owns line width.

Replace `setupTreePanel()` with:

```java
    private Mask setupTreePanel() {
        treeContainer = new DraggableContainer<>();
        treeContainer.setClipsHover(true);
        treeContainer.setSize(new V3(904, 534));
        treeContainer.setMinScale(MIN_ZOOM);
        treeContainer.setMaxScale(MAX_ZOOM);
        treeContainer.setNodeFactory(this::createNode);
        treeContainer.setLinkProvider(connections -> createLinks());
        return treeContainer;
    }
```

- [ ] **Step 2: Add the node factory and link provider**

Add these methods after `setupDetailsPanel()`:

```java
    private AbstractElement<?> createNode(RecipeEntry entry) {
        RecipeNode node = new RecipeNode(getTemplateName(entry.getInputItem()), entry);
        node.setButtonColor(ButtonColor.GRAY_62);
        node.addChild(new ItemRender(entry.getInputItem())
                .setSize(new V3(NODE_IMAGE_SIZE, NODE_IMAGE_SIZE))
                .setOriginAndAlign(Relative.CENTER));
        node.registerEvent(ButtonLeftActionEvent.class, event -> selectNode(entry));
        node.registerEvent(PreRenderEvent.class, event -> {
            if (node.isHover()) {
                ItemTooltip.update(entry.getInputItem());
            }
        });
        return node;
    }

    /**
     * Builds this frame's link geometry. The connection list is deliberately
     * ignored: lanes come from the recipe data in {@link #currentLanes}, and
     * {@code GraphNode.parents} is left empty so there is only ever one
     * representation of a link.
     */
    private List<GraphLink> createLinks() {
        Map<String, AbstractElement<?>> elementsByName = new HashMap<>();
        for (AbstractElement<?> element : treeContainer.getNodeElements()) {
            elementsByName.put(element.getId(), element);
        }

        // Group lanes by their unordered node pair, so each pair's links share a
        // consistent start node and the lane offsets separate them cleanly.
        Map<String, List<ElbowRouter.Lane>> lanesByPair = new HashMap<>();
        for (SCP914RecipeLayout.Lane lane : currentLanes) {
            AbstractElement<?> from = elementsByName.get(lane.getA());
            AbstractElement<?> to = elementsByName.get(lane.getB());
            if (from == null || to == null) {
                continue;
            }
            String key = lane.getA() + "\u0000" + lane.getB();
            lanesByPair.computeIfAbsent(key, k -> new ArrayList<>()).add(new ElbowRouter.Lane(
                    lane.getMode() == SCP914Mode.UPGRADE ? LINE_COLOR_UPGRADE : LINE_COLOR_DOWNGRADE,
                    lane.isArrowToA(),
                    lane.isArrowToB()));
        }

        List<GraphLink> links = new ArrayList<>();
        for (Map.Entry<String, List<ElbowRouter.Lane>> entry : lanesByPair.entrySet()) {
            int separator = entry.getKey().indexOf('\u0000');
            String a = entry.getKey().substring(0, separator);
            String b = entry.getKey().substring(separator + 1);
            AbstractElement<?> from = elementsByName.get(a);
            AbstractElement<?> to = elementsByName.get(b);
            if (from == null || to == null) {
                continue;
            }
            links.addAll(ElbowRouter.route(
                    treeContainer.getNodeCenter(from),
                    treeContainer.getNodeCenter(to),
                    NODE_SIZE,
                    entry.getValue()));
        }
        return links;
    }
```

Add the backing field next to the other fields:

```java
    private List<SCP914RecipeLayout.Lane> currentLanes = Collections.emptyList();
```

- [ ] **Step 3: Replace `rebuildTree()` and delete the old graph code**

Replace `rebuildTree()` with:

```java
    private void rebuildTree() {
        currentLanes = Collections.emptyList();
        if (selectedTabIndex >= payload.getCategories().size()) {
            treeContainer.setNodes(Collections.<GraphNode<RecipeEntry>>emptyList());
            return;
        }

        RecipeCategory category = payload.getCategories().get(selectedTabIndex);
        List<RecipeEntry> entries = category.getEntries();
        if (entries.isEmpty()) {
            treeContainer.setNodes(Collections.<GraphNode<RecipeEntry>>emptyList());
            return;
        }

        Map<String, Map<SCP914Mode, List<String>>> graph = buildGraph(entries);
        currentLanes = SCP914RecipeLayout.computeLanes(graph);
        Map<String, V3> positions = SCP914RecipeLayout.computePositions(
                graph, NODE_SIZE, NODE_SPACING_X, NODE_SPACING_Y);

        Map<String, RecipeEntry> entryMap = new HashMap<>();
        for (RecipeEntry entry : entries) {
            entryMap.put(getTemplateName(entry.getInputItem()), entry);
        }

        // Products that are not recipe inputs in this tab have no RecipeEntry and
        // cannot be clicked. With the shipped config every product is an input, so
        // this never happens; it would need a payload change to render properly.
        List<GraphNode<RecipeEntry>> nodes = new ArrayList<>();
        for (Map.Entry<String, V3> entry : positions.entrySet()) {
            String name = entry.getKey();
            RecipeEntry recipe = entryMap.get(name);
            if (recipe == null) {
                continue;
            }
            GraphNode<RecipeEntry> node = new GraphNode<>();
            node.setId(name);
            node.setData(recipe);
            node.setPos(entry.getValue());
            node.setSize(NODE_SIZE);
            nodes.add(node);
        }

        // Parents are left empty on purpose: the container builds connections from
        // them, but this menu derives link geometry from currentLanes instead, and
        // populating both would be two representations of one link that can drift.
        treeContainer.setNodes(nodes);
        treeContainer.setContextPos(new V3(0, 0, 0));
        treeContainer.setContextScale(1);

        selectNode(entries.get(0));
    }

    private Map<String, Map<SCP914Mode, List<String>>> buildGraph(List<RecipeEntry> entries) {
        Map<String, Map<SCP914Mode, List<String>>> graph = new LinkedHashMap<>();
        for (RecipeEntry entry : entries) {
            Map<SCP914Mode, List<String>> byMode = graph.computeIfAbsent(
                    getTemplateName(entry.getInputItem()), k -> new LinkedHashMap<>());
            byMode.computeIfAbsent(SCP914Mode.UPGRADE, k -> new ArrayList<>())
                    .addAll(templateNames(entry.getUpgradeOutputs()));
            byMode.computeIfAbsent(SCP914Mode.DOWNGRADE, k -> new ArrayList<>())
                    .addAll(templateNames(entry.getDowngradeOutputs()));
        }
        return graph;
    }

    private static List<String> templateNames(List<ItemStack> items) {
        List<String> names = new ArrayList<>();
        for (ItemStack item : items) {
            names.add(getTemplateName(item));
        }
        return names;
    }
```

Delete these methods entirely: `pairKey`, `buildPairEdges`, `parallelShift`,
`findConnectedComponents`, `layoutComponent`, `computeLayout`, `drawArrow`, the old
`buildGraph`, and the `Edge` class. Keep `RecipeNode` and `getTemplateName`; make
`getTemplateName` `static` so `templateNames` can call it.

- [ ] **Step 4: Compile the module**

Run: `./gradlew :game-mod:compileJava`
Expected: `BUILD SUCCESSFUL`. Expect unused-import warnings; remove any import the
compiler flags. Full clean rebuild, so allow time.

- [ ] **Step 5: Run the test suites**

Run: `./gradlew :commons-mod:test :game-mod:test`
Expected: `BUILD SUCCESSFUL`, 17 tests in `commons-mod` and 19 in `game-mod`.

- [ ] **Step 6: Commit**

```bash
git add game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeMenu.java
git commit -m "feat(game-mod): render SCP-914 recipe links as batched elbows with arrows"
```

- [ ] **Step 7: Manual verification, not automated**

There is no GL context in CI, so this needs a running client. Open the recipe menu
via the world control button and confirm, on the Оружие tab (11 nodes, the densest
graph):

1. Panning by LMB drag on empty background moves the graph, and does not move it when
   the cursor is outside the panel.
2. The wheel zooms between 0.3 and 3.0, and panning still tracks the cursor at a
   non-1.0 zoom. Zoom with the cursor **over a node**, not just over bare background:
   the wheel path is gated on the same two terms as the pan, and a node that takes
   the hover away from the container is the case that dead zone hides. Pan over a
   node at the same time and check both happen on the same frame.
3. Nodes scrolled outside the panel do not react to clicks (the `setClipsHover(true)`
   fix).
4. Every link is one of three shapes: a straight vertical segment between two nodes in
   the same column (the common case — `com-15`→`com-18` on Оружие); a single horizontal
   segment between two nodes in the same BFS row (`ak`↔`mtf-e11-sr` on Оружие,
   `card-5`↔`card-6` on Карты доступа); or an elbow leaving sideways, running across,
   and dropping into the target's top (`card-4`→`card-6` on Карты доступа). Arrowheads
   point down on a vertical leg and on an elbow's last leg, and horizontally on a
   same-row link. No line crosses a node body. The examples are spread over two tabs, so
   switch tabs to see all three shapes.
5. `com-15` and `com-18` show two parallel lines, green and red, arrows pointing
   opposite ways.
6. `ak` and `mtf-e11-sr` show a single green line with an arrowhead at each end.
7. The Патроны tab shows `9x19mm` and `556x45mm` joined by two lines, green and red,
   each with an arrowhead at both ends.
8. Lines do not pass under node buttons. Two lanes' arrowheads overlap by about 2px and
   therefore blend twice, but only during the open animation, while the links fade in.
   That is expected and not a bug; once the fade completes the overlap is gone.
9. Clicking a node still updates the details panel, and hovering still shows the
   tooltip.
10. Switching tabs resets the camera and shows the new tab's graph.

---

## Self-Review

**Spec coverage.** Every spec section maps to a task: architecture and port scope →
Tasks 1–5; the container link seam → Task 5; link model and lane derivation → Task 3;
routing B and geometry → Task 2; link rendering and arrowheads → Task 1; link colours
→ Task 6; port fixes → Task 5; layout determinism → Task 4; edge cases and retained
behaviour → noted inline in Tasks 3, 4, and 6. `focusOn` retained → Task 5 with a
comment. Zoom range → Task 6 sets `MIN_ZOOM`/`MAX_ZOOM` explicitly. Test config →
folded into Tasks 1 and 3, the tasks that need it. No spec section is unimplemented.

**Known deviations from the port, all deliberate.** `renderLine` and the
`BiConsumer` line seam are replaced by `linkProvider` (batching); `Connection`
becomes `public static final` so the menu can read it; `Node` is renamed `GraphNode`;
`updateMove` is hover-gated and scale-corrected; `elements` map is `LinkedHashMap`.

**Design note worth a reviewer's attention.** `SCP914RecipeMenu` leaves
`GraphNode.parents` empty and ignores the connection list its link provider is
handed, because link geometry comes from `currentLanes` — the recipe data is the
only source of truth for a link. `parents` and `getConnections()` are retained on the
container because they are part of the ported widget's generic API and a future
graph may want them. So for this one consumer, `getConnections()` is always empty.
That is intentional, not an oversight. If a reviewer prefers the container to own
link routing, the alternative is a `setConnections(List<Connection>)` entry point at
the cost of one more public method and one more representation of a link.
