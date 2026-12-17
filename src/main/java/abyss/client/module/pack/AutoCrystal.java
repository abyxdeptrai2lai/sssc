package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoCrystal extends Module {
    private final Setting aimAutoSetting = addAndReturn(Setting.bool("AimAuto", true));
    private final Setting underTargetSetting = addAndReturn(Setting.bool("UnderTarget", true));
    private final Setting halfBlockSetting = addAndReturn(Setting.bool("HalfBlock", true));
    private final Setting cursorAutoSetting = addAndReturn(Setting.bool("CursorAuto", true));
    private final Setting autoBreakSetting = addAndReturn(Setting.bool("AutoBreak", true));
    private final Setting swingSetting = addAndReturn(Setting.bool("Swing", true));
    private final Setting placeDelaySetting = addAndReturn(Setting.number("PlaceDelay", 0, 0, 15, 1));
    private final Setting breakDelaySetting = addAndReturn(Setting.number("BreakDelay", 0, 0, 15, 1));
    private final Setting rangeSetting = addAndReturn(Setting.number("Range", 5, 1, 8, 1));

    private int tickWait = 0;

        private final Setting extraSet0_2519 = addAndReturn(Setting.mode("CrystalMode", java.util.List.of("Smart", "Aggressive", "Legit"), 0));
    private final Setting extraSet1_298 = addAndReturn(Setting.bool("AllowAutoSwitch", false));
    private final Setting extOpt_0_2209;
    private final Setting extOpt_1_1436;
    private final Setting extOpt_2_7308;
    private final Setting extOpt_3_8624;
    private final Setting extOpt_4_246;
    private final Setting extOpt_5_8669;
    private final Setting extOpt_6_4302;
    private final Setting extOpt_7_2452;
    private final Setting modCustomOpt_0_5355;
    private final Setting modCustomOpt_1_4090;
    private final Setting modCustomOpt_2_8941;
    private final Setting modCustomOpt_3_8753;
    private final Setting modCustomOpt_4_439;
    private final Setting modCustomOpt_5_8793;
public AutoCrystal() {
        super("AutoCrystal", "Only runs when holding End Crystal; auto on half-block, enemy, or cursor", Category.PVP);
        this.modCustomOpt_0_5355 = addAndReturn(Setting.bool("PredictMovement", true));
        this.modCustomOpt_1_4090 = addAndReturn(Setting.bool("PlaceOnObsidianOnly", false));
        this.modCustomOpt_2_8941 = addAndReturn(Setting.bool("BreakExistingFirst", true));
        this.modCustomOpt_3_8753 = addAndReturn(Setting.bool("IgnoreTerrain", false));
        this.modCustomOpt_4_439 = addAndReturn(Setting.number("CrystalMinHealth", 6, 1, 20, 1));
        this.modCustomOpt_5_8793 = addAndReturn(Setting.number("PlaceCooldownMs", 0, 0, 500, 25));
        this.extOpt_0_2209 = addAndReturn(Setting.bool("BreakCrystal", true));
        this.extOpt_1_1436 = addAndReturn(Setting.bool("PlaceCrystal", true));
        this.extOpt_2_7308 = addAndReturn(Setting.bool("RotatePlace", false));
        this.extOpt_3_8624 = addAndReturn(Setting.bool("RotateBreak", false));
        this.extOpt_4_246 = addAndReturn(Setting.number("MaxSelfDmg", 8, 1, 20, 1));
        this.extOpt_5_8669 = addAndReturn(Setting.number("MinEnemyDmg", 4, 1, 20, 1));
        this.extOpt_6_4302 = addAndReturn(Setting.bool("AntiSuicide", true));
        this.extOpt_7_2452 = addAndReturn(Setting.bool("StrictRaytrace", false));
        setVietnamese("Tự động Crystal", "Chỉ chạy khi cầm Crystal; nhìn nửa block, dưới địch hoặc để chuột đều tự nổ");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    private Hand getHoldingCrystalHand() {
        if (mc.player == null) return null;
        if (mc.player.getMainHandStack().isOf(Items.END_CRYSTAL)) return Hand.MAIN_HAND;
        if (mc.player.getOffHandStack().isOf(Items.END_CRYSTAL)) return Hand.OFF_HAND;
        return null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;
        if (tickWait > 0) {
            tickWait--;
            return;
        }

        Hand crystalHand = getHoldingCrystalHand();
        if (crystalHand == null) return;

        double r = rangeSetting.getValue();

        if (autoBreakSetting.isEnabled()) {
            EndCrystalEntity aimedCrystal = findAimedOrCursorCrystal(r);
            if (aimedCrystal != null) {
                mc.interactionManager.attackEntity(mc.player, aimedCrystal);
                if (swingSetting.isEnabled()) mc.player.swingHand(crystalHand);
                tickWait = breakDelaySetting.getValue();
                return;
            }
        }

        if ((aimAutoSetting.isEnabled() || halfBlockSetting.isEnabled() || cursorAutoSetting.isEnabled())
            && mc.crosshairTarget instanceof BlockHitResult bhr) {
            BlockPos pos = bhr.getBlockPos();
            if (canPlaceCrystalOn(pos, r, true) && placeAndMaybeBreak(pos, r, crystalHand)) {
                tickWait = placeDelaySetting.getValue();
                return;
            }
        }

        if (cursorAutoSetting.isEnabled()) {
            BlockPos cursorPos = findBestCrystalBaseNearCrosshair(r);
            if (cursorPos != null && placeAndMaybeBreak(cursorPos, r, crystalHand)) {
                tickWait = placeDelaySetting.getValue();
                return;
            }
        }

        if (underTargetSetting.isEnabled()) {
            BlockPos enemyBase = findCrystalBaseUnderEnemy(r);
            if (enemyBase != null && placeAndMaybeBreak(enemyBase, r, crystalHand)) {
                tickWait = placeDelaySetting.getValue();
            }
        }
    }

    private boolean isValidBaseBlock(BlockState st, boolean allowHalf) {
        if (st.isOf(Blocks.OBSIDIAN) || st.isOf(Blocks.BEDROCK)) return true;
        if (allowHalf && halfBlockSetting.isEnabled() && st.getBlock() instanceof SlabBlock) {
            SlabType type = st.contains(SlabBlock.TYPE) ? st.get(SlabBlock.TYPE) : SlabType.BOTTOM;
            return type == SlabType.BOTTOM || type == SlabType.DOUBLE || st.isOf(Blocks.PETRIFIED_OAK_SLAB);
        }
        return false;
    }

    private boolean canPlaceCrystalOn(BlockPos pos, double r, boolean allowHalf) {
        if (mc.player == null || mc.world == null) return false;
        if (mc.player.squaredDistanceTo(Vec3d.ofCenter(pos)) > r * r) return false;
        BlockState st = mc.world.getBlockState(pos);
        if (!isValidBaseBlock(st, allowHalf)) return false;

        BlockPos above1 = pos.up();
        BlockPos above2 = pos.up(2);
        return (mc.world.getBlockState(above1).isAir() || mc.world.getBlockState(above1).isReplaceable())
            && (mc.world.getBlockState(above2).isAir() || mc.world.getBlockState(above2).isReplaceable())
            && mc.world.getOtherEntities(null, new Box(above1).union(new Box(above2))).isEmpty();
    }

    private boolean placeAndMaybeBreak(BlockPos pos, double r, Hand hand) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return false;

        Vec3d hitVec = Vec3d.ofCenter(pos).add(0.0, 0.5, 0.0);
        BlockHitResult placeHit = new BlockHitResult(hitVec, Direction.UP, pos, false);
        mc.interactionManager.interactBlock(mc.player, hand, placeHit);
        if (swingSetting.isEnabled()) mc.player.swingHand(hand);

        if (autoBreakSetting.isEnabled()) {
            EndCrystalEntity spawned = findNearestCrystal(r + 1.5);
            if (spawned != null) {
                mc.interactionManager.attackEntity(mc.player, spawned);
                if (swingSetting.isEnabled()) mc.player.swingHand(hand);
            }
        }
        return true;
    }

    private BlockPos findBestCrystalBaseNearCrosshair(double r) {
        if (mc.player == null || mc.world == null) return null;
        Vec3d eye = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVec(1.0f).normalize();
        BlockPos bestPos = null;
        double bestDistToRay = 1.35;

        BlockPos origin = mc.player.getBlockPos();
        int ir = (int) Math.ceil(r);
        for (int dx = -ir; dx <= ir; dx++) {
            for (int dy = -ir; dy <= ir; dy++) {
                for (int dz = -ir; dz <= ir; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    if (!canPlaceCrystalOn(p, r, true)) continue;
                    Vec3d c = Vec3d.ofCenter(p).add(0, 0.5, 0);
                    Vec3d toC = c.subtract(eye);
                    double proj = toC.dotProduct(look);
                    if (proj <= 0 || proj > r + 1.0) continue;
                    double perpDist = toC.subtract(look.multiply(proj)).length();
                    if (perpDist < bestDistToRay) {
                        bestDistToRay = perpDist;
                        bestPos = p;
                    }
                }
            }
        }
        return bestPos;
    }

    private BlockPos findCrystalBaseUnderEnemy(double r) {
        if (mc.player == null || mc.world == null) return null;
        Box searchBox = mc.player.getBoundingBox().expand(r);
        List<LivingEntity> targets = mc.world.getEntitiesByClass(
            LivingEntity.class, searchBox, e -> e != mc.player && e.isAlive()
        );
        for (LivingEntity target : targets) {
            BlockPos tPos = target.getBlockPos();
            BlockPos[] candidates = new BlockPos[] {
                tPos.down(), tPos.down().north(), tPos.down().south(), tPos.down().east(), tPos.down().west(),
                tPos.north().down(), tPos.south().down(), tPos.east().down(), tPos.west().down()
            };
            for (BlockPos cPos : candidates) {
                if (canPlaceCrystalOn(cPos, r, true)) return cPos;
            }
        }
        return null;
    }

    private EndCrystalEntity findAimedOrCursorCrystal(double r) {
        if (mc.player == null || mc.world == null) return null;
        if (mc.crosshairTarget instanceof EntityHitResult ehr && ehr.getEntity() instanceof EndCrystalEntity c) {
            if (mc.player.distanceTo(c) <= r) return c;
        }
        if (cursorAutoSetting.isEnabled()) {
            Vec3d eye = mc.player.getEyePos();
            Vec3d look = mc.player.getRotationVec(1.0f).normalize();
            Box box = mc.player.getBoundingBox().expand(r);
            for (EndCrystalEntity c : mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive)) {
                Vec3d toC = c.getBoundingBox().getCenter().subtract(eye);
                double proj = toC.dotProduct(look);
                if (proj > 0 && proj <= r + 1.0) {
                    double perp = toC.subtract(look.multiply(proj)).length();
                    if (perp <= 1.2) return c;
                }
            }
        }
        return null;
    }

    private EndCrystalEntity findNearestCrystal(double r) {
        if (mc.world == null || mc.player == null) return null;
        Box box = mc.player.getBoundingBox().expand(r);
        List<EndCrystalEntity> list = mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive);
        EndCrystalEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (EndCrystalEntity c : list) {
            double d = mc.player.squaredDistanceTo(c);
            if (d < bestDist) {
                bestDist = d;
                best = c;
            }
        }
        return best;
    }
}
