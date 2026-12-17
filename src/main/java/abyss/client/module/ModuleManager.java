package abyss.client.module;

import abyss.client.module.pack.*;
import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<>();

    private ModuleManager() {
        modules.add(new KillAura());
        modules.add(new AutoCrystal());
        modules.add(new CrystalAura());
        modules.add(new AnchorAura());
        modules.add(new KeyPearl());
        modules.add(new Zoom());
        modules.add(new FOV());
        modules.add(new ViewModel());
        modules.add(new XRay());
        modules.add(new Freecam());
        modules.add(new Flight());
        modules.add(new TimerV2());
        modules.add(new SpeedV2());
        modules.add(new FlightV2());
        modules.add(new ScaffoldV2());
        modules.add(new FullbrightV2());
        modules.add(new FastPlace());
        modules.add(new AutoSprint());
        modules.add(new AutoTotemV2());
        modules.add(new FPSBoost());
        modules.add(new NoSlow());
        modules.add(new AntiBlindness());
        modules.add(new Reach());
    }

    public static ModuleManager getInstance() { return INSTANCE; }
    public List<Module> getModules() { return modules; }
}
