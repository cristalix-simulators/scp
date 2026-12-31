package dev.matswuuu.scp.element.graph;

import gg.cristalix.enginex.math.V3;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * A node in a draggable graph: an identity, its placement, and the ids it connects
 * from. Pure data — the element behind it is built by the container's node factory.
 */
@Getter
@Setter
public class GraphNode<T> {

    private String id;
    private List<String> parents = new ArrayList<>();

    private T data;
    private V3 pos = new V3();
    private V3 size = new V3();
    private V3 rotation = new V3();

}
