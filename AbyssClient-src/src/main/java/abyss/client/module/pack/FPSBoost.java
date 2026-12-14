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
    private ParticlesMode lastAppliedParticles;
    private Boolean lastAppliedEntityShadows;
    private boolean particlesChangedExternally;
    private boolean shadowsChangedExternally;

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
        lastAppliedParticles = null;
        lastAppliedEntityShadows = null;
        particlesChangedExternally = false;
        shadowsChangedExternally = false;
        applyOptions();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.options == null) return;
        if (previousParticles == null || previousEntityShadows == null) {
            previousParticles = mc.options.getParticles().getValue();
            previousEntityShadows = mc.options.getEntityShadows().getValue();
        }
        applyOptions();
    }

    private void applyOptions() {
        ParticlesMode currentParticles = mc.options.getParticles().getValue();
        ParticlesMode desiredParticles = limitParticles.isEnabled()
            ? ParticlesMode.MINIMAL
            : reduceParticles.isEnabled() ? ParticlesMode.DECREASED : null;

        if (desiredParticles == null) {
            restoreParticlesIfOwned();
            particlesChangedExternally = false;
        } else if (!particlesChangedExternally) {
            if (lastAppliedParticles == null || currentParticles == lastAppliedParticles) {
                mc.options.getParticles().setValue(desiredParticles);
                lastAppliedParticles = desiredParticles;
            } else {
                previousParticles = currentParticles;
                lastAppliedParticles = null;
                particlesChangedExternally = true;
            }
        }

        boolean currentShadows = mc.options.getEntityShadows().getValue();
        if (!disableEntityShadows.isEnabled()) {
            restoreShadowsIfOwned();
            shadowsChangedExternally = false;
        } else if (!shadowsChangedExternally) {
            if (lastAppliedEntityShadows == null || currentShadows == lastAppliedEntityShadows) {
                mc.options.getEntityShadows().setValue(false);
                lastAppliedEntityShadows = false;
            } else {
                previousEntityShadows = currentShadows;
                lastAppliedEntityShadows = null;
                shadowsChangedExternally = true;
            }
        }
    }

    private void restoreParticlesIfOwned() {
        if (!particlesChangedExternally && lastAppliedParticles != null
            && mc.options.getParticles().getValue() == lastAppliedParticles && previousParticles != null) {
            mc.options.getParticles().setValue(previousParticles);
        }
        lastAppliedParticles = null;
    }

    private void restoreShadowsIfOwned() {
        if (!shadowsChangedExternally && lastAppliedEntityShadows != null
            && mc.options.getEntityShadows().getValue().equals(lastAppliedEntityShadows)
            && previousEntityShadows != null) {
            mc.options.getEntityShadows().setValue(previousEntityShadows);
        }
        lastAppliedEntityShadows = null;
    }

    @Override
    protected void onDisable() {
        if (mc != null && mc.options != null) {
            restoreParticlesIfOwned();
            restoreShadowsIfOwned();
        }
        previousParticles = null;
        previousEntityShadows = null;
        lastAppliedParticles = null;
        lastAppliedEntityShadows = null;
        particlesChangedExternally = false;
        shadowsChangedExternally = false;
    }
}
