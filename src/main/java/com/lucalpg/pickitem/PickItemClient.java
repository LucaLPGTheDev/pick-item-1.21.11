package com.lucalpg.pickitem;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class PickItemClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("pick_item", "main")
    );

    private static final KeyMapping REFILL_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.pick_item.refill",
                    InputConstants.Type.MOUSE,
                    GLFW.GLFW_MOUSE_BUTTON_MIDDLE,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (REFILL_KEY.consumeClick()) {
                refillHotbar(client);
            }
        });
    }

    private static void refillHotbar(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.screen != null) {
            return;
        }

        var player = client.player;
        var menu = player.inventoryMenu;

        // Only run against the normal player inventory, with an empty cursor.
        if (player.containerMenu != menu || !menu.getCarried().isEmpty()) {
            return;
        }

        Inventory inventory = player.getInventory();

        // Player inventory menu slots: main inventory 9-35, hotbar 36-44.
        // Inventory indices: main inventory 9-35, hotbar 0-8.
        for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
            ItemStack target = inventory.getItem(hotbarIndex);
            if (target.isEmpty() || !target.isStackable()
                    || target.getCount() >= target.getMaxStackSize()) {
                continue;
            }

            int targetMenuSlot = 36 + hotbarIndex;

            for (int sourceIndex = 9; sourceIndex < 36; sourceIndex++) {
                target = inventory.getItem(hotbarIndex);
                if (target.isEmpty() || target.getCount() >= target.getMaxStackSize()) {
                    break;
                }

                ItemStack source = inventory.getItem(sourceIndex);
                if (source.isEmpty()
                        || !ItemStack.isSameItemSameComponents(target, source)) {
                    continue;
                }

                // Pick up the source stack, merge into the matching hotbar stack,
                // then return any remainder to its original inventory slot.
                click(client, sourceIndex);
                click(client, targetMenuSlot);
                click(client, sourceIndex);
            }
        }
    }

    private static void click(Minecraft client, int slot) {
        client.gameMode.handleInventoryMouseClick(
                client.player.inventoryMenu.containerId,
                slot,
                0,
                ClickType.PICKUP,
                client.player
        );
    }
}
