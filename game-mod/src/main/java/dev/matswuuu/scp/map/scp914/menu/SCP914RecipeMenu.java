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
import gg.cristalix.enginex.element.button.AbstractButton;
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
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.util.GLUtils;
import org.lwjgl.opengl.GL11;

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

    private static final ButtonColor TAB_ACTIVE_COLOR = new ButtonColor(
            C7xColor.WHITE_0, C7xColor.BLUE_DARK, C7xColor.BLUE, C7xColor.BLUE_DARK);
    private static final ButtonColor NODE_COLOR = new ButtonColor(
            C7xColor.WHITE_0, C7xColor.GRAY_DARK_86, C7xColor.GRAY_MIDDLE_62, C7xColor.GRAY_28);

    private static final Color LINE_COLOR_UPGRADE = new Color(0xFF49DF74);
    private static final Color LINE_COLOR_DOWNGRADE = new Color(0xFFE73D4B);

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
    private double lineOffset = 1;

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
        setHeader("SCP-009 | Машина");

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
                selectedTab.setOutlineColor(Palette.BLUE_LIGHT);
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

            lineOffset -= 0.02 * Enginex.getPartialTicks();
            if (lineOffset <= 0) lineOffset++;
            for (int i = 0; i < treeContainer.getChildCount(); i++) {
                if (treeContainer.getChild(i) instanceof RecipeNode) {
                    ((RecipeNode) treeContainer.getChild(i)).renderParentLines(lineOffset);
                }
            }
        });

        treeContainer.registerEvent(MouseWheelEvent.class, event -> {
            double factor = event.getDWheel() > 0 ? 0.9 : 1.1;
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
                .setFont(Font.MINECRAFT_FIVE)
                .setOriginAndAlign(Relative.CENTER);
        Container nameContainer = new Container()
                .setSize(new V3(312, 16))
                .addChild(itemNameText);

        VerticalLayout nameBlock = new VerticalLayout()
                .addChild(separator.clone(), nameContainer, separator.clone());

        statsLayout = new VerticalLayout()
                .setSpacing(14);

        VerticalLayout innerLayout = new VerticalLayout()
                .setSpacing(14)
                .setInset(14)
                .addChild(itemContainer, nameBlock, statsLayout);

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
        List<String> roots = findRoots(graph, entries);
        Map<String, V3> positions = computeLayout(roots, graph);

        Map<String, RecipeEntry> entryMap = new HashMap<>();
        for (RecipeEntry entry : entries) {
            entryMap.put(getTemplateName(entry.getInputItem()), entry);
        }

        Map<String, RecipeNode> nodeMap = new HashMap<>();
        for (Map.Entry<String, V3> e : positions.entrySet()) {
            String name = e.getKey();
            V3 pos = e.getValue();
            RecipeEntry entry = entryMap.get(name);

            RecipeNode node = new RecipeNode(name, entry);
            node.setButtonColor(NODE_COLOR);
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
            RecipeNode parentNode = nodeMap.get(e.getKey());
            if (parentNode == null) continue;
            for (Edge edge : e.getValue()) {
                RecipeNode childNode = nodeMap.get(edge.name);
                if (childNode == null) continue;
                childNode.parents.add(new ParentLink(parentNode, edge.upgrade));
            }
        }

        for (Map.Entry<String, List<Edge>> e : graph.entrySet()) {
            V3 parentPos = positions.get(e.getKey());
            if (parentPos == null) continue;
            for (Edge edge : e.getValue()) {
                V3 childPos = positions.get(edge.name);
                if (childPos == null) continue;

                double dx = parentPos.getX() - childPos.getX();
                double dy = parentPos.getY() - childPos.getY();
                double len = Math.sqrt(dx * dx + dy * dy);
                if (len < 1) continue;
                double nx = dx / len;
                double ny = dy / len;
                double arrowX = childPos.getX() + nx * NODE_SIZE.getX() / 2;
                double arrowY = childPos.getY() + ny * NODE_SIZE.getY() / 2;

                drawArrow(arrowX, arrowY, parentPos.getX(), parentPos.getY());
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

    private static class ParentLink {
        final RecipeNode parent;
        final boolean upgrade;

        ParentLink(RecipeNode parent, boolean upgrade) {
            this.parent = parent;
            this.upgrade = upgrade;
        }
    }

    private static class RecipeNode extends Button {
        final String name;
        final RecipeEntry entry;
        final List<ParentLink> parents = new ArrayList<>();

        RecipeNode(String name, RecipeEntry entry) {
            this.name = name;
            this.entry = entry;
        }

        void renderParentLines(double lineOffset) {
            for (ParentLink link : parents) {
                RecipeNode parent = link.parent;
                double segmentSize = 3;
                V3 vector = parent.getPos().clone().subtract(getPos());
                int count = (int) (vector.getLength() / (link.upgrade ? 12 : 15.0));
                if (count <= 0) continue;
                V3 step = vector.clone().divide(count);

                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GlStateManager.disableTexture2D();

                Color color = link.upgrade ? LINE_COLOR_UPGRADE : LINE_COLOR_DOWNGRADE;
                color.alpha(getAbsoluteAlpha()).apply();

                GlStateManager.pushMatrix();
                GlStateManager.translate(getPos().getX(), getPos().getY(), 0);

                boolean hasParallel = false;
                for (ParentLink other : parents) {
                    if (other.parent == parent && other.upgrade != link.upgrade) {
                        hasParallel = true;
                        break;
                    }
                }
                if (hasParallel) {
                    double length = vector.getLength();
                    if (length > 0) {
                        double offset = link.upgrade ? -4 : 4;
                        double px = -vector.getY() / length * offset;
                        double py = vector.getX() / length * offset;
                        GlStateManager.translate(px, py, 0);
                    }
                }

                GlStateManager.translate(step.getX() * lineOffset, step.getY() * lineOffset, 0);

                Tessellator tessellator = Enginex.getTessellator();
                BufferBuilder buffer = tessellator.getBufferBuilder();
                buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
                for (int i = 0; i < count; i++) {
                    double x = step.getX() * i;
                    double y = step.getY() * i;
                    buffer.pos(x - segmentSize, y + segmentSize, 0).endVertex();
                    buffer.pos(x + segmentSize, y + segmentSize, 0).endVertex();
                    buffer.pos(x + segmentSize, y - segmentSize, 0).endVertex();
                    buffer.pos(x - segmentSize, y - segmentSize, 0).endVertex();
                }
                tessellator.draw();

                GlStateManager.popMatrix();
                GlStateManager.enableTexture2D();
                GlStateManager.disableBlend();
                GlStateManager.color(1, 1, 1, 1);
            }
        }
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

    private List<String> findRoots(Map<String, List<Edge>> graph, List<RecipeEntry> entries) {
        Set<String> allOutputs = new HashSet<>();
        for (List<Edge> edges : graph.values()) {
            for (Edge edge : edges) {
                allOutputs.add(edge.name);
            }
        }

        List<String> roots = new ArrayList<>();
        for (RecipeEntry entry : entries) {
            String inputName = getTemplateName(entry.getInputItem());
            if (!allOutputs.contains(inputName)) {
                roots.add(inputName);
            }
        }

        if (roots.isEmpty() && !entries.isEmpty()) {
            roots.add(getTemplateName(entries.get(0).getInputItem()));
        }

        return roots;
    }

    private Map<String, V3> computeLayout(List<String> roots, Map<String, List<Edge>> graph) {
        Map<String, V3> positions = new LinkedHashMap<>();
        Set<String> visited = new HashSet<>();
        Map<String, Integer> layerMap = new HashMap<>();

        Queue<String> queue = new LinkedList<>();
        for (String root : roots) {
            queue.add(root);
            layerMap.put(root, 0);
            visited.add(root);
        }

        while (!queue.isEmpty()) {
            String current = queue.poll();
            List<Edge> children = graph.getOrDefault(current, Collections.emptyList());
            int childLayer = layerMap.get(current) + 1;

            for (Edge child : children) {
                if (!visited.contains(child.name)) {
                    visited.add(child.name);
                    layerMap.put(child.name, childLayer);
                    queue.add(child.name);
                }
            }
        }

        for (String key : graph.keySet()) {
            if (!visited.contains(key)) {
                visited.add(key);
                layerMap.put(key, 0);
            }
        }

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

    private void drawArrow(double x, double y, double fromX, double fromY) {
        double dx = x - fromX;
        double dy = y - fromY;
        double angle = Math.toDegrees(Math.atan2(dx, dy));

        Image arrow = new Image(Texture.DROP_DOWN_ARROW.getPath())
                .setSize(new V3(10, 10))
                .setPos(new V3(x, y))
                .setOrigin(new V3(0.5, 0.5))
                .setRotation(new V3(0, 0, angle));
        treeContainer.addChild(arrow);
    }

    private void selectNode(RecipeEntry entry) {
        ItemStack itemStack = entry.getInputItem();

        previewRender.setItem(itemStack);
        itemNameText.setValue(itemStack.getDisplayName());

        statsLayout.clearChildren();
        List<String> lore = ItemTooltip.getLore(itemStack);
        for (String line : lore) {
            statsLayout.addChild(new Text(line));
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
