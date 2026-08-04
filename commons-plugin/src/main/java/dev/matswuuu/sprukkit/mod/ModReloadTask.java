package dev.matswuuu.sprukkit.mod;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.io.File;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModReloadTask implements Runnable {

    ModLoader modLoader;
    Path modsPath;

    public ModReloadTask(ModLoader modLoader) {
        this.modLoader = modLoader;
        this.modsPath = Path.of(modLoader.getModsPath());
    }

    @Override
    public void run() {
        try {
            var watcher = FileSystems.getDefault().newWatchService();
            modsPath.register(watcher, StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_DELETE);
            var modifiedFiles = new ArrayList<File>();

            while (true) {
                WatchKey key;
                try {
                    key = watcher.poll(25, TimeUnit.MILLISECONDS);
                } catch (InterruptedException ignore) {
                    return;
                }

                if (key == null) {
                    Thread.yield();
                    while (!modifiedFiles.isEmpty())
                        modLoader.reload(modifiedFiles.removeFirst());
                    continue;
                }

                for (var event : key.pollEvents()) {
                    var kind = event.kind();

                    @SuppressWarnings("unchecked")
                    var ev = (WatchEvent<Path>) event;
                    var filename = ev.context();
                    var file = modsPath.resolve(filename).toFile();

                    if (kind == StandardWatchEventKinds.OVERFLOW) {
                        Thread.yield();
                        continue;
                    } else if (kind == StandardWatchEventKinds.ENTRY_MODIFY && !modifiedFiles.contains(file)) {
                        modifiedFiles.add(file);
                    } else if (kind == StandardWatchEventKinds.ENTRY_DELETE) {
                        modLoader.remove(file);
                    }

                    if (!key.reset()) break;
                }

                Thread.yield();
                Thread.sleep(100);
            }
        } catch (Exception ignore) {
        }
    }

}
