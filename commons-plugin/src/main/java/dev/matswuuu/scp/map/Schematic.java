package dev.matswuuu.scp.map;

import dev.matswuuu.scp.util.WorldUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.*;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.material.*;
import org.bukkit.util.Vector;

import java.io.*;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Map;

@Slf4j
@SuppressWarnings("deprecation")
public class Schematic {

    private static final int CHUNK_SIZE = 128;

    private static final byte[][] STAIRS_ROTATION = new byte[4][16];
    // rail rotation map: current_data -> rotated_data (steps clockwise)
    private static final byte[][] RAIL_ROTATION = new byte[4][16];
    // vines rotation: 0-15 bits, rotated
    private static final byte[][] VINE_ROTATION = new byte[4][16];
    private static final int[] ROTATE_CW = {2, 3, 1, 0}; // N->E->S->W

    static {
        // stairs rotation (simplified, low 2 bits = facing)
        for (int data = 0; data < 16; data++) {
            for (int step = 0; step < 4; step++) {
                int dir = data & 0x3;
                int topBottom = data & 0xC;

                for (int i = 0; i < step; i++)
                    dir = ROTATE_CW[dir];
                STAIRS_ROTATION[step][data] = (byte) (topBottom | dir);
            }
        }

        // rail rotation
        for (int data = 0; data < 16; data++) {
            for (int step = 0; step < 4; step++) {
                int rot = data;
                for (int i = 0; i < step; i++) rot = rotateRailStep(rot);
                RAIL_ROTATION[step][data] = (byte) rot;
            }
        }

        // vine rotation
        for (int data = 0; data < 16; data++) {
            for (int step = 0; step < 4; step++) {
                int newData = 0;
                for (int i = 0; i < 4; i++) if ((data & (1 << i)) != 0) newData |= 1 << ((i + step) % 4);
                VINE_ROTATION[step][data] = (byte) newData;
            }
        }
    }

    @SneakyThrows
    public boolean saveSelection(World world,
                              int loc1X, int loc1Y, int loc1Z,
                              int loc2X, int loc2Y, int loc2Z,
                              int rotation,
                              int pivotX, int pivotY, int pivotZ,
                              File file) {
        boolean anyBlocks = false;
        try (var out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
            int minX = Math.min(loc1X, loc2X);
            int minY = Math.min(loc1Y, loc2Y);
            int minZ = Math.min(loc1Z, loc2Z);
            int maxX = Math.max(loc1X, loc2X);
            int maxY = Math.max(loc1Y, loc2Y);
            int maxZ = Math.max(loc1Z, loc2Z);

            int originalSizeX = maxX - minX + 1;
            int originalSizeY = maxY - minY + 1;
            int originalSizeZ = maxZ - minZ + 1;
            var blocksAmount = originalSizeX * originalSizeY * originalSizeZ + 1;
            out.writeInt(blocksAmount);

            var sourceWorld = WorldUtil.getNMSWorld(world);
            var pos = new BlockPosition.MutableBlockPosition();
            var steps = switch (rotation) {
                case 90 -> 1;
                case 180 -> 2;
                case 270 -> 3;
                default -> 0;
            };

            for (var x = minX; x <= maxX; x++) {
                for (var y = minY; y <= maxY; y++) {
                    for (var z = minZ; z <= maxZ; z++) {
                        var relX = x - pivotX;
                        var relY = y - pivotY;
                        var relZ = z - pivotZ;

                        // Get block data
                        var blockData = sourceWorld.getType(pivotX + relX, pivotY + relY, pivotZ + relZ);
                        var combined = Block.getCombinedId(blockData);
                        var typeId = combined & 0xFFF;
                        var data = (byte) ((combined >> 12) & 0xF);

                        int rotatedX;
                        int rotatedY = relY;
                        int rotatedZ;

                        switch (rotation) {
                            case 90 -> {
                                rotatedX = -relZ;
                                rotatedZ = relX;
                            }
                            case 180 -> {
                                rotatedX = -relX;
                                rotatedZ = -relZ;
                            }
                            case 270 -> {
                                rotatedX = relZ;
                                rotatedZ = -relX;
                            }
                            default -> {
                                rotatedX = relX;
                                rotatedZ = relZ;
                            }
                        }

                        if (typeId == 0) { // Skip if air
                            out.writeByte(0);
                            continue;
                        }

                        anyBlocks = true;
                        out.writeByte(1);

                        // Get tile entity nbt
                        NBTTagCompound teNBT = null;
                        pos.c(pivotX + relX, pivotY + relY, pivotZ + relZ);
                        var te = sourceWorld.getTileEntity(pos);
                        if (te != null) {
                            teNBT = new NBTTagCompound();
                            te.save(teNBT);
                        }

                        var newData = rotateBlockData(typeId, data, steps);
                        writeBlock(out, rotatedX, rotatedY, rotatedZ, typeId, newData, teNBT);
                    }
                }
            }
        }
        return anyBlocks;
    }

    private void writeBlock(DataOutputStream output,
                            int x, int y, int z,
                            int typeId, byte data,
                            NBTTagCompound tileEntity) throws IOException {
        output.writeInt(x);
        output.writeInt(y);
        output.writeInt(z);

        output.writeShort(typeId);
        output.writeByte(data);

        if (tileEntity != null) {
            output.writeByte(1);
            var baos = new ByteArrayOutputStream();
            var dos = new DataOutputStream(baos);
            NBTCompressedStreamTools.a(tileEntity, (DataOutput) dos);

            var teBytes = baos.toByteArray();
            output.writeInt(teBytes.length);
            output.write(teBytes);
        } else {
            output.writeByte(0);
        }
    }

    private byte rotateEndRod(byte originalData, int steps) {
        if (originalData == 0 || originalData == 1) { // UP, DOWN
            return originalData;
        }

        var newData = originalData;
        for (int i = 0; i < steps; i++) {
            // W -> N
            newData = switch (newData) {
                case 2 -> 5; // N -> E
                case 5 -> 3; // E -> S
                case 3 -> 4; // S -> W
                case 4 -> 2;
                default -> newData;
            };
        }

        return newData;
    }

    private static int rotateRailStep(int data) {
        return switch (data & 0x7) {
            case 0 -> 1;  // N-S -> E-W
            case 1 -> 0;  // E-W -> N-S
            case 2 -> 5;  // Ascending East -> Ascending South
            case 3 -> 4;  // Ascending West -> Ascending North
            case 4 -> 2;  // Ascending North -> Ascending East
            case 5 -> 3;  // Ascending South -> Ascending West
            default -> data; // usually slope variants outside 0–5
        };
    }

    private static boolean isDirectionalFourWay(int typeId) {
        return switch (typeId) {
            case 61, 62, 23, 154, 93, 146, 149 -> true; // furnace, chest, dispenser, hopper, observer
            default -> false;
        };
    }

    private static byte rotateButton(byte data, int steps) {
        // preserve powered bit
        boolean powered = (data & 0x8) == 0x8;
        int dir = data & 0x7; // 0..5 per setFacingDirection mapping

        // 0 = DOWN, 5 = UP are vertical — don't rotate
        if (dir == 0 || dir == 5) {
            return data;
        }

        // clockwise cycle (per setFacingDirection):
        // NORTH(4) -> EAST(1) -> SOUTH(3) -> WEST(2)
        int[] cycle = {4, 1, 3, 2};

        // find current index in cycle
        int idx = 0;
        for (; idx < cycle.length; idx++) {
            if (cycle[idx] == dir) break;
        }
        if (idx == cycle.length) {
            // safety: unknown dir, return unchanged but keep powered bit consistent
            return (byte) (dir | (powered ? 0x8 : 0));
        }

        // normalize steps to 0..3 and apply (supports negative steps)
        int step = ((steps % 4) + 4) % 4;
        int newDir = cycle[(idx + step) & 3];

        return (byte) (newDir | (powered ? 0x8 : 0));
    }

    private static byte rotateLever(byte data, int steps) {
        boolean powered = (data & 0x8) != 0;
        int d = data & 7;

        // top/bottom attachments: these do NOT rotate the attachment
        if (d == 0 || d == 7 || d == 5 || d == 6) {
            // represent axis: N/S = 1, E/W = 0
            int axis = (d == 7 || d == 5) ? 1 : 0;

            // rotate axis: N/S <-> E/W
            int s = steps & 1;
            axis ^= s;

            // powered rule (your rotateLeverPower)
            powered = ((axis == 1) == powered);

            // rebuild raw (UP: 7/0, DOWN: 5/6)
            int newRaw;
            if (d == 0 || d == 7) newRaw = axis == 1 ? 7 : 0;
            else /* d==5||d==6 */       newRaw = axis == 1 ? 5 : 6;

            return (byte) (newRaw | (powered ? 8 : 0));
        }

        // WALL levers (1–4): clockwise cycle 4→1→3→2→4
        int[] cyc = {4, 1, 3, 2};
        int idx = 0;

        // find index
        while (cyc[idx] != d) idx++;

        // rotate
        int s = ((steps % 4) + 4) % 4;
        int newRaw = cyc[(idx + s) & 3];

        return (byte) (newRaw | (powered ? 8 : 0));
    }

    private static byte rotateDoor(byte data, int steps) {
        if ((data & 0x8) != 0) return data;
        var facing = data & 0x3;
        facing = (facing + steps) & 0x3;
        return (byte) ((data & ~0x3) | facing);
    }

    private static byte rotateTrapdoor(byte data, int steps) {
        int facing = data & 0x3;   // 0–3
        int top = data & 0x4;      // bit 2
        int open = data & 0x8;     // bit 3

        int[] TRAPDOOR_ROTATE = {
                /*0 N*/ 3,
                /*1 S*/ 2,
                /*2 W*/ 0,
                /*3 E*/ 1};
        for (int i = 0; i < steps; i++) {
            facing = TRAPDOOR_ROTATE[facing];
        }

        return (byte) (facing | top | open);
    }

    private static byte rotateTripwire(byte data, int steps) {
        int flags = data & 0xC;      // keep bits 2–3 (powered/attached)
        int dir = data & 0x3;      // 0..3

        // clockwise cycle: N(0) → E(1) → S(2) → W(3) → N
        int newDir = (dir + steps) & 3;

        return (byte) (flags | newDir);
    }

    public static byte rotateBanner(byte data, int steps) {
        if (data >= 2 && data <= 5) {
            Map<Byte, Byte> wallRotate = Map.of((byte) 2, (byte) 5, (byte) 5, (byte) 3, (byte) 3, (byte) 4, (byte) 4, (byte) 2);
            byte result = data;
            int s = steps >= 0 ? steps : (4 + (steps % 4)) % 4;
            for (int i = 0; i < s; i++) {
                result = wallRotate.get(result);
            }
            return result; // preserve other bits
        } else {
            byte[] standOrder = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
            int index = -1;
            for (int i = 0; i < standOrder.length; i++) {
                if (standOrder[i] == data) {
                    index = i;
                    break;
                }
            }
            if (index == -1) index = 0;
            int newIndex = (index + steps) % standOrder.length;
            if (newIndex < 0) newIndex += standOrder.length;
            return standOrder[newIndex];
        }
    }

    private static byte rotateSign(int typeId, byte data, int steps) {
        int s = ((steps % 4) + 4) % 4;
        if (typeId == 63) {
            return (byte) ((data + s * 4) & 0xF);
        }

        int dirIndex = switch (data & 0x7) {
            case 2 -> 0; // north
            case 5 -> 1; // east
            case 3 -> 2; // south
            case 4 -> 3; // west
            default -> -1;
        };
        if (dirIndex < 0) return data;

        dirIndex = (dirIndex + s) & 3;
        return (byte) switch (dirIndex) {
            case 0 -> 2; // north
            case 1 -> 5; // east
            case 2 -> 3; // south
            default -> 4; // west
        };
    }

    private byte rotateBlockData(int typeId, byte data, int steps) {
        if (steps == 0) return data;

        var type = Material.getMaterial(typeId);
        var dataClass = type.getData();

        if (type == Material.END_ROD) {
            return rotateEndRod(data, steps);
        }

        if (Stairs.class.isAssignableFrom(dataClass)) {
            return STAIRS_ROTATION[steps][data];
        }
        if (Rails.class.isAssignableFrom(dataClass)) { // TODO: Check later
            return RAIL_ROTATION[steps][data];
        }
        if (Vine.class.isAssignableFrom(dataClass)) {
            return VINE_ROTATION[steps][data];
        }
        if (Tree.class.isAssignableFrom(dataClass)) { // TODO: Check later
            return switch (data & 0xC) {
                case 4 -> (byte) ((data & ~0xC) | 8);
                case 8 -> (byte) ((data & ~0xC) | 4);
                default -> data;
            };
        }
        if (Door.class.isAssignableFrom(dataClass)) {
            return rotateDoor(data, steps);
        }
        if (TrapDoor.class.isAssignableFrom(dataClass)) {
            return rotateTrapdoor(data, steps);
        }
        if (TripwireHook.class.isAssignableFrom(dataClass)) {
            return rotateTripwire(data, steps);
        }
        if (Button.class.isAssignableFrom(dataClass)) {
            return rotateButton(data, steps);
        }
        if (Lever.class.isAssignableFrom(dataClass)) {
            return rotateLever(data, steps);
        }
        if (Bed.class.isAssignableFrom(dataClass)) {
            int r = (data & 0x3); // current direction
            r = (r + steps) & 0x3; // rotate with wrap-around 0-3
            return (byte) ((data & 0xC) | r);
        }
        if (Banner.class.isAssignableFrom(dataClass)) {
            return rotateBanner(data, steps);
        }
        if (Sign.class.isAssignableFrom(dataClass)) {
            return rotateSign(typeId, data, steps);
        }

        // four-way directional blocks
        if (isDirectionalFourWay(typeId)) {
            int dirIndex;
            switch (data & 0x7) {
                case 2 -> dirIndex = 0; // north
                case 5 -> dirIndex = 1; // east
                case 3 -> dirIndex = 2; // south
                case 4 -> dirIndex = 3; // west
                default -> {
                    return data;   // unknown/unrotatable
                }
            }

            for (int i = 0; i < steps; i++) dirIndex = (dirIndex + 1) % 4;

            // Map back to raw data 2..5
            return (byte) switch (dirIndex) {
                case 0 -> 2; // north
                case 1 -> 5; // east
                case 2 -> 3; // south
                case 3 -> 4; // west
                default -> data;
            };
        }

        // all others
        return data;
    }

    private static String getFileName(int x, int y, int z) {
        return "chunk_%s_%s_%s.schm".formatted(x, y, z);
    }

    public void saveLargeSchematic(World world,
                                   Location pivot,
                                   Location pos1, Location pos2,
                                   int rotation, File directory) {
        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());

        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        int pivotX = pivot.getBlockX();
        int pivotY = pivot.getBlockY();
        int pivotZ = pivot.getBlockZ();

        boolean anyBlocks = false;
        for (var x = minX; x <= maxX; x += CHUNK_SIZE) {
            for (var y = minY; y <= maxY; y += CHUNK_SIZE) {
                for (var z = minZ; z <= maxZ; z += CHUNK_SIZE) {
                    int x2 = Math.min(x + CHUNK_SIZE - 1, maxX);
                    int y2 = Math.min(y + CHUNK_SIZE - 1, maxY);
                    int z2 = Math.min(z + CHUNK_SIZE - 1, maxZ);

                    var out = new File(directory, getFileName(x, y, z));
                    anyBlocks = saveSelection(
                            world,
                            x, y, z,
                            x2, y2, z2,
                            rotation,
                            pivotX, pivotY, pivotZ,
                            out
                    );
                }
            }
        }

        log.info("Blocks for {} -> {}: {}", pos1.toVector(), pos2.toVector(), anyBlocks);

//        if (!anyBlocks) {
//            throw new IllegalStateException("No blocks");
//        }
    }

    public void loadLargeSchematic(World world, Location pastePivot, File directory) throws IOException {
        File[] files = directory.listFiles((_, name) -> name.endsWith(".schm"));
        if (files == null) return;

        var pivotX = pastePivot.getBlockX();
        var pivotY = pastePivot.getBlockY();
        var pivotZ = pastePivot.getBlockZ();
        for (var file : files) {
            loadAndPaste(world, file, pivotX, pivotY, pivotZ);
        }
    }

    private void setBlock(net.minecraft.server.v1_12_R1.World world,
                          int x, int y, int z,
                          IBlockData blockData) {
        world.setTypeAndData(new BlockPosition(x, y, z), blockData, 2);

//        var chunkX = x >> 4;
//        var chunkZ = y >> 4;
//        var chunk = world.getChunkAt(chunkX, chunkZ);
//        var sectionY = y >> 4;
//
//        if (sectionY < chunk.getSections().length) {
//            var section = chunk.getSections()[sectionY];
//            if (section == null) {
//                section = new ChunkSection(sectionY << 4, true);
//                chunk.getSections()[sectionY] = section;
//            }
//            section.setType(x & 15, y & 15, z & 15, blockData);
//        }
    }

    public void loadAndPaste(World world, File file,
                             int targetX, int targetY, int targetZ) throws IOException {
        var nmsWorld = WorldUtil.getNMSWorld(world);

        try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ)) {
            var buf = channel.map(FileChannel.MapMode.READ_ONLY, 0, channel.size());
            buf.order(ByteOrder.BIG_ENDIAN);

            int blockCount = buf.getInt();
            var pos = new BlockPosition.MutableBlockPosition();

            for (int i = 1; i < blockCount; i++) {
                var air = buf.get();
                if (air == 0) continue;

                var x = buf.getInt();
                var y = buf.getInt();
                var z = buf.getInt();
                var typeId = buf.getShort() & 0xFFFF;
                var data = buf.get();

                var hasTE = buf.get();
                byte[] teBytes = null;
                if (hasTE == 1) {
                    int teLen = buf.getInt();
                    teBytes = new byte[teLen];
                    buf.get(teBytes);
                }

                if (typeId == 0) continue;

                // compute final world pos (mutating object avoids new allocations)
                int wx = targetX + x;
                int wy = targetY + y;
                int wz = targetZ + z;
                pos.c(wx, wy, wz);

                var blockData = Block.getByCombinedId(
                        (typeId & 0xFFF) | ((data & 0xF) << 12));
                setBlock(nmsWorld, wx, wy, wz, blockData);


                // tile entity present?
                if (teBytes != null) {
                    TileEntity te = nmsWorld.getTileEntity(pos);
                    if (te != null) {
                        NBTTagCompound nbt = NBTCompressedStreamTools.a(new DataInputStream(new ByteArrayInputStream(teBytes)));

                        // update coords
                        nbt.setInt("x", wx);
                        nbt.setInt("y", wy);
                        nbt.setInt("z", wz);

                        te.load(nbt);
                        te.update();
                    }
                }
            }
        }
    }

}
