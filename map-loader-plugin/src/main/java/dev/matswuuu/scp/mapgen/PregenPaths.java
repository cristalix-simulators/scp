package dev.matswuuu.scp.mapgen;

import java.util.Locale;
import java.util.Set;

public final class PregenPaths {

    private PregenPaths() {
    }

    public static String relativeWorldName(String mapName, String mapPath) {
        return "maps/" + sanitize(mapName) + "/" + tail(mapPath);
    }

    public static String uniqueName(String base, Set<String> taken) {
        if (taken.add(base)) {
            return base;
        }
        var i = 1;
        while (!taken.add(base + "-" + i)) {
            i++;
        }
        return base + "-" + i;
    }

    static String sanitize(String name) {
        var slug = name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        return slug.isEmpty() ? "map" : slug;
    }

    static String tail(String mapPath) {
        var noProtocol = mapPath.contains(":")
                ? mapPath.substring(mapPath.indexOf(':') + 1)
                : mapPath;
        var slash = noProtocol.lastIndexOf('/');
        var file = slash >= 0 ? noProtocol.substring(slash + 1) : noProtocol;
        var dot = file.lastIndexOf('.');
        var base = dot > 0 ? file.substring(0, dot) : file;
        var clean = base.replaceAll("[^a-zA-Z0-9-_]+", "_");
        return clean.isEmpty() ? "map" : clean;
    }
}
