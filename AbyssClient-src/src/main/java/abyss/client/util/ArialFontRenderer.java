package abyss.client.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public class ArialFontRenderer {
    private static final Font ARIAL_BASE = loadArialFont();
    private static final Map<String, Identifier> CACHE = new HashMap<>();
    private static final Map<String, Integer> WIDTH_CACHE = new HashMap<>();

    private static Font loadArialFont() {
        String[] candidates = {
            "Arial",
            "Liberation Sans",
            "DejaVu Sans",
            "SansSerif"
        };
        for (String name : candidates) {
            Font f = new Font(name, Font.PLAIN, 14);
            if (f.getFamily().toLowerCase().contains("arial") || !name.equals("Arial")) {
                return f;
            }
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    }

    public static int getWidth(TextRenderer fallback, String text) {
        if (text == null || text.isEmpty()) return 0;
        String key = "w:" + text;
        Integer cached = WIDTH_CACHE.get(key);
        if (cached != null) return cached;

        try {
            BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = probe.createGraphics();
            g.setFont(ARIAL_BASE);
            FontMetrics fm = g.getFontMetrics();
            int w = Math.max(1, fm.stringWidth(text));
            g.dispose();
            WIDTH_CACHE.put(key, w);
            return w;
        } catch (Exception e) {
            return fallback.getWidth(text);
        }
    }

    public static void drawText(DrawContext context, TextRenderer fallback, String text, int x, int y, int argbColor, boolean shadow) {
        if (text == null || text.isEmpty()) return;
        try {
            String texKey = text + "|" + argbColor + "|" + shadow;
            Identifier id = CACHE.get(texKey);
            int drawW;
            int drawH;

            BufferedImage probe = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
            Graphics2D pg = probe.createGraphics();
            pg.setFont(ARIAL_BASE);
            FontMetrics fm = pg.getFontMetrics();
            drawW = Math.max(2, fm.stringWidth(text) + 4);
            drawH = Math.max(10, fm.getHeight() + 2);
            pg.dispose();

            if (id == null) {
                BufferedImage img = new BufferedImage(drawW, drawH, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = img.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setFont(ARIAL_BASE);

                if (shadow) {
                    g.setColor(new Color(0, 0, 0, 120));
                    g.drawString(text, 2, fm.getAscent() + 2);
                }

                int a = (argbColor >>> 24) & 0xFF;
                int r = (argbColor >>> 16) & 0xFF;
                int gr = (argbColor >>> 8) & 0xFF;
                int b = argbColor & 0xFF;
                g.setColor(new Color(r, gr, b, Math.max(20, a)));
                g.drawString(text, 1, fm.getAscent() + 1);
                g.dispose();

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(img, "PNG", baos);
                NativeImage nativeImg = NativeImage.read(baos.toByteArray());
                String safeSlug = Integer.toHexString(texKey.hashCode());
                NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> "abyssclient:arial_" + safeSlug, nativeImg);
                id = Identifier.of("abyssclient", "arial_" + safeSlug);
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
                if (CACHE.size() > 512) {
                    CACHE.clear();
                }
                CACHE.put(texKey, id);
            }

            context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y - 2, 0.0f, 0.0f, drawW, drawH, drawW, drawH);
        } catch (Exception e) {
            if (shadow) {
                context.drawTextWithShadow(fallback, text, x, y, argbColor);
            } else {
                context.drawText(fallback, text, x, y, argbColor, false);
            }
        }
    }
}
