package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;

/**
 * Cosmetic first-person hand/item transforms.
 * Values for position use tenths of a block; scale uses percent.
 */
public final class ViewModelV2 extends Module {
    private static ViewModelV2 instance;

    private final Setting syncHands = Setting.bool("SyncHands", true);

    private final Setting mainX = Setting.number("MainX", 0, -30, 30, 1);
    private final Setting mainY = Setting.number("MainY", 0, -30, 30, 1);
    private final Setting mainZ = Setting.number("MainZ", 0, -30, 30, 1);
    private final Setting mainScale = Setting.number("MainScale", 100, 10, 150, 5);
    private final Setting mainRotX = Setting.number("MainRotX", 0, -180, 180, 5);
    private final Setting mainRotY = Setting.number("MainRotY", 0, -180, 180, 5);
    private final Setting mainRotZ = Setting.number("MainRotZ", 0, -180, 180, 5);
    private final Setting animateMainX = Setting.bool("AnimateMainX", false);
    private final Setting animateMainY = Setting.bool("AnimateMainY", false);
    private final Setting animateMainZ = Setting.bool("AnimateMainZ", false);
    private final Setting mainAnimationSpeed = Setting.number("MainAnimationSpeed", 1, 1, 5, 1);

    private final Setting offX = Setting.number("OffX", 0, -30, 30, 1);
    private final Setting offY = Setting.number("OffY", 0, -30, 30, 1);
    private final Setting offZ = Setting.number("OffZ", 0, -30, 30, 1);
    private final Setting offScale = Setting.number("OffScale", 100, 10, 150, 5);
    private final Setting offRotX = Setting.number("OffRotX", 0, -180, 180, 5);
    private final Setting offRotY = Setting.number("OffRotY", 0, -180, 180, 5);
    private final Setting offRotZ = Setting.number("OffRotZ", 0, -180, 180, 5);
    private final Setting animateOffX = Setting.bool("AnimateOffX", false);
    private final Setting animateOffY = Setting.bool("AnimateOffY", false);
    private final Setting animateOffZ = Setting.bool("AnimateOffZ", false);
    private final Setting offAnimationSpeed = Setting.number("OffAnimationSpeed", 1, 1, 5, 1);

    private final Setting eatX = Setting.number("EatX", 10, -10, 20, 1);
    private final Setting eatY = Setting.number("EatY", 10, -10, 20, 1);

    public ViewModelV2() {
        super("ViewModel V2", "Customizes first-person hand and held-item transforms.", Category.ESP);
        instance = this;

        addSetting(syncHands);

        addSetting(mainX);
        addSetting(mainY);
        addSetting(mainZ);
        addSetting(mainScale);
        addSetting(mainRotX);
        addSetting(mainRotY);
        addSetting(mainRotZ);
        addSetting(animateMainX);
        addSetting(animateMainY);
        addSetting(animateMainZ);
        addSetting(mainAnimationSpeed);

        addSetting(offX);
        addSetting(offY);
        addSetting(offZ);
        addSetting(offScale);
        addSetting(offRotX);
        addSetting(offRotY);
        addSetting(offRotZ);
        addSetting(animateOffX);
        addSetting(animateOffY);
        addSetting(animateOffZ);
        addSetting(offAnimationSpeed);

        addSetting(eatX);
        addSetting(eatY);
    }

    public static ViewModelV2 getInstance() {
        return instance;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        animate(mainRotX, animateMainX, mainAnimationSpeed);
        animate(mainRotY, animateMainY, mainAnimationSpeed);
        animate(mainRotZ, animateMainZ, mainAnimationSpeed);
        animate(offRotX, animateOffX, offAnimationSpeed);
        animate(offRotY, animateOffY, offAnimationSpeed);
        animate(offRotZ, animateOffZ, offAnimationSpeed);
    }

    private static void animate(Setting angle, Setting enabled, Setting speed) {
        if (!enabled.isEnabled()) return;
        int next = angle.getValue() - speed.getValue();
        angle.setValue(next <= -180 ? 180 : next);
    }

    public void applyTransform(MatrixStack matrices, Hand hand, boolean eating) {
        boolean main = hand == Hand.MAIN_HAND;
        boolean useSyncedValues = !main && syncHands.isEnabled();

        int x = useSyncedValues ? mainX.getValue() : (main ? mainX.getValue() : offX.getValue());
        int y = useSyncedValues ? mainY.getValue() : (main ? mainY.getValue() : offY.getValue());
        int z = useSyncedValues ? mainZ.getValue() : (main ? mainZ.getValue() : offZ.getValue());
        int scale = useSyncedValues ? mainScale.getValue() : (main ? mainScale.getValue() : offScale.getValue());

        int rotX = main ? mainRotX.getValue() : offRotX.getValue();
        int rotY = main ? mainRotY.getValue() : offRotY.getValue();
        int rotZ = main ? mainRotZ.getValue() : offRotZ.getValue();

        matrices.translate((main ? x : -x) / 10.0, y / 10.0, z / 10.0);
        matrices.scale(scale / 100.0f, scale / 100.0f, scale / 100.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rotX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotY));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotZ));

        if (eating) {
            matrices.translate(eatX.getValue() / 10.0, eatY.getValue() / 10.0, 0.0);
        }
    }
}
