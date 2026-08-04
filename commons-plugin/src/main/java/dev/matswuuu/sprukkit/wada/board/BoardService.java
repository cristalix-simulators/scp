package dev.matswuuu.sprukkit.wada.board;

import org.bukkit.entity.Player;

public interface BoardService {

    void updateBoards(boolean force);

    void updateBoards();

    void updateSelfContent(Player player, boolean forceUpdate);

    void removeSelfContent(Player player);

}
