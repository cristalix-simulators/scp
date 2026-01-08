package dev.matswuuu.scp.util.i18n;

import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;

import java.util.Arrays;

@UtilityClass
public class I18nPattern {

    public final String ITEM_LOCALIZED_NAME = "scp.item.%s.localized-name";
    public final String ITEM_GROUP_NAME = "scp.item.group.%s";
    public final String ITEM_LORE = "scp.item.lore.%s";
    public final String ITEM_DESCRIPTION = "scp.item.%s.description";

    public final String ROLE_GROUP = "scp.role.group.%s.localized-name";
    public final String ROLE_NAME = "scp.role.%s.localized-name";

    // Map
    public final String MAP_NAME = "scp.map.%s.localized-name";
    public final String ZONE_NAME = "scp.map.zone.%s.localized-name";
    public final String SCHEME_NAME = "scp.map.scheme.%s.localized-name";

    // Game
    public final String STATISTICS_NAME = "scp.game.statistics.%s";
    public final String GAME_END_SCREEN = "scp.game.end.%s";

    // Lobby
    public final String COSMETICS_CATEGORY_NAME = "scp.lobby.cosmetics.category.%s.localized-name";
    public final String COSMETICS_CATEGORY_DESCRIPTION = "scp.lobby.cosmetics.category.%s.description";
    public final String COSMETICS_ITEM_NAME = "scp.lobby.cosmetics.item.%s";

    private boolean isNumeric(final CharSequence cs) {
        if (cs == null || cs.length() == 0) {
            return false;
        }
        final int sz = cs.length();
        for (int i = 0; i < sz; i++) {
            if (!Character.isDigit(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private String getParentName(String schemeId) {
        val parts = schemeId.split("-");
        val length = parts.length;
        if (length <= 1) return schemeId;

        var end = length;
        if (isNumeric(parts[length - 1])) {
            end--;
        }

        return String.join("-", Arrays.copyOfRange(parts, 1, end));
    }

    private int getIndex(String schemeId) {
        val parts = schemeId.split("-");
        val last = parts[parts.length - 1];
        if (isNumeric(last)) {
            return Integer.parseInt(last);
        } else {
            return -1;
        }
    }

    private String of(String key, Object... args) {
        if (key == null) {
            return "null";
        } else {
            StringBuilder builder = new StringBuilder();
            if (key.startsWith("i18n.")) {
                builder.append(key);
            } else {
                builder.append("i18n.").append(key);
            }

            for(Object arg : args) {
                arg = arg == null ? "null" : arg;
                String objectInString = String.valueOf(arg);
                if (objectInString.startsWith("i18n.")) {
                    builder.append("|!|").append('(').append(objectInString).append(')');
                } else {
                    builder.append("|!|").append(objectInString);
                }
            }

            return builder.toString();
        }
    }

    public String getSchemeName(String schemeId) {
        val parentName = getParentName(schemeId);
        val index = getIndex(schemeId);
        var localizedName = String.format(I18nPattern.SCHEME_NAME, parentName);
        if (index != -1) {
            localizedName = of(localizedName, index + 1);
        }

        return localizedName;
    }

}
