package abyss.client.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public class CharacterBgImageUtil {
    private static Identifier loadedId = null;
    private static String statusText = "Chưa nạp ảnh";
    private static boolean removeBgEnabled = true;

    public static boolean isRemoveBgEnabled() {
        return removeBgEnabled;
    }

    public static void toggleRemoveBg() {
        removeBgEnabled = !removeBgEnabled;
        reloadFromFile();
    }

    public static String getStatusText() {
        return statusText;
    }

    public static Identifier getLoadedTextureId() {
        return loadedId;
    }

    public static Path resolveBgDir() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Path base = (mc != null && mc.runDirectory != null)
            ? mc.runDirectory.toPath().resolve("config").resolve("abyss").resolve("charbg")
            : Paths.get("config", "abyss", "charbg");
        try {
            Files.createDirectories(base);
        } catch (Exception ignored) {}
        return base;
    }

    public static void reloadFromFile() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) return;
        Path dir = resolveBgDir();
        Path candidate = null;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.{png,PNG,jpg,JPG,jpeg,JPEG}")) {
            for (Path p : stream) {
                if (Files.isRegularFile(p)) {
                    candidate = p;
                    break;
                }
            }
        } catch (Exception ignored) {}

        if (candidate == null) {
            Path fallbackPng = dir.resolve("../background.png").normalize();
            Path fallbackJpg = dir.resolve("../background.jpg").normalize();
            if (Files.isRegularFile(fallbackPng)) candidate = fallbackPng;
            else if (Files.isRegularFile(fallbackJpg)) candidate = fallbackJpg;
        }

        if (candidate == null) {
            statusText = "Đặt ảnh vào config/abyss/charbg/";
            return;
        }

        try {
            BufferedImage src = ImageIO.read(candidate.toFile());
            if (src == null) {
                statusText = "Ảnh không hợp lệ";
                return;
            }

            BufferedImage processed = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < src.getHeight(); y++) {
                for (int x = 0; x < src.getWidth(); x++) {
                    processed.setRGB(x, y, src.getRGB(x, y));
                }
            }

            if (removeBgEnabled) {
                stripOuterBackground(processed);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(processed, "PNG", baos);
            try (NativeImage nativeImg = NativeImage.read(new ByteArrayInputStream(baos.toByteArray()))) {
                NativeImageBackedTexture tex = new NativeImageBackedTexture(nativeImg);
                Identifier id = Identifier.of("abyss", "char_bg_cutout");
                mc.getTextureManager().registerTexture(id, tex);
                loadedId = id;
            }

            statusText = (removeBgEnabled ? "[Tách nền] " : "[Gốc] ") + candidate.getFileName().toString();
        } catch (Exception e) {
            statusText = "Lỗi đọc ảnh: " + e.getMessage();
        }
    }

    private static void stripOuterBackground(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        if (w < 4 || h < 4) return;

        int bgArgb = img.getRGB(0, 0);
        int bgR = (bgArgb >> 16) & 0xFF;
        int bgG = (bgArgb >> 8) & 0xFF;
        int bgB = bgArgb & 0xFF;
        int tol = 38;

        boolean[][] visited = new boolean[h][w];
        Deque<int[]> queue = new ArrayDeque<>();

        for (int x = 0; x < w; x++) {
            queue.add(new int[]{x, 0});
            queue.add(new int[]{x, h - 1});
        }
        for (int y = 0; y < h; y++) {
            queue.add(new int[]{0, y});
            queue.add(new int[]{w - 1, y});
        }

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int cx = cur[0];
            int cy = cur[1];
            if (cx < 0 || cy < 0 || cx >= w || cy >= h || visited[cy][cx]) continue;
            visited[cy][cx] = true;

            int argb = img.getRGB(cx, cy);
            int a = (argb >>> 24) & 0xFF;
            if (a == 0) {
                img.setRGB(cx, cy, 0x00000000);
            } else {
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                int diff = Math.abs(r - bgR) + Math.abs(g - bgG) + Math.abs(b - bgB);
                if (diff <= tol * 3) {
                    img.setRGB(cx, cy, 0x00000000);
                } else {
                    continue;
                }
            }

            for (int k = 0; k < 4; k++) {
                int nx = cx + dx[k];
                int ny = cy + dy[k];
                if (nx >= 0 && ny >= 0 && nx < w && ny < h && !visited[ny][nx]) {
                    queue.add(new int[]{nx, ny});
                }
            }
        }
    }
}
