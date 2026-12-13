package de.fusspfleger.styles;

import com.mojang.blaze3d.platform.InputConstants;
import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.effects.Effects;
import de.fusspfleger.styles.gui.HubScreen;
import de.fusspfleger.styles.util.DropProtection;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public class FusspflegerStylesClient implements ClientModInitializer {

    public static final String MOD_ID = "fusspfleger_styles";
    public static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        // Rebindable in Options > Controls > Key Binds > "Fusspfleger Styles"
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fusspfleger_styles.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category));

        ClientTickEvents.START_CLIENT_TICK.register(DropProtection::onStartTick);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new HubScreen(null));
                }
            }
            Effects.tick(client);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            Effects.onAttack(player, entity);
            return InteractionResult.PASS;
        });
    }
}
