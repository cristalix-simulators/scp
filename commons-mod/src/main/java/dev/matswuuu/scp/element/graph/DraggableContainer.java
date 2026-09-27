package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.mask.Mask;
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
 *
 * <p><strong>Do set a size on this container.</strong> The pan and zoom gates both
 * keep a {@link #getHover2d} term, and that term tests the cursor against this
 * element's own box, which {@code getHover2d} derives from {@code size} and the
 * absolute scale. A container left at the default {@code (0, 0, 0)} therefore
 * contains nothing: the second term is always false and the viewport never pans or
 * zooms, whatever the node layer says.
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
     * the whole list, so the list reaches the renderer in one call. That is one
     * <em>draw</em> per pass, not one draw: the renderer batches the list twice,
     * once for the {@code GL_QUADS} bodies and once for the {@code GL_TRIANGLES}
     * arrowheads.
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
    // The render-time mouse position. wheel(int) carries no coordinates, so the
    // containment term in the zoom gate has to read them from somewhere; these are
    // the same two doubles updateMove and updateHoverState already used for this
    // element, from the last render, so the gate sees the same frame's mouse.
    private double lastMouseX;
    private double lastMouseY;

    public DraggableContainer() {
        this.context = new Container().setOriginAndAlign(Relative.CENTER);
        super.addChild(context);

        // Links are emitted from the context's PreRenderEvent, which runs before the
        // node children render, so nodes stay on top of the links.
        context.registerEvent(PreRenderEvent.class, event -> renderConnections());
    }

    /**
     * Zooms by one wheel notch, clamped to [{@link #minScale}, {@link #maxScale}].
     *
     * <p>Split out of {@link #wheel(int)} so the gate and the arithmetic are
     * separate: the gate is why the arithmetic exists at all, and a future
     * programmatic zoom wants the arithmetic without the gate.
     */
    private void applyZoom(int dWheel) {
        if (pressed) {
            return;
        }
        double scale = context.getScale().getX() + dWheel / 1200d;
        scale = Math.min(Math.max(scale, minScale), maxScale);
        context.setScale(new V3(scale, scale, scale));
    }

    /**
     * Zooms when the cursor is over the viewport, and forwards the notch to the
     * children either way.
     *
     * <p>Overridden rather than served by a registered
     * {@link gg.cristalix.enginex.event.input.MouseWheelEvent} listener, because
     * {@code AbstractElement.wheel} only fires a registered event
     * {@code if (isHover())}. This container claims hover layer 0 before
     * {@code postRender} recurses into the node children, and
     * {@code InteractionManager} awards that layer to one element, deepest first,
     * forcing the loser to {@code setHoverState(false)} — so any node under the
     * cursor takes the hover away and the listener would never run. That is the
     * same displacement {@link #updateMove} already works around, and it made
     * zooming dead over a node while panning over one worked.
     *
     * <p>The gate has the same two terms as {@code updateMove} for the same
     * reason, and it keeps both: {@code isHoveredOrHasHoveredChild()} alone would
     * let a node outside the mask rect start a zoom from outside the viewport, and
     * {@link #getHover2d} alone would stop the zoom the moment the cursor is over a
     * node. {@code getHover2d} needs coordinates and {@code wheel(int)} has none,
     * hence {@link #lastMouseX}/{@link #lastMouseY}.
     *
     * <p>{@code super.wheel(dWheel)} still recurses into the children, which is
     * what that path is for: with the wheel registration gone there is nothing left
     * for it to fire here, and a node that listens for the wheel must keep getting
     * it.
     */
    @Override
    public void wheel(int dWheel) {
        if (isHoveredOrHasHoveredChild() && getHover2d(lastMouseX, lastMouseY)) {
            applyZoom(dWheel);
            return;
        }
        super.wheel(dWheel);
    }

    public void setContextScale(double scale) {
        // Clamped like the wheel and focusOn paths, and not only for symmetry:
        // updateBounds divides by this value, so an unclamped 0 makes both pan
        // bounds infinite and the next drag is unconstrained.
        double clamped = Math.min(Math.max(scale, minScale), maxScale);
        context.setScale(new V3(clamped, clamped, clamped));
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
     * <p>The gate has two terms, because neither alone is the containment we want.
     * {@code isHoveredOrHasHoveredChild()} is true over the container or any node:
     * enginex awards a hover to one element per hover layer, so a node deeper than this
     * container would otherwise force {@code isHover()} false and kill the drag the
     * moment the cursor crossed a node. But {@link Mask} does not clip hover unless the
     * caller passes {@code true} to {@link #setClipsHover(boolean)}, so on its own that
     * term also lets a node outside the mask rect start a drag from outside the
     * viewport. {@code getHover2d} supplies that missing half. Together: a drag runs
     * when the cursor is within the mask's own rect, and the drag may have begun on a
     * node.
     *
     * <p>{@code getMousePos()} is in screen space and {@code setPos} is in the parent's
     * scaled space, so the delta is divided by the parent's absolute scale. That is
     * {@code getAbsoluteScale()} with this container's own scale divided back out.
     */
    private void updateMove(double mouseX, double mouseY) {
        V3 mouse = GLUtils.getMousePos();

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
            V3 scale = new V3(1, 1, 1).divide(context.getAbsoluteScale()).multiply(context.getScale());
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
        lastMouseX = mouseX;
        lastMouseY = mouseY;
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
