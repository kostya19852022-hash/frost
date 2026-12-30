package frost;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class MenuScreen extends Screen {
    MenuScreen() {
        super(Component.literal("Frost Visuals"));
    }

    @Override
    protected void init() {
        int y = 40;
        for (String key : Config.FLAGS.keySet()) {
            addRenderableWidget(Button.builder(label(key), b -> {
                Config.FLAGS.put(key, !Config.on(key));
                b.setMessage(label(key));
                Config.save();
            }).bounds(width / 2 - 100, y, 200, 20).build());
            y += 22;
        }
        addRenderableWidget(Button.builder(colorLabel(), b -> {
            Config.color = (Config.color + 1) % Config.COLORS.length;
            b.setMessage(colorLabel());
            Config.save();
        }).bounds(width / 2 - 100, y + 4, 200, 20).build());
    }

    private static Component label(String key) {
        return Component.literal(key + ": " + (Config.on(key) ? "УВІМК" : "ВИМК"));
    }

    private static Component colorLabel() {
        return Component.literal("Колір: " + Config.COLOR_NAMES[Config.color]);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 20, 0xFF000000 | Config.rgb());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
