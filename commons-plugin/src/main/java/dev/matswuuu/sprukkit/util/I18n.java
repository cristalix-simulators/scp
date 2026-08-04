package dev.matswuuu.sprukkit.util;

import dev.matswuuu.sprukkit.commons.util.i18n.TranslatableObject;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@UtilityClass
public class I18n {

    public final TranslatableComponent SUCCESSFUL = new TranslatableComponent("sprukkit.util.successful");

    private final String DELIMITER = "|!|";

    public void sendTranslatableMessage(CommandSender sender, String key, Object... args) {
        var message = key.startsWith("i18n") ? key : of(key, args);
        sender.sendMessage(new TranslatableComponent(message));
    }

    public void sendTranslatableMessage(GamePlayer gamePlayer, String key, Object... args) {
        sendTranslatableMessage(gamePlayer.getPlayer(), key, args);
    }

    public void sendTranslatableMessage(UUID playerId, String key, Object... args) {
        sendTranslatableMessage(Bukkit.getPlayer(playerId), key, args);
    }

    public void broadcastTranslatableMessage(String key, Object... args) {
        Bukkit.broadcast(new TranslatableComponent(of(key, args)));
    }

    public void broadcastTranslatableMessage(TranslatableObject translatableObject) {
        broadcastTranslatableMessage(translatableObject.getKey(), translatableObject.getArgs());
    }

    public void broadcastI18NMessage(String i18nMessage) {
        Bukkit.broadcast(new TranslatableComponent(i18nMessage));
    }

    public String of(String key, Object... args) {
        if (key == null) return "null";

        var builder = new StringBuilder();
        if (key.startsWith("i18n.")) builder.append(key);
        else builder.append("i18n.").append(key);

        for (var arg : args) {
            arg = arg == null ? "null" : arg;

            var objectInString = String.valueOf(arg);
            if (objectInString.startsWith("i18n.")) {
                builder.append(DELIMITER).append('(').append(objectInString).append(')');
            } else {
                builder.append(DELIMITER).append(objectInString);
            }
        }

        return builder.toString();
    }



    public static String resolvePlaceholders(String input) {
        var prefix = "$i18n(";
        var suffix = ")";

        while (input.contains(prefix)) {
            int start = input.lastIndexOf(prefix); // deepest nested
            int end = findClosingParen(input, start + prefix.length());
            if (end == -1) break; // no closing bracket found, invalid syntax

            String inside = input.substring(start + prefix.length(), end);
            String resolved = processInside(inside);

            input = input.substring(0, start) + resolved + input.substring(end + 1);
        }
        return input;
    }

    private static int findClosingParen(String str, int start) {
        int depth = 0;
        for (int i = start; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '(') depth++;
            else if (c == ')') {
                if (depth == 0) return i;
                depth--;
            }
        }
        return -1;
    }

    private static String processInside(String inside) {
        // Split key and args
        String key;
        List<String> args = new ArrayList<>();
        int colonIndex = inside.indexOf(':');
        if (colonIndex != -1) {
            key = inside.substring(0, colonIndex).trim();
            String argsPart = inside.substring(colonIndex + 1).trim();
            if (!argsPart.isEmpty()) {
                // Recursively resolve placeholders in arguments too
                for (String arg : splitArgs(argsPart)) {
                    args.add(resolvePlaceholders(arg.trim()));
                }
            }
        } else {
            key = inside.trim();
        }

        return of(key, args.toArray());
    }

    private static List<String> splitArgs(String argsPart) {
        List<String> args = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int depth = 0;
        for (char c : argsPart.toCharArray()) {
            if (c == '(') {
                depth++;
                current.append(c);
            } else if (c == ')') {
                depth--;
                current.append(c);
            } else if (c == ',' && depth == 0) {
                args.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (!current.isEmpty()) {
            args.add(current.toString());
        }
        return args;
    }

}
