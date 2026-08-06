package dev.matswuuu.sprukkit.wada.board;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface BoardSelfContentProvider {

    @NotNull
    CompletableFuture<BoardEntry> getBoardEntry(@NotNull SprukkitBoard board, @NotNull Player player);

}
