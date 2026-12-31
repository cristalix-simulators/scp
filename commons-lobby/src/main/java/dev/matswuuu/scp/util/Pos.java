package dev.matswuuu.scp.util;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Pos {

    int x;
    int y;
    int z;

    public Pos() {

    }

    public Pos(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Pos add(int x, int y, int z) {
        return new Pos(this.x + x, this.y + y, this.z + z);
    }

    public Pos add(Pos pos) {
        return add(pos.x, pos.y, pos.z);
    }

}
