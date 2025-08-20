package dev.matswuuu.scp.map.scp914.menu;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class asdgadsTest implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
//            BinaryTreeMenuElement.Node root = new BinaryTreeMenuElement.Node(
//                    "Root",
//                    new BinaryTreeMenuElement.Node(
//                            "Left",
//                            new BinaryTreeMenuElement.Node("Left.Left", null, null),
//                            new BinaryTreeMenuElement.Node("Left.Right", null, null)
//                    ),
//                    new BinaryTreeMenuElement.Node(
//                            "Right",
//                            null,
//                            new BinaryTreeMenuElement.Node("Right.Right", null, null)
//                    )
//            );

//            val e = new BinaryTreeMenuElement(root);
//            val menu = new SCP914RecipeMenu();
//            val menu = new BinaryTreeOpenGLMenu(root);
//            menu.rootAddChild(e);
//            menu.open();
        });
    }

}
