package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.element.AbstractMenu;
import dev.matswuuu.scp.element.graph.DraggableContainer;
import dev.matswuuu.scp.element.graph.ElbowRouter;
import dev.matswuuu.scp.element.graph.GraphLink;
import dev.matswuuu.scp.element.graph.GraphNode;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.map.scp914.SCP914Mode;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuPayload;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuPayload.RecipeCategory;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuPayload.RecipeEntry;
import dev.matswuuu.scp.tooltip.ItemTooltip;
import dev.matswuuu.scp.util.SCPChannel;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.*;

public class SCP914RecipeMenu extends AbstractMenu {

    private static final V3 NODE_SIZE = new V3(76, 76);
    private static final double NODE_IMAGE_SIZE = 48;
    private static final double NODE_SPACING_X = 140;
    private static final double NODE_SPACING_Y = 140;
    private static final double MIN_ZOOM = 0.3;
    private static final double MAX_ZOOM = 3.0;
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

    private List<SCP914RecipeLayout.Lane> currentLanes = Collections.emptyList();

    public SCP914RecipeMenu(SCP914RecipeMenuPayload payload) {
        this.payload = payload;

        CarvedRectangle tabBar = setupTabBar();
        Mask treePanel = setupTreePanel();
        CarvedRectangle detailsBlock = setupDetailsPanel();

        VerticalLayout leftBlock = new VerticalLayout()
                .addChild(tabBar, treePanel);

        HorizontalLayout content = new HorizontalLayout()
                .addChild(leftBlock, detailsBlock);
        getRootElement()
                .addChild(content);
        setHeader("SCP-914 «Часовой механизм»");

        if (!payload.getCategories().isEmpty()) {
            selectTab(0);
        }
    }

    private CarvedRectangle setupTabBar() {
        this.tabBar = new HorizontalLayout()
                .setSpacing(8)
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);

        List<RecipeCategory> categories = payload.getCategories();
        for (int i = 0; i < categories.size(); i++) {
            RecipeCategory category = categories.get(i);
            int index = i;
            Button tab = new Button(category.getName())
                    .setButtonColor(ButtonColor.GRAY_62)
                    .setCarveSize(2)
                    .setSizeY(30);
            tab.registerEvent(ButtonLeftActionEvent.class, event -> {
                if (selectedTab != null) {
                    selectedTab.setActiveInstant(true);
                    Animation.stop(selectedTab);
                    selectedTab.setOutlineColor(null);
                }
                selectedTab = tab;
                selectedTab.setActiveInstant(false);
                Animation.stop(selectedTab);
                selectedTab.setOutlineColor(Palette.BLUE);
                selectTab(index);
            });
            tabBar.addChild(tab);
        }

        return new CarvedRectangle()
                .setCarveCorners(true, false, false, false)
                .setCarveOutlines(true, true, false, true)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .setSize(new V3(904, 58))
                .addChild(tabBar);
    }

    private Mask setupTreePanel() {
        treeContainer = new DraggableContainer<>();
        treeContainer.setClipsHover(true);
        treeContainer.setCarveCorners(false, false, false, true);
        treeContainer.setSize(new V3(904, 534));
        treeContainer.setColor(AbstractMenu.BACKGROUND_COLOR);
        treeContainer.setMinScale(MIN_ZOOM);
        treeContainer.setMaxScale(MAX_ZOOM);
        treeContainer.setNodeFactory(this::createNode);
        treeContainer.setLinkProvider(connections -> createLinks());
        return treeContainer;
    }

    private CarvedRectangle setupDetailsPanel() {
        Rectangle separator = new Rectangle()
                .setColor(Palette.GRAY_62)
                .setSize(new V3(312, 2));

        previewRender = new ItemRender()
                .setSize(new V3(200, 200))
                .setOriginAndAlign(Relative.CENTER);
        Container itemContainer = new Container()
                .setSize(new V3(312, 200))
                .addChild(previewRender);

        itemNameText = new Text()
                .setScale(1.16)
                .setFont(Font.MINECRAFT_FIVE)
                .setOriginAndAlign(Relative.CENTER);
        Container nameContainer = new Container()
                .setSize(new V3(312, 16))
                .addChild(itemNameText);

        statsLayout = new VerticalLayout()
                .setSpacing(14);

        VerticalLayout innerLayout = new VerticalLayout()
                .setSpacing(14)
                .setInset(14)
                .addChild(itemContainer, separator.clone(), nameContainer, separator.clone(), statsLayout);

        detailsPanel = new CarvedRectangle()
                .setCarveCorners(false, true, true, false)
                .setCarveOutlines(true, true, true, false)
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(DETAILS_PANEL_WIDTH, DETAILS_PANEL_HEIGHT))
                .addChild(innerLayout);

        return detailsPanel;
    }

    /**
     * Builds the element behind one graph node.
     *
     * <p>{@code entry} is null for a product that is not a recipe input in this
     * tab. That node still exists, so the graph keeps its shape, but it has no
     * item to draw and nothing to click or tooltip. A null payload is safe here:
     * the container only hands {@code data} to this factory and does nothing
     * else with it.
     */
    private AbstractElement<?> createNode(RecipeEntry entry) {
        ItemStack item = entry == null ? null : entry.getInputItem();
        RecipeNode node = new RecipeNode(item == null ? null : getTemplateName(item), entry);
        node.setButtonColor(ButtonColor.GRAY_62);
        node.addChild((item == null ? new ItemRender() : new ItemRender(item))
                .setSize(new V3(NODE_IMAGE_SIZE, NODE_IMAGE_SIZE))
                .setOriginAndAlign(Relative.CENTER));
        if (entry != null) {
            node.registerEvent(ButtonLeftActionEvent.class, event -> selectNode(entry));
            node.registerEvent(PreRenderEvent.class, event -> {
                if (node.isHover()) {
                    ItemTooltip.update(item);
                }
            });
        }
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

        // Group lanes by their unordered node pair, so each pair's links leave from
        // one source and the lane offsets separate them cleanly. The layout's own
        // lanes are kept rather than router lanes: a lane's arrow flags still have
        // to be mapped onto the link's start and end, and that mapping is not known
        // until the pair's source is.
        Map<String, List<SCP914RecipeLayout.Lane>> lanesByPair = new HashMap<>();
        for (SCP914RecipeLayout.Lane lane : currentLanes) {
            if (elementsByName.get(lane.getA()) == null || elementsByName.get(lane.getB()) == null) {
                continue;
            }
            String key = lane.getA() + "\u0000" + lane.getB();
            lanesByPair.computeIfAbsent(key, k -> new ArrayList<>()).add(lane);
        }

        List<GraphLink> links = new ArrayList<>();
        for (Map.Entry<String, List<SCP914RecipeLayout.Lane>> entry : lanesByPair.entrySet()) {
            int separator = entry.getKey().indexOf('\u0000');
            AbstractElement<?> elementA = elementsByName.get(entry.getKey().substring(0, separator));
            AbstractElement<?> elementB = elementsByName.get(entry.getKey().substring(separator + 1));
            V3 centerA = treeContainer.getNodeCenter(elementA);
            V3 centerB = treeContainer.getNodeCenter(elementB);
            boolean sourceIsB = sourceIsB(centerA.getY(), centerB.getY());

            List<ElbowRouter.Lane> lanes = new ArrayList<>(entry.getValue().size());
            for (SCP914RecipeLayout.Lane lane : entry.getValue()) {
                boolean[] flags = linkArrowFlags(sourceIsB, lane.isArrowToA(), lane.isArrowToB());
                lanes.add(new ElbowRouter.Lane(
                        lane.getMode() == SCP914Mode.UPGRADE ? LINE_COLOR_UPGRADE : LINE_COLOR_DOWNGRADE,
                        flags[0],
                        flags[1]));
            }

            links.addAll(ElbowRouter.route(
                    sourceIsB ? centerB : centerA,
                    sourceIsB ? centerA : centerB,
                    NODE_SIZE,
                    lanes));
        }
        return links;
    }

    /**
     * Whether a node pair's second endpoint, {@code b}, is the link's source.
     *
     * <p>A link leaves the earlier layer and enters the later one, and the layout
     * turns a layer index into Y, so the smaller Y is the source. That is not the
     * order {@link SCP914RecipeLayout} gives its two endpoints: {@code a} and
     * {@code b} are the alphabetically first and second names of the pair, which
     * is only sometimes the earlier layer, so roughly half of all pairs are the
     * other way round.
     *
     * <p>Reads the two positions and nothing else, never a lane, so both lanes of a
     * pair agree on the source and stay parallel. Equal Ys, which is a same-row
     * pair, keep the alphabetical order, so that shape's shared geometry is left as
     * it was.
     *
     * <p>Package-private rather than private so the same-package test can reach it:
     * {@code createLinks} builds enginex elements and cannot be called headless, so
     * this and {@link #linkArrowFlags} are the whole decision and are covered
     * directly instead.
     */
    static boolean sourceIsB(double yA, double yB) {
        return yB < yA;
    }

    /**
     * Maps a lane's arrow flags onto the start and end of the link built from it.
     *
     * <p>The two flag pairs are named for different things. {@code arrowToA} and
     * {@code arrowToB} say the flag points at the node the layout called A and B;
     * the router's start and end say it points at the link's first and last point.
     * With A as the source, A's flag is the start's; with B as the source the link
     * runs B to A, so B's flag becomes the start flag and A's the end flag. Pairing
     * the names up straight instead would leave every arrowhead on the swapped half
     * of the graph pointing at the wrong node while the link still looked
     * correctly drawn.
     *
     * <p>Package-private for the same reason as {@link #sourceIsB}.
     *
     * @return {@code {arrowAtStart, arrowAtEnd}}
     */
    static boolean[] linkArrowFlags(boolean sourceIsB, boolean arrowToA, boolean arrowToB) {
        return sourceIsB
                ? new boolean[]{arrowToB, arrowToA}
                : new boolean[]{arrowToA, arrowToB};
    }

    private void selectTab(int index) {
        selectedTabIndex = index;
        rebuildTree();
    }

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

        // A product that is not a recipe input *in this tab* has no RecipeEntry, so
        // it gets a blank, inert node rather than no node at all: dropping it would
        // leave a silent hole in the graph, and its links with it. The load-bearing
        // property is per-tab, not global — the shipped config has every product as
        // an input in the same tab, so this never fires, but a cross-category recipe
        // would break it and would need a payload schema change to render properly,
        // which is out of scope here.
        List<GraphNode<RecipeEntry>> nodes = new ArrayList<>();
        for (Map.Entry<String, V3> entry : positions.entrySet()) {
            GraphNode<RecipeEntry> node = new GraphNode<>();
            node.setId(entry.getKey());
            // Null for the product-only case above; createNode handles it.
            node.setData(entryMap.get(entry.getKey()));
            node.setPos(entry.getValue());
            node.setSize(NODE_SIZE);
            nodes.add(node);
        }

        // The camera is reset before the nodes arrive, not after: setNodes derives
        // the pan limits from the context's current scale, so resetting afterwards
        // would leave them computed for the outgoing tab's zoom.
        treeContainer.setContextPos(new V3(0, 0, 0));
        treeContainer.setContextScale(1);

        // Parents are left empty on purpose: the container builds connections from
        // them, but this menu derives link geometry from currentLanes instead, and
        // populating both would be two representations of one link that can drift.
        treeContainer.setNodes(nodes);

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

    private static class RecipeNode extends Button {
        final String name;
        final RecipeEntry entry;

        RecipeNode(String name, RecipeEntry entry) {
            this.name = name;
            this.entry = entry;
        }
    }

    private void selectNode(RecipeEntry entry) {
        ItemStack itemStack = entry.getInputItem();

        previewRender.setItem(itemStack);
        itemNameText.setValue(itemStack.getDisplayName());

        statsLayout.clearChildren();
        List<String> lore = ItemTooltip.getLore(itemStack);
        for (String line : lore) {
            statsLayout.addChild(new Text(line).setClientAutoSkip(312 / 2D));
        }
    }

    private static String getTemplateName(ItemStack itemStack) {
        NBTTagCompound nbt = itemStack.getTagCompound();
        if (nbt != null && nbt.hasKey(SCPNBT.NAME)) {
            return nbt.getString(SCPNBT.NAME);
        }
        return itemStack.getDisplayName();
    }

    public static void init() {
        MessageService.registerListener(
                SCP914RecipeMenuPayload.class, SCPChannel.SCP_914_RECIPE_MENU_OPEN,
                payload -> new SCP914RecipeMenu(payload).open()
        );
    }

}
