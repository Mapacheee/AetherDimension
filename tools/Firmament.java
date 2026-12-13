import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Run with Java 25 from the pack root. Only writes objects under objects/firmament. */
public final class Firmament {
    private record Point(int x, int y, int z) {}

    private final Map<Point, String> blocks = new LinkedHashMap<>();
    private final Random random = new Random(66202314);
    private static final int[] SIDES = {-1, 1};
    private static final String BRICK = "polished_calcite_bricks";
    private static final String LIMESTONE = "polished_calcite";
    private static final String COLUMN = "calcite_pillar";
    private static final String LAMP = "pearlescent_froglight";
    private static final String SUN = "ochre_froglight";
    private static final String TURQUOISE = "waxed_oxidized_cut_copper";
    private static final String SKY = "warped_wart_block";
    private static final String SHADE = "dark_prismarine";

    private void set(int x, int y, int z, String block) {
        var p = new Point(x, y, z);
        if (block == null) {
            blocks.remove(p);
        } else {
            blocks.put(p, block);
        }
    }

    private String pick(String... options) {
        return options[random.nextInt(options.length)];
    }

    private void box(int x, int y, int z, int endX, int endY, int endZ, String block) {
        for (int i = x; i <= endX; i++) {
            for (int j = y; j <= endY; j++) {
                for (int k = z; k <= endZ; k++) {
                    set(i, j, k, block);
                }
            }
        }
    }

    private void pillar(int x, int z, int from, int to, String block) {
        box(x, from, z, x, to, z, block);
    }

    private void blob(int x, int y, int z, int rx, int ry, int rz, String... materials) {
        for (int i = -rx; i <= rx; i++) {
            for (int j = -ry; j <= ry; j++) {
                for (int k = -rz; k <= rz; k++) {
                    double d = square(i / (rx + .25)) + square(j / (ry + .25)) + square(k / (rz + .25));
                    if (d < .89 + random.nextDouble() * .22) {
                        set(x + i, y + j, z + k, pick(materials));
                    }
                }
            }
        }
    }

    private double square(double n) {
        return n * n;
    }

    private void line(int x, int y, int z, int a, int b, int c, String block) {
        int count = Math.max(1, Math.max(Math.abs(a - x), Math.max(Math.abs(b - y), Math.abs(c - z))));
        for (int i = 0; i <= count; i++) {
            double t = (double) i / count;
            set(x + round((a - x) * t), y + round((b - y) * t), z + round((c - z) * t), block);
        }
    }

    private int round(double n) {
        return (int) Math.round(n);
    }

    private void ring(int y, int z, int radius, String outer, String trim) {
        for (int i = -radius; i <= radius; i++) {
            for (int j = -radius; j <= radius; j++) {
                double d = Math.hypot(i, j);
                if (d > radius - 1.4 && d < radius + .45) {
                    set(i, y + j, z, (i * j == 0 || Math.abs(i) == Math.abs(j)) ? trim : outer);
                }
            }
        }
    }

    private void export(String name, boolean centered) throws IOException {
        int low = blocks.keySet().stream().mapToInt(Point::y).min().orElseThrow();
        int high = blocks.keySet().stream().mapToInt(Point::y).max().orElseThrow();
        int off = centered ? Math.floorDiv(high + low, 2) : 0;
        int width = 0;
        int depth = 0;
        for (Point p : blocks.keySet()) {
            width = Math.max(width, Math.abs(p.x));
            depth = Math.max(depth, Math.abs(p.z));
        }
        var palette = new ArrayList<>(new java.util.TreeSet<>(blocks.values()));
        var file = Path.of("objects", "firmament", name + ".iob");
        Files.createDirectories(file.getParent());
        try (var out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeInt(2 * width + 1);
            out.writeInt(2 * Math.max(high - off, off - low) + 1);
            out.writeInt(2 * depth + 1);
            out.writeUTF("Iris V2 IOB;");
            out.writeShort(palette.size());
            for (String id : palette) {
                out.writeUTF("minecraft:" + id);
            }
            out.writeInt(blocks.size());
            for (var entry : blocks.entrySet()) {
                var p = entry.getKey();
                out.writeShort(p.x);
                out.writeShort(p.y - off);
                out.writeShort(p.z);
                out.writeShort(palette.indexOf(entry.getValue()));
            }
            out.writeInt(0);
        }
        System.out.printf("%s %d blocks, y %d..%d%n", name, blocks.size(), low, high);
        blocks.clear();
    }

    private void bough(int x, int y, int z, int size, int arms, String wood, String light, String... leaves) {
        int h = size + random.nextInt(3);
        for (int a = 0; a < arms; a++) {
            double angle = a * 2.4 + size * .73;
            int r = (int) Math.ceil(size * .4);
            int dx = round(r * Math.cos(angle));
            int dz = round(r * Math.sin(angle));
            int top = y + h - 2 - (a % 3);
            int thick = Math.max(2, size / 4);
            blob(x + dx, top, z + dz, thick + 1, 2, thick, leaves);
            line(x, top - 3, z, x + dx, top, z + dz, wood);
            if (a % 3 == 1) {
                pillar(x + dx, z + dz, top - 4, top - 2, leaves[0]);
                set(x + dx, top - 4, z + dz, light);
            }
        }
        blob(x, y + h, z, size / 3 + 1, 2, size / 3 + 1, leaves);
        pillar(x, z, y, y + h - 1, wood);
    }

    private void cloud(int x, int y, int z, int size, String tint) {
        String mist = "white_stained_glass";
        String[] cover = {"white_wool", "white_wool", "white_concrete", tint};
        blob(x, y, z, size, 2, size * 2 / 3, cover);
        for (int i = 0; i < 7; i++) {
            int dx = round(size * .74 * Math.cos(i * 2.4));
            int dz = round(size * .54 * Math.sin(i * 2.4));
            int r = 2 + random.nextInt(Math.max(1, size / 3));
            blob(x + dx, y, z + dz, r + 1, 2, r + 1, mist, mist, tint);
            blob(x + dx, y + 1, z + dz, r, random.nextInt(2, 4), r, cover);
        }
        blob(x, y + 2, z, size / 2, 3, size / 2, cover);
    }

    private void flora() throws IOException {
        for (int i = 1; i <= 3; i++) {
            bough(0, 0, 0, 9 + i, 5, "stripped_spruce_wood", "verdant_froglight",
                    SKY, SKY, "cyan_terracotta", "flowering_azalea_leaves[persistent=true]");
            export("skyroot_" + i, true);
            bough(0, 0, 0, 7 + i, 4, "oak_wood", SUN,
                    "yellow_wool", "yellow_terracotta", "orange_wool", "yellow_wool");
            export("sungold_" + i, true);
            bough(0, 0, 0, 8 + i, 4, "cherry_wood", LAMP,
                    "cherry_leaves[persistent=true]", "cherry_leaves[persistent=true]", "pink_stained_glass");
            export("blossom_" + i, true);
            for (var kind : List.of("rime", "ember", "iolite")) {
                boolean frost = kind.equals("rime");
                boolean fire = kind.equals("ember");
                String core = frost ? "packed_ice" : fire ? "polished_basalt" : "amethyst_block";
                String gem = frost ? "blue_ice" : fire ? "shroomlight" : "budding_amethyst";
                String edge = (frost ? "light_blue" : fire ? "orange" : "purple") + "_stained_glass";
                int height = 5 + i * 2;
                for (int arm = 0; arm < 5; arm++) {
                    int dx = round(2 * Math.sin(arm * 2.4));
                    int dz = round(2 * Math.cos(arm * 2.4));
                    int high = random.nextInt(2, height - 1);
                    line(0, 0, 0, dx, high, dz, core);
                    set(dx, high, dz, edge);
                }
                for (int y = 0; y < height; y++) {
                    set(0, y, 0, y == height - 2 ? gem : core);
                    if (y < height * .67) {
                        for (int sign : SIDES) {
                            set(sign, y, 0, pick(core, edge));
                            set(0, y, sign, pick(core, edge));
                        }
                    }
                }
                set(0, height, 0, frost ? "ice_crystal" : edge);
                export(kind + "_" + i, true);
            }
            pillar(0, 0, 0, 6 + i, "mangrove_roots");
            for (int j = 1; j <= 4; j++) {
                int x = j % 2, z = j / 3;
                pillar(x, z, j, 7 + i, "moss_block");
                set(x, j - 1, z, j == 2 ? "shroomlight" : "hanging_roots");
            }
            export("tendrils_" + i, true);
        }
    }

    private void relics() throws IOException {
        for (int i = 1; i <= 3; i++) {
            int height = i + 2;
            pillar(0, 0, 0, height, COLUMN);
            set(0, 0, 0, BRICK);
            set(0, height, 0, TURQUOISE);
            set(0, height + 1, 0, LAMP);
            set(0, height + 2, 0, "calcite_slab");
            export("wayside_" + i, true);

            for (int j = 0; j < 5; j++) {
                int dx = round(2 * Math.cos(1.26 * j));
                int dz = round(2 * Math.sin(1.26 * j));
                int top = random.nextInt(1, i + 2);
                line(0, 0, 0, dx, top, dz, "prismarine");
                set(dx, top, dz, j % 2 == 1 ? "cyan_stained_glass" : "prismarine_bricks");
            }
            pillar(0, 0, 0, height, SHADE);
            set(0, height, 0, "sea_lantern");
            export("tide_" + i, true);

            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    int end = x == 0 && z == 0 ? height + 2 : random.nextInt(1, height);
                    pillar(x, z, 0, end, pick("basalt", "polished_basalt", "blackstone"));
                    if (x == 0 || z == 0) {
                        set(x, end - 1, z, "orange_stained_glass");
                    }
                }
            }
            set(0, height + 1, 0, "shroomlight");
            export("slag_" + i, true);
        }
    }

    private void island(int rx, int rz, int depth, String surface, String rock, String band) {
        for (int x = -rx - 2; x <= rx + 2; x++) {
            for (int z = -rz - 2; z <= rz + 2; z++) {
                double r = Math.hypot((double) x / rx, (double) z / rz);
                double ripple = .045 * Math.cos(.46 * x + .2 * z) + .05 * Math.cos(.42 * z - .1 * x);
                if (r + ripple > 1) {
                    continue;
                }
                int bottom = 2 + round(depth * Math.pow(1 - Math.min(r, 1), .75) + 10 * ripple + random.nextDouble());
                int top = r < .76 ? 0 : Math.min(0, round(3 * ripple - 4 * (r - .78)));
                for (int y = -bottom; y <= top; y++) {
                    String block = y == top ? surface : y > top - 3 ? band : rock;
                    if (y < -3 && (y == -7 + round(9 * ripple) || y == -12 || random.nextDouble() < .06)) {
                        block = band;
                    }
                    set(x, y, z, block);
                }
            }
        }
    }

    private void colonnade(int x, int z, int base, int height) {
        box(x - 1, base, z - 1, x + 1, base, z + 1, BRICK);
        pillar(x, z, base + 1, base + height - 1, COLUMN);
        for (int sign : SIDES) {
            pillar(x + sign, z, base + 1, base + height - 1, "calcite_wall");
            pillar(x, z + sign, base + 1, base + height - 1, "calcite_wall");
        }
        box(x - 1, base + height, z - 1, x + 1, base + height, z + 1, LIMESTONE);
        set(x, base + height - 1, z + 1, LAMP);
        set(x, base + height - 1, z - 1, LAMP);
    }

    private void silver() throws IOException {
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8;
            cloud(round(19 * Math.cos(a)), -7, round(20 * Math.sin(a)), 8, "light_blue_stained_glass");
        }
        island(24, 27, 14, "grass_block", "calcite", "diorite");
        box(-15, 0, -16, 15, 1, 16, BRICK);
        box(-14, 2, -15, 14, 2, 15, LIMESTONE);
        box(-13, 3, -14, 13, 3, 14, "quartz_bricks");
        for (int y = 0; y <= 3; y++) {
            box(-5, 0, 15 - y, 5, y, 18 - y, "polished_calcite");
        }
        for (int sign : SIDES) {
            for (int z = -12; z <= 12; z += 6) {
                colonnade(sign * 12, z, 4, 9);
            }
            for (int x : new int[]{-6, 0, 6}) {
                if (x != 0 || sign < 0) {
                    colonnade(x, sign * 12, 4, 9);
                }
            }
            int x = sign * 6;
            box(x - 2, 3, -8, x + 2, 3, 8, SHADE);
            box(x - 1, 3, -7, x + 1, 3, 7, "water");
            for (int z : new int[]{-6, 0, 6}) {
                set(x, 2, z, "sea_lantern");
                pillar(x, z, 10, 13, "iron_chain");
                set(x, 9, z, LAMP);
            }
            for (int z : new int[]{-9, 9}) {
                bough(18 * sign, 1, z, 8, 4, "oak_wood", SUN, "yellow_wool", "yellow_terracotta");
            }
        }
        for (int z = -13; z <= 14; z++) {
            for (int x : new int[]{-2, 2}) {
                set(x, 3, z, z % 4 == 0 ? LAMP : TURQUOISE);
            }
        }
        box(-14, 14, -14, 14, 14, 14, BRICK);
        box(-14, 15, -14, 14, 15, 14, SHADE);
        for (int step = 0; step < 8; step++) {
            int half = 14 - step * 2;
            box(-half, 16 + step, -14, half, 16 + step, 14, TURQUOISE);
            for (int side : SIDES) {
                box(-half, 16 + step, side * 14, half, 16 + step, side * 14, LIMESTONE);
            }
        }
        box(-3, 14, -8, 3, 22, 8, null);
        box(-3, 22, -8, 3, 22, 8, "light_blue_stained_glass");
        ring(18, 15, 4, "cut_copper", SUN);
        set(0, 18, 15, LAMP);
        box(-3, 4, -10, 3, 4, -6, BRICK);
        box(-2, 5, -10, 2, 5, -7, SHADE);
        box(-1, 6, -10, 1, 9, -10, TURQUOISE);
        for (int sign : SIDES) {
            pillar(2 * sign, -10, 6, 10, COLUMN);
            set(2 * sign, 11, -10, SUN);
            box(sign, 6, -9, sign, 6, -8, BRICK);
        }
        // Gilded wing tips frame the skylight, leaving the central nave open.
        for (int sign : SIDES) {
            for (int end : SIDES) {
                for (int feather = 0; feather < 4; feather++) {
                    int x = sign * (10 + feather * 2);
                    int z = end * 13;
                    line(x, 16, z, x + sign * 3, 19 + feather, z, BRICK);
                    line(x, 17, z, x + sign * 3, 20 + feather, z, LIMESTONE);
                    set(x + sign * 3, 21 + feather, z, SUN);
                }
                for (int i = 5; i < 12; i++) {
                    int y = 21 - (i - 5) / 2;
                    set(sign * i, y, end * 14, SHADE);
                }
                for (int i = 6; i <= 12; i++) {
                    set(sign * i, 1, end * 17, "flowering_azalea_leaves[persistent=true]");
                }
            }
            pillar(6 * sign, 19, 1, 3, COLUMN);
            set(6 * sign, 4, 19, LAMP);
            set(6 * sign, 5, 19, "polished_calcite_slab");
        }
        export("silver_court", false);
    }

    private void bronze() throws IOException {
        String metal = "waxed_cut_copper";
        String stone = "tuff_bricks";
        island(24, 24, 17, "moss_block", "tuff", "mossy_cobblestone");
        for (int x = -18; x <= 18; x++) {
            for (int z = -17; z <= 17; z++) {
                double r = Math.hypot(x, z);
                int high = round(15 - 3 * Math.sin(x * .22) - Math.max(0, r - 11) * 1.7);
                if (high < 1 || r > 18) {
                    continue;
                }
                pillar(x, z, 1, high, pick("tuff", "andesite", "tuff", "mossy_cobblestone"));
                set(x, high + 1, z, "moss_block");
            }
        }
        box(-9, 1, -9, 9, 9, 9, null);
        box(-3, 1, 9, 3, 6, 19, null);
        box(-10, 0, -10, 10, 0, 10, stone);
        box(-3, 0, 8, 3, 0, 21, stone);
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                int r = Math.max(Math.abs(x), Math.abs(z));
                if (r == 6 || r == 2) {
                    set(x, 0, z, (x + z) % 3 == 0 ? SUN : metal);
                }
                if (r == 10 && z != 10 && (x % 5 == 0 && z % 5 == 0)) {
                    pillar(x, z, 1, 9, "chiseled_tuff_bricks");
                    set(x, 4, z, SUN);
                }
            }
        }
        for (int sign : SIDES) {
            for (int z : new int[]{14, 18}) {
                box(sign * 5 - 1, 0, z - 1, sign * 5 + 1, 8, z, stone);
                pillar(sign * 5, z + 1, 1, 8, metal);
                set(sign * 5, 4, z + 1, SUN);
                box(-6, 7, z - 1, 6, 8, z, metal);
            }
            pillar(sign * 2, 19, 1, 3, "chiseled_tuff");
            set(sign * 2, 4, 19, "lantern");
            bough(sign * 9, 13, -4, 8, 4, "spruce_wood", LAMP, SKY, "moss_block");
        }
        ring(10, 19, 4, metal, SUN);
        ring(10, 19, 2, "polished_tuff", TURQUOISE);
        set(0, 10, 19, SUN);
        box(-2, 1, -7, 2, 5, -3, "chiseled_tuff_bricks");
        box(-1, 2, -3, 1, 4, -3, metal);
        set(0, 3, -3, SUN);
        for (int sign : SIDES) {
            for (int j = 0; j < 4; j++) {
                int x = sign * (8 + 3 * j);
                int z = 16 - 2 * j;
                int high = 8 + j * 2;
                box(x - 1, 0, z - 1, x + 1, high, z + 1, "tuff_bricks");
                box(x - 1, high - 2, z - 1, x + 1, high - 2, z + 1, metal);
                box(x - 1, high, z - 1, x + 1, high, z + 1, "moss_block");
                set(x, high - 1, z + 1, SUN);
                pillar(x - sign, z + 2, 3 + j, high, "mangrove_roots");
                set(x + sign, high + 1, z, "azalea");
            }
            for (int x = 6; x < 16; x++) {
                int z = 20 - x / 3;
                blob(x * sign, 1, z, 2, 1, 2, "azalea_leaves[persistent=true]", "moss_block");
            }
        }
        for (int x = -12; x <= 12; x += 3) {
            int high = 20 - Math.abs(x / 3);
            pillar(x, -7, 12, high, "tuff_bricks");
            set(x, high, -7, metal);
            set(x, high + 1, -7, "moss_block");
        }
        export("bronze_hollow", false);
    }

    private void solar() throws IOException {
        String copper = "waxed_cut_copper";
        String fire = "orange_stained_glass";
        for (int x = -22; x <= 22; x++) {
            for (int z = -22; z <= 22; z++) {
                double radius = Math.hypot(x, z);
                if (radius > 22) {
                    continue;
                }
                int wall = round(Math.sqrt(22 * 22 - radius * radius));
                int cap = Math.min(10, wall);
                for (int y = -wall; y <= cap; y++) {
                    if (y == cap) {
                        set(x, y, z, "grass_block");
                    } else if (y <= -3 && y >= -12 && radius <= 11) {
                        if (y == -12) {
                            set(x, y, z, round(radius) % 4 == 0 ? SUN : "red_nether_bricks");
                        }
                    } else {
                        set(x, y, z, y == -1 || y == -14 ? copper : pick("red_sandstone", "red_terracotta", "terracotta"));
                    }
                }
            }
        }
        box(-3, -11, 8, 3, -6, 22, null);
        box(-4, -12, 10, 4, -12, 26, "polished_blackstone_bricks");
        for (int sign : SIDES) {
            pillar(4 * sign, 21, -11, -5, copper);
            pillar(4 * sign, 22, -11, -5, "red_nether_bricks");
            set(4 * sign, -8, 22, SUN);
            box(sign * 4, -11, 22, sign * 4, -11, 26, copper);
            for (int i = -1; i <= 1; i++) {
                int x = 12 * sign;
                int z = i * 10;
                bough(x, 11, z, 8, 4, "dark_oak_wood", SUN, "yellow_wool", "orange_wool", "yellow_terracotta");
            }
        }
        box(-5, -5, 20, 5, -4, 22, copper);
        ring(-1, 23, 4, copper, SUN);
        set(0, -1, 23, SUN);
        for (int k = 0; k < 8; k++) {
            double a = Math.PI * k / 4;
            int x = round(9 * Math.sin(a));
            int z = round(9 * Math.cos(a));
            if (k != 0) {
                pillar(x, z, -11, -3, "polished_blackstone_bricks");
                set(x, -8, z, SUN);
            }
        }
        blob(0, -7, 0, 2, 2, 2, fire, SUN, "yellow_stained_glass");
        ring(-7, -1, 4, copper, SUN);
        ring(22, -5, 12, copper, SUN);
        ring(22, -5, 10, "yellow_stained_glass", SUN);
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * i / 8;
            int tip = i % 2 == 0 ? 16 : 14;
            line(round(12 * Math.sin(a)), 22 + round(12 * Math.cos(a)), -5,
                    round(tip * Math.sin(a)), 22 + round(tip * Math.cos(a)), -5, SUN);
        }
        bough(0, 11, 0, 15, 8, "dark_oak_wood", SUN, "yellow_wool", "orange_wool", "yellow_wool");
        for (int sign : SIDES) {
            line(4 * sign, 11, 0, sign, 16, 0, "dark_oak_wood");
            pillar(sign, 0, 11, 21, "dark_oak_wood");
        }
        for (int x = -18; x <= 18; x++) {
            for (int z = -18; z <= 18; z++) {
                double r = Math.hypot(x, z);
                if (r > 18 || r < 5) {
                    continue;
                }
                if (round(r) == 16 || Math.abs(x) <= 1 || Math.abs(x) == Math.abs(z)) {
                    set(x, 10, z, r < 15 ? "smooth_sandstone" : "cut_sandstone");
                } else if (Math.floorMod(x * 13 + z * 37, 11) < 3) {
                    set(x, 11, z, (x + z) % 3 == 0 ? "orange_tulip" : "dandelion");
                }
            }
        }
        for (int sign : SIDES) {
            for (int x = 5; x < 21; x++) {
                int z = round(Math.sqrt(22 * 22 - x * x));
                int depth = (x * 11 % 7) + 2;
                pillar(sign * x, z, -depth, 1, x % 2 == 0 ? copper : "orange_terracotta");
                set(sign * x, -depth, z, SUN);
            }
        }
        export("helios", false);
    }

    private void winter() throws IOException {
        island(21, 19, 16, "snow_block", "packed_ice", "blue_ice");
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                double r = Math.hypot(x, z);
                if (r < 12) {
                    set(x, 0, z, r > 10 ? "snow_bricks" : "packed_ice_bricks");
                    if (Math.abs(x) == Math.abs(z) || x == 0 || z == 0) {
                        set(x, 0, z, r < 5 ? "blue_ice" : "sea_lantern");
                    }
                }
            }
        }
        for (int arm = 0; arm < 8; arm++) {
            double a = arm * Math.PI / 4;
            int dx = round(11 * Math.cos(a)), dz = round(11 * Math.sin(a));
            for (int y = 1; y <= 17; y++) {
                double f = 1 - square(Math.max(0, y - 6) / 11.0);
                int x = round(dx * f), z = round(dz * f);
                box(x - 1, y, z - 1, x + 1, y, z + 1, y < 6 ? "snow_bricks" : "packed_ice_bricks");
                set(x, y, z + 1, y % 4 == 0 ? LAMP : "blue_ice");
            }
            pillar(dx, dz, -10, -4, "packed_ice");
            pillar(dx, dz, -14, -11, "blue_ice");
        }
        for (int y = 18; y <= 24; y++) {
            int r = (25 - y) / 2;
            box(-r, y, -r, r, y, r, y == 19 ? LAMP : "blue_ice");
        }
        set(0, 25, 0, "ice_crystal");
        ring(6, 0, 5, "blue_ice", LAMP);
        ring(6, 0, 4, "light_blue_stained_glass", LAMP);
        blob(0, 6, 0, 1, 1, 1, LAMP, "blue_ice");
        for (int sign : SIDES) {
            bough(14 * sign, 1, -2, 7, 4, "spruce_wood", LAMP, "spruce_leaves[persistent=true]", "snow_block");
        }
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8;
            int x = round(16 * Math.cos(a)), z = round(14 * Math.sin(a));
            if (Math.abs(x) < 3 || Math.abs(z) < 3) {
                continue;
            }
            int height = 3 + (k * 5 % 7);
            pillar(x, z, 0, height, "packed_ice");
            pillar(x + 1, z, 0, height - 2, "blue_ice");
            set(x, height + 1, z, "ice_crystal");
        }
        export("frostglass", false);
    }

    private void causeway() throws IOException {
        // The start sits south of Zenith. Each 24-block span joins the next at a shared endpoint.
        for (int span = 0; span < 11; span++) {
            for (int step = 0; step <= 24; step++) {
                int x = -step;
                int z = round(14 * step / 24.0);
                for (int j = -2; j <= 2; j++) {
                    String tile = Math.abs(j) == 2 ? "light_blue_stained_glass" : "white_stained_glass";
                    if (j == 0 && step % 3 == 0) {
                        tile = step % 12 == 0 ? "sea_lantern" : "calcite";
                    }
                    set(x, 0, z + j, tile);
                }
            }
            cloud(-12, -5, 7, 8, span % 3 == 0 ? "light_blue_stained_glass" : "white_wool");
            for (int sign : SIDES) {
                int z = 7 + sign * 3;
                pillar(-12, z, -2, 1, BRICK);
                set(-12, 2, z, LAMP);
                set(-12, 3, z, "calcite_slab");
            }
            if (span % 3 == 1) {
                for (int sign : SIDES) {
                    int z = 7 + sign * 5;
                    pillar(-12, z, 0, 6, COLUMN);
                    set(-12, 6, z, TURQUOISE);
                    set(-12, 7, z - sign, LIMESTONE);
                    set(-12, 8, z - sign * 2, LIMESTONE);
                    set(-12, 9, z - sign * 3, BRICK);
                }
                box(-12, 9, 6, -12, 9, 8, LAMP);
            }
            export("span_" + span, false);
        }
        // Turn around the golden oak and the east colonnade before approaching the stairs.
        cloud(-2, -5, 12, 8, "white_wool");
        box(-3, 0, 0, 1, 0, 18, "white_stained_glass");
        box(-24, 0, 14, -1, 0, 18, "polished_calcite");
        for (int z = 0; z <= 16; z++) {
            set(-1, 0, z, z % 5 == 0 ? "sea_lantern" : "calcite");
        }
        for (int x = -1; x >= -24; x--) {
            set(x, 0, 16, x % 6 == 0 ? "sea_lantern" : TURQUOISE);
        }
        export("span_11", false);
    }

    private void generate() throws IOException {
        flora();
        relics();
        silver();
        bronze();
        solar();
        winter();
        causeway();
        for (int i = 0; i < 3; i++) {
            cloud(0, 0, 0, 6 + i * 2, List.of("white_wool", "light_blue_stained_glass", "yellow_stained_glass").get(i));
            export("aercloud_" + i, false);
        }
        for (int variant = 1; variant <= 3; variant++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    double radius = Math.hypot(x, z);
                    if (radius <= 3.25) {
                        set(x, 0, z, radius < 1.25 ? "sea_lantern" : "prismarine_bricks");
                        set(x, 1, z, radius <= 2 ? "water" : "dark_prismarine");
                    }
                }
            }
            for (int x : SIDES) {
                pillar(x * 2, -2, 2, variant + 2, "prismarine_wall");
                set(x * 2, variant + 3, -2, "sea_lantern");
            }
            export("spring_" + variant, true);
        }
    }

    public static void main(String[] args) throws IOException {
        new Firmament().generate();
    }
}
