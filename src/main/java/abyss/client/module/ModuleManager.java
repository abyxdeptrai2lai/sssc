package abyss.client.module;



import abyss.client.modules.impl.PingSpoof;
import abyss.client.modules.impl.ESP;
import abyss.client.Category;
import abyss.client.module.pack.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Only the explicitly retained modules are registered in this build.
        modules.add(new KillAura());
        modules.add(new AutoCrystal());
        modules.add(new CrystalAura());
        modules.add(new AnchorAura());
        modules.add(new Reach());
        modules.add(new KeyPearl());
        modules.add(new Flight());
        modules.add(new Freecam());
        modules.add(new Fullbright());
        modules.add(new FastPlace());
        modules.add(new AutoTotem());
        modules.add(new NoSlow());
        modules.add(new AntiBlindness());
        modules.add(new FPSBoost());
        modules.add(new Zoom());
    }

    public static ModuleManager getInstance() {
        return INSTANCE;
    }

    public List<Module> getModules() {
        return modules;
    }

    public void tickAll() {
        for (Module m : getModules()) {
            if (m.isEnabled()) {
                try {
                    m.onTick();
                } catch (Exception ignored) {}
            }
        }
    }

    public List<Module> getModulesByCategory(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : getModules()) {
            if (m.getCategory() == category) out.add(m);
        }
        return out;
    }

    public void tickEnabledModules() {
        for (Module m : getModules()) {
            if (m != null && m.isEnabled()) {
                try {
                    m.onTick();
                } catch (Exception ignored) {}
            }
        }
    }

}
