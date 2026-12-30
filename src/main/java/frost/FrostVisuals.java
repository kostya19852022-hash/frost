package frost;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public class FrostVisuals implements ClientModInitializer {
    private int ticks;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("frostvisuals", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.frostvisuals.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT, category));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("frostvisuals", "hud"),
                (graphics, delta) -> Hud.render(graphics));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new MenuScreen());
            }
            effects(mc);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide() && Config.on("Ефект удару")) {
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI * 2 / 24;
                    world.addParticle(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight() / 2, entity.getZ(),
                            Math.cos(a) * 0.2, 0.05, Math.sin(a) * 0.2);
                }
            }
            return InteractionResult.PASS;
        });
    }

    private void effects(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.isPaused()) return;
        ticks++;
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        DustParticleOptions dust = new DustParticleOptions(Config.rgb(), 0.6f);

        boolean moving = mc.player.getDeltaMovement().horizontalDistanceSqr() > 0.003;
        if (Config.on("Шлейф") && moving) {
            mc.level.addParticle(dust, x, y + 0.15, z, 0, 0, 0);
        }

        // only in third person, so it does not block the view
        if (Config.on("Китайський капелюх") && !mc.options.getCameraType().isFirstPerson() && ticks % 3 == 0) {
            double top = y + mc.player.getBbHeight() + 0.35;
            for (int ring = 1; ring <= 3; ring++) {
                double radius = ring * 0.2;
                int points = ring * 8;
                for (int i = 0; i < points; i++) {
                    double a = i * Math.PI * 2 / points;
                    mc.level.addParticle(dust, x + Math.cos(a) * radius, top - ring * 0.08, z + Math.sin(a) * radius, 0, 0, 0);
                }
            }
        }
    }
}
