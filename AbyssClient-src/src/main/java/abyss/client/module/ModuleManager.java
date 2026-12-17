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
        modules.add(new abyss.client.module.pack.AutoHotbarRefill());
        modules.add(new abyss.client.module.pack.AutoBuff());
        modules.add(new abyss.client.module.pack.SeedCracker());
        modules.add(new abyss.client.module.pack.AutoStart());
        modules.add(new KillAura());
        modules.add(new AutoCrystal());
        modules.add(new CrystalAura());
        modules.add(new AnchorAura());
        modules.add(new AutoTotem());
        modules.add(new AutoTotemV2());
        modules.add(new Surround());
        modules.add(new Burrow());
        modules.add(new SelfTrap());
        modules.add(new AutoTrap());
        modules.add(new HoleFiller());
        modules.add(new CriticalHits());
        modules.add(new CriticalHitsV2());
        modules.add(new Velocity());
        modules.add(new AimAssist());
        modules.add(new TriggerBot());
        modules.add(new AutoClicker());
        modules.add(new AutoShield());
        modules.add(new AutoBow());
        modules.add(new BowSpam());
        modules.add(new AutoSword());
        modules.add(new AutoAxe());
        modules.add(new OffhandGap());
        modules.add(new FastBow());
        modules.add(new HitboxExpand());
        modules.add(new HitboxExpandV2());
        modules.add(new Reach());
        modules.add(new AntiBot());
        modules.add(new TotemPopCount());
        modules.add(new KeyPearl());
        modules.add(new Scaffold());
        modules.add(new ScaffoldV2());
        modules.add(new AutoMine());
        modules.add(new AutoEat());
        modules.add(new AutoTool());
        modules.add(new ChestStealer());
        modules.add(new Flight());
        modules.add(new FlightV2());
        modules.add(new Speed());
        modules.add(new SpeedV2());
        modules.add(new NoFall());
        modules.add(new AutoSprint());
        modules.add(new AutoWalk());
        modules.add(new AutoEXP());
        modules.add(new AutoRespawn());
        modules.add(new AutoLog());
        modules.add(new Jesus());
        modules.add(new BoatFly());
        modules.add(new ElytraFly());
        modules.add(new SafeWalk());
        modules.add(new Parkour());
        modules.add(new FastPlace());
        modules.add(new FastBreak());
        modules.add(new AirPlace());
        modules.add(new AutoReplenish());
        modules.add(new InventoryCleaner());
        modules.add(new NoSlow());
        modules.add(new Nametags());
        modules.add(new Fullbright());
        modules.add(new FullbrightV2());
        modules.add(new Xray());
        modules.add(new PlayerESP());
        modules.add(new MobESP());
        modules.add(new CrystalESP());
        modules.add(new ChestESP());
        modules.add(new ShulkerESP());
        modules.add(new ItemESP());
        modules.add(new Tracers());
        modules.add(new HealthTags());
        modules.add(new HoleESP());
        modules.add(new BlockESP());
        modules.add(new SpawnerESP());
        modules.add(new BedESP());
        modules.add(new Freecam());
        modules.add(new NoOverlay());
        modules.add(new NoWeather());
        modules.add(new TimeChanger());
        modules.add(new Zoom());
        modules.add(new FOV());
        modules.add(new ViewModel());
        modules.add(new XRay());
        modules.add(new CameraClip());
        modules.add(new TargetHUD());
        modules.add(new ArmorHUD());
        modules.add(new ArrayListHUD());
        modules.add(new Waypoints());
        modules.add(new Timer());
        modules.add(new TimerV2());
        modules.add(new PacketBypass());
        modules.add(new AntiHunger());
        modules.add(new Blink());
        modules.add(new PortalGodMode());
        modules.add(new NoSwing());
        modules.add(new GhostHand());
        modules.add(new AntiKick());
        modules.add(new DupeCheck());
        modules.add(new Spammer());
        modules.add(new AutoReconnect());
        modules.add(new BetterChat());
        modules.add(new ChatCoords());
        modules.add(new AutoGG());
        modules.add(new MiddleClickFriend());
        modules.add(new AntiAFK());
        modules.add(new SoundFilter());
        modules.add(new TPSMeter());
        modules.add(new FPSBoost());
        LowFire _lowfire = new LowFire(); _lowfire.setEnabled(true); modules.add(_lowfire);
        NoCrystalAnim _nocrystalanim = new NoCrystalAnim(); _nocrystalanim.setEnabled(true); modules.add(_nocrystalanim);
        modules.add(new BaseFinder());
        modules.add(new AntiKnockback());
        modules.add(new AntiVoid());
        modules.add(new AntiBlindness());
        modules.add(new ESP());
        // AutoHotbarRefill, AutoBuff and AutoStart are already registered above.
        modules.add(new PingSpoof());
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
