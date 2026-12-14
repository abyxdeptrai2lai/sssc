package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class HoleESP extends Module {
    private final Setting scanRadius = addAndReturn(Setting.number("HoleScan", 10, 4, 24, 2));
    private final Setting safeOnly = addAndReturn(Setting.bool("SafeOnly", true));
    private final Setting bedrockHoles = addAndReturn(Setting.bool("BedrockHoles", true));
    private final Setting obsidianHoles = addAndReturn(Setting.bool("ObsidianHoles", true));
    private final Setting mixedHoles = addAndReturn(Setting.bool("MixedHoles", true));
    private final Setting doubleHoles = addAndReturn(Setting.bool("DoubleHoles", true));
    private final Setting holeRange = addAndReturn(Setting.number("HoleRange", 12, 4, 24, 2));

    private static final int MAX_HOLES = 300;
    private final List<Box> foundHoles = new ArrayList<>();
    private BlockPos lastOrigin;
    private net.minecraft.client.world.ClientWorld lastWorld;
    private long lastScanTick = Long.MIN_VALUE;

    public HoleESP() {
        super("HoleESP", "Highlights nearby safe 1x1 and 2x1 holes", Category.ESP);
        setVietnamese("ESP hố an toàn", "Đánh dấu hố có sàn và tường bao an toàn quanh người chơi");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        lastOrigin = null;
        lastWorld = null;
        lastScanTick = Long.MIN_VALUE;
        foundHoles.clear();
    }

    @Override
    protected void onDisable() {
        foundHoles.clear();
        lastOrigin = null;
        lastWorld = null;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) {
            foundHoles.clear();
            lastOrigin = null;
            lastWorld = null;
            return;
        }

        BlockPos origin = mc.player.getBlockPos();
        long worldTick = mc.world.getTime();
        boolean worldChanged = lastWorld != mc.world;
        boolean moved = lastOrigin == null || lastOrigin.getSquaredDistance(origin) >= 4.0;
        if (!worldChanged && !moved && worldTick - lastScanTick < 10L) return;

        lastWorld = mc.world;
        lastOrigin = origin.toImmutable();
        lastScanTick = worldTick;
        foundHoles.clear();

        int range = Math.max(4, Math.min(24,
            Math.min(scanRadius.getValue(), holeRange.getValue())));
        int minY = Math.max(mc.world.getBottomY() + 1, origin.getY() - 2);
        int maxY = Math.min(mc.world.getTopY() - 3, origin.getY() + 1);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        outer:
        for (int x = origin.getX() - range; x <= origin.getX() + range; x++) {
            for (int z = origin.getZ() - range; z <= origin.getZ() + range; z++) {
                for (int y = minY; y <= maxY; y++) {
                    mutable.set(x, y, z);
                    BlockPos pos = mutable.toImmutable();
                    if (!hasTwoBlockAirSpace(pos)) continue;

                    if (doubleHoles.isEnabled()) {
                        Box doubleHole = findDoubleHole(pos);
                        if (doubleHole != null) {
                            foundHoles.add(doubleHole);
                            if (foundHoles.size() >= MAX_HOLES) break outer;
                            continue;
                        }
                    }

                    int type = classifySingleHole(pos);
                    if (type != 0 && typeAllowed(type)) {
                        foundHoles.add(new Box(x, y, z, x + 1.0, y + 2.0, z + 1.0));
                        if (foundHoles.size() >= MAX_HOLES) break outer;
                    }
                }
            }
        }
    }

    public List<Box> getFoundHoles() {
        return isEnabled() ? Collections.unmodifiableList(foundHoles) : Collections.emptyList();
    }

    private boolean hasTwoBlockAirSpace(BlockPos pos) {
        return mc.world.getBlockState(pos).isAir()
            && mc.world.getBlockState(pos.up()).isAir();
    }

    private Box findDoubleHole(BlockPos pos) {
        BlockPos east = pos.offset(Direction.EAST);
        if (hasTwoBlockAirSpace(east)) {
            int type = classifyDoubleHole(pos, east, Direction.EAST);
            if (type != 0 && typeAllowed(type)) {
                return new Box(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 2.0, pos.getY() + 2.0, pos.getZ() + 1.0);
            }
        }

        BlockPos south = pos.offset(Direction.SOUTH);
        if (hasTwoBlockAirSpace(south)) {
            int type = classifyDoubleHole(pos, south, Direction.SOUTH);
            if (type != 0 && typeAllowed(type)) {
                return new Box(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0, pos.getY() + 2.0, pos.getZ() + 2.0);
            }
        }
        return null;
    }

    private int classifySingleHole(BlockPos pos) {
        BlockPos[] enclosure = {
            pos.down(), pos.north(), pos.south(), pos.east(), pos.west()
        };
        return classifyEnclosure(enclosure);
    }

    private int classifyDoubleHole(BlockPos first, BlockPos second, Direction axis) {
        BlockPos[] enclosure;
        if (axis == Direction.EAST) {
            enclosure = new BlockPos[] {
                first.down(), second.down(),
                first.north(), second.north(),
                first.south(), second.south(),
                first.west(), second.east()
            };
        } else {
            enclosure = new BlockPos[] {
                first.down(), second.down(),
                first.west(), second.west(),
                first.east(), second.east(),
                first.north(), second.south()
            };
        }
        return classifyEnclosure(enclosure);
    }

    // 1 = all bedrock, 2 = all obsidian, 3 = mixed/other solid enclosure.
    private int classifyEnclosure(BlockPos[] positions) {
        boolean allBedrock = true;
        boolean allObsidian = true;
        boolean containsBedrock = false;
        boolean containsObsidian = false;

        for (BlockPos pos : positions) {
            BlockState state = mc.world.getBlockState(pos);
            if (state.isOf(Blocks.BEDROCK)) {
                containsBedrock = true;
                allObsidian = false;
            } else if (state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.CRYING_OBSIDIAN)) {
                containsObsidian = true;
                allBedrock = false;
            } else {
                allBedrock = false;
                allObsidian = false;
                if (safeOnly.isEnabled() || !state.isSolidBlock(mc.world, pos)) return 0;
            }
        }

        if (allBedrock) return 1;
        if (allObsidian) return 2;
        if (safeOnly.isEnabled() && !(containsBedrock || containsObsidian)) return 0;
        return 3;
    }

    private boolean typeAllowed(int type) {
        return switch (type) {
            case 1 -> bedrockHoles.isEnabled();
            case 2 -> obsidianHoles.isEnabled();
            case 3 -> mixedHoles.isEnabled();
            default -> false;
        };
    }
}
