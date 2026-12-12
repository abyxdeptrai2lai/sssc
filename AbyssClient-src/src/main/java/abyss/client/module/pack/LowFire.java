package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;

public class LowFire extends Module {
    public LowFire() {
        super("LowFire", "Lowers first-person fire overlay height", Category.ESP);
        setEnabled(true);
    }
}
