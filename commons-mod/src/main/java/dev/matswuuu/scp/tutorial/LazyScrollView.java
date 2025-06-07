package dev.matswuuu.scp.tutorial;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.input.MouseWheelEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LazyScrollView<T extends AbstractLayout<T>> extends VerticalScrollView<T> {

    Supplier<Boolean> loadSupplier;

    long lastScrollTime;

    @Setter
    boolean scrollLocked;

    @Getter
    List<AbstractElement<?>> newElements = new ArrayList<>();

    public LazyScrollView(Class<T> layoutClass, Supplier<Boolean> loadSupplier) {
        super(layoutClass);
        this.loadSupplier = loadSupplier;

        initializeScrollView();
        registerEvents();
    }

    private void initializeScrollView() {
        clearEventListeners(MouseWheelEvent.class);
        setOriginAndAlign(Relative.TOP);

        setSize(new V3(1244, 500, 0));
        setInteractive(true);

        handle.setColor(Palette.getHoverColor(Palette.BACKGROUND_COLOR).alpha(1));
        bar.setColor(Palette.BACKGROUND_COLOR);

        handle.setSizeX(6);
        bar.setSize(new V3(6, 896, 0));

//        bar.setPos(new V3(-26, 0, 0));
        scrollStep = 250;

//        handle.setEnabled(false);
//        bar.setEnabled(false);
    }

    private void registerEvents() {
        registerEvent(MouseWheelEvent.class, event -> handleMouseWheel(event.getDWheel()));
    }

    public void handleMouseWheel(int wheelDelta) {
        long currentTime = Instant.now().toEpochMilli();
        if (currentTime - lastScrollTime <= 55 || handle.isLeftPressed()) return;

        lastScrollTime = currentTime;
        int scrollSteps = wheelDelta / -120;
        double progressStep = scrollStep / getLayoutMaxOffset();

        if (Animation.hasAnimation(this, "scroll")) {
            animateScrollOffset -= scrollProgress - animateStartScrollProgress;
        } else {
            animateScrollOffset = 0;
        }

        animateStartScrollProgress = scrollProgress;
        animateScrollOffset = Math.max(Math.min(animateStartScrollProgress + animateScrollOffset + progressStep * scrollSteps, 1), 0) - animateStartScrollProgress;

        if (animateScrollOffset == 0) {
            Animation.stop(this, "scroll");
            if (scrollLocked) return;

            if (shouldLoadMore()) {
                requestMoreContent();
            }
            return;
        }

        Animation.play(this, "scroll", 0.26, (element, progress) ->
            scrollProgress = animateStartScrollProgress + animateScrollOffset * progress
        ).onComplete(e -> {
            if (scrollLocked) return;
            if (shouldLoadMore()) {
                requestMoreContent();
            }
        });
    }

    public void reverseScrollPosition() {
        Animation.stop(this, "scroll");
        scrollLocked = true;

        double currentOffset = getLayoutMaxOffset();
        double scrollPosition = scrollProgress * currentOffset;

        if (!newElements.isEmpty()) {
            for (AbstractElement<?> element : newElements) {
                addChild(layout.getChildren().size(), element);
            }
            newElements.clear();
        }

        double newMaxOffset = getLayoutMaxOffset();
        scrollProgress = scrollPosition / newMaxOffset;

        scrollLocked = false;
    }

    @Override
    public void calculateScrollProgress(double maxHandlePos, double mouseX, double mouseY) {
        super.calculateScrollProgress(maxHandlePos, mouseX, mouseY);

        if (scrollLocked) return;

        if (shouldLoadMore() && !scrollLocked) {
            requestMoreContent();
            handle.mouseRelease(0);
        }
    }

    private void requestMoreContent() {
        boolean loaded = loadSupplier.get();
        if (!loaded) {
            scrollLocked = true;
        }
    }

    private boolean shouldLoadMore() {
        return Math.abs(layout.getPos().getY()) >= getLayoutMaxOffset() - 350 && !scrollLocked;
    }

}
