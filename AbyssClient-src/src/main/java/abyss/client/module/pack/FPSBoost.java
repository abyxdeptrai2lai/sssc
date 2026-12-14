package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.option.ParticlesMode;

public class FPSBoost extends Module {
    private final Setting limitParticles = addAndReturn(Setting.bool("LimitParticles", true));
    private final Setting reduceParticles = addAndReturn(Setting.bool("ReduceParticles", true));
    private final Setting disableEntityShadows = addAndReturn(Setting.bool("DisableEntityShadows", true));

    private ParticlesMode previousParticles;
    private Boolean previousEntityShadows;

    public FPSBoost() {
        super("FPSBoost", "Reduces particle rendering and entity shadows while enabled", Category.MISC);
        setVietnamese("Tối ưu FPS", "Giảm hiệu ứng hạt và bóng thực thể để giảm tải hiển thị");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        if (mc == null || mc.options == null) return;
        previousParticles = mc.options.getParticles().getValue();
        previousEntityShadows = mc.options.getEntityShadows().getValue();
        applyOptions();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.options == null) return;
        applyOptions();
    }

    private void applyOptions() {
        if (limitParticles.isEnabled()) {
            mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
        } else if (reduceParticles.isEnabled()) {
            mc.options.getParticles().setValue(ParticlesMode.DECREASED);
        }
        if (disableEntityShadows.isEnabled()) {
            mc.options.getEntityShadows().setValue(false);
        }
    }

    @Override
    protected void onDisable() {
        if (mc == null || mc.options == null) return;
        if (previousParticles != null) mc.options.getParticles().setValue(previousParticles);
        if (previousEntityShadows != null) mc.options.getEntityShadows().setValue(previousEntityShadows);
        previousParticles = null;
        previousEntityShadows = null;
    }
}
