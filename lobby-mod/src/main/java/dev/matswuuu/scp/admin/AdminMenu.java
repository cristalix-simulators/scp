package dev.matswuuu.scp.admin;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.event.element.InputTextUpdateEvent;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdminMenu extends GuiScreenResize<VerticalLayout> {

    private static final DecimalFormat FORMAT = new DecimalFormat("#.##");
    private static final String MAP_REGEX = "^(https://|http://|classpath:).+\\.json$";

    final List<PlayerGameData> dataList;

    final VerticalLayout mainLayout;

    DropDownList roleDropList;
    Input mapInput;
    VerticalScrollView<VerticalLayout> roleDataScroll;
    VerticalScrollView<VerticalLayout> possibleRolesScroll;

    int selectedIndex;

    public AdminMenu(List<PlayerGameData> dataList) {
        super(new VerticalLayout());
        this.dataList = dataList;
        this.mainLayout = new VerticalLayout()
                .setSpacing(14);

        val names = dataList.stream()
                .map(PlayerGameData::getDisplayName)
                .collect(Collectors.toList());
        val playerDropDown = new DropDownList(names)
                .setColor(Palette.GRAY_DARK)
                .setSize(new V3(482, 38));
        playerDropDown.registerEvent(DropDownListSelectEvent.class, event -> selectPlayer(event.getIndex()));
        mainLayout.addChild(playerDropDown);

        setupRoleSection();
        setupMapSelection();
        setupRoleDate();
        setupPossibleRoles();

        val selfName = Enginex.getPlayer().getName();
        val selfIndex = IntStream.range(0, dataList.size())
                .filter(i -> dataList.get(i).getPlayerName().equals(selfName))
                .findFirst()
                .orElse(0);
        playerDropDown.setSelected(selfIndex, false);
        selectPlayer(selfIndex);

        getRootElement()
                .setColor(Palette.GRAY_DARK_62)
                .setInset(14)
                .addChild(mainLayout);
        setOpenAnimation(true);
        setCloseAnimation(true);
    }

    public static void init() {
        MessageService.registerListener(
                AdminPanelOpenPayload.class, SCPChannel.ADMIN_PANEL_OPEN,
                payload -> {
                    if (Enginex.getCurrentScreen() != null) return;
                    val dataList = payload.getPlayerDataList();
                    new AdminMenu(dataList).open();
                }
        );
    }

    private void selectPlayer(int index) {
        this.selectedIndex = index;
        val playerData = dataList.get(index);

        setChosenRole(getAvailableRoles(playerData), playerData.getChosenRole());
        setChosenMap(playerData.getChosenMap());
        setRolesData(playerData.getRoleDataList());
        setPossibleRoles(playerData.getPossibleRoles());
    }

    public List<String> getAvailableRoles(PlayerGameData playerData) {
        val availableRoles = new ArrayList<>(playerData.getAvailableRoles());
        availableRoles.add(0, "null");
        return availableRoles;
    }

    private void setupRoleSection() {
        val selectedRoleText = new Text(SCPi18n.SCP_LOBBY_MENU_ADMIN_CHOSEN_ROLE);

        roleDropList = new DropDownList("")
                .setColor(Palette.GRAY_DARK)
                .setSize(new V3(482, 38));
        roleDropList.registerEvent(DropDownListSelectEvent.class, event -> {
            val playerData = dataList.get(selectedIndex);
            val playerName = playerData.getPlayerName();
            val roleName = getAvailableRoles(playerData).get(event.getIndex());
            Enginex.getChat().sendChatMessage(String.format("/role set %s %s", playerName, roleName));
        });

        val layout = new VerticalLayout()
                .setSpacing(8)
                .addChild(selectedRoleText, roleDropList);
        mainLayout.addChild(layout);
    }

    private void setupMapSelection() {
        val selectedRoleText = new Text(SCPi18n.SCP_LOBBY_MENU_ADMIN_CHOSEN_MAP);

        val confirmButton = new Button("\uE0EB")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(38, 38))
                .setActive(false);
        mapInput = new Input()
                .setPlaceholder(SCPi18n.SCP_LOBBY_MENU_ADMIN_MAP_PLACEHOLDER)
                .setSize(new V3(434, 38));

        confirmButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val playerData = dataList.get(selectedIndex);
            val playerName = playerData.getPlayerName();
            var text = mapInput.getText();

            if (!text.isEmpty() && !text.matches(MAP_REGEX)) {
                mapInput.playFailAnimation();
                return;
            }

            if (!text.equals(playerData.getChosenMap())) {
                text = text.isEmpty() ? "null" : text;
                Enginex.getChat().sendChatMessage(String.format("/map set %s %s", playerName, text));
            }
        });

        mapInput.registerEvent(InputTextUpdateEvent.class, event -> {
            var text = event.getText();
            text = text.isEmpty() ? "null" : text;
            val playerData = dataList.get(selectedIndex);
            val chosenMap = playerData.getChosenMap();
            confirmButton.setActive(!text.equals(String.valueOf(chosenMap)));
        });

        val controlLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(mapInput, confirmButton);

        val layout = new VerticalLayout()
                .setSpacing(8)
                .addChild(selectedRoleText, controlLayout);
        mainLayout.addChild(layout);
    }

    private void setupRoleDate() {
        roleDataScroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(482 - 14, 16 * 8 + 8 * 7));
        roleDataScroll.getHandle()
                .setColor(Palette.GREY_62);
        roleDataScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val layout = new VerticalLayout()
                .setSpacing(8)
                .addChild(new Text(SCPi18n.SCP_LOBBY_MENU_ADMIN_STATISTICS), roleDataScroll);
        mainLayout.addChild(layout);
    }

    private void setupPossibleRoles() {
        possibleRolesScroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(482 - 14, 16 * 8 + 8 * 7));
        possibleRolesScroll.getHandle()
                .setColor(Palette.GREY_62);
        possibleRolesScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val layout = new VerticalLayout()
                .setSpacing(8)
                .addChild(new Text(SCPi18n.SCP_LOBBY_MENU_ADMIN_ROLE_LIST), possibleRolesScroll);
        mainLayout.addChild(layout);
    }

    private void setChosenRole(List<String> availableRoles, String selectedRole) {
        val localizedNames = availableRoles.stream()
                .map(roleName -> String.format(I18nPattern.ROLE_NAME, roleName))
                .toArray(String[]::new);
        roleDropList.setElements(localizedNames);

        val selectedIndex = availableRoles.indexOf(String.valueOf(selectedRole));
        roleDropList.setSelected(selectedIndex, false);
    }

    private void setChosenMap(String chosenMap) {
        chosenMap = chosenMap == null ? "" : chosenMap;
        mapInput.setText(chosenMap, false);
    }

    private String getRoleDataString(String localizedName, RoleData roleData) {
        return I18n.of(SCPi18n.SCP_LOBBY_MENU_ADMIN_GROUP_STATISTICS,
                localizedName,
                roleData.getTotalGames(),
                roleData.getWins(),
                roleData.getLoses(),
                FORMAT.format(roleData.getWinRate() * 100),
                FORMAT.format(roleData.getLoseRate() * 100),
                roleData.getDraws(),
                roleData.getQuits()
        );
    }

    private void setRolesData(List<RoleData> roleDataList) {
        val groupMap = new HashMap<String, Set<RoleData>>();

        roleDataScroll.clearChildren();
        for (val roleData : roleDataList) {
            val string = getRoleDataString(String.format(I18nPattern.ROLE_NAME, roleData.getRoleName()), roleData);
            val text = new Text(string)
                    .setTooltip(SCPi18n.SCP_LOBBY_MENU_ADMIN_TOOLTIP);
            roleDataScroll.addChild(text);
            groupMap.computeIfAbsent(roleData.getRoleGroup(), k -> new HashSet<>()).add(roleData);
        }

        var totalWins = 0;
        var totalLoses = 0;
        var totalDraws = 0;
        var totalQuits = 0;
        for (val e : groupMap.entrySet()) {
            var groupWins = 0;
            var groupLoses = 0;
            var groupDraws = 0;
            var groupQuits = 0;

            for (val roleData : e.getValue()) {
                groupWins += roleData.getWins();
                groupLoses += roleData.getLoses();
                groupDraws += roleData.getDraws();
                groupQuits += roleData.getQuits();
                totalWins += roleData.getWins();
                totalLoses += roleData.getLoses();
                totalDraws += roleData.getDraws();
                totalQuits += roleData.getQuits();
            }

            val groupData = RoleData.builder()
                    .wins(groupWins)
                    .loses(groupLoses)
                    .draws(groupDraws)
                    .quits(groupQuits)
                    .build();
            val groupName = I18n.of(SCPi18n.SCP_UTIL_COLOR, "§a", String.format(I18nPattern.ROLE_GROUP, e.getKey()));
            val string = getRoleDataString(groupName, groupData);
            val text = new Text(string)
                    .setTooltip(SCPi18n.SCP_LOBBY_MENU_ADMIN_TOOLTIP);
            roleDataScroll.addChild(0, text);
        }

        val allData = RoleData.builder()
                .wins(totalWins)
                .loses(totalLoses)
                .draws(totalDraws)
                .quits(totalQuits)
                .build();
        val all = I18n.of(SCPi18n.SCP_UTIL_COLOR, "§a", SCPi18n.SCP_LOBBY_MENU_ADMIN_ALL);
        val string = getRoleDataString(all, allData);
        val text = new Text(string)
                .setTooltip(SCPi18n.SCP_LOBBY_MENU_ADMIN_TOOLTIP);
        roleDataScroll.addChild(0, text);
    }

    private void setPossibleRoles(Map<String, Double> possibleRoles) {
        possibleRolesScroll.clearChildren();
        for (val e : possibleRoles.entrySet()) {
            val roleName = e.getKey();
            val count = e.getValue();
            val string = I18n.of(SCPi18n.SCP_LOBBY_MENU_ADMIN_ROLE_PRIORITY,
                    String.format(I18nPattern.ROLE_NAME, roleName), FORMAT.format(count));
            possibleRolesScroll.addChild(new Text(string));
        }
    }

}
