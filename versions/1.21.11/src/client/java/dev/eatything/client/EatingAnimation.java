package dev.eatything.client;

import dev.eatything.MealAbility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.GuiGraphics;

public final class EatingAnimation {
    private static final int DURATION_MS = 1900;
    private static long started;
    private static String source = "";
    private static String ability = "";
    private static ItemStack icon = ItemStack.EMPTY;
    private static boolean burped;

    private EatingAnimation() {
    }

    public static void start(String sourceName, String abilityId, ItemStack item) {
        source = sourceName;
        ability = abilityId;
        icon = item;
        started = System.currentTimeMillis();
        burped = false;
    }

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        if (!active()) return;
        draw(new Pen() {
            @Override public void fill(int x1, int y1, int x2, int y2, int color) { graphics.fill(x1, y1, x2, y2, color); }
            @Override public void item(ItemStack stack, int x, int y) { graphics.renderItem(stack, x, y); }
            @Override public void centered(Component text, Font font, int x, int y, int color) { graphics.drawCenteredString(font, text, x, y, color); }
        }, false);
    }

    private interface Pen {
        void fill(int x1, int y1, int x2, int y2, int color);
        void item(ItemStack stack, int x, int y);
        void centered(Component text, Font font, int x, int y, int color);
    }

    private static boolean active() {
        return System.currentTimeMillis() - started < DURATION_MS;
    }

    private static float progress() {
        return Math.min(1.0F, (System.currentTimeMillis() - started) / (float) DURATION_MS);
    }

    private static void draw(Pen pen, boolean hideGuiOnNewRenderer) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        if (client.options.hideGui) return;
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();
        int cx = width / 2;
        int top = Math.max(8, height / 2 - 126);
        float time = progress();

        pen.fill(cx - 119, top - 4, cx + 119, top + 250, 0xD90B0D10);
        pen.fill(cx - 117, top - 2, cx + 117, top + 248, 0xFF171C20);
        pen.fill(cx - 113, top + 2, cx - 110, top + 244, 0xFF65D64A);
        pen.fill(cx + 110, top + 2, cx + 113, top + 244, 0xFF65D64A);

        float open = time < 0.62F ? smooth(0.0F, 0.62F, time) : 1.0F - smooth(0.68F, 0.94F, time);
        open = Math.max(0.08F, open);
        int faceCy = top + 96;
        drawFace(pen, cx, faceCy, open);

        float reach = time < 0.48F ? smooth(0.08F, 0.48F, time) : 1.0F - smooth(0.5F, 0.72F, time);
        if (reach > 0.02F && time < 0.76F) {
            drawTongue(pen, cx, faceCy + 36, reach);
            drawFood(pen, cx, faceCy + 36 + (int) (reach * 46));
        }

        if (time > 0.77F) {
            drawBurst(pen, cx, faceCy + 45, time);
        }
        pen.centered(Component.translatable("eatything.gained", source,
                Component.translatable(MealAbility.byId(ability).label())), client.font, cx, top + 225, 0xFFB8FFAD);

        if (time > 0.76F && !burped) {
            burped = true;
            client.player.playSound(SoundEvents.PLAYER_BURP, 0.8F, 0.75F);
        }
    }

    private static void drawFace(Pen pen, int cx, int cy, float open) {
        // A little blocky Steve, drawn with rectangles so it looks the same on every version.
        pen.fill(cx - 72, cy - 72, cx + 72, cy + 72, 0xFFC68757);
        pen.fill(cx - 72, cy - 72, cx + 72, cy - 46, 0xFF3D2619);
        pen.fill(cx - 72, cy - 46, cx - 58, cy - 8, 0xFF3D2619);
        pen.fill(cx + 58, cy - 46, cx + 72, cy - 8, 0xFF3D2619);
        pen.fill(cx - 58, cy - 38, cx - 34, cy - 28, 0xFF42291C);
        pen.fill(cx + 34, cy - 38, cx + 58, cy - 28, 0xFF42291C);
        pen.fill(cx - 54, cy - 26, cx - 38, cy - 16, 0xFFECEFF1);
        pen.fill(cx + 38, cy - 26, cx + 54, cy - 16, 0xFFECEFF1);
        pen.fill(cx - 49, cy - 24, cx - 42, cy - 17, 0xFF3B5BB5);
        pen.fill(cx + 42, cy - 24, cx + 49, cy - 17, 0xFF3B5BB5);
        pen.fill(cx - 7, cy - 20, cx + 7, cy + 2, 0xFFA66A43);
        pen.fill(cx - 10, cy - 2, cx + 10, cy + 4, 0xFF7A4B2E);

        int mouthTop = cy + 28;
        int mouthHeight = (int) (12 + open * 62);
        drawMouth(pen, cx, mouthTop, mouthHeight, open);
    }

    private static void drawMouth(Pen pen, int cx, int top, int mouthHeight, float open) {
        int half = 43;
        for (int row = 0; row < mouthHeight; row += 3) {
            float curve = (float) Math.sin(Math.PI * row / Math.max(1, mouthHeight));
            int inset = (int) ((1.0F - curve) * 17.0F);
            pen.fill(cx - half + inset, top + row, cx + half - inset, top + row + 3, 0xFF21060A);
        }
        pen.fill(cx - 31, top + mouthHeight - 13, cx + 31, top + mouthHeight - 5, 0xFFA92F49);

        int toothDepth = (int) (8 + open * 15);
        int[] teeth = {-35, -22, -9, 4, 17, 30};
        for (int x : teeth) {
            for (int row = 0; row < toothDepth; row += 2) {
                int inset = row / 2;
                pen.fill(cx + x - 5 + inset, top + row, cx + x + 5 - inset, top + row + 2, 0xFFDCE4E7);
                pen.fill(cx + x - 4 + inset, top + row, cx + x - 1, top + row + 2, 0xFFFFFFFF);
            }
        }
        int lowerDepth = Math.max(3, toothDepth - 5);
        for (int x : teeth) {
            for (int row = 0; row < lowerDepth; row += 2) {
                int inset = row / 2;
                pen.fill(cx + x - 4 + inset, top + mouthHeight - row - 2,
                        cx + x + 4 - inset, top + mouthHeight - row, 0xFFAAB8BD);
            }
        }
    }

    private static void drawTongue(Pen pen, int cx, int mouth, float reach) {
        int tip = mouth + (int) (reach * 46);
        int half = 14;
        for (int y = mouth - 6; y < tip; y += 3) {
            float t = (y - mouth + 6) / (float) Math.max(1, tip - mouth + 6);
            int w = (int) (half * (0.65F + Math.sin(t * Math.PI) * 0.55F));
            pen.fill(cx - w, y, cx + w, y + 3, 0xFFB52E4E);
            pen.fill(cx - w + 3, y, cx + w - 4, y + 1, 0xFFE45873);
        }
        pen.fill(cx - 18, tip - 4, cx + 18, tip + 7, 0xFFB52E4E);
        pen.fill(cx - 10, tip + 2, cx + 10, tip + 6, 0xFFE45873);
    }

    private static void drawFood(Pen pen, int cx, int y) {
        if (!icon.isEmpty()) {
            pen.item(icon, cx - 8, y - 8);
        }
    }

    private static void drawBurst(Pen pen, int cx, int cy, float time) {
        float age = (time - 0.77F) / 0.23F;
        for (int i = 0; i < 34; i++) {
            float angle = (float) (i * 2.399963);
            float speed = 16.0F + (i % 7) * 5.0F;
            float x = cx + (float) Math.cos(angle) * speed * age;
            float y = cy + (float) Math.sin(angle) * speed * age + age * age * 42.0F;
            int size = 2 + i % 3;
            int alpha = (int) (255 * (1.0F - age));
            pen.fill((int) x, (int) y, (int) x + size, (int) y + size,
                    (alpha << 24) | (i % 2 == 0 ? 0x72F04F : 0x3DBA35));
        }
    }

    private static float smooth(float from, float to, float value) {
        float x = Math.max(0.0F, Math.min(1.0F, (value - from) / (to - from)));
        return x * x * (3.0F - 2.0F * x);
    }
}
