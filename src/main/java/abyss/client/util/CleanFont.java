package abyss.client.util;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class CleanFont {
    public static int width(TextRenderer tr, String text) {
        if (text == null || text.isEmpty() || tr == null) return 0;
        return tr.getWidth(text);
    }

    public static void draw(DrawContext context, TextRenderer tr, String text, int x, int y, int color, boolean shadow) {
        if (text == null || text.isEmpty() || tr == null) return;
        if (shadow) {
            context.drawTextWithShadow(tr, text, x, y, color);
        } else {
            context.drawText(tr, text, x, y, color, false);
        }
    }
}
