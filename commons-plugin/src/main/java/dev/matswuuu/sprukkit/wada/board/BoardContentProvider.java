package dev.matswuuu.sprukkit.wada.board;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface BoardContentProvider {

    @NotNull
    CompletableFuture<List<String[]>> getBoardContent(@NotNull SprukkitBoard board);

}
