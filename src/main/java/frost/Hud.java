package frost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

final class Hud {
    private static final int BG = 0x90101018;

    static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        int accent = 0xFF000000 | Config.rgb();
        int w = g.guiWidth();
        int h = g.guiHeight();

        if (Config.on("Інфо (FPS, XYZ, пінг)")) {
            PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
            int ping = info == null ? 0 : info.getLatency();
            panel(g, 4, 4, 130, 38, accent);
            g.drawString(mc.font, "Frost Visuals", 9, 8, accent);
            g.drawString(mc.font, "FPS " + mc.getFps() + "  |  " + ping + " ms", 9, 19, 0xFFFFFFFF);
            g.drawString(mc.font, String.format("%.0f  %.0f  %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), 9, 30, 0xFFCCCCCC);
        }

        if (Config.on("Клавіші")) {
            int x = 4;
            int y = 48;
            key(g, "W", x + 22, y, 20, mc.options.keyUp.isDown(), accent);
            key(g, "A", x, y + 22, 20, mc.options.keyLeft.isDown(), accent);
            key(g, "S", x + 22, y + 22, 20, mc.options.keyDown.isDown(), accent);
            key(g, "D", x + 44, y + 22, 20, mc.options.keyRight.isDown(), accent);
            key(g, "SPACE", x, y + 44, 64, mc.options.keyJump.isDown(), accent);
        }

        if (Config.on("Броня")) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int y = h - 90;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    g.renderItem(stack, w - 22, y);
                    g.renderItemDecorations(mc.font, stack, w - 22, y);
                }
                y += 18;
            }
        }

        if (Config.on("Target HUD") && mc.crosshairPickEntity instanceof LivingEntity target && !target.isInvisible()) {
            int x = w / 2 + 14;
            int y = h / 2 + 10;
            float part = Math.max(0f, Math.min(1f, target.getHealth() / target.getMaxHealth()));
            String name = target.getName().getString();
            int width = Math.max(120, mc.font.width(name) + 12);
            panel(g, x, y, width, 34, accent);
            g.drawString(mc.font, name, x + 6, y + 5, 0xFFFFFFFF);
            g.drawString(mc.font, String.format("%.1f HP", target.getHealth()), x + 6, y + 16, 0xFFCCCCCC);
            g.fill(x + 6, y + 27, x + width - 6, y + 30, 0xFF333340);
            g.fill(x + 6, y + 27, x + 6 + (int) ((width - 12) * part), y + 30, accent);
        }

        if (Config.on("Приціл") && mc.options.getCameraType().isFirstPerson()) {
            int cx = w / 2;
            int cy = h / 2;
            g.fill(cx - 8, cy, cx - 5, cy + 1, accent);
            g.fill(cx + 6, cy, cx + 9, cy + 1, accent);
            g.fill(cx, cy - 8, cx + 1, cy - 5, accent);
            g.fill(cx, cy + 6, cx + 1, cy + 9, accent);
        }
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h, int accent) {
        g.fill(x, y, x + w, y + h, BG);
        g.fill(x, y, x + 2, y + h, accent);
    }

    private static void key(GuiGraphics g, String label, int x, int y, int w, boolean down, int accent) {
        g.fill(x, y, x + w, y + 20, down ? accent : BG);
        Minecraft mc = Minecraft.getInstance();
        g.drawString(mc.font, label, x + (w - mc.font.width(label)) / 2, y + 6, down ? 0xFF000000 : 0xFFFFFFFF);
    }
}
