package abyss.client.ui;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.util.ClientConfig;
import abyss.client.util.ViSettingTranslator;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGUI extends Screen {
    private static final int BG = 0xE9101118;
    private static final int PANEL = 0xF0181B25;
    private static final int PANEL_ALT = 0xFF202431;
    private static final int ACCENT = 0xFF6875FF;
    private static final int ACCENT_DARK = 0xFF30365F;
    private static final int TEXT = 0xFFF2F0F7;
    private static final int MUTED = 0xFF9695A5;
    private static final int ON = 0xFF20232C;
    private static final int HOVER = 0xFF292D3B;

    private final Map<Category, Integer> scroll = new EnumMap<>(Category.class);
    private Category activeCategory = Category.PVP;
    private Module selected;
    private Module hovered;
    private String search = "";
    private boolean listeningForKey;
    private Setting editingNumber;
    private String numberInput = "";
    private int contentX, contentY, contentW, contentH, settingsX;
    private static long lastOpenedMs;

    public ClickGUI() {
        super(Text.literal("Abyss Client"));
    }

    public static void markOpenedNow() { lastOpenedMs = System.currentTimeMillis(); }
    public static long getLastOpenedMs() { return lastOpenedMs; }

    public static void setKeybindFor(String moduleName, int keyCode) {
        Module m = findModule(moduleName);
        if (m != null) {
            m.setKey(keyCode);
            ClientConfig.save();
        }
    }

    public static int getKeybindFor(String moduleName) {
        Module m = findModule(moduleName);
        return m == null ? -1 : m.getKey();
    }

    private static Module findModule(String name) {
        if (name == null) return null;
        for (Module m : ModuleManager.getInstance().getModules()) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    private List<Module> filteredModules() {
        List<Module> result = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT);
        for (Module m : ModuleManager.getInstance().getModules()) {
            if (m.getCategory() != activeCategory) continue;
            if (!q.isEmpty() && !m.getName().toLowerCase(Locale.ROOT).contains(q)
                    && !m.getViName().toLowerCase(Locale.ROOT).contains(q)) continue;
            result.add(m);
        }
        return result;
    }

    private void border(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y, x + 1, y + h, color);
        c.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, BG);
        int outerW = Math.min(1180, width - 28);
        int outerH = Math.min(650, height - 28);
        int ox = (width - outerW) / 2;
        int oy = (height - outerH) / 2;
        c.fill(ox, oy, ox + outerW, oy + outerH, PANEL);
        border(c, ox, oy, outerW, outerH, 0xFF343746);

        c.fill(ox, oy, ox + outerW, oy + 42, PANEL_ALT);
        c.drawTextWithShadow(textRenderer, "ABYSS", ox + 16, oy + 9, ACCENT);
        c.drawTextWithShadow(textRenderer, "CLIENT  /  1.21.1", ox + 72, oy + 10, MUTED);

        int searchW = 190;
        int searchX = ox + outerW - searchW - 16;
        c.fill(searchX, oy + 8, searchX + searchW, oy + 32, 0xFF12151D);
        border(c, searchX, oy + 8, searchW, 24, 0xFF3B4050);
        c.drawTextWithShadow(textRenderer, search.isEmpty() ? "Tim module..." : search, searchX + 8, oy + 16, search.isEmpty() ? MUTED : TEXT);
        if (listeningForKey) c.drawTextWithShadow(textRenderer, "NHAN PHIM...", searchX - 105, oy + 16, ACCENT);

        int tabY = oy + 52;
        int tabX = ox + 16;
        for (Category cat : Category.values()) {
            String label = cat.name();
            int tw = textRenderer.getWidth(label) + 20;
            boolean active = cat == activeCategory;
            c.fill(tabX, tabY, tabX + tw, tabY + 25, active ? ACCENT_DARK : PANEL_ALT);
            if (active) c.fill(tabX, tabY + 23, tabX + tw, tabY + 25, ACCENT);
            c.drawTextWithShadow(textRenderer, label, tabX + 10, tabY + 8, active ? TEXT : MUTED);
            tabX += tw + 7;
        }

        contentX = ox + 16;
        contentY = oy + 88;
        contentH = outerH - 104;
        settingsX = selected == null ? ox + outerW - 16 : ox + outerW - 300;
        contentW = settingsX - contentX - (selected == null ? 0 : 14);
        c.fill(contentX, contentY, contentX + contentW, contentY + contentH, 0xA912151D);
        if (selected != null) c.fill(settingsX, contentY, ox + outerW - 16, contentY + contentH, 0xFF141720);
        border(c, contentX, contentY, contentW, contentH, 0xFF303544);
        if (selected != null) border(c, settingsX, contentY, ox + outerW - 16 - settingsX, contentH, 0xFF303544);

        c.drawTextWithShadow(textRenderer, activeCategory.name() + " MODULES", contentX + 12, contentY + 10, TEXT);
        List<Module> modules = filteredModules();
        c.drawTextWithShadow(textRenderer, modules.size() + " modules", contentX + contentW - 82, contentY + 10, MUTED);

        int gridTop = contentY + 30;
        int gap = 8;
        int cardW = Math.max(150, (contentW - 36) / 4);
        int cardH = 92;
        int cols = Math.max(1, Math.min(4, (contentW - 16 + gap) / (cardW + gap)));
        cardW = (contentW - 16 - (cols - 1) * gap) / cols;
        int rowsVisible = Math.max(1, (contentH - 42) / (cardH + gap));
        int maxScroll = Math.max(0, (int)Math.ceil(modules.size() / (double)cols) - rowsVisible);
        int offset = Math.max(0, Math.min(scroll.getOrDefault(activeCategory, 0), maxScroll));
        scroll.put(activeCategory, offset);
        hovered = null;

        for (int i = offset * cols; i < modules.size() && i < (offset + rowsVisible) * cols; i++) {
            Module m = modules.get(i);
            int local = i - offset * cols;
            int x = contentX + 8 + (local % cols) * (cardW + gap);
            int y = gridTop + (local / cols) * (cardH + gap);
            boolean over = mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + cardH;
            if (over) hovered = m;
            boolean enabled = m.isEnabled();
            c.fill(x, y, x + cardW, y + cardH, enabled ? 0xFF222630 : (over ? 0xFF242731 : 0xFF1B1E26));
            border(c, x, y, cardW, cardH, selected == m ? ACCENT : 0xFF242832);
            c.drawTextWithShadow(textRenderer, "?", x + 13, y + 12, MUTED);
            int sw = 34, sh = 16, sx = x + cardW - 58, sy = y + 12;
            c.fill(sx, sy, sx + sw, sy + sh, enabled ? ACCENT : 0xFF11141A);
            c.fill(enabled ? sx + 18 : sx + 2, sy + 2, enabled ? sx + 32 : sx + 16, sy + 14, 0xFFF4F5FF);
            c.drawTextWithShadow(textRenderer, "⋮", x + cardW - 17, y + 12, MUTED);
            c.drawTextWithShadow(textRenderer, m.getName(), x + 12, y + cardH - 23, enabled ? TEXT : 0xFF9B9DA8);
            String bind = m.getKey() > 0 ? keyName(m.getKey()) : "";
            if (!bind.isEmpty()) c.drawTextWithShadow(textRenderer, bind, x + 12, y + cardH - 10, MUTED);
        }

        if (selected != null) renderSettings(c, mouseX, mouseY, settingsX, contentY, ox + outerW - 16, contentH);
        super.render(c, mouseX, mouseY, delta);
    }

    private void renderSettings(DrawContext c, int mouseX, int mouseY, int x, int y, int right, int h) {
        c.drawTextWithShadow(textRenderer, "SETTINGS", x + 12, y + 10, TEXT);
        if (selected == null) {
            c.drawTextWithShadow(textRenderer, "Chon module de xem", x + 12, y + 34, MUTED);
            c.drawTextWithShadow(textRenderer, "Chuột phải: Settings", x + 12, y + 50, MUTED);
            c.drawTextWithShadow(textRenderer, "Chuột giữa: Gan phim", x + 12, y + 64, MUTED);
            return;
        }
        c.drawTextWithShadow(textRenderer, selected.getName(), x + 12, y + 34, ACCENT);
        c.drawTextWithShadow(textRenderer, selected.getViDescription(), x + 12, y + 49, MUTED);
        int rowY = y + 72;
        int row = 25;
        List<Setting> settings = selected.getSettings();
        for (int i = 0; i < settings.size() && rowY + i * row < y + h - 8; i++) {
            Setting s = settings.get(i);
            int sy = rowY + i * row;
            boolean over = mouseX >= x + 8 && mouseX <= right - 8 && mouseY >= sy && mouseY < sy + 21;
            c.fill(x + 8, sy, right - 8, sy + 21, over ? HOVER : PANEL_ALT);
            String label = ViSettingTranslator.translate(s.getName());
            c.drawTextWithShadow(textRenderer, label, x + 14, sy + 7, TEXT);
            String value = editingNumber == s ? numberInput + "_" : s.formatValue();
            int vw = textRenderer.getWidth(value);
            c.drawTextWithShadow(textRenderer, value, right - vw - 15, sy + 7, ACCENT);
        }
        if (settings.isEmpty()) c.drawTextWithShadow(textRenderer, "Module nay chua co tuy chon.", x + 12, rowY, MUTED);
    }

    private static String keyName(int key) {
        if (key == GLFW.GLFW_KEY_TAB) return "TAB";
        if (key == GLFW.GLFW_KEY_SPACE) return "SPACE";
        if (key == GLFW.GLFW_KEY_LEFT_SHIFT) return "LSHIFT";
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) return "RSHIFT";
        return key >= 32 && key <=  Z_KEY_MAX ? Character.toString((char)key) : "K:" + key;
    }
    private static final int Z_KEY_MAX = 90;

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int outerW = Math.min(1180, width - 28);
        int outerH = Math.min(650, height - 28);
        int ox = (width - outerW) / 2;
        int oy = (height - outerH) / 2;
        int tabX = ox + 16;
        int tabY = oy + 52;
        for (Category cat : Category.values()) {
            int tw = textRenderer.getWidth(cat.name()) + 20;
            if (mx >= tabX && mx <= tabX + tw && my >= tabY && my <= tabY + 25) {
                activeCategory = cat;
                return true;
            }
            tabX += tw + 7;
        }
        if (hovered != null) {
            if (button == 0) {
                hovered.toggle();
                ClientConfig.save();
                return true;
            }
            if (button == 1) {
                selected = selected == hovered ? null : hovered;
                return true;
            }
            if (button == 2) {
                selected = hovered;
                listeningForKey = true;
                return true;
            }
        }
        if (selected != null && (button == 0 || button == 1)) {
            int rowY = contentY + 72;
            List<Setting> settings = selected.getSettings();
            for (int i = 0; i < settings.size(); i++) {
                int sy = rowY + i * 25;
                if (mx >= settingsX + 8 && mx <= width - 20 && my >= sy && my < sy + 21) {
                    Setting s = settings.get(i);
                    if (s.getType() == Setting.Type.NUMBER && button == 1) {
                        editingNumber = s;
                        numberInput = Integer.toString(s.getValue());
                        return true;
                    }
                    if (button == 1) return true;
                    editingNumber = null;
                    if (s.getType() == Setting.Type.BOOLEAN) s.toggleBool();
                    else if (s.getType() == Setting.Type.MODE) s.cycleMode();
                    else s.stepValue(mx > settingsX + 120 ? 1 : -1);
                    ClientConfig.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (editingNumber != null) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                try { if (!numberInput.isBlank() && !numberInput.equals("-")) editingNumber.setValue(Integer.parseInt(numberInput)); }
                catch (NumberFormatException ignored) {}
                editingNumber = null;
                ClientConfig.save();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { editingNumber = null; return true; }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !numberInput.isEmpty()) {
                numberInput = numberInput.substring(0, numberInput.length() - 1);
                return true;
            }
            return true;
        }
        if (listeningForKey && selected != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE) selected.setKey(-1);
            else selected.setKey(keyCode);
            listeningForKey = false;
            ClientConfig.save();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (editingNumber != null) {
            if (Character.isDigit(chr) && numberInput.length() < 9) numberInput += chr;
            else if (chr == '-' && numberInput.isEmpty()) numberInput = "-";
            return true;
        }
        if (!listeningForKey && !Character.isISOControl(chr) && search.length() < 32) {
            search += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (mx >= contentX && mx <= settingsX && my >= contentY && my <= contentY + contentH) {
            scroll.put(activeCategory, Math.max(0, scroll.getOrDefault(activeCategory, 0) + (vertical < 0 ? 1 : -1)));
            return true;
        }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    @Override
    public void close() {
        ClientConfig.save();
        super.close();
    }
}
