package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.element.AbstractMenu;
import dev.matswuuu.scp.item.SCPNBT;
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
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.Texture;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.event.input.MouseWheelEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.LayeredFrameBuffer;
import gg.cristalix.enginex.render.util.GLUtils;

import java.util.*;

public class SCP914RecipeMenu extends AbstractMenu {

    private static final V3 NODE_SIZE = new V3(76, 76);
    private static final double NODE_IMAGE_SIZE = 48;
    private static final double NODE_SPACING_X = 140;
    private static final double NODE_SPACING_Y = 140;
    private static final int TREE_PANEL_WIDTH = 892;
    private static final int TREE_PANEL_HEIGHT = 526;
    private static final int DETAILS_PANEL_WIDTH = 340;
    private static final int DETAILS_PANEL_HEIGHT = 592;

    private static final Color LINE_COLOR_UPGRADE = new Color(0xFF49DF74);
    private static final Color LINE_COLOR_DOWNGRADE = new Color(0xFFE73D4B);
    private static final double LINE_THICKNESS = 2;

    final SCP914RecipeMenuPayload payload;

    private HorizontalLayout tabBar;
    private Container treeContainer;
    private CarvedRectangle detailsPanel;
    private Text itemNameText;
    private VerticalLayout statsLayout;
    private ItemRender previewRender;

    private int selectedTabIndex = 0;
    private Button selectedTab;
    private V3 dragStart = new V3(0, 0, 0);
    private V3 dragOffset = new V3(0, 0, 0);
    private boolean dragging;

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
        treeContainer = new Container()
                .setSize(new V3(TREE_PANEL_WIDTH * 3, TREE_PANEL_HEIGHT * 3));

        treeContainer.registerEvent(MouseLeftClickEvent.class, event -> {
            dragging = true;
            dragStart = GLUtils.getMousePos();
            dragOffset = treeContainer.getPos();
        });

        treeContainer.registerEvent(PreRenderEvent.class, event -> {
            if (dragging && treeContainer.isLeftPressed()) {
                V3 current = GLUtils.getMousePos();
                V3 delta = current.subtract(dragStart);
                treeContainer.setPos(dragOffset.add(delta));
            } else {
                dragging = false;
            }
        });

        treeContainer.registerEvent(MouseWheelEvent.class, event -> {
            double factor = event.getDWheel() < 0 ? 0.9 : 1.1;
            double currentScale = treeContainer.getScale().getX();
            double newScale = Math.max(0.3, Math.min(3.0, currentScale * factor));
            treeContainer.setScale(new V3(newScale, newScale, 1));
        });

        return new Mask()
                .setCarveCorners(false, false, false, true)
                .setSize(new V3(904, 534))
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .addChild(treeContainer);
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

    private void selectTab(int index) {
        selectedTabIndex = index;
        rebuildTree();
    }

    private void rebuildTree() {
        treeContainer.clearChildren();
        treeContainer.setPos(new V3(0, 0, 0));
        treeContainer.setScale(new V3(1, 1, 1));

        if (selectedTabIndex >= payload.getCategories().size()) return;

        RecipeCategory category = payload.getCategories().get(selectedTabIndex);
        List<RecipeEntry> entries = category.getEntries();
        if (entries.isEmpty()) return;

        Map<String, List<Edge>> graph = buildGraph(entries);
        Map<String, V3> positions = computeLayout(graph);

        Map<String, RecipeEntry> entryMap = new HashMap<>();
        for (RecipeEntry entry : entries) {
            entryMap.put(getTemplateName(entry.getInputItem()), entry);
        }

        double half = NODE_SIZE.getX() / 2.0;

        Map<String, List<Edge>> pairEdges = buildPairEdges(graph);

        for (Map.Entry<String, List<Edge>> e : graph.entrySet()) {
            V3 parentPos = positions.get(e.getKey());
            if (parentPos == null) continue;
            for (Edge edge : e.getValue()) {
                V3 childPos = positions.get(edge.name);
                if (childPos == null) continue;

                double ccX = childPos.getX() + half;
                double ccY = childPos.getY() + half;
                double pcX = parentPos.getX() + half;
                double pcY = parentPos.getY() + half;
                double dx = pcX - ccX;
                double dy = pcY - ccY;
                double dist = Math.sqrt(dx * dx + dy * dy);
                if (dist < 2) continue;

                V3 shift = parallelShift(e.getKey(), edge, positions, pairEdges);
                ccX += shift.getX();
                ccY += shift.getY();

                double angle = Math.toDegrees(Math.atan2(pcY - ccY, pcX - ccX));

                Color lineColor = edge.upgrade ? LINE_COLOR_UPGRADE : LINE_COLOR_DOWNGRADE;
                Rectangle line = new Rectangle()
                        .setSize(new V3(dist, LINE_THICKNESS))
                        .setOrigin(new V3(0, 0.5))
                        .setPos(new V3(ccX, ccY))
                        .setRotation(new V3(0, 0, angle))
                        .setColor(lineColor.alpha(0.9))
                        .setInteractive(false);
                treeContainer.addChild(line);
            }
        }

        Map<String, RecipeNode> nodeMap = new HashMap<>();
        for (Map.Entry<String, V3> e : positions.entrySet()) {
            String name = e.getKey();
            V3 pos = e.getValue();
            RecipeEntry entry = entryMap.get(name);

            RecipeNode node = new RecipeNode(name, entry);
            node.setButtonColor(ButtonColor.GRAY_62);
            node.setSize(NODE_SIZE);
            node.setPos(pos);

            ItemStack itemStack = entry != null ? entry.getInputItem() : null;
            ItemRender itemRender = itemStack != null
                    ? new ItemRender(itemStack).setSize(new V3(NODE_IMAGE_SIZE, NODE_IMAGE_SIZE)).setOriginAndAlign(Relative.CENTER)
                    : new ItemRender().setSize(new V3(NODE_IMAGE_SIZE, NODE_IMAGE_SIZE)).setOriginAndAlign(Relative.CENTER);
            node.addChild(itemRender);

            if (entry != null) {
                node.registerEvent(ButtonLeftActionEvent.class, event -> selectNode(entry));
                node.registerEvent(PreRenderEvent.class, event -> {
                    if (node.isHover()) {
                        ItemTooltip.update(entry.getInputItem());
                    }
                });
            }

            nodeMap.put(name, node);
            treeContainer.addChild(node);
        }

        for (Map.Entry<String, List<Edge>> e : graph.entrySet()) {
            V3 parentPos = positions.get(e.getKey());
            if (parentPos == null) continue;
            for (Edge edge : e.getValue()) {
                V3 childPos = positions.get(edge.name);
                if (childPos == null) continue;

                double ccX = childPos.getX() + half;
                double ccY = childPos.getY() + half;
                double pcX = parentPos.getX() + half;
                double pcY = parentPos.getY() + half;
                double dx = pcX - ccX;
                double dy = pcY - ccY;
                double len = Math.sqrt(dx * dx + dy * dy);
                if (len < 1) continue;
                double nx = dx / len;
                double ny = dy / len;

                V3 shift = parallelShift(e.getKey(), edge, positions, pairEdges);
                ccX += shift.getX();
                ccY += shift.getY();

                double arrowX = ccX + nx * NODE_SIZE.getX() / 2;
                double arrowY = ccY + ny * NODE_SIZE.getY() / 2;

                Color arrowColor = edge.upgrade ? LINE_COLOR_UPGRADE : LINE_COLOR_DOWNGRADE;
                drawArrow(arrowX, arrowY, pcX, pcY, arrowColor.alpha(0.9));
            }
        }

        if (!entries.isEmpty()) {
            selectNode(entries.get(0));
        }
    }

    private static class Edge {
        final String name;
        final boolean upgrade;

        Edge(String name, boolean upgrade) {
            this.name = name;
            this.upgrade = upgrade;
        }
    }

    private static class RecipeNode extends Button {
        final String name;
        final RecipeEntry entry;

        RecipeNode(String name, RecipeEntry entry) {
            this.name = name;
            this.entry = entry;
        }
    }

    private static String pairKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "\u0000" + b : b + "\u0000" + a;
    }

    private static Map<String, List<Edge>> buildPairEdges(Map<String, List<Edge>> graph) {
        Map<String, List<Edge>> pairEdges = new HashMap<>();
        for (Map.Entry<String, List<Edge>> e : graph.entrySet()) {
            for (Edge edge : e.getValue()) {
                String key = pairKey(e.getKey(), edge.name);
                pairEdges.computeIfAbsent(key, k -> new ArrayList<>()).add(edge);
            }
        }
        return pairEdges;
    }

    private V3 parallelShift(String parent, Edge edge, Map<String, V3> positions, Map<String, List<Edge>> pairEdges) {
        String key = pairKey(parent, edge.name);
        List<Edge> pair = pairEdges.get(key);
        if (pair == null || pair.size() < 2) return new V3();
        int idx = pair.indexOf(edge);
        double offset = (idx - (pair.size() - 1) / 2.0) * 8;
        int sep = key.indexOf('\u0000');
        V3 a = positions.get(key.substring(0, sep));
        V3 b = positions.get(key.substring(sep + 1));
        if (a == null || b == null) return new V3();
        double dxs = b.getX() - a.getX();
        double dys = b.getY() - a.getY();
        double plen = Math.sqrt(dxs * dxs + dys * dys);
        if (plen < 1) return new V3();
        return new V3(-dys / plen * offset, dxs / plen * offset);
    }

    private Map<String, List<Edge>> buildGraph(List<RecipeEntry> entries) {
        Map<String, List<Edge>> graph = new LinkedHashMap<>();
        for (RecipeEntry entry : entries) {
            String inputName = getTemplateName(entry.getInputItem());
            List<Edge> outputs = new ArrayList<>();
            for (ItemStack output : entry.getUpgradeOutputs()) {
                outputs.add(new Edge(getTemplateName(output), true));
            }
            for (ItemStack output : entry.getDowngradeOutputs()) {
                outputs.add(new Edge(getTemplateName(output), false));
            }
            graph.computeIfAbsent(inputName, k -> new ArrayList<>()).addAll(outputs);
        }
        return graph;
    }

    private List<Set<String>> findConnectedComponents(Map<String, List<Edge>> graph) {
        Map<String, Set<String>> adjacency = new HashMap<>();
        for (Map.Entry<String, List<Edge>> e : graph.entrySet()) {
            String parent = e.getKey();
            adjacency.computeIfAbsent(parent, k -> new HashSet<>());
            for (Edge edge : e.getValue()) {
                adjacency.get(parent).add(edge.name);
                adjacency.computeIfAbsent(edge.name, k -> new HashSet<>()).add(parent);
            }
        }

        Set<String> visited = new HashSet<>();
        List<Set<String>> components = new ArrayList<>();
        for (String node : adjacency.keySet()) {
            if (visited.contains(node)) continue;
            Set<String> component = new LinkedHashSet<>();
            Deque<String> stack = new ArrayDeque<>();
            stack.push(node);
            visited.add(node);
            while (!stack.isEmpty()) {
                String current = stack.pop();
                component.add(current);
                for (String neighbor : adjacency.getOrDefault(current, Collections.emptySet())) {
                    if (visited.add(neighbor)) stack.push(neighbor);
                }
            }
            components.add(component);
        }
        return components;
    }

    private Map<String, V3> layoutComponent(Set<String> component, Map<String, List<Edge>> graph) {
        Set<String> targets = new HashSet<>();
        for (String node : component) {
            for (Edge edge : graph.getOrDefault(node, Collections.emptyList())) {
                if (component.contains(edge.name)) targets.add(edge.name);
            }
        }

        List<String> compRoots = new ArrayList<>();
        for (String node : component) {
            if (!targets.contains(node)) compRoots.add(node);
        }
        if (compRoots.isEmpty() && !component.isEmpty()) {
            compRoots.add(component.iterator().next());
        }

        Map<String, Integer> layerMap = new HashMap<>();
        Queue<String> queue = new LinkedList<>();
        for (String root : compRoots) {
            queue.add(root);
            layerMap.put(root, 0);
        }

        Set<String> visited = new HashSet<>(compRoots);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            int childLayer = layerMap.get(current) + 1;
            for (Edge edge : graph.getOrDefault(current, Collections.emptyList())) {
                if (!visited.contains(edge.name)) {
                    visited.add(edge.name);
                    layerMap.put(edge.name, childLayer);
                    queue.add(edge.name);
                }
            }
        }

        for (String node : component) {
            if (!visited.contains(node)) layerMap.put(node, 0);
        }

        Map<String, V3> positions = new LinkedHashMap<>();
        Map<Integer, List<String>> layerNodes = new TreeMap<>();
        for (Map.Entry<String, Integer> e : layerMap.entrySet()) {
            layerNodes.computeIfAbsent(e.getValue(), k -> new ArrayList<>()).add(e.getKey());
        }

        for (Map.Entry<Integer, List<String>> e : layerNodes.entrySet()) {
            int layer = e.getKey();
            List<String> nodes = e.getValue();
            double totalWidth = nodes.size() * NODE_SPACING_X;
            double startX = -totalWidth / 2.0;
            for (int i = 0; i < nodes.size(); i++) {
                double x = startX + i * NODE_SPACING_X + NODE_SPACING_X / 2.0;
                double y = layer * NODE_SPACING_Y;
                positions.put(nodes.get(i), new V3(x, y, 0));
            }
        }
        return positions;
    }

    private Map<String, V3> computeLayout(Map<String, List<Edge>> graph) {
        Map<String, V3> positions = new LinkedHashMap<>();
        List<Set<String>> components = findConnectedComponents(graph);

        double yOffset = 0;
        for (Set<String> component : components) {
            Map<String, V3> cp = layoutComponent(component, graph);
            double maxY = 0;
            for (V3 p : cp.values()) maxY = Math.max(maxY, p.getY());
            for (Map.Entry<String, V3> e : cp.entrySet()) {
                positions.put(e.getKey(), new V3(e.getValue().getX(), e.getValue().getY() + yOffset, 0));
            }
            yOffset += maxY + NODE_SIZE.getY() + 60;
        }

        return positions;
    }

    private void drawArrow(double x, double y, double fromX, double fromY, Color color) {
        double dx = fromX - x;
        double dy = fromY - y;
        double angle = Math.toDegrees(Math.atan2(dx, dy));

        Image arrow = new Image(Texture.DROP_DOWN_ARROW.getPath())
                .setSize(new V3(18, 18))
                .setPos(new V3(x, y))
                .setOrigin(new V3(0.5, 0.5))
                .setRotation(new V3(0, 0, angle))
                .setColor(color)
                .setRenderLayer(1)
                .setRenderLayerBlending(LayeredFrameBuffer.Blending.TRANSLUCENT);
        treeContainer.addChild(arrow);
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

    private String getTemplateName(ItemStack itemStack) {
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
