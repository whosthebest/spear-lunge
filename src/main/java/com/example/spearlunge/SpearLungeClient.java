package com.example.spearlunge;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SpearLungeClient implements ClientModInitializer {
    private KeyBinding lungeKey;
    private int returnSlot = -1;

    @Override
    public void onInitializeClient() {
        lungeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spearlunge.lunge",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.create(Identifier.of("spearlunge", "main"))));

        ClientTickEvents.START_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        if (client.player == null) {
            returnSlot = -1;
            return;
        }
        PlayerInventory inventory = client.player.getInventory();

        // Swap back on the tick after the jab
        if (returnSlot != -1) {
            inventory.setSelectedSlot(returnSlot);
            returnSlot = -1;
            while (lungeKey.wasPressed()) { } // ignore presses made mid-swap
            return;
        }

        boolean pressed = false;
        while (lungeKey.wasPressed()) pressed = true;
        if (!pressed || client.currentScreen != null || client.player.isUsingItem()) return;

        int spearSlot = findSpear(inventory);
        if (spearSlot == -1) return;

        int current = inventory.getSelectedSlot();
        if (spearSlot != current) {
            returnSlot = current;
            inventory.setSelectedSlot(spearSlot);
        }

        // Queue one normal left click; the game handles it later this tick
        KeyBinding.onKeyPressed(InputUtil.fromTranslationKey(
                client.options.attackKey.getBoundKeyTranslationKey()));
    }

    private int findSpear(PlayerInventory inventory) {
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getStack(slot).isIn(ItemTags.SPEARS)) return slot;
        }
        return -1;
    }
}
