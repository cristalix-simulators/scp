package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.element.AbstractElement;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The pan and zoom gates both open on {@code isMouseOverViewport}, whose first term is
 * {@code isHoveredOrHasHoveredChild()}. That first term can be satisfied by a hovered
 * node — the node is a {@code Button} and registers {@code ButtonLeftActionEvent}, so
 * enginex marks it interactive — but on the viewport's own empty space only
 * {@code this.isHover()} is left, and {@code AbstractElement.updateHoverState} resolves
 * hover to {@code false} for any element that is not interactive.
 *
 * <p>A non-interactive viewport therefore takes no hover of its own, the gate stays shut
 * between nodes, and pressing empty space pans nothing. These tests pin the
 * interactivity the gate depends on, which is the part of the contract that is headless:
 * whether a given cursor point is inside the viewport needs a GL modelview matrix, but
 * whether the viewport is <em>able</em> to be hovered does not.
 */
class DraggableContainerHoverTest {

    @Test
    void viewportTakesHoverOnItsOwnRectangle() {
        assertThat(isInteractive(new DraggableContainer<>()))
                .as("a pan/zoom gate built on isHoveredOrHasHoveredChild() can only open")
                .isTrue();
    }

    @Test
    void emptyViewportStillTakesHover() {
        // The reported case: nothing to press but the empty background. With no node
        // child hovered, the gate has this element's own hover and nothing else.
        DraggableContainer<String> viewport = new DraggableContainer<>();

        assertThat(viewport.getNodeElements()).isEmpty();
        assertThat(isInteractive(viewport)).isTrue();
    }

    /**
     * {@code AbstractElement.isInteractive()} is {@code interactive || Enginex.isDebugLayers()},
     * and the second term dereferences the client singleton — so a headless test reads the
     * flag the setter writes instead. The field is enginex's own {@code interactive}, the
     * one {@code setInteractive} assigns and {@code updateHoverState} reads.
     */
    private static boolean isInteractive(AbstractElement<?> element) {
        try {
            Field field = AbstractElement.class.getDeclaredField("interactive");
            field.setAccessible(true);
            return field.getBoolean(element);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("enginex no longer declares AbstractElement.interactive", e);
        }
    }

}
