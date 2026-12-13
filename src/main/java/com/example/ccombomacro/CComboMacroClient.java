package com.example.ccombomacro;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class CComboMacroClient implements ClientModInitializer {
    private static KeyBinding activateKey;
    private static KeyBinding gammaKey;
    private static boolean fullbrightEnabled = false;
    private static double previousGamma = 0.5D;

    // Resolve Q, E and 5 against the player's actual Controls > Key Binds.
    // This means Q/E work even when the player has rebound hotbar slots.
    private static final int[] HOTBAR_KEY_CODES = {
            GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_5
    };

    // 3 client ticks per step: one tick to send use, then a short release/
    // transition window. About 0.45 seconds for all three steps at 20 TPS.
    // This is a fast client-side cadence, not a promise about server acceptance.
    private static final int TICKS_PER_STEP = 3;

    private static boolean running = false;
    private static boolean useKeyIsDown = false;
    private static int step = 0;
    private static int tickInStep = 0;

    @Override
    public void onInitializeClient() {
        activateKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ccombomacro.activate",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.ccombomacro"
        ));

        gammaKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ccombomacro.gamma",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.ccombomacro"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client));
    }

    private static void tick(MinecraftClient client) {
        while (gammaKey.wasPressed()) {
            toggleFullbright(client);
        }

        if (client.player == null || client.interactionManager == null) {
            stop(client);
            return;
        }

        // Do not run while a GUI (inventory, chest, menu, etc.) is open,
        // because right-click would interact with the GUI instead of using the item.
        if (client.currentScreen != null) {
            stop(client);
            while (activateKey.wasPressed()) { /* clear queued presses */ }
            return;
        }

        if (!running && activateKey.wasPressed()) {
            running = true;
            step = 0;
            tickInStep = 0;
            startStep(client);
            return;
        }

        if (!running) return;

        tickInStep++;
        if (tickInStep == 1) {
            // Release after one client tick so Minecraft registers one right-click.
            client.options.useKey.setPressed(false);
            useKeyIsDown = false;
        }

        if (tickInStep >= TICKS_PER_STEP) {
            step++;
            if (step >= HOTBAR_SLOTS.length) {
                stop(client);
            } else {
                tickInStep = 0;
                startStep(client);
            }
        }
    }

    private static void toggleFullbright(MinecraftClient client) {
        if (!fullbrightEnabled) {
            previousGamma = client.options.getGamma().getValue();
            client.options.getGamma().setValue(100.0D);
            fullbrightEnabled = true;
        } else {
            client.options.getGamma().setValue(previousGamma);
            fullbrightEnabled = false;
        }
    }

    private static void startStep(MinecraftClient client) {
        int slot = findHotbarSlotForKey(client, HOTBAR_KEY_CODES[step]);
        if (slot < 0) {
            // The requested key is not currently bound to a hotbar slot.
            stop(client);
            return;
        }

        client.player.getInventory().setSelectedSlot(slot);
        client.options.useKey.setPressed(true);
        useKeyIsDown = true;
    }

    private static int findHotbarSlotForKey(MinecraftClient client, int keyCode) {
        for (int i = 0; i < client.options.hotbarKeys.length; i++) {
            if (client.options.hotbarKeys[i].getBoundKey().getCode() == keyCode) {
                return i;
            }
        }
        return -1;
    }

    private static void stop(MinecraftClient client) {
        if (useKeyIsDown && client != null) {
            client.options.useKey.setPressed(false);
        }
        useKeyIsDown = false;
        running = false;
        step = 0;
        tickInStep = 0;
    }
}
