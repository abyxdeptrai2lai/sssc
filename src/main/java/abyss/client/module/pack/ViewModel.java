package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.util.math.MatrixStack;

public final class ViewModel extends Module {
    private final Setting x = addAndReturn(Setting.number("PositionX", 0, -1.5, 1.5, 0.05));
    private final Setting y = addAndReturn(Setting.number("PositionY", 0, -1.5, 1.5, 0.05));
    private final Setting z = addAndReturn(Setting.number("PositionZ", 0, -1.5, 1.5, 0.05));
    private final Setting scale = addAndReturn(Setting.number("Scale", 1, 0.5, 1.5, 0.05));

    public ViewModel() {
        super("ViewModel", "Adjusts first-person held item position and scale", Category.ESP);
        setVietnamese("ViewModel", "Điều chỉnh vị trí và kích thước vật phẩm trên tay");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    public static boolean isActive() {\n        ViewModel module = getInstance();\n        return module != null && module.isEnabled();\n    }\n\n    public static boolean apply(MatrixStack matrices) {
        ViewModel module = getInstance();
        if (module == null || !module.isEnabled()) return false;
        matrices.push();
        matrices.translate(module.x.getValue(), module.y.getValue(), module.z.getValue());
        float factor = (float) module.scale.getValue();
        matrices.scale(factor, factor, factor);
        return true;
    }

    public static void restore(MatrixStack matrices, boolean pushed) {
        if (pushed) matrices.pop();
    }

    private static ViewModel getInstance() {
        for (var module : abyss.client.module.ModuleManager.getInstance().getModules()) {
            if (module instanceof ViewModel viewModel) return viewModel;
        }
        return null;
    }
}
