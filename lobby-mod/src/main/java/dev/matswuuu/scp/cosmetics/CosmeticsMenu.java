package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import dev.matswuuu.scp.cosmetics.element.ControlLayout;
import dev.matswuuu.scp.cosmetics.element.item.CosmeticsItemElement;
import dev.matswuuu.scp.cosmetics.element.item.DefaultCosmeticsItemElement;
import dev.matswuuu.scp.cosmetics.element.modal.ConfirmationModal;
import dev.matswuuu.scp.cosmetics.element.preview.CosmeticsPreviewElement;
import dev.matswuuu.scp.cosmetics.payload.LoadCosmeticsCategoryRequestPayload;
import dev.matswuuu.scp.element.ErrorModal;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class CosmeticsMenu extends GuiScreenResize<HorizontalLayout> {

    private static final int HEIGHT = 256;
    private static final ButtonColor BUTTON_COLOR = new ButtonColor(
            C7xColor.WHITE_0, C7xColor.GRAY_DARK_86, C7xColor.GRAY_MIDDLE_62, C7xColor.GRAY_28);

    private static CosmeticsMenu INSTANCE = new CosmeticsMenu();

    // Data
    final LinkedHashMap<String, CosmeticsCategory> categoryMap = new LinkedHashMap<>();
    final Map<CosmeticsType, Map<String, dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties>> propertiesMap = new EnumMap<>(CosmeticsType.class);
    @Setter
    Map<String, Currency> currencyMap;
    Set<String> purchased;
    Map<CosmeticsType, String> selectedMap;

    // Elements
    final ConfirmationModal confirmationModal = new ConfirmationModal(this);
    final ErrorModal errorModal = new ErrorModal();

    VerticalScrollView<VerticalLayout> categoryScroll;

    Text titleText;
    ControlLayout controlLayout;
    VerticalScrollView<GridLayout> itemScroll;
    Text loadingText;

    Text leftBalanceText;
    Text rightBalanceText;
    CarvedRectangle previewBlock;
    CosmeticsPreviewElement<?> previewElement;

    // State values
    CosmeticsCategory selectedCategory;
    CosmeticsFilter selectedFilter;
    int pendingCategory;

    private CosmeticsMenu() {
        super(new HorizontalLayout());

        val categoryBlock = setupCategoryBlock();
        val itemBlock = setupItemBlock();
        val previewBlock = setupPreviewBlock();

        getRootElement()
                .setSpacing(14)
                .addChild(categoryBlock, itemBlock, previewBlock);
        setModalAlpha(0.62);
        addModal(confirmationModal);
        addModal(errorModal);
        setBlur(4);
    }

    public static CosmeticsMenu get() {
        if (INSTANCE == null) INSTANCE = new CosmeticsMenu();
        return INSTANCE;
    }

    private VerticalLayout setupCategoryBlock() {
        val searchInput = new Input()
                .setPlaceholder(SCPi18n.SCP_LOBBY_COSMETICS_SEARCH)
                .setSize(new V3(248, 38));

        categoryScroll = new VerticalScrollView<>(VerticalLayout.class)
                .setSize(new V3(248, 594));
        categoryScroll.getLayout()
                .setSpacing(8);
        categoryScroll.getBar().setAlpha(0);

        return new VerticalLayout()
                .setSpacing(8)
                .addChild(searchInput, categoryScroll);
    }

    private VerticalLayout setupItemBlock() {
        controlLayout = new ControlLayout(this);
        controlLayout.getPurchasableCheckbox().setChecked(true);

        itemScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(200 * 3 + 14 * 2, HEIGHT * 2 + 14));
        itemScroll.getLayout()
                .setSpacing(14)
                .setColumns(3);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        val layout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14))
                .addChild(controlLayout, itemScroll);

        loadingText = new Text(SCPi18n.SCP_LOBBY_COSMETICS_LOADING)
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);
        val carved = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(layout.getSize().add(new V3(28 + 14, 28)))
                .addChild(layout, loadingText);

        val fitlerText = new Text(SCPi18n.SCP_LOBBY_COSMETICS_SORT_BY);
        val filterNames = CosmeticsFilter.FILTERS.stream()
                .map(CosmeticsFilter::getName)
                .collect(Collectors.toList());
        val filterDropDown = new DropDownList(filterNames)
                .setColor(Palette.GRAY_DARK);
        filterDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
            selectedFilter = CosmeticsFilter.FILTERS.get(event.getIndex());
            updateItems();
        });
        selectedFilter = CosmeticsFilter.FILTERS.get(0);

        val filterLayout = new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(fitlerText, filterDropDown);

        titleText = new Text()
                .setOriginAndAlign(Relative.LEFT)
                .setScale(1.48);
        val headerContainer = new Container()
                .setSize(new V3(carved.getSize().getX(), 38))
                .addChild(titleText, filterLayout);
        return new VerticalLayout()
                .setSpacing(8)
                .addChild(headerContainer, carved);
    }

    private Container setupPreviewBlock() {
        leftBalanceText = new Text()
                .setPos(new V3(14, 14));
        rightBalanceText = new Text()
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        previewBlock = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(320 + 28, 584))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(leftBalanceText, rightBalanceText);
        return new Container()
                .setSize(previewBlock.getSize().add(new V3(0, 8 + 38)))
                .addChild(previewBlock);
    }

    private void selectCategory(int index) {
        val e = new ArrayList<>(categoryMap.entrySet()).get(index);
        val category = e.getValue();

        categoryScroll.getChildren(AbstractButton.class).forEach(v -> v.setActive(true));
        val button = (AbstractButton<?>) categoryScroll.getChildren().get(index);
        button.setActive(false);

        val localizedName = String.format(I18nPattern.COSMETICS_CATEGORY_NAME, e.getKey());
        titleText.setValue(localizedName);

        if (category == null) {
            pendingCategory = index;
            loadingText.setEnabled(true);
            controlLayout.setEnabled(false);
            itemScroll.setEnabled(false);

            val categoryName = e.getKey();
            val payload = new LoadCosmeticsCategoryRequestPayload(categoryName);
            MessageService.get().sendJson(SCPChannel.COSMETICS_CATEGORY_LOAD_REQUEST, payload);
        } else {
            selectedCategory = category;
            pendingCategory = -1;
            loadingText.setEnabled(false);
            controlLayout.setEnabled(true);
            itemScroll.setEnabled(true);
            updateItems();

            previewBlock.removeChild(previewElement);
            previewElement = CosmeticsPreviewElement.of(selectedCategory.getType());
            previewBlock.addChild(previewElement);
            selectItem(0);
        }
    }

    private CosmeticsItemState getItemState(CosmeticsType type, CosmeticsItem item) {
        val itemName = item.getName();
        if (selectedMap.getOrDefault(type, "").equals(itemName)) return CosmeticsItemState.EQUIPPED;
        else if (purchased.contains(itemName)) return CosmeticsItemState.BOUGHT;
        else return CosmeticsItemState.CAN_BUY;
    }

    private List<CosmeticsItem> getItems() {
        var items = selectedCategory.getItems();
        return selectedFilter.filter(items);
    }

    private void selectItem(int index) {
        val items = getItems();
        if (index < 0 || index >= items.size()) return;

        itemScroll.getChildren(AbstractButton.class).forEach(v -> v.setActive(true));
        val element = (AbstractButton<?>) itemScroll.getChild(index + 1);
        element.setActive(false);

        val item = items.get(index);
        val propertiesMap = this.propertiesMap.get(selectedCategory.getType());
        var properties = propertiesMap.get(item.getName());
        previewElement.setPreviewItem(item, properties);
    }

    public void updateItems() {
        val type = selectedCategory.getType();
        val propertiesMap = this.propertiesMap.get(type);
        val items = getItems();

        var owned = 0;
        var purchasable = 0;
        val requiredOwned = controlLayout.getOwnedCheckbox().isChecked();
        val requirePurchasable = controlLayout.getPurchasableCheckbox().isChecked();

        itemScroll.clearChildren();

        val defaultItem = new DefaultCosmeticsItemElement(type);
        itemScroll.addChild(defaultItem);

        for (val item : items) {
            val isOwned = purchased.contains(item.getName());
            val isPurchasable = !item.getPriceMap().isEmpty();
            if (isOwned) owned++;
            if (isPurchasable) purchasable++;

            if (requiredOwned && !isOwned) continue;
            if (requirePurchasable && !isPurchasable) continue;

            var properties = propertiesMap.getOrDefault(item.getName(), new TagProperties());
            if (properties == null) {
                throw new IllegalStateException("No properties found for item " + item.getName());
            }

            val itemState = getItemState(type, item);
            val element = CosmeticsItemElement.of(type, currencyMap, item, properties);
            element.setState(itemState);
            element.registerEvent(ButtonLeftActionEvent.class, event -> {
                itemScroll.getChildren(AbstractButton.class).forEach(v -> v.setActive(true));
                element.setActive(false);
                previewElement.setPreviewItem(item, properties);
            });
            element.getBuyButton().registerEvent(ButtonLeftActionEvent.class, event -> confirmationModal.open(item.getName()));
            itemScroll.addChild(element);
        }

        controlLayout.setOwned(owned);
        controlLayout.setPurchasable(purchasable);
    }

    public void open(List<String> categories) {
        open();

        for (val categoryName : categories) {
            if (categoryMap.containsKey(categoryName)) continue;
            categoryMap.put(categoryName, null);

            val localizedName = String.format(I18nPattern.COSMETICS_CATEGORY_NAME, categoryName);
            val description = String.format(I18nPattern.COSMETICS_CATEGORY_DESCRIPTION, categoryName);
            val button = new Button(localizedName)
                    .setButtonColor(BUTTON_COLOR)
                    .setSize(new V3(248, 38))
                    .setTooltip(description);
            button.getTextElement()
                    .setPos(new V3(8, 0))
                    .setOriginAndAlign(Relative.LEFT);
            val index = categories.indexOf(categoryName);
            button.registerEvent(ButtonLeftActionEvent.class, event -> selectCategory(index));

            categoryScroll.addChild(button);
        }

        if (selectedCategory == null) {
            selectCategory(0);
        } else {
            val index = categories.indexOf(selectedCategory.getName());
            selectCategory(index);
        }
    }

    public void setBalance(Map<String, Integer> balanceMap) {
        leftBalanceText.setValue("");
        rightBalanceText.setValue("\uE113 " + balanceMap.getOrDefault("coins", 0));
    }

    public void setPurchased(Set<String> purchased) {
        this.purchased = purchased;
        if (currencyMap != null) {
            val index = new ArrayList<>(categoryMap.keySet()).indexOf(selectedCategory.getName());
            selectCategory(index);
        }
    }

    public void setSelectedMap(Map<CosmeticsType, String> selectedMap) {
        this.selectedMap = selectedMap;
        if (currencyMap != null) {
            val index = new ArrayList<>(categoryMap.keySet()).indexOf(selectedCategory.getName());
            selectCategory(index);
        }
    }

    public void loadCategory(CosmeticsCategory category,
                             Map<String, CosmeticsProperties> propertiesMap) {
        this.propertiesMap.put(category.getType(), propertiesMap);

        val categoryName = category.getName();
        categoryMap.put(categoryName, category);
        val index = new ArrayList<>(categoryMap.keySet()).indexOf(categoryName);
        if (index == pendingCategory) {
            selectCategory(index);
        }
    }

}
