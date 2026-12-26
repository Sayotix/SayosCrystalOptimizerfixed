package de.sayo.crystaloptimizer;

import com.mojang.blaze3d.platform.InputConstants;
import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.feature.CrystalBreakOptimizer;\nimport de.sayo.crystaloptimizer.feature.CrystalPlaceRepeater;
import de.sayo.crystaloptimizer.feature.ExplosionOptimizer;
import de.sayo.crystaloptimizer.feature.InputManager;
import de.sayo.crystaloptimizer.feature.PingMonitor;
import de.sayo.crystaloptimizer.gui.ClickGuiScreen;
import de.sayo.crystaloptimizer.hud.HudManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class SayosCrystalOptimizer implements ClientModInitializer {
    public static final String ID = "sayoscrystaloptimizer";

    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.sayoscrystaloptimizer.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        AttackEntityCallback.EVENT.register(CrystalBreakOptimizer::onAttack);
        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> InputManager.onEntityLoad(entity));
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> CrystalBreakOptimizer.onRemoved(entity));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                if (client.screen == null) client.setScreen(new ClickGuiScreen());
            }
            if (client.player == null) return;
            CrystalBreakOptimizer.tick();
            CrystalPlaceRepeater.tick(client);
            PingMonitor.tick(client);
            ExplosionOptimizer.tick(client);
            InputManager.tick();
            HudManager.tick(client);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            CrystalBreakOptimizer.clear();
            PingMonitor.clear();
            InputManager.clear();
            CrystalPlaceRepeater.reset();
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "hud"),
                (graphics, delta) -> HudManager.render(graphics));
    }
}
