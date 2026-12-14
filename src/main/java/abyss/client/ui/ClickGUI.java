package abyss.client.ui;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.util.ClientConfig;
import abyss.client.util.ViSettingTranslator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.nio.file.Path;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * GRAVE-inspired Abyss menu.
 * Left click: toggle module. Right click: open module settings.
 * Middle click: bind a key; Escape clears the bind to NONE.
 */
public class ClickGUI extends Screen {
    private static final int BG = 0xB9070912;
    private static final int FRAME = 0xF5121420;
    private static final int HEADER = 0xFF171A2A;
    private static final int BAR = 0xFF1B2032;
    private static final int PANEL = 0xFF1B2030;
    private static final int CARD = 0xFF242B40;
    private static final int CARD_HOVER = 0xFF303A56;
    private static final int BORDER = 0xFF39435E;
    private static final int ACCENT = 0xFF8B6CFF;
    private static final int ACCENT_2 = 0xFF36D6D0;
    private static final int TEXT = 0xFFF4F5FF;
    private static final int MUTED = 0xFF9AA5C2;
    private static final int OFF = 0xFF343C52;

    private enum Group {
        COMBAT("Combat"),
        MOVEMENT("Movement"),
        VISUALS("Visuals"),
        RENDER("Render"),
        PLAYERS("Players"),
        EXPLOITS("Exploits");

        final String label;
        Group(String label) { this.label = label; }
    }

    private static final Set<String> MOVEMENT_MODULES = Set.of(
        "flight", "speed", "autosprint", "autowalk", "scaffold", "elytrafly",
        "boatfly", "jesus", "safewalk", "parkour", "nofall", "noslow",
        "velocity", "antiknockback", "antivoid", "fastplace", "fastbreak",
        "airplace", "timer", "cameraclip"
    );

    private static final Set<String> COMBAT_MODULES = Set.of("autototem", "offhandgap", "totempopcount");

    private static final Set<String> PLAYER_MODULES = Set.of(
        "playeresp", "nametags", "healthtags", "antibot", "middleclickfriend",
        "autolog", "autorespawn", "autoreconnect", "chatcoords",
        "autogg", "betterchat", "antiafk", "basefinder", "autoeat", "autototem",
        "keypearl", "autobuff", "autoexp", "autohotbarrefill", "autoreplenish",
        "inventorycleaner", "autotool", "autostart"
    );

    private static final Set<String> RENDER_MODULES = Set.of(
        "fullbright", "lowfire", "nocrystalanim", "nooverlay", "noweather",
        "timechanger", "targethud", "armorhud", "arraylisthud", "waypoints",
        "soundfilter", "tpsmeter", "fpsboost", "zoom"
    );

    private String activeTopTab = "Modules";
    private Group group = Group.COMBAT;
    private Module selected;
    private Module binding;
    private Setting editing;
    private String numberBuffer = "";
    private String search = "";
    private boolean searchFocused;
    private Setting draggingSlider;
    private int moduleScroll;
    private int settingsScroll;
    private final List<Module> visible = new ArrayList<>();
    private boolean listDirty = true;
    private boolean awaitingConfigDrop;
    private String configStatus = "";

    private int panelX, panelY, panelW, panelH;
    private int searchX, searchY, searchW;
    private int groupY, gridX, gridY, gridW, gridBottom;
    private int settingsX, settingsW, settingsListY;
    private int cardW, cardH, columns, rowsVisible;
    private static volatile long lastOpenedMs;

    public ClickGUI() {
        super(Text.literal("Abyss Client"));
    }

    public static void markOpenedNow() { lastOpenedMs = System.currentTimeMillis(); }
    public static long getLastOpenedMs() { return lastOpenedMs; }

    public static int getKeybindFor(String moduleName) {
        if (moduleName == null) return -1;
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module != null && module.getName().equalsIgnoreCase(moduleName)) {
                return module.getKey();
            }
        }
        return -1;
    }

    public static void setKeybindFor(String moduleName, int keyCode) {
        if (moduleName == null) return;
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module != null && module.getName().equalsIgnoreCase(moduleName)) {
                module.setKey(keyCode);
                ClientConfig.save();
                return;
            }
        }
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    private void rebuildVisible() {
        visible.clear();
        Set<String> seenNames = new HashSet<>();
        String query = search.toLowerCase(Locale.ROOT).trim();
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module == null || !matchesGroup(module)) continue;
            String name = module.getName().toLowerCase(Locale.ROOT);
            if (!seenNames.add(name)) continue;
            String viName = module.getViName() == null ? "" : module.getViName().toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !name.contains(query) && !viName.contains(query)) continue;
            visible.add(module);
        }
        listDirty = false;
        moduleScroll = 0;
    }

    private boolean matchesGroup(Module module) {
        String name = module.getName().toLowerCase(Locale.ROOT);
        Category original = module.getCategory();
        return switch (group) {
            case COMBAT -> (original == Category.PVP && !MOVEMENT_MODULES.contains(name)) || COMBAT_MODULES.contains(name);
            case MOVEMENT -> MOVEMENT_MODULES.contains(name);
            case VISUALS -> original == Category.ESP && !PLAYER_MODULES.contains(name);
            case RENDER -> RENDER_MODULES.contains(name)
                || (original == Category.MISC && !PLAYER_MODULES.contains(name) && !RENDER_MODULES.contains(name));
            case PLAYERS -> PLAYER_MODULES.contains(name)
                || (original == Category.SURVIVAL && !MOVEMENT_MODULES.contains(name))
                || (original == Category.ESP && PLAYER_MODULES.contains(name));
            case EXPLOITS -> original == Category.EXPLOIT;
        };
    }

    private void layout() {
        panelW = Math.min(width - 24, Math.min(760, Math.max(480, (int)(width * 0.54))));
        panelH = Math.min(height - 24, Math.min(500, Math.max(300, (int)(height * 0.56))));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        searchW = 164;
        searchX = panelX + panelW - searchW - 14;
        searchY = panelY + 7;

        groupY = panelY + 72;
        gridX = panelX + 14;
        gridY = panelY + 106;
        gridBottom = panelY + panelH - 10;

        settingsW = selected == null ? 0 : Math.min(280, Math.max(190, panelW / 3));
        settingsX = selected == null ? panelX + panelW - 14 : panelX + panelW - settingsW - 14;
        gridW = settingsX - gridX - (selected == null ? 0 : 10);

        columns = gridW >= 640 ? 3 : 2;
        int gap = 8;
        cardW = (gridW - 20 - gap * (columns - 1)) / columns;
        cardH = Math.min(76, Math.max(62, (panelH - 168) / 4));
        rowsVisible = Math.max(1, (gridBottom - (gridY + 34) + gap) / (cardH + gap));
        // Start settings immediately below the module name; descriptions are
        // intentionally omitted so they cannot overlap controls on short screens.
        settingsListY = gridY + 62;
    }

    private void fillRound(DrawContext c, int x, int y, int w, int h, int color, int radius) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) { double dy = r - row - 0.5; inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy))); }
            else if (row >= h - r) { double dy = row - (h - r) + 0.5; inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy))); }
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private int mixColor(int a, int b, float t) {
        int aa=(a>>>24)&255, ar=(a>>>16)&255, ag=(a>>>8)&255, ab=a&255;
        int ba=(b>>>24)&255, br=(b>>>16)&255, bg=(b>>>8)&255, bb=b&255;
        return ((int)(aa+(ba-aa)*t)<<24)|((int)(ar+(br-ar)*t)<<16)|((int)(ag+(bg-ag)*t)<<8)|(int)(ab+(bb-ab)*t);
    }

    private void fillRoundGradient(DrawContext c, int x, int y, int w, int h, int top, int bottom, int radius) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) { double dy = r - row - 0.5; inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy))); }
            else if (row >= h - r) { double dy = row - (h - r) + 0.5; inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy))); }
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, mixColor(top, bottom, h <= 1 ? 0 : row / (float)(h - 1)));
        }
    }
    private void drawBorder(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y, x + 1, y + h, color);
        c.fill(x + w - 1, y, x + w, y + h, color);
    }

    private void drawTab(DrawContext c, String label, int x, int y, boolean active) {
        int w = textRenderer.getWidth(label) + 24;
        fillRound(c, x, y, w, 25, active ? 0xFF303653 : BAR, 8);
        if (active) fillRoundGradient(c, x + 7, y + 22, w - 14, 2, ACCENT, ACCENT_2, 1);
        c.drawTextWithShadow(textRenderer, label, x + 10, y + 8, active ? TEXT : MUTED);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        layout();
        if (listDirty) rebuildVisible();

        c.fill(0, 0, width, height, BG);
        fillRound(c, panelX + 2, panelY + 3, panelW, panelH, 0x90000000, 16);
        fillRound(c, panelX, panelY, panelW, panelH, FRAME, 16);
        drawBorder(c, panelX, panelY, panelW, panelH, BORDER);

        fillRound(c, panelX + 1, panelY + 1, panelW - 2, 40, HEADER, 15);
        fillRoundGradient(c, panelX + 14, panelY + 37, panelW - 28, 2, ACCENT, ACCENT_2, 1);
        c.drawTextWithShadow(textRenderer, "ABYSS", panelX + 14, panelY + 11, TEXT);
        c.drawTextWithShadow(textRenderer, "CLIENT", panelX + 96, panelY + 12, MUTED);

        fillRound(c, searchX, searchY, searchW, 24, 0xFF12182A, 9);
        drawBorder(c, searchX, searchY, searchW, 24, searchFocused ? ACCENT : BORDER);
        String searchText = search.isEmpty() ? "Search modules" : "Search: " + search;
        c.drawTextWithShadow(textRenderer, searchText, searchX + 9, searchY + 8, search.isEmpty() ? MUTED : TEXT);
        if (binding != null) {
            c.drawTextWithShadow(textRenderer,
                "Bind " + binding.getName() + "  |  ESC = NONE",
                panelX + 14, panelY + 25, 0xFFFFD479);
        }

        int topX = panelX + 20;
        int topY = panelY + 40;
        String[] topTabs = {"Modules", "Config", "Friends", "HUD"};
        for (String tab : topTabs) {
            int tabWidth = textRenderer.getWidth(tab) + 28;
            drawTab(c, tab, topX, topY, tab.equals(activeTopTab));
            topX += textRenderer.getWidth(tab) + 31;
        }

        if (!activeTopTab.equals("Modules")) {
            fillRound(c, panelX + 20, groupY + 38, panelW - 40, panelH - 122, BAR, 13);
            String pageTitle = activeTopTab.toUpperCase(Locale.ROOT);
            c.drawTextWithShadow(textRenderer, pageTitle, panelX + 38, groupY + 56, TEXT);
            if (activeTopTab.equals("Config")) {
                c.drawTextWithShadow(textRenderer, "Cấu hình tự động lưu khi thay đổi.", panelX + 38, groupY + 82, MUTED);
                c.drawTextWithShadow(textRenderer, "Xuất file hoặc kéo file .properties vào cửa sổ Minecraft.", panelX + 38, groupY + 98, MUTED);
                fillRound(c, panelX + 38, groupY + 126, 124, 28, CARD_HOVER, 8);
                drawBorder(c, panelX + 38, groupY + 126, 124, 28, BORDER);
                c.drawTextWithShadow(textRenderer, "Xuất config", panelX + 62, groupY + 136, TEXT);
                fillRound(c, panelX + 172, groupY + 126, 124, 28, CARD_HOVER, 8);
                drawBorder(c, panelX + 172, groupY + 126, 124, 28, BORDER);
                c.drawTextWithShadow(textRenderer, "Nhập config", panelX + 196, groupY + 136, TEXT);
                String status = awaitingConfigDrop ? "Đang chờ kéo file config vào Minecraft..." : configStatus;
                if (!status.isEmpty()) c.drawTextWithShadow(textRenderer, status, panelX + 38, groupY + 168, 0xFFFFD479);
                c.drawTextWithShadow(textRenderer, "File xuất: .minecraft/config/abyssclient-export.properties", panelX + 38, groupY + 188, MUTED);
            } else if (activeTopTab.equals("Friends")) {
                c.drawTextWithShadow(textRenderer, "Quản lý bạn bè chưa được triển khai trong bản này.", panelX + 38, groupY + 82, MUTED);
            } else if (activeTopTab.equals("HUD")) {
                c.drawTextWithShadow(textRenderer, "Bật hoặc tắt HUD trong Modules > Render.", panelX + 38, groupY + 82, MUTED);
                c.drawTextWithShadow(textRenderer, "Ví dụ: ArrayListHUD, ArmorHUD và TargetHUD.", panelX + 38, groupY + 98, MUTED);
            }
            super.render(c, mouseX, mouseY, delta);
            return;
        }

        int catX = panelX + 20;
        String[] groupLabels = {"Combat", "Movement", "Visuals", "Render", "Players", "Exploits"};
        for (Group item : Group.values()) {
            int tabWidth = textRenderer.getWidth(item.label) + 28;
            drawTab(c, item.label, catX, groupY, item == group);
            catX += textRenderer.getWidth(item.label) + 31;
        }

        if (listDirty) rebuildVisible();
        fillRound(c, gridX, gridY, gridW, gridBottom - gridY, BAR, 13);
        c.drawTextWithShadow(textRenderer, group.label.toUpperCase(Locale.ROOT), gridX + 10, gridY + 10, TEXT);
        c.drawTextWithShadow(textRenderer, visible.size() + " modules", gridX + gridW - 82, gridY + 10, MUTED);

        int listY = gridY + 34;
        int gap = 8;
        int maxScroll = Math.max(0, (int)Math.ceil(visible.size() / (double)columns) - rowsVisible);
        moduleScroll = Math.max(0, Math.min(moduleScroll, maxScroll));

        for (int i = moduleScroll * columns;
             i < visible.size() && i < (moduleScroll + rowsVisible) * columns; i++) {
            Module module = visible.get(i);
            int local = i - moduleScroll * columns;
            int x = gridX + 12 + (local % columns) * (cardW + gap);
            int y = listY + (local / columns) * (cardH + gap);
            boolean hover = mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + cardH;
            boolean enabled = module.isEnabled();

            fillRound(c, x, y, cardW, cardH, hover ? CARD_HOVER : CARD, 10);
            drawBorder(c, x, y, cardW, cardH, binding == module ? 0xFFFFD479 : (selected == module ? ACCENT : BORDER));
            fillRoundGradient(c, x + 1, y + 8, 3, cardH - 16, enabled ? ACCENT : BORDER, enabled ? ACCENT_2 : BORDER, 2);
            c.drawTextWithShadow(textRenderer, "◆", x + 10, y + 12, enabled ? ACCENT_2 : MUTED);

            int toggleX = x + cardW - 50;
            int toggleY = y + 8;
            fillRound(c, toggleX, toggleY, 28, 13, enabled ? ACCENT : OFF, 7);
            c.fill(enabled ? toggleX + 16 : toggleX + 2, toggleY + 2,
                   enabled ? toggleX + 26 : toggleX + 12, toggleY + 11, 0xFFF7F7FA);
            c.drawTextWithShadow(textRenderer, "⋮", x + cardW - 20, y + 11, MUTED);

            c.drawTextWithShadow(textRenderer, module.getName(), x + 10, y + cardH - 23, enabled ? TEXT : MUTED);
            String key = module.getKey() > 0
                ? InputUtil.fromKeyCode(module.getKey(), 0).getLocalizedText().getString() : "NONE";
            if (!key.isEmpty()) c.drawTextWithShadow(textRenderer, key, x + 10, y + cardH - 11, MUTED);
            c.drawTextWithShadow(textRenderer, "☆", x + cardW - 18, y + cardH - 23, MUTED);
        }

        if (selected != null) renderSettings(c, mouseX, mouseY);
        super.render(c, mouseX, mouseY, delta);
    }

    private void renderSettings(DrawContext c, int mouseX, int mouseY) {
        fillRound(c, settingsX, gridY, settingsW, gridBottom - gridY, PANEL, 13);
        drawBorder(c, settingsX, gridY, settingsW, gridBottom - gridY, BORDER);
        c.drawTextWithShadow(textRenderer, "SETTINGS", settingsX + 16, gridY + 14, TEXT);
        c.drawTextWithShadow(textRenderer, selected.getName(), settingsX + 16, gridY + 40, ACCENT);

        List<Setting> settings = selected.getSettings();
        int rowHeight = 23;
        int availableRows = Math.max(1, (gridBottom - settingsListY - 38) / rowHeight);
        int maxScroll = Math.max(0, settings.size() - availableRows);
        settingsScroll = Math.max(0, Math.min(settingsScroll, maxScroll));

        for (int i = settingsScroll; i < settings.size() && i < settingsScroll + availableRows; i++) {
            Setting setting = settings.get(i);
            int row = i - settingsScroll;
            int y = settingsListY + row * rowHeight;
            fillRound(c, settingsX + 8, y, settingsW - 16, 20, CARD, 7);
            String label = ViSettingTranslator.translate(setting.getName());
            c.drawTextWithShadow(textRenderer, label, settingsX + 12, y + 6, TEXT);

            if (isFastBreakMultiplier(setting)) {
                int sx = fastBreakSliderStart();
                int ex = fastBreakSliderEnd();
                double min = setting.getMinValue();
                double max = setting.getMaxValue();
                double ratio = max <= min ? 0.0 : (setting.getDoubleValue() - min) / (max - min);
                int thumb = sx + (int)Math.round((ex - sx) * Math.max(0.0, Math.min(1.0, ratio)));
                c.fill(sx, y + 9, ex, y + 13, OFF);
                c.fill(sx, y + 9, thumb, y + 13, ACCENT);
                fillRound(c, thumb - 3, y + 6, 7, 10, ACCENT_2, 4);
                String multiplier = "x" + setting.formatValue();
                int mw = textRenderer.getWidth(multiplier);
                c.drawTextWithShadow(textRenderer, multiplier, settingsX + settingsW - mw - 10, y - 1, 0xFFFFD479);
                continue;
            }
            String value = editing == setting ? numberBuffer + "_" : setting.formatValue();
            int valueWidth = textRenderer.getWidth(value);
            c.drawTextWithShadow(textRenderer, value,
                settingsX + settingsW - valueWidth - 12, y + 6,
                editing == setting ? 0xFFFFD479 : (setting.getType() == Setting.Type.BOOLEAN && setting.isEnabled() ? ACCENT : MUTED));
        }

        if (editing != null) {
            c.drawTextWithShadow(textRenderer, "Nhập số rồi Enter để lưu", settingsX + 12, gridBottom - 30, 0xFFFFD479);
            c.drawTextWithShadow(textRenderer, "Esc để hủy", settingsX + 12, gridBottom - 17, MUTED);
        } else {
            c.drawTextWithShadow(textRenderer, "Chuột trái: đổi giá trị", settingsX + 12, gridBottom - 18, MUTED);
        }
    }

    private boolean isFastBreakMultiplier(Setting setting) {
        return selected != null
            && selected.getName().equalsIgnoreCase("FastBreak")
            && setting != null
            && setting.getName().equalsIgnoreCase("BreakMultiplier")
            && setting.getType() == Setting.Type.NUMBER;
    }

    private int fastBreakSliderStart() { return settingsX + 100; }
    private int fastBreakSliderEnd() { return settingsX + settingsW - 38; }

    private void updateFastBreakSlider(Setting setting, double mouseX) {
        int start = fastBreakSliderStart();
        int end = fastBreakSliderEnd();
        double range = Math.max(1, end - start);
        double amount = Math.max(0.0, Math.min(1.0, (mouseX - start) / range));
        setting.setDoubleValue(setting.getMinValue() + (setting.getMaxValue() - setting.getMinValue()) * amount);
        ClientConfig.save();
    }

    private Module moduleAt(double mouseX, double mouseY) {
        int listY = gridY + 34;
        int gap = 8;
        for (int i = moduleScroll * columns;
             i < visible.size() && i < (moduleScroll + rowsVisible) * columns; i++) {
            int local = i - moduleScroll * columns;
            int x = gridX + 12 + (local % columns) * (cardW + gap);
            int y = listY + (local / columns) * (cardH + gap);
            if (mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + cardH) return visible.get(i);
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        layout();
        if (mouseX >= searchX && mouseX <= searchX + searchW && mouseY >= searchY && mouseY <= searchY + 28) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        int topX = panelX + 20;
        int topY = panelY + 40;
        String[] topTabs = {"Modules", "Config", "Friends", "HUD"};
        for (String tab : topTabs) {
            int w = textRenderer.getWidth(tab) + 28;
            if (mouseX >= topX && mouseX <= topX + w && mouseY >= topY && mouseY <= topY + 25) {
                activeTopTab = tab;
                selected = null;
                editing = null;
                binding = null;
                if (tab.equals("Config")) ClientConfig.save();
                return true;
            }
            topX += textRenderer.getWidth(tab) + 31;
        }

        if (activeTopTab.equals("Config") && mouseY >= groupY + 126 && mouseY <= groupY + 154) {
            if (mouseX >= panelX + 38 && mouseX <= panelX + 162) {
                boolean ok = ClientConfig.exportConfig();
                configStatus = ok ? "Đã xuất: abyssclient-export.properties" : "Xuất config thất bại.";
                awaitingConfigDrop = false;
                return true;
            }
            if (mouseX >= panelX + 172 && mouseX <= panelX + 296) {
                awaitingConfigDrop = true;
                configStatus = "Kéo file .properties từ máy tính vào cửa sổ game.";
                return true;
            }
        }

        if (mouseY >= groupY && mouseY <= groupY + 25) {
            int x = panelX + 20;
            for (Group item : Group.values()) {
                int w = textRenderer.getWidth(item.label) + 24;
                if (mouseX >= x && mouseX <= x + w) {
                    group = item;
                    selected = null;
                    settingsScroll = 0;
                    listDirty = true;
                    return true;
                }
                x += w + 7;
            }
        }

        if (selected != null && mouseX >= settingsX && mouseX <= settingsX + settingsW
                && mouseY >= settingsListY && mouseY < gridBottom - 34) {
            int index = settingsScroll + (int)((mouseY - settingsListY) / 23);
            List<Setting> settings = selected.getSettings();
            if (index >= 0 && index < settings.size()) {
                Setting setting = settings.get(index);
                if (button == 0 && isFastBreakMultiplier(setting)) {
                    editing = null;
                    draggingSlider = setting;
                    updateFastBreakSlider(setting, mouseX);
                    return true;
                }
                if (button == 1 && setting.getType() == Setting.Type.NUMBER) {
                    editing = setting;
                    numberBuffer = setting.formatValue();
                    return true;
                }
                if (button == 0) {
                    editing = null;
                    if (setting.getType() == Setting.Type.BOOLEAN) setting.toggleBool();
                    else if (setting.getType() == Setting.Type.MODE) setting.cycleMode();
                    else setting.stepValue(mouseX > settingsX + settingsW / 2 ? 1 : -1);
                    ClientConfig.save();
                    return true;
                }
            }
        }

        if (mouseY >= gridY + 28 && mouseY < gridBottom && mouseX >= gridX && mouseX <= gridX + gridW) {
            Module module = moduleAt(mouseX, mouseY);
            if (module != null) {
                if (button == 0) {
                    module.toggle();
                    ClientConfig.save();
                    return true;
                }
                if (button == 1) {
                    selected = module;
                    settingsScroll = 0;
                    editing = null;
                    return true;
                }
                if (button == 2) {
                    binding = module;
                    editing = null;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                binding.setKey(-1);
                binding = null;
                ClientConfig.save();
            } else if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                binding.setKey(-1);
                binding = null;
                ClientConfig.save();
            } else if (keyCode != GLFW.GLFW_KEY_UNKNOWN) {
                binding.setKey(keyCode);
                binding = null;
                ClientConfig.save();
            }
            return true;
        }

        if (editing != null) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                try {
                    if (!numberBuffer.isBlank() && !numberBuffer.equals("-") && !numberBuffer.equals(".") && !numberBuffer.equals(",")) editing.setDoubleValue(Double.parseDouble(numberBuffer.replace(',', '.')));
                } catch (NumberFormatException ignored) { }
                editing = null;
                ClientConfig.save();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { editing = null; return true; }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !numberBuffer.isEmpty()) {
                numberBuffer = numberBuffer.substring(0, numberBuffer.length() - 1);
                return true;
            }
            return true;
        }

        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { searchFocused = false; return true; }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                listDirty = true;
                return true;
            }
            if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && keyCode == GLFW.GLFW_KEY_A) {
                search = "";
                listDirty = true;
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (editing != null) {
            if (Character.isDigit(chr) && numberBuffer.length() < 12) numberBuffer += chr;
            else if ((chr == '.' || chr == ',') && !numberBuffer.contains(".") && !numberBuffer.contains(",")) numberBuffer += chr;
            else if (chr == '-' && numberBuffer.isEmpty()) numberBuffer = "-";
            return true;
        }
        if (searchFocused && !Character.isISOControl(chr) && search.length() < 48) {
            search += chr;
            listDirty = true;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSlider != null && button == 0) {
            updateFastBreakSlider(draggingSlider, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider != null) {
            draggingSlider = null;
            ClientConfig.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        layout();
        if (selected != null && mouseX >= settingsX && mouseX <= settingsX + settingsW) {
            int rows = Math.max(1, (gridBottom - settingsListY - 38) / 23);
            int max = Math.max(0, selected.getSettings().size() - rows);
            settingsScroll = Math.max(0, Math.min(max, settingsScroll + (vertical < 0 ? 1 : -1)));
            return true;
        }
        if (mouseX >= gridX && mouseX <= gridX + gridW) {
            int max = Math.max(0, (int)Math.ceil(visible.size() / (double)columns) - rowsVisible);
            moduleScroll = Math.max(0, Math.min(max, moduleScroll + (vertical < 0 ? 1 : -1)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    @Override
    public void close() {
        ClientConfig.save();
        super.close();
    }
}
