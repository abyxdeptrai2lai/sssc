package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;

public class NoCrystalAnim extends Module {
    public NoCrystalAnim() {
        super("NoCrystalAnim", "Disables End Crystal spin and bobbing animation", Category.ESP);
        setEnabled(true);
    }
}
